package net.client.replay.session;

import net.client.replay.record.ReplayMeta;
import net.client.replay.record.PacketCodec;
import net.client.replay.record.SnapshotSample;
import net.client.replay.record.ParticleEventRecord;
import net.client.replay.util.ReplayPaths;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Reads our own .lcr container: a plain ZIP with meta.json, packets.bin and
 * snapshots.bin. No ReplayMod format compatibility is involved.
 */
public final class ReplayReader implements AutoCloseable {
    /** 单个回放解压后的总大小上限（含 packets/snapshots/audio）。 */
    private static final long MAX_REPLAY_BYTES = 8L * 1024L * 1024L * 1024L;

    public static final class PacketRecord {
        public final long timeNanos;
        public final String className;
        public final long payloadOffset;
        public final int payloadLength;

        PacketRecord(long timeNanos, String className, long payloadOffset, int payloadLength) {
            this.timeNanos = timeNanos;
            this.className = className;
            this.payloadOffset = payloadOffset;
            this.payloadLength = payloadLength;
        }
    }

    public static final class SnapshotRecord {
        public final long timeNanos;
        public final long offset;
        public final int entityCount;

        SnapshotRecord(long timeNanos, long offset, int entityCount) {
            this.timeNanos = timeNanos;
            this.offset = offset;
            this.entityCount = entityCount;
        }
    }

    public final File file;
    public final ReplayMeta meta;
    /** 1.0.2：格式版本属于「这一个文件」，不再写成 EntitySnapshot 的全局静态字段。
     *  原来打开 A 回放后再打开 B（不同版本），A 还没关掉的 reader 会按 B 的版本解析快照。 */
    public final int formatVersion;
    private final List<PacketRecord> packets = new ArrayList<PacketRecord>();
    private final List<SnapshotRecord> snapshots = new ArrayList<SnapshotRecord>();
    /** 1.0.2：建索引时顺手记下 GameJoin 的下标，避免每次 seek 全量扫。 */
    private final List<Integer> joinPackets = new ArrayList<Integer>();
    private final RandomAccessFile packetFile;
    private final RandomAccessFile snapshotFile;
    private final File audioFile;
    private final File gameAudioFile;
    private final File soundEventsFile;
    private final File particleEventsFile;
    private final java.util.Map<Integer, SnapshotSample> sampleCache = new java.util.HashMap<Integer, SnapshotSample>();

    private ReplayReader(File file, ReplayMeta meta, File packetFile, File snapshotFile,
                         File audioFile, File gameAudioFile, File soundEventsFile,
                         File particleEventsFile) throws IOException {
        this.file = file;
        this.meta = meta;
        this.audioFile = audioFile;
        this.gameAudioFile = gameAudioFile;
        this.soundEventsFile = soundEventsFile;
        this.particleEventsFile = particleEventsFile;
        this.formatVersion = meta != null && meta.formatVersion >= 2 ? 2 : 1;
        RandomAccessFile packets = new RandomAccessFile(packetFile, "r");
        RandomAccessFile snapshots;
        try {
            snapshots = new RandomAccessFile(snapshotFile, "r");
        } catch (IOException e) {
            packets.close();
            throw e;
        }
        this.packetFile = packets;
        this.snapshotFile = snapshots;
        try {
            indexPackets();
            indexSnapshots();
        } catch (IOException e) {
            // 1.0.2：索引失败（文件被截断/伪造）时构造函数直接抛出，
            // 两个已经打开的句柄原来会泄漏到 GC 才知道。
            try {
                packets.close();
            } catch (IOException ignored) {
            }
            try {
                snapshots.close();
            } catch (IOException ignored) {
            }
            throw e;
        }
    }

