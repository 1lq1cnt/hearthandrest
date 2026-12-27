package com.oleg.hearthandrest;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class RestedMobEffect extends MobEffect {
	public static final int CAMPFIRE_DURATION_TICKS = 12_000;
	public static final int CUSHION_DURATION_TICKS = 18_000;
	public static final int COCOA_BONUS_TICKS = 3_600;
	public static final int MAX_DURATION_TICKS = 18_000;

	private static final int COLOR = 0xE89B3C;

	public RestedMobEffect() {
		super(MobEffectCategory.BENEFICIAL, COLOR);
		addAttributeModifier(
				Attributes.BLOCK_BREAK_SPEED,
				Hearthandrest.id("effect.rested.mining"),
				0.1,
				AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
		);
		addAttributeModifier(
				Attributes.MOVEMENT_SPEED,
				Hearthandrest.id("effect.rested.speed"),
				0.05,
				AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
		);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity mob, int amplification) {
		int frozen = mob.getTicksFrozen();
		if (frozen > 0) {
			// -2/tick outpaces +1/tick powder snow and 26.4 FREEZING while progressively thawing.
			mob.setTicksFrozen(Math.max(0, frozen - 2));
		}
		return true;
	}

	public static boolean grantAtLeast(ServerPlayer player, int durationTicks) {
		MobEffectInstance current = player.getEffect(Hearthandrest.RESTED);
		if (current != null && (current.isInfiniteDuration() || current.getDuration() >= durationTicks)) {
			return false;
		}
		player.addEffect(new MobEffectInstance(Hearthandrest.RESTED, durationTicks, 0, false, true, true));
		player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
		return true;
	}

	public static void extend(LivingEntity entity, int bonusTicks) {
		MobEffectInstance current = entity.getEffect(Hearthandrest.RESTED);
		if (current == null || !current.isInfiniteDuration()) {
			int currentDuration = current != null ? current.getDuration() : 0;
			int newDuration = Math.max(currentDuration, Math.min(MAX_DURATION_TICKS, currentDuration + bonusTicks));
			if (newDuration > currentDuration) {
				entity.addEffect(new MobEffectInstance(Hearthandrest.RESTED, newDuration, 0, false, true, true));
			}
		}
		if (entity instanceof ServerPlayer player) {
			player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
		}
	}
}
