package dev.falak.client.mixin;

import dev.falak.client.EmoteAnim;
import dev.falak.client.Emotes;
import dev.falak.client.Models;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Moves your arms, legs and head while an emote plays. */
@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void falak$emote(AvatarRenderState state, CallbackInfo info) {
        Minecraft mc = Minecraft.getInstance();
        if (Emotes.current() == Emotes.Emote.NONE || mc.player == null || state.id != mc.player.getId()) return;

        PlayerModel model = (PlayerModel) (Object) this;
        EmoteAnim.Pose p = Emotes.pose(Models.time());
        model.head.xRot = p.headX;
        model.head.yRot = p.headY;
        model.head.zRot = p.headZ;
        model.rightArm.xRot = p.rightArmX;
        model.rightArm.zRot = p.rightArmZ;
        model.leftArm.xRot = p.leftArmX;
        model.leftArm.zRot = p.leftArmZ;
        model.rightLeg.xRot = p.rightLegX;
        model.rightLeg.zRot = p.rightLegZ;
        model.leftLeg.xRot = p.leftLegX;
        model.leftLeg.zRot = p.leftLegZ;
        // the whole body: jump, spin and lean (y points down in model space)
        model.root().y -= p.lift;
        model.root().yRot = p.spin;
        model.root().zRot = p.lean;
    }
}
