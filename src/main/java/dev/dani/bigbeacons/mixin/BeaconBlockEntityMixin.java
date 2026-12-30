package dev.dani.bigbeacons.mixin;

import dev.dani.bigbeacons.BigBeacons;
import dev.dani.bigbeacons.PlayerModdedState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;

@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin {

    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;"
            )
    )
    private static List<List<Holder<MobEffect>>> bigbeacons$expandEffectTiers(
            Object a, Object b, Object c, Object d) {
        // Original Big Beacons 1.2.7 order. These primary options unlock at
        // pyramid levels 1, 2, 3, 5, 6, 7, 8, and 9. Level 4 is Secondary Power.
        return List.of(
                List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED),
                List.of(MobEffects.DAMAGE_RESISTANCE, MobEffects.JUMP),
                List.of(MobEffects.DAMAGE_BOOST),
                List.of(MobEffects.REGENERATION),
                List.of(MobEffects.FIRE_RESISTANCE),
                List.of(MobEffects.SATURATION),
                List.of(MobEffects.ABSORPTION),
                List.of(MobEffects.LUCK)
        );
    }

    @ModifyConstant(method = "updateBase", constant = @Constant(intValue = 4))
    private static int bigbeacons$allowSixteenLevels(int original) {
        return 16;
    }

    @Inject(method = "applyEffects", at = @At("TAIL"))
    private static void bigbeacons$applyExtraPowers(
            Level level,
            BlockPos pos,
            int beaconLevel,
            Holder<MobEffect> primary,
            Holder<MobEffect> secondary,
            CallbackInfo ci) {
        // Vanilla applies Primary and Secondary effects at levels 1-9, including
        // Haste II when Haste is selected in both slots at level 4.
        if (level.isClientSide || beaconLevel < 10) {
            return;
        }

        // Match the vanilla BeaconBlockEntity.applyEffects radius and duration.
        double radius = beaconLevel * 10.0D + 10.0D;
        AABB effectArea = new AABB(pos).inflate(radius)
                .expandTowards(0.0D, level.getHeight(), 0.0D);
        List<Player> players = level.getEntitiesOfClass(Player.class, effectArea);
        int duration = (9 + beaconLevel * 2) * 20;

        // Original level-10+ rule: matching Primary and Secondary grants Primary III.
        if (primary != null && Objects.equals(primary, secondary)) {
            for (Player player : players) {
                player.addEffect(new MobEffectInstance(primary, duration, 2, true, true));
            }
        }

        // Original level-16 special effect, controlled by /gamerule beaconFlight.
        if (beaconLevel >= 16 && level.getGameRules().getBoolean(BigBeacons.BEACON_FLIGHT)) {
            for (Player player : players) {
                // A vanilla client does not know the custom Flight effect and must not receive it.
                if (!(player instanceof ServerPlayer serverPlayer)
                        || PlayerModdedState.hasMod(serverPlayer.getUUID())) {
                    player.addEffect(new MobEffectInstance(BigBeacons.FLIGHT, duration, 0, true, false));
                }
            }
        }
    }
}