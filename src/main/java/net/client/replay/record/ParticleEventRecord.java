package net.client.replay.record;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/**
 * 一次客户端粒子生成事件。
 *
 * <p>服务端 {@code ParticleS2CPacket} 只能在有玩家附近时把粒子交给
 * ParticleManager；自定义暴击/横扫粒子、方块碎屑等完全由客户端生成，
 * 它们不会出现在服务端包流里。录制这一层事件，回放导出时才不会整段没有粒子。</p>
 */
public final class ParticleEventRecord {
    public static final int MAGIC = 0x50545231; // "PTR1"

    public long timeNanos;
    public int id;
    public double x;
    public double y;
    public double z;
    public double velocityX;
    public double velocityY;
    public double velocityZ;
    public int[] args = new int[0];

    public void write(DataOutput out) throws IOException {
        out.writeLong(timeNanos);
        out.writeInt(id);
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeDouble(velocityX);
        out.writeDouble(velocityY);
        out.writeDouble(velocityZ);
        int[] values = args == null ? new int[0] : args;
        out.writeInt(values.length);
        for (int value : values) out.writeInt(value);
    }

    public static ParticleEventRecord read(DataInput in) throws IOException {
        ParticleEventRecord event = new ParticleEventRecord();
        event.timeNanos = in.readLong();
        event.id = in.readInt();
        event.x = in.readDouble();
        event.y = in.readDouble();
        event.z = in.readDouble();
        event.velocityX = in.readDouble();
        event.velocityY = in.readDouble();
        event.velocityZ = in.readDouble();
        int count = in.readInt();
        if (count < 0 || count > 4096) throw new IOException("粒子参数数量非法：" + count);
        event.args = new int[count];
        for (int i = 0; i < count; i++) event.args[i] = in.readInt();
        return event;
    }
}
