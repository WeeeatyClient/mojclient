package pl.astraclient;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("astraclient.json");
	}

	public static void save() {
		try {
			JsonObject root = new JsonObject();
			for (Toggle t : ModuleManager.all()) {
				JsonObject o = new JsonObject();
				o.addProperty("enabled", t.enabled);
				if (t instanceof HudModule m) {
					o.addProperty("x", m.x);
					o.addProperty("y", m.y);
				}
				root.add(t.id, o);
			}
			Files.writeString(path(), new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception e) {
			System.err.println("[AstraClient] Nie udalo sie zapisac ustawien: " + e);
		}
	}

	public static void load() {
		try {
			Path p = path();
			if (!Files.exists(p)) return;
			JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
			for (Toggle t : ModuleManager.all()) {
				JsonElement el = root.get(t.id);
				if (el == null || !el.isJsonObject()) continue;
				JsonObject o = el.getAsJsonObject();
				if (o.has("enabled")) t.enabled = o.get("enabled").getAsBoolean();
				if (t instanceof HudModule m) {
					if (o.has("x")) m.x = o.get("x").getAsInt();
					if (o.has("y")) m.y = o.get("y").getAsInt();
				}
			}
		} catch (Exception e) {
			System.err.println("[AstraClient] Nie udalo sie wczytac ustawien: " + e);
		}
	}
}
