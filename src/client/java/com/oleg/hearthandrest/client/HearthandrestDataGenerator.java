package com.oleg.hearthandrest.client;

import com.oleg.hearthandrest.Hearthandrest;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

public class HearthandrestDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();

		pack.addProvider((output, registries) -> new FabricModelProvider(output) {
			@Override
			public void generateBlockStateModels(BlockModelGenerators blocks) {
			}

			@Override
			public void generateItemModels(ItemModelGenerators items) {
				items.generateFlatItem(Hearthandrest.EXAMPLE_ITEM, ModelTemplates.FLAT_ITEM);
			}
		});

		pack.addProvider((output, registries) -> new FabricLanguageProvider(output, "en_us", registries) {
			@Override
			public void generateTranslations(HolderLookup.Provider lookup, TranslationBuilder builder) {
				builder.add(Hearthandrest.EXAMPLE_ITEM, "Example Item");
			}
		});

		pack.addProvider((output, registries) -> new FabricRecipeProvider(output, registries) {
			@Override
			protected RecipeProvider createRecipeProvider(
					HolderLookup.Provider lookup,
					BootstrapContext<Recipe<?>> recipes,
					BootstrapContext<Advancement> advancements
			) {
				return new RecipeProvider(recipes, advancements) {
					@Override
					public void buildRecipes() {
						this.shapeless(RecipeCategory.MISC, Hearthandrest.EXAMPLE_ITEM)
								.requires(Items.STICK)
								.requires(Items.COBBLESTONE)
								.unlockedBy(getHasName(Items.STICK), this.has(Items.STICK))
								.save(this.output);
					}
				};
			}
		});
	}
}
