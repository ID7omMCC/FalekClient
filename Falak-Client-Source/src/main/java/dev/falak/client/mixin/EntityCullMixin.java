package dev.falak.client.mixin;

import dev.falak.client.Config;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FPS Booster: does not draw far away entities. Players are never hidden. */
@Mixin(EntityRenderDispatcher.class)
public class EntityCullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void falak$cull(Entity entity, Frustum frustum, double camX, double camY, double camZ,
                            CallbackInfoReturnable<Boolean> info) {
        if (!Config.on("fps_boost") || entity instanceof Player) return;
        // clutter (drops, frames, stands) disappears sooner than mobs
        boolean clutter = entity instanceof ItemEntity || entity instanceof ItemFrame || entity instanceof ArmorStand;
        double limit = clutter ? 24 : 56;
        if (entity.distanceToSqr(camX, camY, camZ) > limit * limit) info.setReturnValue(false);
    }
}
