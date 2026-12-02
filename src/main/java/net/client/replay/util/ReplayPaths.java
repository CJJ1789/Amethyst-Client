package net.client.replay.util;

import net.client.replay.ReplayClient;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

/** 回放目录与文件名工具。所有目录都按需创建。 */
public final class ReplayPaths {
    private ReplayPaths() {
    }

    public static File replaysDir() {
        return ensure(new File(ReplayClient.gameDir(), "replays"));
    }

    public static File exportsDir() {
        return ensure(new File(ReplayClient.gameDir(), "exports"));
    }

    public static File cacheDir() {
        return ensure(new File(replaysDir(), ".cache"));
    }

    /** 删除某个回放对应的解压缓存目录，避免删除 .lcr 后缓存继续占盘。 */
    public static void deleteCacheFor(File replay) {
        if (replay == null) return;
        File[] dirs = cacheDir().listFiles((dir, name) -> name.startsWith(replay.getName() + "-"));
        if (dirs != null) {
            for (File dir : dirs) deleteTree(dir);
        }
    }

    /**
     * 启动时清理过期缓存和崩溃留下的临时录制目录。
     * 7 天内的缓存保留，重复打开同一个回放仍可直接命中。
     */
    public static void cleanupOrphanCache() {
        long now = System.currentTimeMillis();
        File[] dirs = cacheDir().listFiles();
        if (dirs != null) {
            for (File dir : dirs) {
                if (dir.isDirectory() && now - dir.lastModified() > 7L * 24L * 60L * 60L * 1000L) {
                    deleteTree(dir);
                }
            }
        }
        File[] temps = replaysDir().listFiles((dir, name) -> name.startsWith(".tmp-"));
        if (temps != null) {
            for (File tmp : temps) {
                if (now - tmp.lastModified() > 24L * 60L * 60L * 1000L) {
                    deleteTree(tmp);
                }
            }
        }
    }

    public static File ensure(File dir) {
        if (!dir.isDirectory() && !dir.mkdirs()) {
            ReplayClient.LOGGER.warn("无法创建目录 {}", dir);
        }
        return dir;
    }

    public static String sanitizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            name = "replay";
        }
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    public static String timestampName() {
        return new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(new Date());
    }

    /** 按修改时间倒序列出所有 .lcr 回放。 */
    public static File[] listReplays() {
        File[] files = replaysDir().listFiles(new java.io.FileFilter() {
            @Override
            public boolean accept(File file) {
                return file.isFile() && file.getName().toLowerCase(Locale.ROOT).endsWith(".lcr");
            }
        });
        if (files == null) return new File[0];
        Arrays.sort(files, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return Long.compare(b.lastModified(), a.lastModified());
            }
        });
        return files;
    }

    public static File latestReplay() {
        File[] files = listReplays();
        return files.length == 0 ? null : files[0];
    }

    /** 递归删除文件或目录（仅用于缓存/临时文件）。 */
    private static void deleteTree(File file) {
        if (file == null) return;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteTree(child);
        }
        file.delete();
    }

    public static File cameraFileFor(File replay) {
        if (replay == null) return null;
        String name = replay.getName();
        String base = name.toLowerCase(Locale.ROOT).endsWith(".lcr")
                ? name.substring(0, name.length() - 4) : name;
        return new File(replay.getParentFile(), base + ".camera.json");
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.ROOT, "%.0f KB", bytes / 1024.0D);
        }
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0D * 1024.0D));
        }
        return String.format(Locale.ROOT, "%.2f GB", bytes / (1024.0D * 1024.0D * 1024.0D));
    }

    public static String formatTime(long millis) {
        return new SimpleDateFormat("MM-dd HH:mm", Locale.ROOT).format(new Date(millis));
    }

    public static String formatDuration(double seconds) {
        if (seconds < 0.0D || Double.isNaN(seconds)) seconds = 0.0D;
        int total = (int) Math.round(seconds);
        int m = total / 60;
        int s = total % 60;
        return String.format(Locale.ROOT, "%d:%02d", m, s);
    }
}
