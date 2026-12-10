package pl.astraclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudModule extends Toggle {
	public int x;
	public int y;
	public int w;
	public int h;
	public final int defX;
	public final int defY;

	public HudModule(String id, String name, boolean enabled, int x, int y, int w, int h) {
		super(id, name, enabled);
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
		this.defX = x;
		this.defY = y;
	}

	public abstract void render(DrawContext ctx, MinecraftClient mc);
}
