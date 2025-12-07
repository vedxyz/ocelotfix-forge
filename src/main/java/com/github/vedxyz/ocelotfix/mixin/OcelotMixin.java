package com.github.vedxyz.ocelotfix.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ocelot.class)
public abstract class OcelotMixin {

    @Shadow
    abstract boolean isTrusting();

    @Inject(at = @At("RETURN"), method = "mobInteract")
    public void onMobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        //noinspection DataFlowIssue
        Ocelot ocelot = (Ocelot) (Object) this;

        if (!isTrusting() || ocelot.level().isClientSide) return;

        ServerLevel level = (ServerLevel) ocelot.level();

        Cat cat = EntityType.CAT.create(level);
        assert cat != null;

        cat.setPos(ocelot.position());
        cat.tame(player);
        cat.setOrderedToSit(true);
        cat.setBaby(ocelot.isBaby());
        cat.setPersistenceRequired();

        // Spawns heart particles (through TamableAnimal)
        cat.level().broadcastEntityEvent(cat, (byte) 7);

        cat.finalizeSpawn(
                level,
                level.getCurrentDifficultyAt(ocelot.getOnPos()),
                MobSpawnType.NATURAL,
                null,
                null
        );

        // This is needed to set rotation for some reason. setXRot doesn't work
        cat.moveTo(ocelot.getOnPos().above(), ocelot.getYRot(), ocelot.getXRot());

        level.addFreshEntityWithPassengers(cat);
        ocelot.remove(Entity.RemovalReason.DISCARDED);
    }
}
