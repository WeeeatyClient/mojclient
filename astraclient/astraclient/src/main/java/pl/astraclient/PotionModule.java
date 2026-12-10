package pl.astraclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class PotionModule extends HudModule {
	private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

	public PotionModule(int x, int y) {
		super("potions", "Potion Status", true, x, y, 80, 13);
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		if (mc.player == null) return;

		int cy = y;
		int maxW = 0;

		for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
			if (ModuleManager.FULLBRIGHT.enabled && effect.getEffectType().equals(StatusEffects.NIGHT_VISION)) {
				continue;
			}

			String name = effect.getEffectType().value().getName().getString();
			int amp = effect.getAmplifier();
			String level = amp < ROMAN.length ? ROMAN[amp] : String.valueOf(amp + 1);

			String time;
			if (effect.isInfinite()) {
				time = "**:**";
			} else {
				int secs = effect.getDuration() / 20;
				time = String.format("%d:%02d", secs / 60, secs % 60);
			}

			String line = name + " " + level + "  " + time;
			int lw = mc.textRenderer.getWidth(line) + 6;
			ctx.fill(x, cy, x + lw, cy + 13, 0x70000000);
			ctx.drawTextWithShadow(mc.textRenderer, line, x + 3, cy + 3, 0xFFFFFFFF);
			maxW = Math.max(maxW, lw);
			cy += 14;
		}

		if (cy == y) {
			if (ModuleManager.editing) {
				ctx.fill(x, y, x + 60, y + 13, 0x70000000);
				ctx.drawTextWithShadow(mc.textRenderer, "Efekty", x + 3, y + 3, 0xFFFFFFFF);
			}
			w = 60;
			h = 13;
		} else {
			w = maxW;
			h = cy - y;
		}
	}
}
