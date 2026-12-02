package net.amethystcos.render;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.ModelBox;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.util.TexturedQuad;
import net.minecraft.client.util.math.TexturePosition;

/**
 * 翅膀单片羽面。逐字移植 OCB 的 {@code com.cheatbreaker.client.cosmetic.WingBox}：
 * 一个零厚度的四边形 + 它的镜像副本，一次画两面。
 */
public class WingBox extends ModelBox {

    public final TexturedQuad quad;
    public final TexturedQuad mirroredQuad;

    public WingBox(ModelPart part, int u, int v, float x, float y, float z, int width, int height) {
        super(part, u, v, x, y, z, width, 0, height, 0.0F);
        float maxX = x + (float) width;
        float maxZ = z + (float) height;
        this.quad = new TexturedQuad(
                new TexturePosition[]{
                        new TexturePosition(maxX, y, z, 0.0F, 0.0F),
                        new TexturePosition(x, y, z, 0.0F, 0.0F),
                        new TexturePosition(x, y, maxZ, 0.0F, 0.0F),
                        new TexturePosition(maxX, y, maxZ, 0.0F, 0.0F)
                },
                u, v + height, u + width, v,
                part.textureWidth, part.textureHeight);
        this.mirroredQuad = new TexturedQuad(this.quad.positions.clone());
        this.mirroredQuad.mirror();
    }

    @Override
    public void draw(BufferBuilder buffer, float scale) {
        this.quad.draw(buffer, scale);
        this.mirroredQuad.draw(buffer, scale);
    }
}
