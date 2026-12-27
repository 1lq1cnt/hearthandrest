package com.oleg.hearthandrest;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HotCocoaItem extends Item {
	public HotCocoaItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		ItemStack result = super.finishUsingItem(stack, level, entity);
		if (!level.isClientSide()) {
			entity.clearFreeze();
			RestedMobEffect.extend(entity, RestedMobEffect.COCOA_BONUS_TICKS);
		}
		return result;
	}
}
