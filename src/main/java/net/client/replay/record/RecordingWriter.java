package net.client.replay.record;

import net.client.replay.util.ReplayPaths;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import net.minecraft.network.Packet;

/**
 * 录制写入器。序列化仍在调用线程完成（快照必须读渲染线程的世界状态），
 * 但真正的磁盘写由单独一个写线程串行执行，避免 Netty/渲染线程被磁盘 IO 卡住。
 */
public final class RecordingWriter {
    private static final int KIND_PACKET = 1;
    private static final int KIND_SNAPSHOT = 2;
    private static final int KIND_SOUND = 3;
    private static final int KIND_PARTICLE = 4;
    /** 队列满时宁可丢数据也不阻塞游戏线程；正常磁盘不会追不上这个容量。 */
    private static final int QUEUE_CAPACITY = 2048;
    /** 除了条数，还按字节限制，防止几个超大区块包把堆内存吃光。 */
    private static final long MAX_QUEUED_BYTES = 64L * 1024L * 1024L;

    private final File tempDir;
    private final File packetFile;
    private final File snapshotFile;
    private final File gameAudioFile;
    private final File soundFile;
    private final File particleFile;
    private final DataOutputStream packetOut;
    private final DataOutputStream snapshotOut;
    private final DataOutputStream soundOut;
    private final DataOutputStream particleOut;
    private final BlockingQueue<WriteTask> queue = new ArrayBlockingQueue<WriteTask>(QUEUE_CAPACITY);
    private final Thread writerThread;
    private final AtomicBoolean queueDropWarned = new AtomicBoolean();
    private final AtomicBoolean serializeWarned = new AtomicBoolean();
    private final AtomicLong queuedBytes = new AtomicLong();
    private volatile boolean running = true;
    private volatile boolean finished;
    private volatile Throwable writeFailure;
    private volatile int packetCount;
    private volatile int snapshotCount;
    private volatile int soundCount;
    private volatile int particleCount;

