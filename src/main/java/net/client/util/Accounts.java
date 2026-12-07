package net.client.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.client.mixin.SessionAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Session;

/**
 * Account storage plus the immutable "launcher" account.
 *
 * <p>The session the game starts with is always kept as a synthetic, non-deletable
 * entry.  Deleting the last saved account therefore falls back to that session
 * instead of leaving the game on the account that was just removed.</p>
 */
public final class Accounts {
   private static final List<Accounts.Account> LIST = new ArrayList<>();
   private static int current = -1;
   private static boolean loaded;
   private static boolean loadFailed;
   /** 上一次读到的是旧版明文 token，保存时要跳过明文 .bak 备份。 */
   private static boolean plaintextOnDisk;
   private static boolean usingLauncher;
   private static Accounts.Account launcher;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   private Accounts() {
   }

   /** Apply the saved selection (or the launcher session) once the title screen exists. */
   public static void bootstrap() {
      load();
      if (current >= 0 && current < LIST.size()) {
         apply(LIST.get(current));
      } else {
         current = -1;
         applyLauncher();
      }
   }

   public static List<Accounts.Account> list() {
      load();
      return LIST;
   }

   public static int currentIndex() {
      load();
      return current;
   }

   public static Accounts.Account current() {
      load();
      return current >= 0 && current < LIST.size() ? LIST.get(current) : null;
   }

   /** The session the launcher started the game with; never stored on disk. */
   public static Accounts.Account launcher() {
      load();
      captureLauncher();
      return launcher;
   }

   public static boolean usingLauncher() {
      load();
      return usingLauncher;
   }

   public static void remove(int index) {
      load();
      if (index < 0 || index >= LIST.size()) {
         return;
      }

      LIST.remove(index);
      if (current > index) {
         current--;
      } else if (current == index) {
         if (LIST.isEmpty()) {
            current = -1;
            applyLauncher();
         } else {
            current = Math.min(index, LIST.size() - 1);
            apply(LIST.get(current));
         }
      } else if (current < 0) {
         applyLauncher();
      }
      save();
   }

   public static void add(Accounts.Account account) {
      load();
      if (account == null) {
         return;
      }
      account = normalize(account);

      for (int i = 0; i < LIST.size(); i++) {
         Accounts.Account existing = LIST.get(i);
         if (existing != null && existing.name.equalsIgnoreCase(account.name)
               && existing.type.equals(account.type)) {
            LIST.set(i, account);
            current = i;
            save();
            apply(account);
            return;
         }
      }

      LIST.add(account);
      current = LIST.size() - 1;
      save();
      apply(account);
   }

   public static void select(int index) {
      load();
      if (index >= 0 && index < LIST.size()) {
         current = index;
         save();
         apply(LIST.get(index));
      }
   }

   public static void selectLauncher() {
      load();
      current = -1;
      save();
      applyLauncher();
   }

   public static boolean apply(Accounts.Account account) {
      if (account == null) {
         return false;
      }
      usingLauncher = "launcher".equals(account.type);
      String userType = account.userType;
      if (userType == null || userType.isEmpty()) {
         userType = !"microsoft".equals(account.type) && !"token".equals(account.type) ? "legacy" : "mojang";
      }
      Session session = new Session(account.name, dashed(account.uuid), account.token, userType);

      try {
         ((SessionAccessor)MinecraftClient.getInstance()).client$setSession(session);
         return true;
      } catch (Exception var5) {
         ClientLog.warn("SessionAccessor 写会话失败，转反射兜底", var5);

         try {
            MinecraftClient client = MinecraftClient.getInstance();
            // 1.0.2_1：运行时类/字段都被重映射成 intermediary，写死 "session" 必然
            // NoSuchFieldException；改成按字段类型（Session）扫，名字变了也能命中。
            Field field = findSessionField(MinecraftClient.class);
            if (field == null) {
               ClientLog.warn("找不到 Session 字段，无法切换账号");
               return false;
            }
            field.setAccessible(true);
            field.set(client, session);
            return true;
         } catch (Exception var4) {
            return false;
         }
      }
   }

   /** 在类及其父类里找类型为 Session 的字段（只用类型，不依赖字段名）。 */
   private static Field findSessionField(Class<?> type) {
      for (Class<?> c = type; c != null; c = c.getSuperclass()) {
         for (Field f : c.getDeclaredFields()) {
            if (f.getType() == Session.class) {
               return f;
            }
         }
      }
      return null;
   }

   private static void applyLauncher() {
      captureLauncher();
      if (launcher != null) {
         apply(launcher);
      } else {
         usingLauncher = true;
      }
   }

   private static void captureLauncher() {
      if (launcher != null) {
         return;
      }
      try {
         MinecraftClient client = MinecraftClient.getInstance();
         Session session = client == null ? null : client.getSession();
         if (session == null) {
            return;
         }
         Accounts.Account account = new Accounts.Account();
         account.type = "launcher";
         account.name = session.getUsername() == null ? "" : session.getUsername();
         account.uuid = session.getUuid() == null ? "" : session.getUuid();
         account.token = session.getAccessToken() == null ? "" : session.getAccessToken();
         account.userType = session.getAccountType() == null ? "legacy"
                 : session.getAccountType().name().toLowerCase(java.util.Locale.ROOT);
         launcher = account;
      } catch (Exception e) {
         ClientLog.warn("记录启动器账号失败", e);
      }
   }

