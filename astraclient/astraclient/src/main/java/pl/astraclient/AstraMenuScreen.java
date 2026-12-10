package pl.astraclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class AstraMenuScreen extends Screen {

	public AstraMenuScreen() {
		super(Text.literal("Astra Client"));
	}

	@Override
	protected void init() {
		List<Toggle> toggles = ModuleManager.all();

		int cols = this.width >= 420 ? 3 : 2;
		int bw = 130;
		int bh = 20;
		int gap = 4;
		int rows = (toggles.size() + cols - 1) / cols;

		int totalW = cols * bw + (cols - 1) * gap;
		int startX = this.width / 2 - totalW / 2;
		int startY = Math.max(28, this.height / 2 - (rows * (bh + gap) + 30) / 2);

		for (int i = 0; i < toggles.size(); i++) {
			Toggle t = toggles.get(i);
			int col = i % cols;
			int row = i / cols;
			int bx = startX + col * (bw + gap);
			int by = startY + row * (bh + gap);

			addDrawableChild(ButtonWidget.builder(label(t), button -> {
				t.enabled = !t.enabled;
				button.setMessage(label(t));
				Config.save();
			}).dimensions(bx, by, bw, bh).build());
		}

		int bottomY = Math.min(this.height - 26, startY + rows * (bh + gap) + 6);
		int half = (totalW - gap) / 2;

		addDrawableChild(ButtonWidget.builder(Text.literal("Edytuj HUD"),
				button -> this.client.setScreen(new HudEditorScreen()))
				.dimensions(startX, bottomY, half, bh).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), button -> close())
				.dimensions(startX + half + gap, bottomY, half, bh).build());
	}

	private static Text label(Toggle t) {
		return Text.literal(t.name + ": " + (t.enabled ? "WL." : "WYL."));
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, "ASTRA CLIENT", this.width / 2, 12, 0xFF8AB4FF);
	}
}
