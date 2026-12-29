package dev.dani.bigbeacons.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ApplyBonusCount.class)
public abstract class FortuneMixin {
    @Shadow @Final
    private Holder<Enchantment> enchantment;

    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void bigbeacons$addLuckToFortune(
            ItemStack stack,
            LootContext context,
            CallbackInfoReturnable<ItemStack> cir) {
        if (!this.enchantment.is(Enchantments.FORTUNE)) {
            return;
        }

        if (!(context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof LivingEntity entity)
                || !entity.hasEffect(MobEffects.LUCK)) {
            return;
        }

        int fortuneLevel = EnchantmentHelper.getItemEnchantmentLevel(
                this.enchantment, entity.getMainHandItem());
        fortuneLevel += entity.getEffect(MobEffects.LUCK).getAmplifier() + 1;

        int bonus = context.getRandom().nextInt(fortuneLevel + 2) - 1;
        if (bonus < 0) {
            bonus = 0;
        }

        stack.setCount(stack.getCount() * (bonus + 1));
        cir.setReturnValue(stack);
    }
}