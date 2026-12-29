package dev.dani.bigbeacons.mixin;

import dev.dani.bigbeacons.PlayerModdedState;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BeaconMenu.class)
public abstract class BeaconMenuMixin {
    @Inject(
            method = "<init>(ILnet/minecraft/world/Container;Lnet/minecraft/world/inventory/ContainerData;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("TAIL")
    )
    private void bigbeacons$shiftPlayerInventorySlots(
            int containerId, Container container, ContainerData data,
            ContainerLevelAccess access, CallbackInfo ci) {
        for (Slot slot : ((AbstractContainerMenu) (Object) this).slots) {
            SlotPositionAccessor position = (SlotPositionAccessor) (Object) slot;

            if (!(slot.container instanceof Inventory inventory)) {
                // BeaconMenu has one non-player slot: the payment slot.
                // Move it far outside the viewport instead of relying on a
                // constructor integer constant, which differs across loaders.
                position.bigbeacons$setX(1_000_000);
                continue;
            }

            // Client inventories belong to LocalPlayer; server inventories must
            // wait for the optional Big Beacons capability acknowledgement.
            boolean hasModdedClient = !(inventory.player instanceof ServerPlayer serverPlayer)
                    || PlayerModdedState.hasMod(serverPlayer.getUUID());
            if (hasModdedClient) {
                position.bigbeacons$setX(slot.x + 26);
                position.bigbeacons$setY(slot.y + 7);
            }
        }
    }

    @Redirect(
            method = "quickMoveStack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/BeaconMenu$PaymentSlot;hasItem()Z"
            )
    )
    private boolean bigbeacons$preventShiftClickingIntoPaymentSlot(@Coerce Slot slot) {
        return true;
    }

    @Redirect(
            method = "updateEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/BeaconMenu$PaymentSlot;hasItem()Z"
            )
    )
    private boolean bigbeacons$allowSelectingWithoutPayment(@Coerce Slot slot) {
        return true;
    }

    @Inject(method = "hasPayment", at = @At("HEAD"), cancellable = true)
    private void bigbeacons$paymentIsAlwaysSatisfied(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}