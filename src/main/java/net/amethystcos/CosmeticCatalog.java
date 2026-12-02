package net.amethystcos;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Identifier;

/**
 * 饰品清单，直接读 OCB 的 {@code cosmetics/local_catalog.json}
 * （205 披风 / 141 翅膀 / 9 顶帽子），条目结构、字段名、缩略图推导规则都照原实现。
 *
 * <p>条目全部来自 jar 内这份真实清单 + 真实贴图，不读取任何外部目录。
 */
public final class CosmeticCatalog {

    private static final String INDEX = "cosmetics/local_catalog.json";

    private static final Map<CosmeticType, List<Cosmetic>> LISTS =
            new EnumMap<CosmeticType, List<Cosmetic>>(CosmeticType.class);
    private static final Map<String, Cosmetic> BY_KEY = new HashMap<String, Cosmetic>();

    static {
        for (CosmeticType type : CosmeticType.values()) {
            LISTS.put(type, new ArrayList<Cosmetic>());
        }
    }

    private CosmeticCatalog() {
    }

    public static void reload() {
        for (List<Cosmetic> list : LISTS.values()) {
            list.clear();
        }
        BY_KEY.clear();
        loadBuiltin();
        for (CosmeticType type : CosmeticType.values()) {
            CosmeticsAddon.LOGGER.info("[CheatBreakerCosmetics] {}: {} entries",
                    type.folder, Integer.valueOf(LISTS.get(type).size()));
        }
    }

    public static List<Cosmetic> list(CosmeticType type) {
        List<Cosmetic> list = LISTS.get(type);
        return list == null ? new ArrayList<Cosmetic>() : list;
    }

    public static int count(CosmeticType type) {
        return list(type).size();
    }

    public static Cosmetic find(CosmeticType type, String key) {
        if (key == null || key.isEmpty()) {
            return null;
        }
        Cosmetic cosmetic = BY_KEY.get(key);
        return cosmetic != null && cosmetic.type == type ? cosmetic : null;
    }

    /* ------------------------------------------------------------------ */
    /* builtin                                                             */
    /* ------------------------------------------------------------------ */

    private static void loadBuiltin() {
        Identifier index = CosmeticAssets.id(INDEX);
        InputStream in = CosmeticAssets.open(index);
        if (in == null) {
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] catalog missing: {}", index);
            return;
        }
        try {
            JsonObject root = new JsonParser()
                    .parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            addGroup(root, "capes", CosmeticType.CAPE);
            addGroup(root, "wings", CosmeticType.WINGS);
            addGroup(root, "hats", CosmeticType.HAT);
        } catch (Throwable t) {
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] failed to parse catalog", t);
        } finally {
            try {
                in.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void addGroup(JsonObject root, String key, CosmeticType type) {
        if (root == null || !root.has(key) || !root.get(key).isJsonArray()) {
            return;
        }
        JsonArray array = root.getAsJsonArray(key);
        for (int i = 0; i < array.size(); i++) {
            JsonElement element = array.get(i);
            if (element == null || !element.isJsonObject()) {
                continue;
            }
            JsonObject entry = element.getAsJsonObject();
            String name = entry.has("name") ? entry.get("name").getAsString() : key + "_" + i;
            String texture = entry.has("texture") ? entry.get("texture").getAsString() : null;
            float scale = entry.has("scale") ? entry.get("scale").getAsFloat() : 1.0F;
            if (type == CosmeticType.WINGS) {
                // 与 OCB LocalCosmeticsLoader 一致：离线翅膀统一用固定尺寸
                scale = Cosmetic.WING_SCALE;
            }
            Identifier textureId = CosmeticAssets.id(texture);
            if (textureId == null) {
                continue;
            }
            register(new Cosmetic(type, name, scale, textureId, thumbnailOf(type, textureId)));
        }
    }

    /**
     * 缩略图位置——照抄 OCB {@code Cosmetic#getThumbnailLocation}：
     * <ul>
     *   <li>帽子：先找 {@code <同名>_thumbnail.png}，再找 {@code <目录名>_thumbnail.png}，最后 {@code 目录/thumbnail.png}；</li>
     *   <li>翅膀：{@code cosmetics/wings/thumbnail/<原相对路径>}；</li>
     *   <li>披风：直接用本体。</li>
     * </ul>
     */
    public static Identifier thumbnailOf(CosmeticType type, Identifier texture) {
        if (texture == null) {
            return null;
        }
        String path = texture.getPath();
        String namespace = texture.getNamespace();

        if (type == CosmeticType.CAPE) {
            int slash = path.lastIndexOf('/');
            String fileName = slash >= 0 ? path.substring(slash + 1) : path;
            Identifier thumb = new Identifier(namespace, path.substring(0, slash + 1) + "thumbnail/" + fileName);
            return CosmeticAssets.exists(thumb) ? thumb : texture;
        }

        if (type == CosmeticType.WINGS) {
            String relative = path.startsWith(CosmeticAssets.ROOT)
                    ? path.substring(CosmeticAssets.ROOT.length()) : path;
            Identifier thumb = new Identifier(namespace, CosmeticAssets.ROOT + "wings/thumbnail/" + relative);
            return CosmeticAssets.exists(thumb) ? thumb : texture;
        }

        // HAT
        String base = path.endsWith(".png") ? path.substring(0, path.length() - 4) : path;
        Identifier same = new Identifier(namespace, base + "_thumbnail.png");
        if (CosmeticAssets.exists(same)) {
            return same;
        }
        int dirEnd = base.lastIndexOf('/');
        if (dirEnd > 0) {
            String directory = base.substring(0, dirEnd + 1);
            String dirName = directory.substring(directory.lastIndexOf('/', dirEnd - 1) + 1, dirEnd);
            Identifier byDir = new Identifier(namespace, directory + dirName + "_thumbnail.png");
            if (!byDir.equals(same) && CosmeticAssets.exists(byDir)) {
                return byDir;
            }
            Identifier shared = new Identifier(namespace, directory + "thumbnail.png");
            return CosmeticAssets.exists(shared) ? shared : texture;
        }
        return texture;
    }

    private static void register(Cosmetic cosmetic) {
        if (BY_KEY.containsKey(cosmetic.key)) {
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] duplicate key {}, skipped: {}",
                    cosmetic.key, cosmetic.texture);
            return;
        }
        BY_KEY.put(cosmetic.key, cosmetic);
        LISTS.get(cosmetic.type).add(cosmetic);
    }
}
