package dev.falak.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Draws the 3D cosmetics on your own player. */
public class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier WHITE = FalakClient.id("textures/cosmetic/white.png");

    public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yRot, float xRot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || state.id != mc.player.getId() || state.isInvisible) return;

        float time = Models.time();
        for (Models.Cosmetic cosmetic : Models.ALL) {
            if (!Config.on(cosmetic.key())) continue;
            pose.pushPose();
            getParentModel().root().translateAndRotate(pose); // jumps and spins
            // follow the head or body, including while crouching and emoting
            if (cosmetic.onHead()) getParentModel().head.translateAndRotate(pose);
            else getParentModel().body.translateAndRotate(pose);
            var boxes = Models.boxes(cosmetic.key(), time, Emotes.current() != Emotes.Emote.NONE);
            collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE), (matrix, buffer) -> {
                for (Models.Box box : boxes) draw(matrix, buffer, box, box.glow() ? 15728880 : light);
            });
            pose.popPose();
        }
    }

    private static void draw(PoseStack.Pose m, VertexConsumer v, Models.Box b, int light) {
        float x1 = b.x1() / 16, y1 = b.y1() / 16, z1 = b.z1() / 16;
        float x2 = b.x2() / 16, y2 = b.y2() / 16, z2 = b.z2() / 16;
        int c = b.color();
        face(m, v, c, light, 0, 0, -1, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1);
        face(m, v, c, light, 0, 0, 1, x2, y1, z2, x1, y1, z2, x1, y2, z2, x2, y2, z2);
        face(m, v, c, light, -1, 0, 0, x1, y1, z2, x1, y1, z1, x1, y2, z1, x1, y2, z2);
        face(m, v, c, light, 1, 0, 0, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1);
        face(m, v, c, light, 0, -1, 0, x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1);
        face(m, v, c, light, 0, 1, 0, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2);
    }

    private static void face(PoseStack.Pose m, VertexConsumer v, int color, int light,
                             float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 4; i++) {
            v.addVertex(m, p[i * 3], p[i * 3 + 1], p[i * 3 + 2])
                    .setColor(color)
                    .setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(m, nx, ny, nz);
        }
    }
}
