package net.amethystcos;

import java.lang.reflect.Method;

/**
 * 读客户端界面语言设置（0 = 中文，1 = 英文）。
 *
 * <p>{@code net.client.ClientConfig#langIndex()} 是客户端自己的静态方法，
 * addon 编译期不依赖客户端 jar，所以走反射；读不到就按中文处理。
 */
final class ClientLang {

    private static Method langIndexMethod;
    private static boolean failed;

    private ClientLang() {
    }

    static boolean zh() {
        return index() == 0;
    }

    static int index() {
        if (failed) {
            return 0;
        }
        try {
            if (langIndexMethod == null) {
                langIndexMethod = Class.forName("net.client.ClientConfig").getMethod("langIndex");
            }
            Object value = langIndexMethod.invoke(null);
            return value instanceof Integer ? ((Integer) value).intValue() : 0;
        } catch (Throwable t) {
            failed = true;
            return 0;
        }
    }

    /** 中英二选一。 */
    static String t(String zh, String en) {
        return zh() ? zh : en;
    }
}
