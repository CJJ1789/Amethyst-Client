package net.amethystcos;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 客户端 → YSM 的反射桥。YSM 的界面已经全部删掉，模型面板改由本模组的
 * {@link YsmModelsScreen} 画；两边不在同一个编译单元，所以只认一个入口类
 * {@code com.elfmcys.yesstevemodel.api.YsmUiApi}（它内部只暴露 JDK 类型）。
 *
 * <p>所有调用都兜异常：YSM 没装、被关掉、或者哪天方法签名变了，面板最多是空的，
 * 不会连带把客户端打死。
 */
public final class YsmBridge {

    private static final String API = "com.elfmcys.yesstevemodel.api.YsmUiApi";

    private static boolean looked;
    private static boolean available;

    private static Method isEnabled;
    private static Method modelIds;
    private static Method loadedCount;
    private static Method displayName;
    private static Method author;
    private static Method leafName;
    private static Method selectedId;
    private static Method selectedTexture;
    private static Method textureNames;
    private static Method apply;
    private static Method clear;
    private static Method isFavorite;
    private static Method toggleFavorite;
    private static Method requestBatch;
    private static Method requestLoad;
    private static Method isLoaded;
    private static Method isLoading;
    private static Method renderPreview;
    private static Method resetPreview;
    private static Method cacheLimit;
    private static Method setCacheLimit;
    private static Method setLoadBatch;
    private static Method loadBatch;
    private static Method trimCache;
    private static Method reload;
    private static Method setEnabled;
    private static Method loadThreads;
    private static Method setLoadThreads;
    private static Method extraAnimations;
    private static Method playExtraAnimation;
    private static Method folderName;
    private static Method defaultTexture;
    private static Method flagKeys;
    private static Method flagGet;
    private static Method flagSet;
    private static Method loadingPosition;
    private static Method cycleLoadingPosition;
    private static Method openModelFolder;
    private static Method openAnimationRoulette;
    private static Method consumeOpenPanelRequest;
    private static Method setAccentColor;
    private static Method hasPlayer;

    private YsmBridge() {
    }

    private static synchronized boolean resolve() {
        if (looked) {
            return available;
        }
        looked = true;
        try {
            Class<?> api = Class.forName(API);
            isEnabled = api.getMethod("isEnabled");
            modelIds = api.getMethod("modelIds");
            loadedCount = api.getMethod("loadedCount");
            displayName = api.getMethod("displayName", String.class);
            author = api.getMethod("author", String.class);
            leafName = api.getMethod("leafName", String.class);
            selectedId = api.getMethod("selectedId");
            selectedTexture = api.getMethod("selectedTexture", String.class);
            textureNames = api.getMethod("textureNames", String.class);
            apply = api.getMethod("apply", String.class, String.class);
            clear = api.getMethod("clear");
            isFavorite = api.getMethod("isFavorite", String.class);
            toggleFavorite = api.getMethod("toggleFavorite", String.class);
            requestBatch = api.getMethod("requestBatch");
            requestLoad = api.getMethod("requestLoad", String.class);
            isLoaded = api.getMethod("isLoaded", String.class);
            isLoading = api.getMethod("isLoading");
            renderPreview = api.getMethod("renderPreview", String.class, int.class, int.class,
                    float.class, float.class, float.class, float.class);
            resetPreview = api.getMethod("resetPreview");
            cacheLimit = api.getMethod("cacheLimit");
            setCacheLimit = api.getMethod("setCacheLimit", int.class);
            setLoadBatch = api.getMethod("setLoadBatch", int.class);
            loadBatch = api.getMethod("loadBatch");
            trimCache = api.getMethod("trimCache");
            reload = api.getMethod("reload");
            setEnabled = api.getMethod("setEnabled", boolean.class);
            loadThreads = api.getMethod("loadThreads");
            setLoadThreads = api.getMethod("setLoadThreads", int.class);
            extraAnimations = api.getMethod("extraAnimations");
            playExtraAnimation = api.getMethod("playExtraAnimation", String.class);
            folderName = api.getMethod("folderName", String.class);
            defaultTexture = api.getMethod("defaultTexture", String.class);
            flagKeys = api.getMethod("flagKeys");
            flagGet = api.getMethod("flagGet", String.class);
            flagSet = api.getMethod("flagSet", String.class, boolean.class);
            loadingPosition = api.getMethod("loadingPosition");
            cycleLoadingPosition = api.getMethod("cycleLoadingPosition");
            openModelFolder = api.getMethod("openModelFolder");
            openAnimationRoulette = api.getMethod("openAnimationRoulette");
            consumeOpenPanelRequest = api.getMethod("consumeOpenPanelRequest");
            setAccentColor = api.getMethod("setAccentColor", int.class);
            hasPlayer = api.getMethod("hasPlayer");
            available = true;
        } catch (Throwable t) {
            available = false;
        }
        return available;
    }

