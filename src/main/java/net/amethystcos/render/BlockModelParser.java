package net.amethystcos.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GlStateManager;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import net.amethystcos.Cosmetic;
import net.amethystcos.CosmeticAssets;
import net.amethystcos.CosmeticState;
import net.amethystcos.CosmeticType;
import net.amethystcos.CosmeticsAddon;
import net.amethystcos.CosmeticsConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * 帽子方块模型解析器，逐字移植 OCB 的 {@code com.cheatbreaker.client.emote.BlockModelParser}。
 *
 * <p>OCB 的帽子不是「贴一张图」而是「一个 16×16×16 的方块模型」：每顶帽子是
 * {@code <目录>/<名字>.json} + 若干张贴图（例如墨镜的镜片 {@code front.png}、镜框 {@code sides.png}），
 * json 用 Minecraft 方块模型格式描述 elements / faces / display.head。
 * 解析、面顶点、UV、旋转、法线、贴图解析、缓存与回退规则全部照原实现，没有简化。
 *
 * <p>与原实现只有一处不同：模型和贴图不再走客户端的 {@code ResourceManager}，
 * 而是从 addon 自己的资源树（{@link CosmeticAssets}）读，Identifier 依旧是
 * {@code amethystcosmetics:cosmetics/...}，所以 json 里 {@code "textures": {"0": "ears"}}
 * 这种相对引用仍然按 json 所在目录解析成 {@code cosmetics/hats/<目录>/ears.png}。
 */
public class BlockModelParser {

    public static final Map<Identifier, BlockModelParser> CACHE = new HashMap<Identifier, BlockModelParser>();
    public static final Set<Identifier> FAILED_MODELS = new HashSet<Identifier>();
    public static final String[] FACE_NAMES = new String[]{"down", "up", "north", "south", "west", "east"};

    public final Map<Identifier, List<float[]>> quads;
    public final float[] translation;
    public final float[] rotation;
    public final float[] scale;

    public BlockModelParser(Map<Identifier, List<float[]>> quads, float[] translation,
                            float[] rotation, float[] scale) {
        this.quads = quads;
        this.translation = translation;
        this.rotation = rotation;
        this.scale = scale;
    }

    /* ------------------------------------------------------------------ */
    /* 几何工具（与 OCB 完全一致）                                          */
    /* ------------------------------------------------------------------ */

    public static float[] getDefaultUv(String face, float[] from, float[] to) {
        switch (face) {
            case "down":
                return new float[]{from[0], 16.0F - to[2], to[0], 16.0F - from[2]};
            case "up":
                return new float[]{from[0], from[2], to[0], to[2]};
            case "north":
                return new float[]{16.0F - to[0], 16.0F - to[1], 16.0F - from[0], 16.0F - from[1]};
            case "south":
                return new float[]{from[0], 16.0F - to[1], to[0], 16.0F - from[1]};
            case "west":
                return new float[]{from[2], 16.0F - to[1], to[2], 16.0F - from[1]};
            default:
                return new float[]{16.0F - to[2], 16.0F - to[1], 16.0F - from[2], 16.0F - from[1]};
        }
    }

