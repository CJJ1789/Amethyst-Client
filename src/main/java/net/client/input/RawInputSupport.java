package net.client.input;

import net.client.ClientConfig;
import net.java.games.input.ControllerEnvironment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.MouseInput;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Constructor;

/**
 * 原始鼠标输入的装配与回退。
 *
 * <p>由 {@code MinecraftClient#tick} 末尾每 tick 调用一次：设置开着且平台支持就把
 * {@code mc.mouse} 换成 {@link RawMouseInput}，关掉或平台不支持就换回原实例。
 * 换实例本身很便宜（不动 GL、不动设备），所以直接按状态对齐而不是去 hook 设置点击。
 *
 * <p>目前只在 Windows 上启用：JInput 的 DirectInput / RawInput 插件是增量语义，
 * 而 Linux(evdev)/macOS(IOKit) 插件的轴值语义不同（可能是绝对位置），
 * 没有真机验证前不接管鼠标，宁可退回原版链路也不要把指针弄飞。
 */
public final class RawInputSupport {

    private static final Logger LOGGER = LogManager.getLogger("AmethystClient");

    /** 候选环境插件：先试 RawInput+DirectInput，再退到只有 DirectInput。 */
    private static final String[] WINDOWS_PLUGINS = {
            "DirectAndRawInputEnvironmentPlugin",
            "DirectInputEnvironmentPlugin"
    };

    private static boolean probed;
    private static ControllerEnvironment environment;
    private static MouseInput vanillaMouse;
    private static boolean active;

    private RawInputSupport() {
    }

    public static boolean isRawActive() {
        return active;
    }

    /** 每 tick 调用：把实际鼠标实例和设置开关对齐。 */
    public static void update(MinecraftClient mc) {
        if (mc == null) {
            return;
        }
        if (!ClientConfig.rawInput) {
            restore(mc);
            return;
        }

        ControllerEnvironment env = environment();
        if (env == null) {
            restore(mc);
            return;
        }
        if (mc.mouse instanceof RawMouseInput) {
            active = true;
            return;
        }

        RawMouseInput raw = new RawMouseInput(env);
        if (!raw.hasDevices()) {
            // 枚举不到鼠标设备（虚拟机/远程桌面常见）：不接管
            restore(mc);
            return;
        }

        vanillaMouse = mc.mouse;
        mc.mouse = raw;
        active = true;
        LOGGER.info("[AmethystClient] raw mouse input enabled ({} devices)", env.getControllers().length);
    }

    private static void restore(MinecraftClient mc) {
        if (!active) {
            return;
        }
        if (vanillaMouse != null) {
            mc.mouse = vanillaMouse;
        }
        active = false;
    }

    /** 首次开启时才探测，避免没开这个功能的玩家平白加载 JInput。 */
    private static ControllerEnvironment environment() {
        if (probed) {
            return environment;
        }
        probed = true;

        String os = System.getProperty("os.name", "");
        if (!os.toLowerCase(java.util.Locale.ROOT).contains("win")) {
            LOGGER.info("[AmethystClient] raw mouse input not enabled on this OS ({}), using vanilla mouse", os);
            return null;
        }

        for (String plugin : WINDOWS_PLUGINS) {
            try {
                Class<?> type = Class.forName("net.java.games.input." + plugin);
                Constructor<?> ctor = type.getDeclaredConstructor();
                ctor.setAccessible(true);
                ControllerEnvironment candidate = (ControllerEnvironment) ctor.newInstance();
                if (candidate.getControllers().length > 0) {
                    environment = candidate;
                    LOGGER.info("[AmethystClient] raw mouse input using {}", plugin);
                    return environment;
                }
            } catch (Throwable t) {
                LOGGER.debug("[AmethystClient] raw mouse plugin {} unavailable: {}", plugin, t.toString());
            }
        }

        LOGGER.warn("[AmethystClient] no usable JInput mouse environment, raw input falls back to vanilla");
        return null;
    }
}
