package com.mervyn.harpseal.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.mervyn.harpseal.HarpSeal;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

// config/harpseal.json, created with defaults on first launch; missing keys keep their defaults
public class HarpSealConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static HarpSealConfig instance = new HarpSealConfig();

	public int spawnWeight = 8;
	public int spawnMinGroup = 3;
	public int spawnMaxGroup = 6;
	public double maxHealth = 20.0;
	public double movementSpeed = 0.2;
	public boolean dancing = true;
	public boolean slapping = true;
	public boolean huntFish = true;
	public boolean polarBearsHuntSeals = true;
	// feedings before a seal can be tamed, then a 1 in tameChance chance per fish
	public int tameFeedings = 3;
	public int tameChance = 3;

	public static HarpSealConfig get() {
		return instance;
	}

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(HarpSeal.MOD_ID + ".json");
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				HarpSealConfig loaded = GSON.fromJson(reader, HarpSealConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (IOException | JsonParseException e) {
				HarpSeal.LOGGER.warn("Could not read {}, using defaults", path, e);
			}
		}
		instance.sanitize();
		// write back so new options show up in existing files
		try (Writer writer = Files.newBufferedWriter(path)) {
			GSON.toJson(instance, writer);
		} catch (IOException e) {
			HarpSeal.LOGGER.warn("Could not write {}", path, e);
		}
	}

	private void sanitize() {
		this.spawnWeight = Math.max(0, this.spawnWeight);
		this.spawnMinGroup = Math.max(1, this.spawnMinGroup);
		this.spawnMaxGroup = Math.max(this.spawnMinGroup, this.spawnMaxGroup);
		this.maxHealth = Math.max(1.0, this.maxHealth);
		this.movementSpeed = Math.max(0.01, this.movementSpeed);
		this.tameFeedings = Math.max(1, this.tameFeedings);
		this.tameChance = Math.max(1, this.tameChance);
	}
}