    public static float[] rotateVertex(float[] vertex, String axis, float angle, float[] origin, boolean rescale) {
        if (axis == null || angle == 0.0F) {
            return (float[]) vertex.clone();
        }
        float[] pivot = origin == null ? new float[3] : origin;
        float x = vertex[0] - pivot[0];
        float y = vertex[1] - pivot[1];
        float z = vertex[2] - pivot[2];
        double radians = Math.toRadians((double) angle);
        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);
        float factor = rescale && origin != null ? 1.0F / Math.abs(cos) : 1.0F;
        float nx = x;
        float ny = y;
        float nz = z;
        switch (axis) {
            case "x":
                ny = (y * cos - z * sin) * factor;
                nz = (y * sin + z * cos) * factor;
                break;
            case "y":
                nx = (x * cos + z * sin) * factor;
                nz = (-x * sin + z * cos) * factor;
                break;
            case "z":
                nx = (x * cos - y * sin) * factor;
                ny = (x * sin + y * cos) * factor;
                break;
            default:
                return (float[]) vertex.clone();
        }
        return new float[]{nx + pivot[0], ny + pivot[1], nz + pivot[2]};
    }

    public static float[] readVector(JsonObject object, String key, float[] fallback) {
        return object.has(key) ? readFloats(object.getAsJsonArray(key), 3) : fallback;
    }

    public static float[] getFaceNormal(String face) {
        switch (face) {
            case "down":
                return new float[]{0.0F, -1.0F, 0.0F};
            case "up":
                return new float[]{0.0F, 1.0F, 0.0F};
            case "north":
                return new float[]{0.0F, 0.0F, -1.0F};
            case "south":
                return new float[]{0.0F, 0.0F, 1.0F};
            case "west":
                return new float[]{-1.0F, 0.0F, 0.0F};
            default:
                return new float[]{1.0F, 0.0F, 0.0F};
        }
    }

    public static float[][] getFaceVertices(String face, float[] from, float[] to) {
        float x1 = from[0];
        float y1 = from[1];
        float z1 = from[2];
        float x2 = to[0];
        float y2 = to[1];
        float z2 = to[2];
        switch (face) {
            case "down":
                return new float[][]{{x1, y1, z2}, {x1, y1, z1}, {x2, y1, z1}, {x2, y1, z2}};
            case "up":
                return new float[][]{{x1, y2, z1}, {x1, y2, z2}, {x2, y2, z2}, {x2, y2, z1}};
            case "north":
                return new float[][]{{x2, y2, z1}, {x2, y1, z1}, {x1, y1, z1}, {x1, y2, z1}};
            case "south":
                return new float[][]{{x1, y2, z2}, {x1, y1, z2}, {x2, y1, z2}, {x2, y2, z2}};
            case "west":
                return new float[][]{{x1, y2, z1}, {x1, y1, z1}, {x1, y1, z2}, {x1, y2, z2}};
            default:
                return new float[][]{{x2, y2, z2}, {x2, y1, z2}, {x2, y1, z1}, {x2, y2, z1}};
        }
    }

    /* ------------------------------------------------------------------ */
    /* 加载                                                                */
    /* ------------------------------------------------------------------ */

    public static BlockModelParser loadModel(Identifier jsonId, Identifier textureId) throws IOException {
        InputStream in = CosmeticAssets.open(jsonId);
        if (in == null) {
            throw new FileNotFoundException(jsonId.toString());
        }
        JsonObject root;
        try {
            root = new JsonParser()
                    .parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } finally {
            try {
                in.close();
            } catch (Throwable ignored) {
            }
        }

        String path = jsonId.getPath();
        String directory = path.substring(0, path.lastIndexOf('/') + 1);

        Map<String, String> declared = new HashMap<String, String>();
        if (root.has("textures")) {
            for (Entry<String, JsonElement> entry : root.getAsJsonObject("textures").entrySet()) {
                declared.put(entry.getKey(), entry.getValue().getAsString());
            }
        }

        Map<Identifier, List<float[]>> parsed = new LinkedHashMap<Identifier, List<float[]>>();
        if (root.has("elements")) {
            for (JsonElement element : root.getAsJsonArray("elements")) {
                parseElement(element.getAsJsonObject(), declared, jsonId.getNamespace(), directory, parsed);
            }
        }

        if (textureId != null) {
            Identifier jsonPng = new Identifier(jsonId.getNamespace(),
                    path.substring(0, path.length() - 5) + ".png");
            List<float[]> moved = parsed.remove(jsonPng);
            if (moved != null) {
                List<float[]> target = parsed.get(textureId);
                if (target == null) {
                    target = new ArrayList<float[]>();
                    parsed.put(textureId, target);
                }
                target.addAll(moved);
            }
        }

        float[] displayTranslation = new float[]{0.0F, 0.0F, 0.0F};
        float[] displayRotation = new float[]{0.0F, 0.0F, 0.0F};
        float[] displayScale = new float[]{1.0F, 1.0F, 1.0F};
        if (root.has("display") && root.getAsJsonObject("display").has("head")) {
            JsonObject head = root.getAsJsonObject("display").getAsJsonObject("head");
            displayTranslation = readVector(head, "translation", displayTranslation);
            displayRotation = readVector(head, "rotation", displayRotation);
            displayScale = readVector(head, "scale", displayScale);
            for (int i = 0; i < 3; i++) {
                displayTranslation[i] = MathHelper.clamp(displayTranslation[i], -80.0F, 80.0F);
                displayScale[i] = MathHelper.clamp(displayScale[i], -4.0F, 4.0F);
            }
        }
        return new BlockModelParser(parsed, displayTranslation, displayRotation, displayScale);
    }

    /**
     * 把 json 里的贴图引用解析成 Identifier：{@code "#0"} 先按 {@code textures} 表解引用，
     * 再相对 json 所在目录拼成 {@code <namespace>:<dir><name>.png}。解不出来返回 null（这个面跳过）。
     */
    public static Identifier resolveTexture(String reference, Map<String, String> declared,
                                            String namespace, String directory) {
        String value = reference;
        for (int guard = 0; value != null && value.startsWith("#") && guard < 8; guard++) {
            value = declared.get(value.substring(1));
        }
        if (value == null || value.isEmpty() || value.startsWith("#")) {
            return null;
        }
        String name = value.substring(Math.max(value.lastIndexOf('/'), value.lastIndexOf(':')) + 1);
        if (name.endsWith(".png")) {
            name = name.substring(0, name.length() - 4);
        }
        return new Identifier(namespace, directory + name + ".png");
    }

    public static void parseElement(JsonObject element, Map<String, String> declared,
                                    String namespace, String directory,
                                    Map<Identifier, List<float[]>> output) {
        float[] from = readVector(element, "from", null);
        float[] to = readVector(element, "to", null);
        if (from == null || to == null || !element.has("faces")) {
            return;
        }
        float[] min = new float[]{Math.min(from[0], to[0]), Math.min(from[1], to[1]), Math.min(from[2], to[2])};
        float[] max = new float[]{Math.max(from[0], to[0]), Math.max(from[1], to[1]), Math.max(from[2], to[2])};

        String axis = null;
        float angle = 0.0F;
        float[] origin = new float[]{8.0F, 8.0F, 8.0F};
        boolean rescale = false;
        if (element.has("rotation")) {
            JsonObject rotation = element.getAsJsonObject("rotation");
            axis = rotation.has("axis") ? rotation.get("axis").getAsString() : null;
            angle = rotation.has("angle") ? rotation.get("angle").getAsFloat() : 0.0F;
            origin = readVector(rotation, "origin", origin);
            rescale = rotation.has("rescale") && rotation.get("rescale").getAsBoolean();
        }

        JsonObject faces = element.getAsJsonObject("faces");
        for (String face : FACE_NAMES) {
            if (!faces.has(face)) {
                continue;
            }
            JsonObject data = faces.getAsJsonObject(face);
            Identifier texture = data.has("texture")
                    ? resolveTexture(data.get("texture").getAsString(), declared, namespace, directory) : null;
            if (texture == null) {
                continue;
            }
            float[] uv = data.has("uv") ? readFloats(data.getAsJsonArray("uv"), 4) : getDefaultUv(face, min, max);
            int uvRotation = data.has("rotation") ? Math.floorMod(data.get("rotation").getAsInt() / 90, 4) : 0;
            float[][] vertices = getFaceVertices(face, min, max);
            float[][] uvCorners = new float[][]{
                    {uv[0], uv[1]}, {uv[0], uv[3]}, {uv[2], uv[3]}, {uv[2], uv[1]}
            };
            float[] packed = new float[23];
            for (int i = 0; i < 4; i++) {
                float[] rotated = rotateVertex(vertices[i], axis, angle, origin, rescale);
                float[] corner = uvCorners[(i + uvRotation) % 4];
                packed[i * 5] = rotated[0] / 16.0F;
                packed[i * 5 + 1] = rotated[1] / 16.0F;
                packed[i * 5 + 2] = rotated[2] / 16.0F;
                packed[i * 5 + 3] = corner[0] / 16.0F;
                packed[i * 5 + 4] = corner[1] / 16.0F;
            }
            float[] normal = rotateVertex(getFaceNormal(face), axis, angle, null, false);
            packed[20] = normal[0];
            packed[21] = normal[1];
            packed[22] = normal[2];

            List<float[]> list = output.get(texture);
            if (list == null) {
                list = new ArrayList<float[]>();
                output.put(texture, list);
            }
            list.add(packed);
        }
    }

    /**
     * 由帽子贴图推模型：先找同名 json（{@code ears.png → ears.json}），
     * 找不到再试「同目录+目录名 json」（{@code hats/bear_ears/ears.png → hats/bear_ears/bear_ears.json}），
     * 并把该 json 自带的 png 面转移到这张贴图的 Identifier 上。完全按 OCB 的回退规则。
     */
    public static BlockModelParser get(Identifier textureId) {
        if (textureId == null) {
            return null;
        }
        BlockModelParser cached = CACHE.get(textureId);
        if (cached != null || FAILED_MODELS.contains(textureId)) {
            return cached;
        }
        String path = textureId.getPath();
        Identifier json = new Identifier(textureId.getNamespace(),
                (path.endsWith(".png") ? path.substring(0, path.length() - 4) : path) + ".json");
        BlockModelParser model = null;
        try {
            try {
                model = loadModel(json, null);
            } catch (FileNotFoundException missing) {
                int slash = path.lastIndexOf('/');
                if (slash < 0) {
                    throw missing;
                }
                String directory = path.substring(0, slash);
                Identifier fallback = new Identifier(textureId.getNamespace(),
                        directory + "/" + directory.substring(directory.lastIndexOf('/') + 1) + ".json");
                if (fallback.equals(json)) {
                    throw missing;
                }
                json = fallback;
                model = loadModel(fallback, textureId);
            }
            CACHE.put(textureId, model);
            preloadQuads(model);
        } catch (Exception e) {
            FAILED_MODELS.add(textureId);
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] could not load hat model {} for {}: {}",
                    json, textureId, e);
        }
        return model;
    }

    /** 帽子模型里每个面组都自带贴图 id，渲染时会 bindTexture，所以要先把它们注册好。 */
    private static void preloadQuads(BlockModelParser model) {
        if (model == null) {
            return;
        }
        for (Identifier texture : model.quads.keySet()) {
            CosmeticAssets.ensureLoaded(texture);
        }
    }

    /** 给某只实体找帽子模型（OCB 的 {@code forEntity}）。 */
    public static BlockModelParser forEntity(Entity entity) {
        if (!(entity instanceof PlayerEntity) || entity.isInvisible() || !CosmeticsConfig.enabled) {
            return null;
        }
        Cosmetic hat = CosmeticState.getHat(entity);
        return hat != null && hat.type == CosmeticType.HAT ? get(hat.texture) : null;
    }

    /* ------------------------------------------------------------------ */
    /* 渲染（与 OCB 完全一致）                                              */
    /* ------------------------------------------------------------------ */

    public void renderOnHead(ModelPart head, float modelScale) {
        GlStateManager.pushMatrix();
        head.preRender(modelScale);
        GlStateManager.translate(0.0F, -0.25F, 0.0F);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(0.625F, -0.625F, -0.625F);
        this.render();
        GlStateManager.popMatrix();
    }

    public void renderStatic() {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 0.25F, 0.0F);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(0.625F, 0.625F, 0.625F);
        this.render();
        GlStateManager.popMatrix();
    }

    public void render() {
        if (this.quads.isEmpty()) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.translation[0] / 16.0F, this.translation[1] / 16.0F,
                this.translation[2] / 16.0F);
        GlStateManager.rotate(this.rotation[1], 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(this.rotation[0], 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(this.rotation[2], 0.0F, 0.0F, 1.0F);
        GlStateManager.scale(this.scale[0], this.scale[1], this.scale[2]);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        boolean cullWasOn = GL11.glIsEnabled(2884);
        GlStateManager.enableCull();

        try {
            for (Entry<Identifier, List<float[]>> entry : this.quads.entrySet()) {
                if (!CosmeticAssets.ensureLoaded(entry.getKey())) {
                    continue;
                }
                MinecraftClient.getInstance().getTextureManager().bindTexture(entry.getKey());
                buffer.begin(7, VertexFormats.POSITION_TEXTURE_NORMAL);
                for (float[] quad : entry.getValue()) {
                    for (int vertex = 0; vertex < 4; vertex++) {
                        int base = vertex * 5;
                        buffer.vertex((double) quad[base], (double) quad[base + 1], (double) quad[base + 2])
                                .texture((double) quad[base + 3], (double) quad[base + 4])
                                .normal(quad[20], quad[21], quad[22])
                                .next();
                    }
                }
                tessellator.draw();
            }
        } finally {
            if (!cullWasOn) {
                GlStateManager.disableCull();
            }
            GlStateManager.popMatrix();
        }
    }

    public static float[] readFloats(JsonArray array, int count) {
        float[] values = new float[count];
        for (int i = 0; i < count && i < array.size(); i++) {
            values[i] = array.get(i).getAsFloat();
        }
        return values;
    }
}
