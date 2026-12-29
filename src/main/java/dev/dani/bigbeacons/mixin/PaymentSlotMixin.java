package dev.dani.bigbeacons.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Big Beacons has no visible or usable payment slot.
 *
 * The slot is kept in BeaconMenu because the vanilla menu expects it to exist,
 * but it is moved off-screen and refuses inserted items. This also prevents
 * shift-click transfers from placing an item into the hidden payment slot.
 */
@Mixin(targets = "net.minecraft.world.inventory.BeaconMenu$PaymentSlot")
public abstract class PaymentSlotMixin {
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void bigbeacons$rejectPaymentItems(
            ItemStack stack,
            CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
