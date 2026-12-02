package net.amethystcos;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/**
 * 开关与当前选择。
 *
 * <p>开关（启用饰品 / 显示他人饰品）挂在 Amethyst 设置界面的「饰品」分类里；
 * 具体穿哪件由饰品面板控制。两边都写 {@code config/cheatbreaker-cosmetics.properties}。
 *
 * <p>存的是饰品键（{@code wings:autumn}）而不是下标：清单增删条目后原来的选择还能对上。
 * 翅膀大小不再单独存：OCB 离线版就是把 {@code Cosmetic#scale}（固定 0.14）交给
 * {@code WingModel}，这里照做，少一个会跑偏的旋钮。
 */
public final class CosmeticsConfig {

    public static boolean enabled = true;
    public static boolean showOthers = false;

    public static String capeKey = "";
    public static String wingsKey = "";
    public static String hatKey = "";

    private static final String FILE_NAME = "cheatbreaker-cosmetics.properties";
    private static File configFile;

    private CosmeticsConfig() {
    }

    public static Cosmetic selected(CosmeticType type) {
        return CosmeticCatalog.find(type, keyOf(type));
    }

    public static String keyOf(CosmeticType type) {
        switch (type) {
            case CAPE: return capeKey;
            case WINGS: return wingsKey;
            case HAT: return hatKey;
            default: return "";
        }
    }

    public static void equip(CosmeticType type, String key) {
        String value = key == null ? "" : key;
        switch (type) {
            case CAPE: capeKey = value; break;
            case WINGS: wingsKey = value; break;
            case HAT: hatKey = value; break;
            default: return;
        }
        save();
    }

    public static void load(File gameDir) {
        File dir = new File(gameDir, "config");
        configFile = new File(dir, FILE_NAME);
        Properties props = new Properties();
        if (configFile.isFile()) {
            try (InputStream in = new FileInputStream(configFile)) {
                props.load(in);
            } catch (IOException e) {
                CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] failed to read config", e);
            }
        }
        enabled = getBoolean(props, "enabled", enabled);
        showOthers = getBoolean(props, "showOthers", showOthers);
        capeKey = props.getProperty("cape", capeKey);
        wingsKey = props.getProperty("wings", wingsKey);
        hatKey = props.getProperty("hat", hatKey);
        if (!configFile.isFile()) {
            save();
        }
    }

    public static void save() {
        if (configFile == null) {
            return;
        }
        File dir = configFile.getParentFile();
        if (!dir.isDirectory() && !dir.mkdirs()) {
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] could not create config directory {}", dir);
            return;
        }
        Properties props = new Properties();
        props.setProperty("enabled", Boolean.toString(enabled));
        props.setProperty("showOthers", Boolean.toString(showOthers));
        props.setProperty("cape", capeKey == null ? "" : capeKey);
        props.setProperty("wings", wingsKey == null ? "" : wingsKey);
        props.setProperty("hat", hatKey == null ? "" : hatKey);
        try (OutputStream out = new FileOutputStream(configFile)) {
            props.store(out, "CheatBreaker Cosmetics Addon");
        } catch (IOException e) {
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] failed to write config", e);
        }
    }

    private static boolean getBoolean(Properties props, String key, boolean def) {
        String value = props.getProperty(key);
        return value == null ? def : Boolean.parseBoolean(value.trim());
    }
}
