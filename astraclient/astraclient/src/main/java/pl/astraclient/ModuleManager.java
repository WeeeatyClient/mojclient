package pl.astraclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
	public static boolean editing = false;

	public static final List<HudModule> HUD = new ArrayList<>();

	public static final Toggle ZOOM = new Toggle("zoom", "Zoom (klawisz C)", true);
	public static final Toggle FULLBRIGHT = new Toggle("fullbright", "Fullbright", false);
	public static final Toggle SPRINT = new Toggle("sprint", "Toggle Sprint", false);

	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

	static {
		HUD.add(new TextModule("fps", "FPS", true, 4, 4, mc -> "FPS: " + mc.getCurrentFps()));
		HUD.add(new TextModule("cps", "CPS", true, 4, 19,
				mc -> "CPS: " + Tracker.leftCps() + " | " + Tracker.rightCps()));
		HUD.add(new TextModule("coords", "Koordynaty", true, 4, 34, mc -> {
			if (mc.player == null) return "XYZ: -";
			return String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
		}));
		HUD.add(new TextModule("ping", "Ping", true, 4, 49, mc -> {
			var handler = mc.getNetworkHandler();
			if (handler == null || mc.player == null) return "Ping: -";
			var entry = handler.getPlayerListEntry(mc.player.getUuid());
			return "Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms";
		}));
		HUD.add(new TextModule("speed", "Predkosc", false, 4, 64,
				mc -> String.format("Speed: %.2f b/s", Tracker.speed)));
		HUD.add(new TextModule("direction", "Kierunek", false, 4, 79, mc -> {
			if (mc.player == null) return "Dir: -";
			float yaw = MathHelper.wrapDegrees(mc.player.getYaw());
			return "Dir: " + mc.player.getHorizontalFacing().name() + String.format(" (%.0f)", yaw);
		}));
		HUD.add(new TextModule("clock", "Zegar", false, 4, 94,
				mc -> LocalTime.now().format(CLOCK)));
		HUD.add(new TextModule("day", "Dzien swiata", false, 4, 109, mc -> {
			if (mc.world == null) return "Dzien: -";
			return "Dzien: " + (mc.world.getTimeOfDay() / 24000L);
		}));
		HUD.add(new TextModule("memory", "Pamiec RAM", false, 4, 124, mc -> {
			Runtime r = Runtime.getRuntime();
			long used = (r.totalMemory() - r.freeMemory()) / 1048576L;
			long max = r.maxMemory() / 1048576L;
			return "RAM: " + used + "/" + max + " MB";
		}));
		HUD.add(new TextModule("server", "Adres serwera", false, 4, 139, mc -> {
			var info = mc.getCurrentServerEntry();
			return info == null ? "Singleplayer" : info.address;
		}));
		HUD.add(new KeystrokesModule(4, 160));
		HUD.add(new ArmorModule(150, 4));
		HUD.add(new PotionModule(150, 110));
	}

	public static List<Toggle> all() {
		List<Toggle> list = new ArrayList<>(HUD);
		list.add(ZOOM);
		list.add(FULLBRIGHT);
		list.add(SPRINT);
		return list;
	}

	public static void renderHud(DrawContext ctx, MinecraftClient mc) {
		int sw = mc.getWindow().getScaledWidth();
		int sh = mc.getWindow().getScaledHeight();
		for (HudModule m : HUD) {
			if (!m.enabled) continue;
			m.x = Math.max(0, Math.min(m.x, Math.max(0, sw - m.w)));
			m.y = Math.max(0, Math.min(m.y, Math.max(0, sh - m.h)));
			m.render(ctx, mc);
		}
	}
}
