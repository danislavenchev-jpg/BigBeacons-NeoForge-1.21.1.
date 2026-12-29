package dev.dani.bigbeacons.network;

import dev.dani.bigbeacons.PlayerModdedState;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class BigBeaconsNetwork {
    private BigBeaconsNetwork() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Both directions are optional so vanilla clients are not rejected during login.
        var registrar = event.registrar("1").optional();

        registrar.playToClient(ModCheckPayload.TYPE, ModCheckPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        PacketDistributor.sendToServer(new ModCheckPayload(true))));

        registrar.playToServer(ModCheckPayload.TYPE, ModCheckPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (payload.acknowledgement() && context.player() instanceof ServerPlayer player) {
                        PlayerModdedState.markModded(player.getUUID());
                    }
                }));
    }
}