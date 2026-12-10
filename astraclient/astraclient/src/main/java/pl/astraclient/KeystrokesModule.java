package pl.astraclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;

public class KeystrokesModule extends HudModule {

	public KeystrokesModule(int x, int y) {
		super("keystrokes", "Keystrokes", true, x, y, 64, 80);
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		TextRenderer tr = mc.textRenderer;
		GameOptions o = mc.options;

		key(ctx, tr, x + 22, y, 20, 20, "W", o.forwardKey.isPressed());
		key(ctx, tr, x, y + 22, 20, 20, "A", o.leftKey.isPressed());
		key(ctx, tr, x + 22, y + 22, 20, 20, "S", o.backKey.isPressed());
		key(ctx, tr, x + 44, y + 22, 20, 20, "D", o.rightKey.isPressed());
		key(ctx, tr, x, y + 44, 31, 20, "LMB", Tracker.leftDown);
		key(ctx, tr, x + 33, y + 44, 31, 20, "RMB", Tracker.rightDown);
		key(ctx, tr, x, y + 66, 64, 14, "SPACE", o.jumpKey.isPressed());
	}

	private void key(DrawContext ctx, TextRenderer tr, int bx, int by, int bw, int bh, String label, boolean pressed) {
		int bg = pressed ? 0xB0FFFFFF : 0x70000000;
		int fg = pressed ? 0xFF000000 : 0xFFFFFFFF;
		ctx.fill(bx, by, bx + bw, by + bh, bg);
		int tx = bx + (bw - tr.getWidth(label)) / 2;
		int ty = by + (bh - 8) / 2;
		ctx.drawText(tr, label, tx, ty, fg, false);
	}
}
