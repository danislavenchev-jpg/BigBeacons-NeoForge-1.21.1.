package dev.dani.bigbeacons.network;

import dev.dani.bigbeacons.BigBeacons;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Optional capability handshake, kept bidirectional like the original Fabric mod. */
public record ModCheckPayload(boolean acknowledgement) implements CustomPacketPayload {
    public static final Type<ModCheckPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(BigBeacons.MOD_ID, "mod_check"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ModCheckPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    ModCheckPayload::acknowledgement,
                    ModCheckPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}