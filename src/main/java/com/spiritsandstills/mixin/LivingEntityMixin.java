package com.spiritsandstills.mixin;

import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.registry.ModEffects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Shadow
	protected ItemStack useItem;

	@ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true)
	private float spiritsAndStills$modifyDamage(float amount, ServerLevel level, DamageSource source) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (source.is(DamageTypeTags.IS_FIRE) && self.hasEffect(ModEffects.ETHANOL_SOAKED)) {
			amount *= 2.0f;
		}
		if (self instanceof ServerPlayer player) {
			return IntoxicationManager.modifyIncomingDamage(player, source, amount);
		}
		return amount;
	}

	@Inject(method = "completeUsingItem", at = @At("HEAD"))
	private void spiritsAndStills$onWaterDrink(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof ServerPlayer player && useItem != null && useItem.is(Items.POTION)) {
			PotionContents contents = useItem.get(DataComponents.POTION_CONTENTS);
			if (contents != null && contents.is(Potions.WATER)) {
				IntoxicationManager.onWaterBottleConsumed(player);
			}
		}
	}
}
