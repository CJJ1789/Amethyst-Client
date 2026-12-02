package net.client.replay.session;

/**
 * 回放/导出的统一时间基准。
 *
 * <p>录制文件的包、快照、声音和粒子都使用“回放时间轴”，而残影等纯客户端
 * 视觉效果如果继续读 {@link System#currentTimeMillis()}，导出速度一变就会和
 * 回放画面对不上：导出很快时残影会停留过多帧，导出很慢时又可能只出现一两帧。
 * 回放会话在推进时间时更新这里；没有回放时自动退回墙钟时间。</p>
 */
public final class ReplayClock {
    private static volatile boolean active;
    private static volatile long timeNanos;

    private ReplayClock() {
    }

    public static void setTime(long nanos) {
        if (nanos < 0L) nanos = 0L;
        timeNanos = nanos;
        active = true;
    }

    public static void clear() {
        active = false;
        timeNanos = 0L;
    }

    public static boolean isActive() {
        return active;
    }

    public static long nowNanos() {
        return active ? timeNanos : System.nanoTime();
    }

    public static long nowMillis() {
        return active ? timeNanos / 1000000L : System.currentTimeMillis();
    }
}
