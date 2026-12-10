package pl.astraclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorModule extends HudModule {
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD,
			EquipmentSlot.CHEST,
			EquipmentSlot.LEGS,
			EquipmentSlot.FEET,
			EquipmentSlot.MAINHAND
	};

	public ArmorModule(int x, int y) {
		super("armor", "Armor Status", true, x, y, 60, 18);
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		if (mc.player == null) return;

		int cy = y;
		int maxW = 24;

		for (EquipmentSlot slot : SLOTS) {
			ItemStack stack = mc.player.getEquippedStack(slot);
			if (stack.isEmpty()) continue;

			String t = "";
			if (stack.isDamageable()) {
				t = String.valueOf(stack.getMaxDamage() - stack.getDamage());
			} else if (stack.getCount() > 1) {
				t = "x" + stack.getCount();
			}

			ctx.drawItem(stack, x, cy);
			ctx.drawStackOverlay(mc.textRenderer, stack, x, cy);
			if (!t.isEmpty()) {
				ctx.drawTextWithShadow(mc.textRenderer, t, x + 20, cy + 5, 0xFFFFFFFF);
			}
			maxW = Math.max(maxW, 20 + mc.textRenderer.getWidth(t) + 4);
			cy += 18;
		}

		if (cy == y) {
			// nic nie zalozone
			if (ModuleManager.editing) {
				ctx.fill(x, y, x + 60, y + 13, 0x70000000);
				ctx.drawTextWithShadow(mc.textRenderer, "Pancerz", x + 3, y + 3, 0xFFFFFFFF);
			}
			w = 60;
			h = 13;
		} else {
			w = maxW;
			h = cy - y;
		}
	}
}
