package net.amethystcos;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

/**
 * 饰品状态：每只实体身上装备的披风 / 翅膀 / 帽子。
 *
 * <p>对应 OCB 的 {@code CosmeticState}。原版 1.8.9 的实体没有这些字段，
 * 所以用「实体 → 三件饰品」的旁挂表；OCB 用 IdentityHashMap + 显式清理，
 * 这里用 {@code WeakHashMap}，实体卸载后条目自然回收，长时间游戏不会越攒越多。
 */
public final class CosmeticState {

    public static final class Holder {
        public Cosmetic cape;
        public Cosmetic wings;
        public Cosmetic hat;
    }

    private static final Holder EMPTY = new Holder();

    /** 最近一次套到本地玩家身上的披风：回放换玩家实体后，tick 可能还没跑到新实体。 */
    private static volatile Cosmetic lastLocalCape;

    private static final Map<Entity, Holder> STATE =
            Collections.synchronizedMap(new WeakHashMap<Entity, Holder>());

    private CosmeticState() {
    }

    /** 配置里当前选中的披风；即使还没有真实玩家实体，也先记下来给回放用。 */
    public static void rememberLocalCape(Cosmetic cape) {
        lastLocalCape = cape;
    }

    public static Cosmetic getCape(Entity entity) {
        if (entity == null) {
            return null;
        }
        Holder holder = STATE.get(entity);
        if (holder != null && holder.cape != null) {
            return holder.cape;
        }
        // 回放/录制切换会替换 mc.player 实例；新实体还没被 tick 套上时，
        // 回退到最近一次本地玩家使用的披风，保证原版 CapeFeatureRenderer 仍能拿到纹理。
        return isLocal(entity) ? lastLocalCape : null;
    }

    private static boolean isLocal(Entity entity) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.player != null && entity == client.player;
    }

    public static Cosmetic getWings(Entity entity) {
        return entity == null ? null : get(entity).wings;
    }

    public static Cosmetic getHat(Entity entity) {
        return entity == null ? null : get(entity).hat;
    }

    private static Holder get(Entity entity) {
        Holder holder = STATE.get(entity);
        return holder == null ? EMPTY : holder;
    }

    /** 给一只实体套上当前选择；三件都传 null 等于不戴任何饰品。 */
    public static void apply(Entity entity, Cosmetic cape, Cosmetic wings, Cosmetic hat) {
        if (entity == null) {
            return;
        }
        if (cape == null && wings == null && hat == null) {
            STATE.remove(entity);
            return;
        }
        Holder holder = STATE.get(entity);
        if (holder == null) {
            holder = new Holder();
            STATE.put(entity, holder);
        }
        holder.cape = cape;
        holder.wings = wings;
        holder.hat = hat;
        if (isLocal(entity)) {
            lastLocalCape = cape;
        }
    }

    public static void clear(Entity entity) {
        if (entity != null) {
            STATE.remove(entity);
            if (isLocal(entity)) {
                lastLocalCape = null;
            }
        }
    }
}
