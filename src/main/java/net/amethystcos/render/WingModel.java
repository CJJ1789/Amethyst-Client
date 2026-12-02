package net.amethystcos.render;

import com.mojang.blaze3d.platform.GlStateManager;
import net.amethystcos.CosmeticAssets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

/**
 * 龙翅膀模型，逐字移植 OCB 的 {@code com.cheatbreaker.client.cosmetic.WingModel}。
 *
 * <p>几何完全一样：骨架（bone 长方体）+ 两片 {@link WingBox} 羽面，256×256 贴图布局，
 * 拍翅动画用 {@code System.currentTimeMillis()}，游戏暂停时停表。
 *
 * <p>唯一改动是把贴图来源换成 addon 自己的 {@link CosmeticAssets}：绑定之前先确保
 * 这张 Identifier 已经注册进 {@code TextureManager}。渲染时的 GL 状态操作
 * （cullFace 正/反面切换、缩放、旋转、平移）全部保持原样，不做额外美化。
 */
public class WingModel extends EntityModel {

    private static long lastTime = System.currentTimeMillis();
    private static long elapsed;

    public ModelPart wing;
    public ModelPart wingtip;

    public WingModel() {
        this.textureWidth = 256;
        this.textureHeight = 256;
        this.putTexture("wing.bone", 112, 88);
        this.putTexture("wingtip.bone", 112, 136);

        this.wing = new ModelPart(this, "wing");
        this.wing.setPivot(-12.0F, 5.0F, 2.0F);
        this.wing.addCuboid("bone", -56.0F, -4.0F, -4.0F, 56, 8, 8);
        this.wing.cuboids.add(new WingBox(this.wing, 56, 88, -56.0F, 0.0F, 2.0F, 56, 56));

        this.wingtip = new ModelPart(this, "wingtip");
        this.wingtip.setPivot(-56.0F, 0.0F, 0.0F);
        this.wingtip.addCuboid("bone", -56.0F, -2.0F, -2.0F, 56, 4, 4);
        this.wingtip.cuboids.add(new WingBox(this.wingtip, 56, 144, -56.0F, 0.0F, 2.0F, 56, 56));
        this.wing.add(this.wingtip);
    }

    /**
     * @param entity    只有玩家才画
     * @param modelScale 玩家模型缩放（{@code PlayerEntityModel#render} 的 scale，通常是 0.0625）
     * @param scale      这件翅膀的缩放（清单固定 0.14，和 OCB 离线版一致）
     * @param texture    翅膀贴图
     */
    public void render(Entity entity, float modelScale, float scale, Identifier texture) {
        if (!(entity instanceof PlayerEntity) || texture == null) {
            return;
        }
        if (!CosmeticAssets.ensureLoaded(texture)) {
            return;
        }
        MinecraftClient.getInstance().getTextureManager().bindTexture(texture);

        GlStateManager.pushMatrix();
        GL11.glScaled((double) scale, (double) scale, (double) scale);
        GL11.glRotatef(15.0F, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.5F, 0.25F);

        long now = System.currentTimeMillis();
        if (!MinecraftClient.getInstance().isPaused()) {
            elapsed += now - lastTime;
        }
        lastTime = now;
        float phase = (float) (elapsed % 2000L) / 2000.0F * (float) Math.PI * 2.0F;

        for (int side = 0; side < 2; side++) {
            GL11.glEnable(2884);
            this.wing.posX = -0.125F - (float) Math.cos((double) phase) * 0.2F;
            this.wing.posY = 0.75F;
            this.wing.posZ = (float) (Math.sin((double) phase) + 0.125) * 0.8F;
            this.wingtip.posZ = (float) (Math.sin((double) (phase + 2.0F)) + 0.5) * 0.75F;
            this.wing.render(modelScale);
            GL11.glScalef(-1.0F, 1.0F, 1.0F);
            if (side == 0) {
                GL11.glCullFace(1028);
            }
        }

        GlStateManager.popMatrix();
        GL11.glCullFace(1029);
        GL11.glDisable(2884);
    }
}
