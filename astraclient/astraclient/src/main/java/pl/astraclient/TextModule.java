package pl.astraclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Function;

public class TextModule extends HudModule {
	private final Function<MinecraftClient, String> text;

	public TextModule(String id, String name, boolean enabled, int x, int y, Function<MinecraftClient, String> text) {
		super(id, name, enabled, x, y, 60, 13);
		this.text = text;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		String s;
		try {
			s = text.apply(mc);
		} catch (Exception e) {
			s = name;
		}
		w = mc.textRenderer.getWidth(s) + 6;
		h = 13;
		ctx.fill(x, y, x + w, y + h, 0x70000000);
		ctx.drawTextWithShadow(mc.textRenderer, s, x + 3, y + 3, 0xFFFFFFFF);
	}
}
