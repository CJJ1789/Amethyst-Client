package net.amethystcos;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * 饰品贴图仓库：把 jar 内图片，
 * 按 OCB 原来的 {@link Identifier} 布局注册进客户端的 {@code TextureManager}。
 *
 * <p>为什么要走 Identifier 而不是像第一版那样直接拿 GL 号：
 * OCB 的整条渲染链都是 Identifier 的 ——
 * 披风由原版 {@code CapeFeatureRenderer} 调 {@code getCapeId()} 后自己 bindTexture，
 * 翅膀用 {@code TextureManager#bindTexture}，帽子方块模型里每个面还各自带一个贴图 id
 * （比如墨镜的镜片是 {@code front.png}、镜框是 {@code sides.png}）。
 * 只有统一成 Identifier，才能和原实现一一对上。
 *
 * <p>注册的路径镜像 OCB 包内布局：{@code amethystcosmetics:cosmetics/capes/xxx.png}、
 * {@code .../wings/xxx.png}、{@code .../hats/<帽子目录>/<文件>.png}。
 */
public final class CosmeticAssets {

    public static final String NAMESPACE = "amethystcosmetics";
    /** 资源根，和 OCB 的 {@code client/cosmetics/} 对应。 */
    public static final String ROOT = "cosmetics/";

    /** 已注册的贴图 → 它的 GL 号（面板画缩略图要用）。 */
    private static final Map<Identifier, Integer> GL_IDS = new HashMap<Identifier, Integer>();
    /** 加载失败过的贴图，避免每帧重试。 */
    private static final Set<Identifier> FAILED = new HashSet<Identifier>();
    /** 已加载贴图的像素尺寸（面板按比例放缩缩略图要用，避免每帧重新解码）。 */
    private static final Map<Identifier, int[]> SIZES = new HashMap<Identifier, int[]>();

    private CosmeticAssets() {
    }

    /** 由 OCB 那边的相对路径（如 {@code capes/cb_blue.png}）拼出 Identifier。 */
    public static Identifier id(String relative) {
        if (relative == null || relative.isEmpty()) {
            return null;
        }
        String path = relative.startsWith(ROOT) ? relative : ROOT + relative;
        return new Identifier(NAMESPACE, path.toLowerCase());
    }

    /** 这张图存不存在（jar 内资源）。 */
    public static boolean exists(Identifier id) {
        return openBuiltin(id) != null;
    }

    /** 打开图片流；找不到返回 null。 */
    public static InputStream open(Identifier id) {
        if (id == null) {
            return null;
        }
        return openBuiltin(id);
    }

    private static InputStream openBuiltin(Identifier id) {
        String resource = "assets/" + id.getNamespace() + "/" + id.getPath();
        ClassLoader loader = CosmeticAssets.class.getClassLoader();
        InputStream in = loader == null ? null : loader.getResourceAsStream(resource);
        if (in == null) {
            in = CosmeticAssets.class.getResourceAsStream("/" + resource);
        }
        return in;
    }

    /**
     * 确保这张贴图已经注册进 {@code TextureManager}（必要时解码 + 上传）。
     *
     * <p>GL 上传只能在客户端主线程做，所以这里带线程守卫：非渲染线程调用时直接返回 false，
     * 调用方跳过这一帧，下一 tick 的预热会把图补上。
     */
    public static boolean ensureLoaded(Identifier id) {
        if (id == null || FAILED.contains(id)) {
            return false;
        }
        if (GL_IDS.containsKey(id)) {
            return true;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || !mc.isOnThread() || mc.getTextureManager() == null) {
            return false;
        }
        InputStream in = open(id);
        if (in == null) {
            FAILED.add(id);
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] texture missing: {}", id);
            return false;
        }
        try {
            BufferedImage image = ImageIO.read(in);
            if (image == null) {
                FAILED.add(id);
                return false;
            }
            // 量化产物里披风/翅膀本体是 P（调色板）模式；直接喂给 NativeImageBackedTexture
            // 会得到空白贴图，这里统一展开成 TYPE_INT_ARGB 栅格再上传。
            BufferedImage argb = new BufferedImage(image.getWidth(), image.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = argb.createGraphics();
            g.drawImage(image, 0, 0, null);
            g.dispose();
            NativeImageBackedTexture texture = new NativeImageBackedTexture(argb);
            mc.getTextureManager().loadTexture(id, texture);
            GL_IDS.put(id, Integer.valueOf(texture.getGlId()));
            SIZES.put(id, new int[]{image.getWidth(), image.getHeight()});
            return true;
        } catch (Throwable t) {
            FAILED.add(id);
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] failed to load texture " + id, t);
            return false;
        } finally {
            try {
                in.close();
            } catch (Throwable ignored) {
            }
        }
    }

    /** 已注册贴图的 GL 号；未加载或加载失败返回 0。 */
    public static int glId(Identifier id) {
        if (!ensureLoaded(id)) {
            return 0;
        }
        Integer value = GL_IDS.get(id);
        return value == null ? 0 : value.intValue();
    }

    /** 已加载贴图的宽高；没加载过返回 {0,0}。 */
    public static int[] sizeOf(Identifier id) {
        if (!ensureLoaded(id)) {
            return new int[]{0, 0};
        }
        int[] size = SIZES.get(id);
        return size == null ? new int[]{0, 0} : size;
    }

    public static void clearCache() {
        GL_IDS.clear();
        FAILED.clear();
        SIZES.clear();
    }
}
