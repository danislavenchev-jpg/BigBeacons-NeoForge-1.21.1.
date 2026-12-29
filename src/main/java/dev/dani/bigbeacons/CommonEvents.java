package dev.dani.bigbeacons;

import dev.dani.bigbeacons.network.ModCheckS2CPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = BigBeacons.MOD_ID)
public final class CommonEvents {
    private CommonEvents() {}

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerModdedState.remove(player.getUUID());
            PacketDistributor.sendToPlayer(player, new ModCheckS2CPayload(false));
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerModdedState.remove(player.getUUID());
            PacketDistributor.sendToPlayer(player, new ModCheckS2CPayload(false));
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PlayerModdedState.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onFlightRemoved(MobEffectEvent.Remove event) {
        if (event.getEffect().value() == BigBeacons.FLIGHT.get()) {
            revokeFlight(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onFlightExpired(MobEffectEvent.Expired event) {
        var instance = event.getEffectInstance();
        if (instance != null && instance.getEffect().value() == BigBeacons.FLIGHT.get()) {
            revokeFlight(event.getEntity());
        }
    }

    private static void revokeFlight(LivingEntity entity) {
        if (entity instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) {
            Abilities abilities = player.getAbilities();
            abilities.mayfly = false;
            abilities.flying = false;
            player.onUpdateAbilities();
        }
    }
}