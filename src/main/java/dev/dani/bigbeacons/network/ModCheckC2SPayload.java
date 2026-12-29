package dev.dani.bigbeacons.network;

import dev.dani.bigbeacons.BigBeacons;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client-to-server Big Beacons capability handshake. */
public record ModCheckC2SPayload(boolean acknowledgement) implements CustomPacketPayload {
    public static final Type<ModCheckC2SPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(BigBeacons.MOD_ID, "mod_check_c2s"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ModCheckC2SPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    ModCheckC2SPayload::acknowledgement,
                    ModCheckC2SPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
