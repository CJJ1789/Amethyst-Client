package net.client.util;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.client.MinecraftClient;

/**
 * 账号 token 的静态加密（AES-256-GCM）。
 *
 * <p>这不是"防住本机恶意进程"级别的保护：密钥就在同一个 config 目录里，
 * 能读到账号文件的人通常也能读到密钥。它解决的是更常见的问题——
 * token 以明文躺在 json 里，被网盘同步、误上传、日志/截图、备份工具、
 * 或者同机其他账户直接 grep 到。加密后这些场景都拿不到明文。</p>
 *
 * <p>1.0.3_x：密钥文件 {@code config/client-accounts.key} 首次使用时生成，
 * 权限同样收紧到仅当前用户可读写。密钥丢失后旧 token 无法解密，只能重新登录。</p>
 */
public final class TokenCipher {
   private static final String PREFIX = "v1:";
   private static final int IV_BYTES = 12;
   private static final int TAG_BITS = 128;
   private static final SecureRandom RANDOM = new SecureRandom();
   private static byte[] key;
   private static boolean keyFailed;

   private TokenCipher() {
   }

   /** 加密一个 token；失败时返回 null，由调用方决定是否回退明文。 */
   public static String encrypt(String plain) {
      if (plain == null || plain.isEmpty()) {
         return "";
      }
      byte[] k = key();
      if (k == null) {
         return null;
      }
      try {
         byte[] iv = new byte[IV_BYTES];
         RANDOM.nextBytes(iv);
         Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
         cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(k, "AES"), new GCMParameterSpec(TAG_BITS, iv));
         byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
         return PREFIX + Base64.getEncoder().encodeToString(iv) + ":"
               + Base64.getEncoder().encodeToString(ct);
      } catch (Throwable t) {
         ClientLog.warn("token 加密失败，本次以明文写入", t);
         return null;
      }
   }

   /** 解密 {@link #encrypt(String)} 的结果；不是本格式或失败时返回 null。 */
   public static String decrypt(String stored) {
      if (stored == null || stored.isEmpty()) {
         return "";
      }
      if (!stored.startsWith(PREFIX)) {
         return null;
      }
      byte[] k = key();
      if (k == null) {
         return null;
      }
      try {
         String body = stored.substring(PREFIX.length());
         int split = body.indexOf(':');
         if (split <= 0) {
            return null;
         }
         byte[] iv = Base64.getDecoder().decode(body.substring(0, split));
         byte[] ct = Base64.getDecoder().decode(body.substring(split + 1));
         Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
         cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(k, "AES"), new GCMParameterSpec(TAG_BITS, iv));
         return new String(cipher.doFinal(ct), StandardCharsets.UTF_8);
      } catch (Throwable t) {
         ClientLog.warn("token 解密失败（密钥文件丢失或数据损坏）", t);
         return null;
      }
   }

   private static synchronized byte[] key() {
      if (key != null || keyFailed) {
         return key;
      }
      try {
         File target = keyFile();
         if (target.isFile()) {
            byte[] loaded = Files.readAllBytes(target.toPath());
            if (loaded.length == 32) {
               key = loaded;
               return key;
            }
            // 长度不对时先把旧密钥留档，再生成新密钥。直接把旧文件覆盖掉会让
            // 旧 token 永久无法解密，连“以后修好密钥再试”的机会都没有。
            File bad = new File(target.getPath() + ".bad-" + System.currentTimeMillis());
            try {
               Files.move(target.toPath(), bad.toPath(),
                     java.nio.file.StandardCopyOption.REPLACE_EXISTING);
               ClientLog.warn("账号密钥文件长度异常（" + loaded.length + " 字节），已备份为 "
                     + bad.getName() + " 并重新生成；旧 token 需要重新登录");
            } catch (Throwable moveFailure) {
               ClientLog.warn("账号密钥文件长度异常（" + loaded.length + " 字节），且无法备份旧文件；将重新生成", moveFailure);
            }
         }
         byte[] created = new byte[32];
         RANDOM.nextBytes(created);
         Path tmp = new File(target.getPath() + ".tmp").toPath();
         Files.write(tmp, created, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
               StandardOpenOption.WRITE);
         Accounts.tightenPermissions(tmp.toFile());
         try {
            Files.move(tmp, target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                  java.nio.file.StandardCopyOption.ATOMIC_MOVE);
         } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
            Files.move(tmp, target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
         }
         Accounts.tightenPermissions(target);
         key = created;
      } catch (Throwable t) {
         keyFailed = true;
         ClientLog.warn("无法创建/读取账号密钥，token 将以明文保存", t);
      }
      return key;
   }

   private static File keyFile() {
      File dir = new File(MinecraftClient.getInstance().runDirectory, "config");
      if (!dir.exists()) {
         dir.mkdirs();
      }
      return new File(dir, "client-accounts.key");
   }
}
