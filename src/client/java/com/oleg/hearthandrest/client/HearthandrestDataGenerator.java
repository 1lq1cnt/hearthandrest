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
				items.generateFlatItem(Hearthandrest.HOT_COCOA, ModelTemplates.FLAT_ITEM);
			}
		});

		pack.addProvider((output, registries) -> new FabricLanguageProvider(output, "en_us", registries) {
			@Override
			public void generateTranslations(HolderLookup.Provider lookup, TranslationBuilder builder) {
				builder.add(Hearthandrest.HOT_COCOA, "Hot Cocoa");
				builder.add(Hearthandrest.RESTED.value(), "Rested");
				builder.add("message.hearthandrest.warming", "Warming up... (%s/%ss)");
				builder.add("message.hearthandrest.rested", "You feel warm and rested");
			}
		});

		pack.addProvider((output, registries) -> new FabricLanguageProvider(output, "ru_ru", registries) {
			@Override
			public void generateTranslations(HolderLookup.Provider lookup, TranslationBuilder builder) {
				builder.add(Hearthandrest.HOT_COCOA, "Горячее какао");
				builder.add(Hearthandrest.RESTED.value(), "Отдохнувший");
				builder.add("message.hearthandrest.warming", "Вы согреваетесь... (%s/%s с)");
				builder.add("message.hearthandrest.rested", "Вы согрелись и отдохнули");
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
						this.shapeless(RecipeCategory.FOOD, Hearthandrest.HOT_COCOA, 2)
								.requires(Items.MILK_BUCKET)
								.requires(Items.COCOA_BEANS)
								.requires(Items.SUGAR)
								.requires(Items.GLASS_BOTTLE, 2)
								.unlockedBy(getHasName(Items.COCOA_BEANS), this.has(Items.COCOA_BEANS))
								.save(this.output);
					}
				};
			}
		});
	}
}
