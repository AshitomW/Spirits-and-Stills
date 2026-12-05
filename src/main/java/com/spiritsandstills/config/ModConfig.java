package com.spiritsandstills.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.spiritsandstills.SpiritsAndStillsMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance()
			.getConfigDir()
			.resolve(SpiritsAndStillsMod.MOD_ID + ".json");

	private static ModConfig instance = new ModConfig();

	public boolean reducedMotion = false;
	public boolean enableChatSlurring = true;
	public boolean alwaysShowHud = false;
	public boolean permanentHeartLoss = true;
	public double minMaxHealth = 6.0;
	public float bacDecayPerSecond = 0.25f;
	public float strainDecayPerSecondWhenSober = 0.0f;
	public boolean retainStrainOnDeath = true;

	public static ModConfig get() {
		return instance;
	}

	public static void load() {
		if (Files.exists(CONFIG_PATH)) {
			try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
				ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
				if (loaded != null) {
					loaded.sanitize();
					instance = loaded;
					return;
				}
			} catch (Exception e) {
				SpiritsAndStillsMod.LOGGER.warn("Failed to read config {}, using defaults", CONFIG_PATH, e);
			}
		}
		instance.sanitize();
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			SpiritsAndStillsMod.LOGGER.warn("Failed to write config {}", CONFIG_PATH, e);
		}
	}

	private void sanitize() {
		if (minMaxHealth < 2.0) minMaxHealth = 2.0;
		if (minMaxHealth > 20.0) minMaxHealth = 20.0;
		if (bacDecayPerSecond < 0.01f) bacDecayPerSecond = 0.01f;
		if (strainDecayPerSecondWhenSober < 0.0f) strainDecayPerSecondWhenSober = 0.0f;
	}
}
