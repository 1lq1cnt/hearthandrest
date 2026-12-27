package com.oleg.hearthandrest;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.level.block.CampfireBlock;

public final class CampfireRestHandler {
	private static final int CHECK_INTERVAL_TICKS = 20;
	private static final int CAMPFIRE_RADIUS = 5;
	private static final int CAMPFIRE_RADIUS_SQ = CAMPFIRE_RADIUS * CAMPFIRE_RADIUS;
	private static final int STANDING_REST_SECONDS = 10;
	private static final int CUSHION_REST_SECONDS = 5;
	private static final int RECENT_HURT_TICKS = 60;
	private static final int RECENT_COMBAT_TICKS = 100;
	// Avoid re-triggering warming feedback immediately after a buff is granted.
	private static final int REFRESH_MARGIN_TICKS = 600;

	private static final Map<UUID, Integer> PROGRESS_SECONDS = new HashMap<>();
	private static final BlockPos.MutableBlockPos SCAN_POS = new BlockPos.MutableBlockPos();

	private CampfireRestHandler() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(CampfireRestHandler::onServerTick);
		ServerPlayConnectionEvents.DISCONNECT.register(
				(handler, server) -> PROGRESS_SECONDS.remove(handler.getPlayer().getUUID())
		);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> PROGRESS_SECONDS.clear());
	}

	private static void onServerTick(MinecraftServer server) {
		if (server.getTickCount() % CHECK_INTERVAL_TICKS != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			tickPlayer(player);
		}
	}

	private static void tickPlayer(ServerPlayer player) {
		UUID uuid = player.getUUID();
		if (!player.isAlive() || player.isSpectator() || !isCalm(player)) {
			PROGRESS_SECONDS.remove(uuid);
			return;
		}

		boolean onCushion = player.getVehicle() instanceof Cushion;
		int targetDuration = onCushion
				? RestedMobEffect.CUSHION_DURATION_TICKS
				: RestedMobEffect.CAMPFIRE_DURATION_TICKS;

		MobEffectInstance existing = player.getEffect(Hearthandrest.RESTED);
		if (existing != null
				&& (existing.isInfiniteDuration() || existing.getDuration() >= targetDuration - REFRESH_MARGIN_TICKS)) {
			PROGRESS_SECONDS.remove(uuid);
			return;
		}

		ServerLevel level = player.level();
		if (!isNearLitCampfire(level, player.blockPosition())) {
			PROGRESS_SECONDS.remove(uuid);
			return;
		}

		int requiredSeconds = onCushion ? CUSHION_REST_SECONDS : STANDING_REST_SECONDS;
		int seconds = PROGRESS_SECONDS.getOrDefault(uuid, 0) + 1;
		if (seconds < requiredSeconds) {
			PROGRESS_SECONDS.put(uuid, seconds);
			player.sendOverlayMessage(Component.translatable("message.hearthandrest.warming", seconds, requiredSeconds));
			return;
		}

		PROGRESS_SECONDS.remove(uuid);
		if (RestedMobEffect.grantAtLeast(player, targetDuration)) {
			player.sendOverlayMessage(Component.translatable("message.hearthandrest.rested"));
			level.playSound(
					null,
					player.getX(),
					player.getY(),
					player.getZ(),
					SoundEvents.AMETHYST_BLOCK_CHIME,
					SoundSource.PLAYERS,
					0.5F,
					1.15F
			);
			level.sendParticles(
					ParticleTypes.SMALL_FLAME,
					player.getX(),
					player.getY() + 1.0,
					player.getZ(),
					6,
					0.35,
					0.4,
					0.35,
					0.02
			);
			level.sendParticles(
					ParticleTypes.HEART,
					player.getX(),
					player.getY() + 1.4,
					player.getZ(),
					2,
					0.25,
					0.2,
					0.25,
					0.01
			);
		}
	}

	private static boolean isCalm(ServerPlayer player) {
		if (player.isInWater() || player.isInLava() || player.isOnFire() || player.isSprinting()) {
			return false;
		}
		if (player.hurtTime > 0 || player.getLastDamageSource(RECENT_HURT_TICKS) != null) {
			return false;
		}
		int tick = player.tickCount;
		int lastHurtByMob = player.getLastHurtByMobTimestamp();
		if (lastHurtByMob > 0 && tick - lastHurtByMob < RECENT_COMBAT_TICKS) {
			return false;
		}
		int lastHurtMob = player.getLastHurtMobTimestamp();
		return lastHurtMob <= 0 || tick - lastHurtMob >= RECENT_COMBAT_TICKS;
	}

	private static boolean isNearLitCampfire(ServerLevel level, BlockPos origin) {
		int ox = origin.getX();
		int oy = origin.getY();
		int oz = origin.getZ();
		for (int dy = -CAMPFIRE_RADIUS; dy <= CAMPFIRE_RADIUS; dy++) {
			int dy2 = dy * dy;
			for (int dx = -CAMPFIRE_RADIUS; dx <= CAMPFIRE_RADIUS; dx++) {
				int dxy2 = dx * dx + dy2;
				if (dxy2 > CAMPFIRE_RADIUS_SQ) {
					continue;
				}
				for (int dz = -CAMPFIRE_RADIUS; dz <= CAMPFIRE_RADIUS; dz++) {
					if (dxy2 + dz * dz > CAMPFIRE_RADIUS_SQ) {
						continue;
					}
					SCAN_POS.set(ox + dx, oy + dy, oz + dz);
					if (CampfireBlock.isLitCampfire(level.getBlockState(SCAN_POS))) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