    public static ReplayReader open(File file) throws IOException {
        ZipFile zip = new ZipFile(file);
        File cache = null;
        try {
            ReplayMeta meta;
            ZipEntry metaEntry = zip.getEntry("meta.json");
            if (metaEntry == null) throw new IOException("不是有效的回放文件：缺少 meta.json");
            try (InputStream in = zip.getInputStream(metaEntry)) {
                meta = ReplayMeta.fromJson(readString(in));
            }
            cache = new File(ReplayPaths.cacheDir(), file.getName() + "-" + file.length() + "-" + file.lastModified()
                    + "-v" + Math.max(1, meta.formatVersion));
            if (!cache.isDirectory() && !cache.mkdirs()) throw new IOException("Could not create cache " + cache);
            File packetCache = new File(cache, "packets.bin");
            File snapshotCache = new File(cache, "snapshots.bin");
            // 回放文件是用户间可以互相发送的输入，不能让一个构造出来的 zip 把磁盘写满。
            long budget = MAX_REPLAY_BYTES;
            budget -= extract(zip, "packets.bin", packetCache, budget);
            budget -= extract(zip, "snapshots.bin", snapshotCache, budget);
            File audioCache = new File(cache, "audio.wav");
            if (zip.getEntry("audio.wav") != null) {
                try {
                    budget -= extract(zip, "audio.wav", audioCache, budget);
                } catch (Throwable ignored) {
                    audioCache.delete();
                    audioCache = null;
                }
            } else {
                audioCache = null;
            }
            File gameAudioCache = new File(cache, "gameaudio.wav");
            if (zip.getEntry("gameaudio.wav") != null) {
                try {
                    budget -= extract(zip, "gameaudio.wav", gameAudioCache, budget);
                } catch (Throwable ignored) {
                    gameAudioCache.delete();
                    gameAudioCache = null;
                }
            } else {
                gameAudioCache = null;
            }
            File soundsCache = new File(cache, "soundevents.bin");
            if (zip.getEntry("soundevents.bin") != null) {
                try {
                    budget -= extract(zip, "soundevents.bin", soundsCache, budget);
                } catch (Throwable ignored) {
                    soundsCache.delete();
                    soundsCache = null;
                }
            } else {
                soundsCache = null;
            }
            File particlesCache = new File(cache, "particles.bin");
            if (zip.getEntry("particles.bin") != null) {
                try {
                    budget -= extract(zip, "particles.bin", particlesCache, budget);
                } catch (Throwable ignored) {
                    particlesCache.delete();
                    particlesCache = null;
                }
            } else {
                particlesCache = null;
            }
            return new ReplayReader(file, meta, packetCache, snapshotCache,
                    audioCache, gameAudioCache, soundsCache, particlesCache);
        } catch (IOException | RuntimeException e) {
            // 解压到一半失败（含超过大小上限）时把本次缓存整体删掉，别把几 GB 的半成品留在磁盘。
            deleteTree(cache);
            throw e;
        } finally {
            zip.close();
        }
    }

