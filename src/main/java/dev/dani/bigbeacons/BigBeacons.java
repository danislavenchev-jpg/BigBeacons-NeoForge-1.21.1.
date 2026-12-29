package dev.dani.bigbeacons;

import dev.dani.bigbeacons.network.BigBeaconsNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(BigBeacons.MOD_ID)
public final class BigBeacons {
    public static final String MOD_ID = "bigbeacons";

    private static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, MOD_ID);

    public static final DeferredHolder<MobEffect, FlightEffect> FLIGHT =
            MOB_EFFECTS.register("flight", FlightEffect::new);

    public BigBeacons(IEventBus modEventBus, ModContainer modContainer) {
        MOB_EFFECTS.register(modEventBus);
        modEventBus.addListener(BigBeaconsNetwork::registerPayloads);
    }
}