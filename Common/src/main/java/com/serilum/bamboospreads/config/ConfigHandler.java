package com.serilum.bamboospreads.config;

import com.natamus.collective.config.DuskConfig;
import com.serilum.bamboospreads.util.Reference;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ConfigHandler extends DuskConfig {
	public static HashMap<String, List<String>> configMetaData = new HashMap<>();

	@Entry(min = 0, max = 1.0) public static double newShootOnGrowthChance = 0.15;
	@Entry(min = 0, max = 1.0) public static double runningShootChance = 0.35;
	@Entry(min = 2, max = 16) public static int maximumRunnerDistance = 5;
	@Entry(min = 0, max = 25) public static int maximumBambooNearby = 15;

	public static void initConfig() {
		configMetaData.put("newShootOnGrowthChance", Arrays.asList(
			"The chance bamboo spreads a new shoot each time it grows."
		));
		configMetaData.put("runningShootChance", Arrays.asList(
			"The chance a new shoot runs out along the ground, instead of appearing right next to the stalk."
		));
		configMetaData.put("maximumRunnerDistance", Arrays.asList(
			"The furthest a running shoot can travel from the stalk, in blocks."
		));
		configMetaData.put("maximumBambooNearby", Arrays.asList(
			"The most bamboo stalks a 5x5 area may hold before new shoots stop spreading into it. 0 disables the limit."
		));

		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}