    public static boolean available() {
        return resolve();
    }

    public static boolean isEnabled() {
        if (!resolve()) {
            return false;
        }
        try {
            Object value = isEnabled.invoke(null);
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public static List<String> modelIds() {
        if (!resolve()) {
            return Collections.emptyList();
        }
        try {
            Object value = modelIds.invoke(null);
            if (value instanceof List) {
                List<String> out = new ArrayList<String>();
                for (Object id : (List<Object>) value) {
                    if (id instanceof String) {
                        out.add((String) id);
                    }
                }
                return out;
            }
        } catch (Throwable ignored) {
            // ignore
        }
        return Collections.emptyList();
    }

    public static int loadedCount() {
        if (!resolve()) {
            return 0;
        }
        try {
            Object value = loadedCount.invoke(null);
            return value instanceof Integer ? ((Integer) value).intValue() : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    public static String displayName(String modelId) {
        String value = string(displayName, modelId);
        return value == null || value.isEmpty() ? leafName(modelId) : value;
    }

    public static String author(String modelId) {
        String value = string(author, modelId);
        return value == null ? "" : value;
    }

    public static String leafName(String modelId) {
        String value = string(leafName, modelId);
        return value == null ? "" : value;
    }

    public static String selectedId() {
        String value = string(selectedId, null);
        return value == null ? "" : value;
    }

    public static String selectedTexture(String modelId) {
        String value = string(selectedTexture, modelId);
        return value == null ? "" : value;
    }

    @SuppressWarnings("unchecked")
    public static List<String> textureNames(String modelId) {
        if (!resolve()) {
            return Collections.emptyList();
        }
        try {
            Object value = textureNames.invoke(null, modelId);
            if (value instanceof List) {
                List<String> out = new ArrayList<String>();
                for (Object name : (List<Object>) value) {
                    if (name instanceof String) {
                        out.add((String) name);
                    }
                }
                return out;
            }
        } catch (Throwable ignored) {
            // ignore
        }
        return Collections.emptyList();
    }

    public static boolean apply(String modelId, String texture) {
        if (!resolve()) {
            return false;
        }
        try {
            Object value = apply.invoke(null, modelId, texture);
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    public static void clear() {
        if (!resolve()) {
            return;
        }
        try {
            clear.invoke(null);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static boolean isFavorite(String modelId) {
        if (!resolve()) {
            return false;
        }
        try {
            Object value = isFavorite.invoke(null, modelId);
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    public static void toggleFavorite(String modelId) {
        if (!resolve()) {
            return;
        }
        try {
            toggleFavorite.invoke(null, modelId);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static void requestBatch() {
        if (!resolve()) {
            return;
        }
        try {
            requestBatch.invoke(null);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static void requestLoad(String modelId) {
        if (!resolve()) {
            return;
        }
        try {
            requestLoad.invoke(null, modelId);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static boolean isLoaded(String modelId) {
        if (!resolve()) {
            return false;
        }
        try {
            Object value = isLoaded.invoke(null, modelId);
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isLoading() {
        if (!resolve()) {
            return false;
        }
        try {
            Object value = isLoading.invoke(null);
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean renderPreview(String modelId, int x, int y, float scale,
                                        float yaw, float pitch, float partialTicks) {
        if (!resolve()) {
            return false;
        }
        try {
            Object value = renderPreview.invoke(null, modelId, Integer.valueOf(x), Integer.valueOf(y),
                    Float.valueOf(scale), Float.valueOf(yaw), Float.valueOf(pitch),
                    Float.valueOf(partialTicks));
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    public static void resetPreview() {
        if (!resolve()) {
            return;
        }
        try {
            resetPreview.invoke(null);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static int cacheLimit() {
        if (!resolve()) {
            return 0;
        }
        try {
            Object value = cacheLimit.invoke(null);
            return value instanceof Integer ? ((Integer) value).intValue() : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    public static void setCacheLimit(int limit) {
        if (!resolve()) {
            return;
        }
        try {
            setCacheLimit.invoke(null, Integer.valueOf(Math.max(0, limit)));
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static boolean hasPlayer() {
        if (!resolve()) {
            return false;
        }
        try {
            Object value = hasPlayer.invoke(null);
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    public static int loadBatch() {
        if (!resolve()) {
            return 30;
        }
        try {
            Object value = loadBatch.invoke(null);
            return value instanceof Integer ? ((Integer) value).intValue() : 30;
        } catch (Throwable t) {
            return 30;
        }
    }

    public static void setLoadBatch(int batch) {
        if (!resolve()) {
            return;
        }
        try {
            setLoadBatch.invoke(null, Integer.valueOf(Math.max(0, batch)));
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static void setEnabled(boolean enabled) {
        if (!resolve()) {
            return;
        }
        try {
            setEnabled.invoke(null, Boolean.valueOf(enabled));
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static int loadThreads() {
        if (!resolve()) {
            return 1;
        }
        try {
            Object value = loadThreads.invoke(null);
            return value instanceof Integer ? ((Integer) value).intValue() : 1;
        } catch (Throwable t) {
            return 1;
        }
    }

    public static void setLoadThreads(int threads) {
        if (!resolve()) {
            return;
        }
        try {
            setLoadThreads.invoke(null, Integer.valueOf(threads));
        } catch (Throwable ignored) {
            // ignore
        }
    }

    /** 打开 YSM 原版动作轮盘（额外动作按钮）。 */
    /** 游戏内按 YSM 键时，客户端要不要现在把面板拉起来。 */
    public static boolean consumeOpenRequest() {
        if (!resolve()) return false;
        try {
            return (Boolean) consumeOpenPanelRequest.invoke(null);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 把客户端主题主色推给 YSM，轮盘用同一套配色。 */
    public static void pushAccent(int argb) {
        if (!resolve()) return;
        try {
            setAccentColor.invoke(null, argb);
        } catch (Throwable ignored) {
        }
    }

    public static boolean openRoulette() {
        if (!resolve()) {
            return false;
        }
        try {
            return (Boolean) openAnimationRoulette.invoke(null);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static List<String> extraAnimations() {
        if (!resolve()) {
            return Collections.emptyList();
        }
        try {
            Object value = extraAnimations.invoke(null);
            if (value instanceof List) {
                @SuppressWarnings("unchecked")
                List<String> list = (List<String>) value;
                return list;
            }
        } catch (Throwable ignored) {
            // ignore
        }
        return Collections.emptyList();
    }

    public static void playExtraAnimation(String animation) {
        if (!resolve()) {
            return;
        }
        try {
            playExtraAnimation.invoke(null, animation);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static String folderName(String modelId) {
        if (!resolve()) {
            return "";
        }
        try {
            Object value = folderName.invoke(null, modelId);
            return value instanceof String ? (String) value : "";
        } catch (Throwable t) {
            return "";
        }
    }

    public static String defaultTexture(String modelId) {
        if (!resolve()) {
            return "";
        }
        try {
            Object value = defaultTexture.invoke(null, modelId);
            return value instanceof String ? (String) value : "";
        } catch (Throwable t) {
            return "";
        }
    }

    public static List<String> flagKeys() {
        if (!resolve()) {
            return Collections.emptyList();
        }
        try {
            Object value = flagKeys.invoke(null);
            if (value instanceof List) {
                @SuppressWarnings("unchecked")
                List<String> list = (List<String>) value;
                return list;
            }
        } catch (Throwable ignored) {
            // ignore
        }
        return Collections.emptyList();
    }

    public static boolean flagGet(String key) {
        if (!resolve()) {
            return false;
        }
        try {
            Object value = flagGet.invoke(null, key);
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    public static void flagSet(String key, boolean value) {
        if (!resolve()) {
            return;
        }
        try {
            flagSet.invoke(null, key, Boolean.valueOf(value));
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static String loadingPosition() {
        if (!resolve()) {
            return "";
        }
        try {
            Object value = loadingPosition.invoke(null);
            return value instanceof String ? (String) value : "";
        } catch (Throwable t) {
            return "";
        }
    }

    public static void cycleLoadingPosition() {
        if (!resolve()) {
            return;
        }
        try {
            cycleLoadingPosition.invoke(null);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static void openModelFolder() {
        if (!resolve()) {
            return;
        }
        try {
            openModelFolder.invoke(null);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static void reload() {
        if (!resolve()) {
            return;
        }
        try {
            reload.invoke(null);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    public static void trimCache() {
        if (!resolve()) {
            return;
        }
        try {
            trimCache.invoke(null);
        } catch (Throwable ignored) {
            // ignore
        }
    }

    private static String string(Method method, String arg) {
        if (!resolve() || method == null) {
            return null;
        }
        try {
            Object value = arg == null ? method.invoke(null) : method.invoke(null, arg);
            return value instanceof String ? (String) value : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
