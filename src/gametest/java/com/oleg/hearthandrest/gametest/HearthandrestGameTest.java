package com.oleg.hearthandrest.gametest;

import com.mojang.authlib.GameProfile;
import com.oleg.hearthandrest.Hearthandrest;
import com.oleg.hearthandrest.RestedMobEffect;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.Vec3;

public class HearthandrestGameTest {
	@GameTest(maxTicks = 340)
	public void litCampfireGrantsRestedClearsFreezeAndPreservesLonger(GameTestHelper helper) {
		buildStoneFloor(helper);
		helper.setBlock(new BlockPos(2, 2, 3), Blocks.CAMPFIRE);

		ServerPlayer resting = spawnSurvivalPlayer(helper, new Vec3(4.5, 2.0, 3.5));
		resting.getStats().setValue(resting, Stats.CUSTOM.get(Stats.TIME_SINCE_REST), 100_000);

		ServerPlayer alreadyLongRested = spawnSurvivalPlayer(helper, new Vec3(4.5, 2.0, 4.5));
		int fourteenMinTicks = 16_800;
		alreadyLongRested.addEffect(new MobEffectInstance(Hearthandrest.RESTED, fourteenMinTicks, 0));

		helper.runAfterDelay(220, () -> {
			MobEffectInstance rested = resting.getEffect(Hearthandrest.RESTED);
			helper.assertTrue(rested != null, "Resting near lit campfire must grant Rested");
			helper.assertTrue(
					rested.getDuration() >= RestedMobEffect.CAMPFIRE_DURATION_TICKS - 100
							&& rested.getDuration() <= RestedMobEffect.CAMPFIRE_DURATION_TICKS,
					"Campfire Rested duration must be ~10 min, got " + rested.getDuration()
			);
			int timeSinceRest = resting.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
			helper.assertTrue(timeSinceRest < 200, "TIME_SINCE_REST must be reset, got " + timeSinceRest);

			MobEffectInstance longRested = alreadyLongRested.getEffect(Hearthandrest.RESTED);
			helper.assertTrue(
					longRested != null && longRested.getDuration() > 16_000,
					"Standing by campfire must not shorten a longer Rested timer"
			);
			removePlayer(helper, alreadyLongRested);

			// Apply active 26.4 FREEZING (+1/tick, suppresses vanilla thaw) to verify Rested actively thaws.
			resting.setTicksFrozen(60);
			resting.addEffect(new MobEffectInstance(MobEffects.FREEZING, 70, 0));
		});

		helper.runAfterDelay(285, () -> {
			int frozenDuringEffect = resting.getTicksFrozen();
			helper.assertTrue(
					resting.hasEffect(MobEffects.FREEZING) && frozenDuringEffect <= 1,
					"Rested must actively counter FREEZING (expected <= 1, got " + frozenDuringEffect + ")"
			);
		});

		helper.runAfterDelay(300, () -> {
			int remainingFreeze = resting.getTicksFrozen();
			removePlayer(helper, resting);
			helper.assertTrue(remainingFreeze == 0, "Rested must clear ticksFrozen to 0, got " + remainingFreeze);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 260)
	public void unlitCampfireDoesNotGrantRested(GameTestHelper helper) {
		buildStoneFloor(helper);
		helper.setBlock(
				new BlockPos(3, 2, 3),
				Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false)
		);

		ServerPlayer player = spawnSurvivalPlayer(helper, new Vec3(4.5, 2.0, 3.5));

		helper.runAfterDelay(220, () -> {
			boolean hasRested = player.hasEffect(Hearthandrest.RESTED);
			removePlayer(helper, player);
			helper.assertTrue(!hasRested, "Unlit campfire must not grant Rested");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 260)
	public void waterBlocksCampfireRest(GameTestHelper helper) {
		buildStoneFloor(helper);
		helper.setBlock(new BlockPos(2, 2, 3), Blocks.CAMPFIRE);

		// Enclosed 1x1 water basin at (4, 2, 3) so water cannot extinguish the campfire.
		helper.setBlock(new BlockPos(3, 2, 3), Blocks.STONE);
		helper.setBlock(new BlockPos(5, 2, 3), Blocks.STONE);
		helper.setBlock(new BlockPos(4, 2, 2), Blocks.STONE);
		helper.setBlock(new BlockPos(4, 2, 4), Blocks.STONE);
		helper.setBlock(new BlockPos(4, 2, 3), Blocks.WATER);

		ServerPlayer player = spawnSurvivalPlayer(helper, new Vec3(4.5, 2.0, 3.5));

		helper.runAfterDelay(220, () -> {
			boolean inWater = player.isInWater();
			boolean hasRested = player.hasEffect(Hearthandrest.RESTED);
			removePlayer(helper, player);
			helper.assertTrue(inWater, "Player must be detected in water");
			helper.assertTrue(!hasRested, "Player standing in water must not gain Rested");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 180)
	public void cushionNearCampfireGrantsLongerRestedFaster(GameTestHelper helper) {
		buildStoneFloor(helper);
		helper.setBlock(new BlockPos(2, 2, 3), Blocks.CAMPFIRE);

		BlockPos seatPos = new BlockPos(4, 2, 3);
		helper.setBlock(seatPos.below(), Blocks.OAK_PLANKS);
		Cushion cushion = helper.spawn(EntityTypes.CUSHION, seatPos);

		ServerPlayer player = spawnSurvivalPlayer(helper, new Vec3(4.5, 2.0, 3.5));
		boolean mounted = player.startRiding(cushion, true, false);
		helper.assertTrue(mounted && player.getVehicle() instanceof Cushion, "Player must be seated on Cushion");

		BlockPos upgradeSeatPos = new BlockPos(4, 2, 5);
		helper.setBlock(upgradeSeatPos.below(), Blocks.OAK_PLANKS);
		Cushion upgradeCushion = helper.spawn(EntityTypes.CUSHION, upgradeSeatPos);

		ServerPlayer upgrading = spawnSurvivalPlayer(helper, new Vec3(4.5, 2.0, 5.5));
		upgrading.addEffect(new MobEffectInstance(Hearthandrest.RESTED, RestedMobEffect.CAMPFIRE_DURATION_TICKS, 0));
		boolean upgradeMounted = upgrading.startRiding(upgradeCushion, true, false);
		helper.assertTrue(
				upgradeMounted && upgrading.getVehicle() instanceof Cushion,
				"Upgrading player must be seated on Cushion"
		);

		// 120 ticks (6s) is >5s cushion rest and <10s standing rest.
		helper.runAfterDelay(120, () -> {
			MobEffectInstance rested = player.getEffect(Hearthandrest.RESTED);
			MobEffectInstance upgraded = upgrading.getEffect(Hearthandrest.RESTED);
			removePlayer(helper, player);
			removePlayer(helper, upgrading);
			cushion.discard();
			upgradeCushion.discard();
			helper.assertTrue(rested != null, "Sitting on Cushion near lit campfire must grant Rested in 5s");
			helper.assertTrue(
					rested.getDuration() >= RestedMobEffect.CUSHION_DURATION_TICKS - 100
							&& rested.getDuration() <= RestedMobEffect.CUSHION_DURATION_TICKS,
					"Cushion Rested duration must be ~15 min, got " + rested.getDuration()
			);
			helper.assertTrue(
					upgraded != null
							&& upgraded.getDuration() >= RestedMobEffect.CUSHION_DURATION_TICKS - 100
							&& upgraded.getDuration() <= RestedMobEffect.CUSHION_DURATION_TICKS,
					"Sitting on Cushion with 10 min Rested must upgrade to ~15 min in 5s, got "
							+ (upgraded == null ? -1 : upgraded.getDuration())
			);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 40)
	public void hotCocoaRecipeAndConsumption(GameTestHelper helper) {
		helper.assertTrue(
				BuiltInRegistries.ITEM.containsKey(Hearthandrest.id("hot_cocoa")),
				"hot_cocoa item must be registered"
		);
		boolean hasRecipe = helper.getLevel().recipeAccess()
				.byKey(ResourceKey.create(Registries.RECIPE, Hearthandrest.id("hot_cocoa")))
				.isPresent();
		helper.assertTrue(hasRecipe, "hot_cocoa recipe must be loaded in RecipeManager");
		helper.assertTrue(
				Items.MILK_BUCKET.getCraftingRemainder() != null
						&& Items.MILK_BUCKET.getCraftingRemainder().is(Items.BUCKET),
				"milk_bucket must keep vanilla empty bucket crafting remainder"
		);
		helper.assertTrue(
				Hearthandrest.HOT_COCOA.getCraftingRemainder() == null,
				"hot_cocoa must have no crafting remainder"
		);

		buildStoneFloor(helper);
		ServerPlayer player = spawnSurvivalPlayer(helper, new Vec3(3.5, 2.0, 3.5));
		player.setTicksFrozen(120);
		player.getStats().setValue(player, Stats.CUSTOM.get(Stats.TIME_SINCE_REST), 50_000);
		player.getFoodData().setFoodLevel(10);

		ItemStack afterSingle = new ItemStack(Hearthandrest.HOT_COCOA).finishUsingItem(helper.getLevel(), player);
		helper.assertTrue(
				afterSingle.is(Items.GLASS_BOTTLE) && afterSingle.getCount() == 1,
				"Drinking single Hot Cocoa must return 1 glass_bottle"
		);
		helper.assertTrue(player.getTicksFrozen() == 0, "Hot Cocoa must clear ticksFrozen to 0");
		helper.assertTrue(player.getFoodData().getFoodLevel() == 14, "Hot Cocoa must restore 4 hunger");
		helper.assertTrue(
				player.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)) == 0,
				"Hot Cocoa must reset TIME_SINCE_REST"
		);
		MobEffectInstance firstRested = player.getEffect(Hearthandrest.RESTED);
		helper.assertTrue(
				firstRested != null && firstRested.getDuration() == RestedMobEffect.COCOA_BONUS_TICKS,
				"First Hot Cocoa must grant 3 min Rested"
		);

		ItemStack afterStacked = new ItemStack(Hearthandrest.HOT_COCOA, 2).finishUsingItem(helper.getLevel(), player);
		helper.assertTrue(
				afterStacked.is(Hearthandrest.HOT_COCOA) && afterStacked.getCount() == 1,
				"Drinking from stacked Hot Cocoa must consume 1"
		);
		helper.assertTrue(
				player.getInventory().countItem(Items.GLASS_BOTTLE) >= 1,
				"Drinking from stacked Hot Cocoa must put glass_bottle into inventory"
		);
		MobEffectInstance extendedRested = player.getEffect(Hearthandrest.RESTED);
		helper.assertTrue(
				extendedRested != null && extendedRested.getDuration() == RestedMobEffect.COCOA_BONUS_TICKS * 2,
				"Second Hot Cocoa must extend Rested to 6 min"
		);

		// Cap check: 14 min + 3 min must cap at 15 min (18000 ticks).
		player.addEffect(new MobEffectInstance(Hearthandrest.RESTED, 16_800, 0));
		new ItemStack(Hearthandrest.HOT_COCOA).finishUsingItem(helper.getLevel(), player);
		MobEffectInstance cappedRested = player.getEffect(Hearthandrest.RESTED);
		removePlayer(helper, player);
		helper.assertTrue(
				cappedRested != null && cappedRested.getDuration() == RestedMobEffect.MAX_DURATION_TICKS,
				"Hot Cocoa Rested extension must cap at 15 min, got "
						+ (cappedRested == null ? -1 : cappedRested.getDuration())
		);
		helper.succeed();
	}

	private static void buildStoneFloor(GameTestHelper helper) {
		for (int x = 1; x <= 6; x++) {
			for (int z = 1; z <= 6; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
	}

	private static ServerPlayer spawnSurvivalPlayer(GameTestHelper helper, Vec3 relativePos) {
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(
				new GameProfile(UUID.randomUUID(), "hr-test-player"),
				false
		);
		ServerPlayer player = new ServerPlayer(
				helper.getLevel().getServer(),
				helper.getLevel(),
				cookie.gameProfile(),
				cookie.clientInformation()
		);
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
		player.setGameMode(GameType.SURVIVAL);
		Vec3 abs = helper.absoluteVec(relativePos);
		player.setPos(abs.x, abs.y, abs.z);
		player.setDeltaMovement(Vec3.ZERO);
		// Mock EmbeddedChannel connections are not ticked by ServerConnectionListener, so drive ServerPlayer.doTick().
		helper.onEachTick(() -> {
			if (!player.isRemoved()) {
				player.doTick();
			}
		});
		return player;
	}

	private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
		helper.getLevel().getServer().getPlayerList().remove(player);
	}
}
