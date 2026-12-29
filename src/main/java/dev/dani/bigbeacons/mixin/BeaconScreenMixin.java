package dev.dani.bigbeacons.mixin;

import dev.dani.bigbeacons.BigBeacons;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.client.gui.screens.inventory.BeaconScreen.BeaconPowerButton;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconScreen.class)
public abstract class BeaconScreenMixin extends AbstractContainerScreen<BeaconMenu> {

    @Shadow private Holder<MobEffect> primary;

    @Shadow
    private <T extends AbstractWidget & BeaconScreen.BeaconButton> void addBeaconButton(T button) {}

    protected BeaconScreenMixin(BeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/resources/ResourceLocation;withDefaultNamespace(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;",
                    ordinal = 0
            )
    )
    private static ResourceLocation bigbeacons$useExpandedTexture(String ignored) {
        return ResourceLocation.fromNamespaceAndPath(BigBeacons.MOD_ID,
                "textures/gui/container/bigbeacon.png");
    }

    @ModifyConstant(method = "<init>", constant = @Constant(intValue = 219))
    private static int bigbeacons$resizeScreen(int original) {
        return 233;
    }

    @Redirect(
            method = "renderBg",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;II)V"
            )
    )
    private void bigbeacons$hidePaymentItem(GuiGraphics graphics, ItemStack stack, int x, int y) {
        // The original UI has no payment slot or payment-item icon.
    }

    @ModifyConstant(method = "init", constant = @Constant(intValue = 164))
    private static int bigbeacons$moveConfirmButton(int original) {
        return 61;
    }

    @ModifyConstant(method = "init", constant = @Constant(intValue = 190))
    private static int bigbeacons$moveCancelButton(int original) {
        return 87;
    }

    @ModifyArg(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconPowerButton;<init>(Lnet/minecraft/client/gui/screens/inventory/BeaconScreen;IILnet/minecraft/core/Holder;ZI)V",
                    ordinal = 0
            ),
            index = 1
    )
    private int bigbeacons$realignPrimaryPowerButtons(int originalX) {
        int offset = originalX - this.leftPos - 76;
        return (offset == -11 || offset == -23)
                ? this.leftPos + 22
                : this.leftPos + 46;
    }

    @ModifyConstant(method = "init", constant = @Constant(intValue = 2, ordinal = 0))
    private static int bigbeacons$showSevenPrimaryOptions(int original) {
        return 7;
    }

    @ModifyArg(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/inventory/BeaconScreen$BeaconPowerButton;<init>(Lnet/minecraft/client/gui/screens/inventory/BeaconScreen;IILnet/minecraft/core/Holder;ZI)V",
                    ordinal = 0
            ),
            index = 5
    )
    private int bigbeacons$adjustTierNumbers(int originalTier) {
        // Primary option groups after Strength skip tier 4, reserved for Secondary Power.
        return originalTier >= 3 ? originalTier + 1 : originalTier;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void bigbeacons$addTertiaryPowerButton(CallbackInfo ci) {
        BeaconScreen screen = (BeaconScreen) (Object) this;
        BeaconPowerButton tertiaryButton = screen.new BeaconPowerButton(
                this.leftPos + 157,
                this.topPos + 100,
                BeaconBlockEntity.BEACON_EFFECTS.get(0).get(0),
                false,
                9
        ) {
            @Override
            protected MutableComponent createEffectDescription(Holder<MobEffect> effect) {
                return Component.translatable(effect.value().getDescriptionId()).append(" III");
            }

            @Override
            public void updateStatus(int level) {
                if (BeaconScreenMixin.this.primary != null) {
                    this.visible = true;
                    this.setEffect(BeaconScreenMixin.this.primary);
                    super.updateStatus(level);
                } else {
                    this.visible = false;
                }
            }
        };
        tertiaryButton.active = false;
        this.addBeaconButton(tertiaryButton);
    }

    @Inject(method = "renderLabels", at = @At("TAIL"))
    private void bigbeacons$drawPowerNumbers(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        graphics.drawCenteredString(this.font,
                Component.translatable("block.minecraft.beacon.tertiary"), 169, 84, 0xE0E0E0);

        for (int i = 1; i < 9; i++) {
            int label = i <= 3 ? i : i + 1;
            graphics.drawCenteredString(this.font, Integer.toString(label),
                    16, 29 + (i - 1) * 25, 0xE0E0E0);
        }
        graphics.drawCenteredString(this.font, "4", 138, 54, 0xE0E0E0);
        graphics.drawCenteredString(this.font, "10", 149, 108, 0xE0E0E0);
    }

}