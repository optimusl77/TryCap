package dev.trycap;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Tiny properties config: config/trycap.properties */
public final class Config {
	/** item entities allowed per chunk (trysmp: 108, all item types together) */
	public static int limit = 108;
	/** percent of the limit where the warning starts */
	public static int warnPercent = 85;
	public static boolean hud = true;
	/** 0 off, 1 only chunks near/over the limit, 2 every chunk that holds items */
	public static int outline = 1;
	public static boolean sound = true;
	public static boolean chat = true;
	public static int hudX = 4, hudY = 16;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("trycap.properties");

	private Config() {}

	public static int warnAt() {
		return Math.max(1, (int) Math.ceil(limit * warnPercent / 100.0));
	}

	public static void load() {
		if (!Files.exists(FILE)) return;
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(FILE)) {
			p.load(r);
		} catch (Exception e) {
			TryCap.LOG.warn("Could not read config", e);
			return;
		}
		limit = Math.max(1, num(p, "limit", 108));
		warnPercent = Math.max(1, Math.min(100, num(p, "warnPercent", 85)));
		hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
		outline = Math.max(0, Math.min(2, num(p, "outline", 1)));
		sound = Boolean.parseBoolean(p.getProperty("sound", "true"));
		chat = Boolean.parseBoolean(p.getProperty("chat", "true"));
		hudX = num(p, "hudX", 4);
		hudY = num(p, "hudY", 16);
	}

	private static int num(Properties p, String k, int def) {
		try { return Integer.parseInt(p.getProperty(k, String.valueOf(def)).trim()); } catch (Exception e) { return def; }
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("limit", String.valueOf(limit));
		p.setProperty("warnPercent", String.valueOf(warnPercent));
		p.setProperty("hud", String.valueOf(hud));
		p.setProperty("outline", String.valueOf(outline));
		p.setProperty("sound", String.valueOf(sound));
		p.setProperty("chat", String.valueOf(chat));
		p.setProperty("hudX", String.valueOf(hudX));
		p.setProperty("hudY", String.valueOf(hudY));
		try (Writer w = Files.newBufferedWriter(FILE)) {
			p.store(w, "TryCap");
		} catch (Exception e) {
			TryCap.LOG.warn("Could not save config", e);
		}
	}
}
