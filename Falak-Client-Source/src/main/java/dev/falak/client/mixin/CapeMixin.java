package dev.falak.client.mixin;

import dev.falak.client.Config;
import dev.falak.client.FalakClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gives your own player the Falak cape on your screen. */
@Mixin(AbstractClientPlayer.class)
public class CapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void falak$cape(CallbackInfoReturnable<PlayerSkin> info) {
        if ((Object) this != Minecraft.getInstance().player || !Config.on("cape")) return;
        PlayerSkin skin = info.getReturnValue();
        ClientAsset.Texture cape = new ClientAsset.ResourceTexture(
                FalakClient.id("cosmetic/cape"), FalakClient.id("textures/cosmetic/cape.png"));
        info.setReturnValue(new PlayerSkin(skin.body(), cape, skin.elytra(), skin.model(), skin.secure()));
    }
}