    public RecordingWriter() throws IOException {
        tempDir = new File(ReplayPaths.replaysDir(), ".tmp-" + UUID.randomUUID().toString().substring(0, 8));
        if (!tempDir.isDirectory() && !tempDir.mkdirs()) {
            throw new IOException("Could not create " + tempDir);
        }
        packetFile = new File(tempDir, "packets.bin");
        snapshotFile = new File(tempDir, "snapshots.bin");
        gameAudioFile = new File(tempDir, "gameaudio.wav");
        soundFile = new File(tempDir, "soundevents.bin");
        particleFile = new File(tempDir, "particles.bin");
        packetOut = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(packetFile)));
        snapshotOut = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(snapshotFile)));
        soundOut = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(soundFile)));
        particleOut = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(particleFile)));
        // Signatures so corrupted/foreign files are never mistaken for tables.
        soundOut.writeInt(SoundEventRecord.MAGIC);
        particleOut.writeInt(ParticleEventRecord.MAGIC);
        writerThread = new Thread(new Runnable() {
            @Override
            public void run() {
                drainQueue();
            }
        }, "ReplayClient-record-writer");
        writerThread.setDaemon(true);
        writerThread.start();
    }

    public boolean writePacket(long timeNanos, net.minecraft.network.Packet<?> packet) {
        if (finished) return false;
        try {
            byte[] data = PacketCodec.encode(packet);
            return enqueue(new WriteTask(KIND_PACKET, timeNanos, packet.getClass().getName(), data));
        } catch (Throwable t) {
            net.client.replay.ReplayClient.LOGGER.warn("Could not record packet {}",
                    packet == null ? "null" : packet.getClass().getName(), t);
            return false;
        }
    }

    public void writeSnapshot(SnapshotSample sample) {
        if (finished || sample == null) return;
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(4096);
            DataOutputStream out = new DataOutputStream(bytes);
            sample.write((DataOutput) out);
            out.flush();
            enqueue(new WriteTask(KIND_SNAPSHOT, 0L, null, bytes.toByteArray()));
        } catch (Throwable t) {
            logOnce("Could not serialize replay snapshot", t);
        }
    }

    public File getGameAudioFile() {
        return gameAudioFile;
    }

    public void writeParticleEvent(ParticleEventRecord event) {
        if (finished || event == null) return;
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(128);
            DataOutputStream out = new DataOutputStream(bytes);
            event.write(out);
            out.flush();
            enqueue(new WriteTask(KIND_PARTICLE, 0L, null, bytes.toByteArray()));
        } catch (Throwable t) {
            logOnce("Could not serialize replay particle event", t);
        }
    }

    public void writeSoundEvent(SoundEventRecord event) {
        if (finished || event == null) return;
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(512);
            DataOutputStream out = new DataOutputStream(bytes);
            event.writeTable(out);
            out.flush();
            enqueue(new WriteTask(KIND_SOUND, 0L, null, bytes.toByteArray()));
        } catch (Throwable t) {
            logOnce("Could not serialize replay sound event", t);
        }
    }

    public int getPacketCount() {
        return packetCount;
    }

    public int getSnapshotCount() {
        return snapshotCount;
    }

    public int getParticleCount() {
        return particleCount;
    }

    public synchronized File finish(ReplayMeta meta) throws IOException {
        if (finished) {
            throw new IOException("Already finished");
        }
        finished = true;
        running = false;
        joinWriter();
        queuedBytes.set(0L);

        IOException closeFailure = null;
        closeFailure = closeStream(packetOut, closeFailure);
        closeFailure = closeStream(snapshotOut, closeFailure);
        closeFailure = closeStream(soundOut, closeFailure);
        closeFailure = closeStream(particleOut, closeFailure);

        Throwable failure = writeFailure;
        if (failure != null) {
            deleteTree(tempDir);
            throw new IOException("录制写入失败，回放已丢弃: " + failure, failure);
        }
        if (closeFailure != null) {
            deleteTree(tempDir);
            throw closeFailure;
        }

        String baseName = ReplayPaths.sanitizeName(meta.worldName) + "-" + ReplayPaths.timestampName();
        File out = new File(ReplayPaths.replaysDir(), baseName + ".lcr");
        int suffix = 1;
        while (out.exists()) {
            // 时间戳只取一次，否则跨秒时重试会跳到另一个基准名上。
            out = new File(ReplayPaths.replaysDir(), baseName + "-" + suffix + ".lcr");
            suffix++;
        }
        meta.packetCount = packetCount;
        meta.snapshotCount = snapshotCount;
        meta.soundEventCount = soundCount;
        meta.particleEventCount = particleCount;
        boolean hasGameAudio = gameAudioFile.isFile() && gameAudioFile.length() > 44L;

        try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(out)))) {
            // Replays are huge but the save must not stall the game.  STORED
            // entries avoid the multi-second Deflater pass; the extra disk
            // space is intentional and can be traded back later.
            zip.setLevel(java.util.zip.Deflater.NO_COMPRESSION);
            writeEntry(zip, "meta.json", meta.toJson().getBytes("UTF-8"));
            copyEntry(zip, "packets.bin", packetFile);
            copyEntry(zip, "snapshots.bin", snapshotFile);
            if (hasGameAudio) {
                copyEntry(zip, "gameaudio.wav", gameAudioFile);
            }
            if (soundCount > 0 && soundFile.isFile()) {
                copyEntry(zip, "soundevents.bin", soundFile);
            }
            if (particleCount > 0 && particleFile.isFile()) {
                copyEntry(zip, "particles.bin", particleFile);
            }
        } catch (IOException e) {
            // 写到一半失败会留下一个结构不完整的 .lcr（元数据里的计数却是完整的），
            // 下次打开时表现为"回放只有一半"。删掉，让失败是可见的。
            if (out.isFile() && !out.delete()) {
                net.client.replay.ReplayClient.LOGGER.warn("Could not delete partial replay {}", out);
            }
            throw e;
        } finally {
            deleteTree(tempDir);
        }
        return out;
    }

    public synchronized void abort() {
        if (finished) return;
        finished = true;
        running = false;
        queue.clear();
        queuedBytes.set(0L);
        writerThread.interrupt();
        try {
            writerThread.join(1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        try { packetOut.close(); } catch (Throwable ignored) {}
        try { snapshotOut.close(); } catch (Throwable ignored) {}
        try { soundOut.close(); } catch (Throwable ignored) {}
        try { particleOut.close(); } catch (Throwable ignored) {}
        deleteTree(tempDir);
    }

    private boolean enqueue(WriteTask task) {
        if (!running || finished) {
            return false;
        }
        long size = task.data.length;
        if (queuedBytes.addAndGet(size) > MAX_QUEUED_BYTES) {
            queuedBytes.addAndGet(-size);
            if (queueDropWarned.compareAndSet(false, true)) {
                net.client.replay.ReplayClient.LOGGER.warn("Replay write queue is full; dropping data");
            }
            return false;
        }
        if (!queue.offer(task)) {
            queuedBytes.addAndGet(-size);
            if (queueDropWarned.compareAndSet(false, true)) {
                net.client.replay.ReplayClient.LOGGER.warn("Replay write queue is full; dropping data");
            }
            return false;
        }
        return true;
    }

    private void drainQueue() {
        while (true) {
            WriteTask task;
            try {
                task = queue.poll(25L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            if (task == null) {
                if (!running && queue.isEmpty()) {
                    break;
                }
                continue;
            }
            try {
                writeTask(task);
                queuedBytes.addAndGet(-task.data.length);
            } catch (Throwable t) {
                writeFailure = t;
                running = false;
                queue.clear();
                queuedBytes.set(0L);
                net.client.replay.ReplayClient.LOGGER.error("Replay writer stopped after IO failure", t);
                break;
            }
        }
    }

    private void writeTask(WriteTask task) throws IOException {
        if (task.kind == KIND_PACKET) {
            packetOut.writeLong(task.timeNanos);
            packetOut.writeUTF(task.className);
            packetOut.writeInt(task.data.length);
            packetOut.write(task.data);
            packetCount++;
        } else if (task.kind == KIND_SNAPSHOT) {
            snapshotOut.write(task.data);
            snapshotCount++;
        } else if (task.kind == KIND_SOUND) {
            soundOut.write(task.data);
            soundCount++;
        } else if (task.kind == KIND_PARTICLE) {
            particleOut.write(task.data);
            particleCount++;
        }
    }

    private void joinWriter() {
        try {
            writerThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void logOnce(String message, Throwable t) {
        if (serializeWarned.compareAndSet(false, true)) {
            net.client.replay.ReplayClient.LOGGER.warn(message, t);
        }
    }

    /** 关一条流；已经失败过就继续关剩下的，只保留第一个异常。 */
    private static IOException closeStream(DataOutputStream stream, IOException previous) {
        try {
            stream.flush();
            stream.close();
        } catch (IOException e) {
            return previous == null ? e : previous;
        }
        return previous;
    }

    private static void writeEntry(ZipOutputStream zip, String name, byte[] data) throws IOException {
        ZipEntry entry = new ZipEntry(name);
        entry.setTime(0L);
        zip.putNextEntry(entry);
        zip.write(data);
        zip.closeEntry();
    }

    private static void copyEntry(ZipOutputStream zip, String name, File file) throws IOException {
        ZipEntry entry = new ZipEntry(name);
        entry.setTime(0L);
        zip.putNextEntry(entry);
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) >= 0) {
                zip.write(buffer, 0, read);
            }
        }
        zip.closeEntry();
    }

    private static void deleteTree(File file) {
        if (file == null) return;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteTree(child);
        }
        file.delete();
    }

    private static final class WriteTask {
        private final int kind;
        private final long timeNanos;
        private final String className;
        private final byte[] data;

        private WriteTask(int kind, long timeNanos, String className, byte[] data) {
            this.kind = kind;
            this.timeNanos = timeNanos;
            this.className = className;
            this.data = data;
        }
    }
}
