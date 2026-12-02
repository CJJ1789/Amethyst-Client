package net.amethystcos.render;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;
import net.amethystcos.Cosmetic;
import net.amethystcos.CosmeticState;
import net.amethystcos.CosmeticType;
import net.amethystcos.CosmeticsAddon;
import net.amethystcos.CosmeticsConfig;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 在玩家模型上追加翅膀与帽子。逐字移植 OCB 的
 * {@code com.cheatbreaker.client.cosmetic.CosmeticRenderer#renderOnModel}：
 * <ul>
 *   <li>翅膀：{@link WingModel}，scale 取饰品自己的 {@code Cosmetic#scale}；</li>
 *   <li>帽子：{@link BlockModelParser#forEntity} → {@code renderOnHead(head, modelScale)}。</li>
 * </ul>
 * 披风不在这里画：它走原版 {@code CapeFeatureRenderer}，由 {@code getCapeId} 注入换图。
 */
public final class CosmeticRenderer {

    private static WingModel wingModel;
    private static final Map<PlayerEntityModel, ModelPart> HEAD_CACHE =
            new WeakHashMap<PlayerEntityModel, ModelPart>();

    /**
     * 「正在给受击残影画模型」的标记。残影渲染器（{@code net.client.util.AfterimageRenderer}）
     * 直接调 {@code PlayerEntityModel#render} 重画一遍玩家，本模组挂在 TAIL 上，
     * 于是帽子/翅膀也被画进残影里：外扩外壳层层层叠加 + 被染成残影色，脑袋上方就浮出一圈光。
     * 残影应当是纯剪影，这里在残影期间整体跳过饰品。
     */
    private static volatile long afterimageUntil;

    private CosmeticRenderer() {
    }

    /** 由 {@code AfterimageRendererMixin} 在残影渲染前后调用。 */
    public static void setRenderingAfterimage(boolean rendering) {
        afterimageUntil = rendering ? System.nanoTime() + 60_000_000L : 0L;
    }

    /** 标记带 60ms 超时，避免残影渲染抛异常时饰品被永久跳过。 */
    private static boolean inAfterimage() {
        long until = afterimageUntil;
        return until != 0L && System.nanoTime() < until;
    }

    public static void renderOnModel(Entity entity, PlayerEntityModel model, float modelScale) {
        if (inAfterimage()) {
            return;
        }
        if (!(entity instanceof PlayerEntity) || entity.isInvisible() || !CosmeticsConfig.enabled) {
            return;
        }

        try {
            Cosmetic wings = CosmeticState.getWings(entity);
            if (wings != null && wings.type == CosmeticType.WINGS && wings.texture != null) {
                if (wingModel == null) {
                    wingModel = new WingModel();
                }
                wingModel.render(entity, modelScale, wings.scale, wings.texture);
            }
        } catch (Throwable t) {
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] wing render failed", t);
        }

        try {
            BlockModelParser hat = BlockModelParser.forEntity(entity);
            if (hat != null) {
                ModelPart head = headOf(model);
                if (head != null) {
                    hat.renderOnHead(head, modelScale);
                }
            }
        } catch (Throwable t) {
            CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] hat render failed", t);
        }
    }

    /**
     * 找玩家模型的 {@code head} 部件。1.8.9 里它是 {@link BiPedModel} 的 public 字段；
     * 但混淆环境下字段名会变成 {@code field_1473}，所以保留 OCB 那套「按名字在父类里找」的反射回退。
     */
    private static ModelPart headOf(PlayerEntityModel model) {
        if (model == null) {
            return null;
        }
        if (HEAD_CACHE.containsKey(model)) {
            return HEAD_CACHE.get(model);
        }
        ModelPart head = null;
        if (model instanceof BiPedModel) {
            head = ((BiPedModel) model).head;
        }
        if (head == null) {
            Class<?> type = model.getClass();
            for (Field field : type.getSuperclass().getDeclaredFields()) {
                if (!field.getType().equals(ModelPart.class)
                        || (!field.getName().equals("field_1473") && !field.getName().equals("head"))) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    head = (ModelPart) field.get(model);
                } catch (Throwable t) {
                    CosmeticsAddon.LOGGER.warn("[CheatBreakerCosmetics] head part lookup failed", t);
                }
                break;
            }
        }
        HEAD_CACHE.put(model, head);
        return head;
    }
}
