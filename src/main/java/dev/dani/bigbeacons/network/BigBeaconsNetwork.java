package dev.dani.bigbeacons.network;

import dev.dani.bigbeacons.PlayerModdedState;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class BigBeaconsNetwork {
    private BigBeaconsNetwork() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // NeoForge uses one global payload ID registry. Give each direction its own ID.
        // Both directions are optional so vanilla clients are not rejected during login.
        var registrar = event.registrar("2").optional();

        registrar.playToClient(ModCheckS2CPayload.TYPE, ModCheckS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        PacketDistributor.sendToServer(new ModCheckC2SPayload(true))));

        registrar.playToServer(ModCheckC2SPayload.TYPE, ModCheckC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (payload.acknowledgement() && context.player() instanceof ServerPlayer player) {
                        PlayerModdedState.markModded(player.getUUID());
                    }
                }));
    }
}