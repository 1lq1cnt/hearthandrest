package com.oleg.hearthandrest.gametest;

import com.oleg.hearthandrest.Hearthandrest;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;

public class HearthandrestGameTest {
	@GameTest
	public void exampleItemAndRecipeRegistered(GameTestHelper helper) {
		helper.assertTrue(
				BuiltInRegistries.ITEM.containsKey(Hearthandrest.id("example_item")),
				"example_item must be registered"
		);
		boolean hasRecipe = helper.getLevel().recipeAccess()
				.byKey(ResourceKey.create(Registries.RECIPE, Hearthandrest.id("example_item")))
				.isPresent();
		helper.assertTrue(hasRecipe, "example_item recipe must be loaded");
		helper.succeed();
	}
}