   public static String offlineUuid(String name) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)).toString().replace("-", "");
   }

   public static String dashed(String uuid) {
      if (uuid == null) {
         return "";
      } else {
         String s = uuid.replace("-", "").trim();
         return s.length() != 32
            ? s
            : s.substring(0, 8) + "-" + s.substring(8, 12) + "-" + s.substring(12, 16) + "-" + s.substring(16, 20) + "-" + s.substring(20);
      }
   }

   private static File file() {
      File dir = new File(MinecraftClient.getInstance().runDirectory, "config");
      if (!dir.exists()) {
         dir.mkdirs();
      }

      return new File(dir, "client-accounts.json");
   }

   private static void load() {
      if (loaded) {
         return;
      }
      loaded = true;
      captureLauncher();

      File file = file();
      if (!file.isFile()) {
         return;
      }
      try {
         String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
         Accounts.Saved saved = (Accounts.Saved)GSON.fromJson(json, Accounts.Saved.class);
         if (saved == null) {
            throw new java.io.IOException("账号文件内容为空");
         }
         if (saved.accounts != null) {
            for (int i = 0; i < saved.accounts.size(); i++) {
               Accounts.Account account = saved.accounts.get(i);
               // JSON 里可能出现 null 项 / 缺字段的项；直接塞进 LIST 会让设置页和
               // save() 在后面某次遍历时 NPE。这里一次性补成可用的账号对象。
               if (account != null) {
                  LIST.add(normalize(account));
               }
            }
         }

         current = saved.current;

         // 1.0.3_x：token 改为 AES-GCM 静态加密。旧文件里的 token 是明文，
         // 读进来后立刻重写一遍，顺手把可能残留的明文 .bak 删掉。
         boolean legacyPlaintext = false;
         for (int i = 0; i < LIST.size(); i++) {
            Accounts.Account account = LIST.get(i);
            if (account == null) {
               continue;
            }
            if (account.tokenEnc != null && !account.tokenEnc.isEmpty()) {
               String decrypted = TokenCipher.decrypt(account.tokenEnc);
               if (decrypted != null && !decrypted.isEmpty()) {
                  account.token = decrypted;
                  account.tokenEnc = "";
               } else {
                  // 解不开就保留密文，等密钥恢复后再试；不要用空 token 覆盖掉它。
                  ClientLog.warn("账号 " + account.name + " 的 token 无法解密（密钥丢失或数据损坏）");
               }
            } else if (account.token != null && !account.token.isEmpty()) {
               legacyPlaintext = true;
            }
         }
         plaintextOnDisk = legacyPlaintext;
         if (legacyPlaintext) {
            save();
            try {
               Files.deleteIfExists(new File(file.getPath() + ".bak").toPath());
            } catch (Throwable ignored) {
            }
         }
         // 1.0.2：老版本写下的文件是 644，只在「下一次保存」时才被收紧。
         // 读到就顺手修一次，别让 token 在磁盘上继续对同机其他账户可读。
         tightenPermissions(file);
      } catch (Throwable t) {
         // 解析失败时先把原文件留一份，再继续用空列表；绝不能直接让下一次保存
         // 用空列表覆盖掉用户原有的账号。原文件改名后保存会写新文件，旧数据仍可恢复。
         quarantineCorrupt(file, t);
      }
   }

   private static Accounts.Account normalize(Accounts.Account account) {
      if (account == null) {
         account = new Accounts.Account();
      }
      if (account.type == null || account.type.isEmpty()) {
         account.type = "offline";
      }
      if (account.name == null) {
         account.name = "";
      }
      if (account.uuid == null) {
         account.uuid = "";
      }
      if (account.token == null) {
         account.token = "";
      }
      if (account.tokenEnc == null) {
         account.tokenEnc = "";
      }
      return account;
   }

   private static void quarantineCorrupt(File file, Throwable cause) {
      File backup = new File(file.getParentFile(), file.getName() + ".corrupt-" + System.currentTimeMillis());
      boolean backedUp = false;
      try {
         Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
         tightenPermissions(backup);
         backedUp = true;
         ClientLog.warn("读取账号文件失败，原文件已备份到 " + backup.getName() + "，本次使用空列表", cause);
      } catch (Throwable copyFailure) {
         ClientLog.warn("读取账号文件失败，且无法备份原文件；为避免覆盖，本次不自动保存", cause);
         ClientLog.warn("备份账号文件失败", copyFailure);
         loadFailed = true;
      }
      if (backedUp) {
         try {
            Files.deleteIfExists(file.toPath());
         } catch (Throwable deleteFailure) {
            // 副本已经存在时，原文件删不掉也没什么关系：保存会用原子替换覆盖它。
            ClientLog.warn("删除损坏的账号文件失败", deleteFailure);
         }
      }
   }

   private static void save() {
      if (loadFailed) {
         ClientLog.warn("账号文件之前读取失败且无法备份，拒绝自动覆盖；请手动处理 config/client-accounts.json");
         return;
      }
      File target = null;
      File tmp = null;
      try {
         Accounts.Saved saved = new Accounts.Saved();
         saved.accounts = new ArrayList<Accounts.Account>();
         for (int i = 0; i < LIST.size(); i++) {
            Accounts.Account account = LIST.get(i);
            if (account != null) {
               saved.accounts.add(account.copyForDisk());
            }
         }
         saved.current = current;
         target = file();
         tmp = new File(target.getPath() + ".tmp");
         byte[] bytes = GSON.toJson(saved).getBytes(StandardCharsets.UTF_8);
         Files.write(tmp.toPath(), bytes, StandardOpenOption.CREATE,
               StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
         // 文件里是 accessToken，临时文件也要先收紧权限，再替换正式文件。
         tightenPermissions(tmp);
         File backup = new File(target.getPath() + ".bak");
         if (plaintextOnDisk) {
            // 旧文件里是明文 token，绝不能复制成 .bak 再留在磁盘上。
            Files.deleteIfExists(backup.toPath());
         } else if (target.isFile()) {
            Files.copy(target.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            tightenPermissions(backup);
         }
         try {
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING,
                  StandardCopyOption.ATOMIC_MOVE);
         } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
         }
         tightenPermissions(target);
         plaintextOnDisk = false;
      } catch (Throwable t) {
         ClientLog.warn("保存账号文件失败", t);
         if (tmp != null) {
            try {
               Files.deleteIfExists(tmp.toPath());
            } catch (Throwable ignored) {
            }
         }
      }
   }

   /**
    * 把账号文件收紧成「仅当前用户可读写」。
    * POSIX 用 600；Windows 等 ACL 文件系统上改为只保留 owner 的完全控制项。
    * 两者都不可用时只记录日志，不再静默跳过。
    */
   static void tightenPermissions(File target) {
      Path path = target.toPath();
      try {
         Files.setPosixFilePermissions(path,
               EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
         return;
      } catch (UnsupportedOperationException ignored) {
         // Windows / FAT 等没有 POSIX 权限，继续尝试 ACL。
      } catch (java.io.IOException | SecurityException e) {
         ClientLog.warn("无法收紧账号文件权限（POSIX）: " + target, e);
         return;
      }

      try {
         AclFileAttributeView view = Files.getFileAttributeView(path, AclFileAttributeView.class);
         if (view == null) {
            ClientLog.warn("无法收紧账号文件权限：文件系统不支持 POSIX 或 ACL: " + target);
            return;
         }
         AclEntry entry = AclEntry.newBuilder()
               .setType(AclEntryType.ALLOW)
               .setPrincipal(view.getOwner())
               .setPermissions(EnumSet.allOf(AclEntryPermission.class))
               .build();
         view.setAcl(Collections.singletonList(entry));
      } catch (Throwable t) {
         ClientLog.warn("无法收紧账号文件权限（ACL）: " + target, t);
      }
   }

   public static final class Account {
      public String type = "offline";
      public String name = "";
      public String uuid = "";
      /** 运行期的明文 token，只存在于内存；落盘时改写成 {@link #tokenEnc}。 */
      public String token = "";
      /** 落盘用的 AES-GCM 密文（v1:iv:ciphertext）；内存里通常为空。 */
      public String tokenEnc = "";
      public String site = "";
      public String email = "";
      public String userType = "";

      private Accounts.Account copyForDisk() {
         Accounts.Account copy = new Accounts.Account();
         copy.type = this.type;
         copy.name = this.name;
         copy.uuid = this.uuid;
         copy.site = this.site;
         copy.email = this.email;
         copy.userType = this.userType;
         if (this.token == null || this.token.isEmpty()) {
            copy.token = "";
            copy.tokenEnc = this.tokenEnc == null ? "" : this.tokenEnc;
            return copy;
         }
         String encrypted = TokenCipher.encrypt(this.token);
         if (encrypted != null) {
            copy.tokenEnc = encrypted;
            copy.token = "";
         } else {
            // 密钥不可用时回退明文，至少不丢账号；下次密钥恢复后会重新加密。
            copy.token = this.token == null ? "" : this.token;
            copy.tokenEnc = "";
         }
         return copy;
      }

      public String display() {
         String t;
         if ("offline".equals(this.type)) {
            t = "离线";
         } else if ("token".equals(this.type)) {
            t = "Token";
         } else if ("skin".equals(this.type)) {
            t = "皮肤站";
         } else if ("launcher".equals(this.type)) {
            t = "启动器";
         } else {
            t = "正版";
         }

         return this.name + "  ·  " + t;
      }
   }

   private static final class Saved {
      List<Accounts.Account> accounts;
      int current;

      private Saved() {
      }
   }
}
