package com.oleg.hearthandrest;

import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Hearthandrest implements ModInitializer {
	public static final String MOD_ID = "hearthandrest";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Holder<MobEffect> RESTED = registerEffect("rested", new RestedMobEffect());

	public static final Item HOT_COCOA = registerItem(
			"hot_cocoa",
			HotCocoaItem::new,
			new Item.Properties()
					.stacksTo(16)
					.food(
							new FoodProperties.Builder()
									.nutrition(4)
									.saturationModifier(0.8F)
									.alwaysEdible()
									.build(),
							Consumables.defaultDrink().build()
					)
					.usingConvertsTo(Items.GLASS_BOTTLE)
	);

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
				.register(output -> output.accept(HOT_COCOA));
		CampfireRestHandler.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static Holder<MobEffect> registerEffect(String path, MobEffect effect) {
		ResourceKey<MobEffect> key = ResourceKey.create(Registries.MOB_EFFECT, id(path));
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, key, effect);
	}

	private static Item registerItem(String path, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(path));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}
}