    private static String readString(InputStream in) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) >= 0) {
            out.write(buffer, 0, read);
            // 1.0.2：meta.json 只可能是几百字节。原来是无限读，构造一个塞满
            // meta.json 的 zip 就能让客户端在读元数据时先把内存吃光。
            if (out.size() > 1024 * 1024) {
                throw new IOException("meta.json 过大（>1 MiB），不是有效的回放文件");
            }
        }
        return new String(out.toByteArray(), "UTF-8");
    }

    private static void deleteTree(File file) {
        if (file == null) return;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteTree(child);
        }
        file.delete();
    }

    private static long extract(ZipFile zip, String name, File out, long limit) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        if (entry == null) throw new IOException("Missing " + name);
        if (limit <= 0L) {
            throw new IOException("回放解压后超过大小上限（" + (MAX_REPLAY_BYTES >> 20) + " MiB）");
        }
        long declared = entry.getSize();
        if (declared > limit) {
            throw new IOException(name + " 声明大小 " + declared + " 超过剩余上限 " + limit);
        }
        long written = 0L;
        try (InputStream in = new BufferedInputStream(zip.getInputStream(entry));
             OutputStream os = new FileOutputStream(out)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) >= 0) {
                written += read;
                if (written > limit) {
                    throw new IOException(name + " 解压后超过大小上限（" + (MAX_REPLAY_BYTES >> 20) + " MiB）");
                }
                os.write(buffer, 0, read);
            }
        } catch (IOException e) {
            // 不要把一个写到一半的超大文件留在缓存里。
            out.delete();
            throw e;
        }
        return written;
    }

    private void indexPackets() throws IOException {
        long length = packetFile.length();
        long pos = 0L;
        while (pos < length) {
            // 1.0.2：索引原来完全信任文件里的长度字段。payloadLength 为负时
            // pos 会往回走，形成死循环；为超大值时下次 readPacketPayload 直接 OOM。
            if (length - pos < 8L + 2L + 4L) {
                throw new IOException("packets.bin 在偏移 " + pos + " 处被截断");
            }
            packetFile.seek(pos);
            long time = packetFile.readLong();
            String className;
            try {
                className = packetFile.readUTF();
            } catch (java.io.UTFDataFormatException e) {
                throw new IOException("packets.bin 在偏移 " + pos + " 处的类名损坏", e);
            }
            int payloadLength = packetFile.readInt();
            long payloadOffset = packetFile.getFilePointer();
            if (payloadLength < 0 || payloadLength > PacketCodec.MAX_PACKET_BYTES) {
                throw new IOException("packets.bin 在偏移 " + pos + " 处的长度非法：" + payloadLength);
            }
            if (payloadOffset + payloadLength > length) {
                throw new IOException("packets.bin 在偏移 " + payloadOffset + " 处被截断（需要 "
                        + payloadLength + " 字节，只剩 " + (length - payloadOffset) + "）");
            }
            if (isJoinClassName(className)) {
                joinPackets.add(packets.size());
            }
            packets.add(new PacketRecord(time, className, payloadOffset, payloadLength));
            pos = payloadOffset + payloadLength;
        }
    }

    private void indexSnapshots() throws IOException {
        long length = snapshotFile.length();
        int stride = formatVersion >= 2
                ? net.client.replay.record.EntitySnapshot.BYTES_V2
                : net.client.replay.record.EntitySnapshot.BYTES;
        long pos = 0L;
        while (pos < length) {
            if (length - pos < 8L + 4L) {
                throw new IOException("snapshots.bin 在偏移 " + pos + " 处被截断");
            }
            snapshotFile.seek(pos);
            long time = snapshotFile.readLong();
            int count = snapshotFile.readInt();
            long dataStart = snapshotFile.getFilePointer();
            if (count < 0) {
                throw new IOException("snapshots.bin 在偏移 " + pos + " 处的实体数非法：" + count);
            }
            long bytes = (long) count * (long) stride;
            if (bytes > length - dataStart) {
                throw new IOException("snapshots.bin 在偏移 " + dataStart + " 处被截断（声明 "
                        + count + " 个实体，需要 " + bytes + " 字节）");
            }
            snapshots.add(new SnapshotRecord(time, pos, count));
            pos = dataStart + bytes;
        }
    }

    public int getPacketCount() {
        return packets.size();
    }

    public int getSnapshotCount() {
        return snapshots.size();
    }

    public PacketRecord packet(int index) {
        return packets.get(index);
    }

    public byte[] readPacketPayload(PacketRecord record) throws IOException {
        byte[] data = new byte[record.payloadLength];
        packetFile.seek(record.payloadOffset);
        packetFile.readFully(data);
        return data;
    }

    public List<SnapshotRecord> snapshots() {
        return snapshots;
    }

    public long firstPacketTime() {
        return packets.isEmpty() ? 0L : packets.get(0).timeNanos;
    }

    public long lastPacketTime() {
        return packets.isEmpty() ? 0L : packets.get(packets.size() - 1).timeNanos;
    }

    /**
     * 1.0.2：GameJoin 的索引在建库时算一次，之后 hasGameJoin() 是 O(1)、
     * 每次回退 seek 也不用再全量扫描 packet 列表。原来每次 resetWorld() 都要
     * 把整条流（可能上百万个包）走一遍并对每个类名做一次类解析，长回放里拖动
     * 时间轴会明显卡顿。
     */
    public boolean hasGameJoin() {
        return !joinPackets.isEmpty();
    }

    /** GameJoin 记录在 packets 列表里的下标（已按文件顺序）。 */
    public List<Integer> joinPacketIndexes() {
        return java.util.Collections.unmodifiableList(joinPackets);
    }

    private final java.util.Map<String, Boolean> joinClassCache = new java.util.HashMap<String, Boolean>();

    private boolean isJoinClassName(String className) {
        if (className == null) return false;
        Boolean cached = joinClassCache.get(className);
        if (cached != null) return cached;
        boolean join = false;
        String runtimeName = net.minecraft.network.packet.s2c.play.GameJoinS2CPacket.class.getName();
        // Production Fabric uses intermediary class names (class_...), so a
        // simple suffix check would reject every real replay recorded on a
        // device. Compare the runtime name and, as a fallback, resolve it.
        if (className.equals(runtimeName) || className.endsWith("GameJoinS2CPacket")) {
            join = true;
        } else {
            try {
                // 1.0.2_18：只解析类、不初始化，避免容器里的类名触发静态初始化。
                join = net.minecraft.network.packet.s2c.play.GameJoinS2CPacket.class
                        .isAssignableFrom(PacketCodec.resolvePacketClass(className));
            } catch (Throwable ignored) {
                join = false;
            }
        }
        joinClassCache.put(className, join);
        return join;
    }

    public File getAudioFile() {
        if (gameAudioFile != null && gameAudioFile.isFile() && gameAudioFile.length() > 44L) return gameAudioFile;
        return audioFile != null && audioFile.isFile() && audioFile.length() > 44L ? audioFile : null;
    }

    public boolean hasSoundEvents() {
        return soundEventsFile != null && soundEventsFile.isFile() && soundEventsFile.length() > 0L;
    }

    public boolean hasParticleEvents() {
        return particleEventsFile != null && particleEventsFile.isFile() && particleEventsFile.length() > 0L;
    }

    /**
     * Reads the optional client-side particle table. Missing/corrupt files are
     * treated as "no particle events", so old replays remain playable.
     */
    public java.util.List<ParticleEventRecord> readParticleEvents() {
        java.util.List<ParticleEventRecord> list = new java.util.ArrayList<ParticleEventRecord>();
        if (!hasParticleEvents()) return list;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(particleEventsFile))) ) {
            if (in.readInt() != ParticleEventRecord.MAGIC) return list;
            while (true) {
                list.add(ParticleEventRecord.read(in));
            }
        } catch (java.io.EOFException ignored) {
        } catch (Throwable ignored) {
            list.clear();
        }
        return list;
    }


    public java.util.List<net.client.replay.record.SoundEventRecord> readSoundEvents() {
        java.util.List<net.client.replay.record.SoundEventRecord> list = new java.util.ArrayList<net.client.replay.record.SoundEventRecord>();
        if (!hasSoundEvents()) return list;
        try (java.io.DataInputStream in = new java.io.DataInputStream(new java.io.BufferedInputStream(new java.io.FileInputStream(soundEventsFile))) ) {
            // soundevents.bin starts with a file signature; anything without it
            // is not a sound table and is treated as "no sound events".
            if (in.readInt() != net.client.replay.record.SoundEventRecord.MAGIC) {
                return list;
            }
            while (true) {
                list.add(net.client.replay.record.SoundEventRecord.readTable(in));
            }
        } catch (java.io.EOFException ignored) {
        } catch (Throwable ignored) {
        }
        return list;
    }

    public long contentStartNanos() {
        if (meta.contentStartNanos > 0L) return meta.contentStartNanos;
        return 0L;
    }

    public int findSnapshotIndex(long timeNanos) {
        int low = 0;
        int high = snapshots.size() - 1;
        int result = -1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (snapshots.get(mid).timeNanos <= timeNanos) {
                result = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    public SnapshotSample snapshot(int index) throws IOException {
        if (index < 0 || index >= snapshots.size()) return null;
        SnapshotSample sample = sampleCache.get(index);
        if (sample != null) return sample;
        SnapshotRecord record = snapshots.get(index);
        snapshotFile.seek(record.offset);
        sample = SnapshotSample.read(snapshotFile, formatVersion);
        if (sampleCache.size() > 24) sampleCache.clear();
        sampleCache.put(index, sample);
        return sample;
    }

    @Override
    public void close() throws IOException {
        packetFile.close();
        snapshotFile.close();
    }
}
