package dev.dani.bigbeacons.network;

import dev.dani.bigbeacons.BigBeacons;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client Big Beacons capability handshake. */
public record ModCheckS2CPayload(boolean acknowledgement) implements CustomPacketPayload {
    public static final Type<ModCheckS2CPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(BigBeacons.MOD_ID, "mod_check_s2c"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ModCheckS2CPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    ModCheckS2CPayload::acknowledgement,
                    ModCheckS2CPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
