package pl.astraclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class HudEditorScreen extends Screen {
	private HudModule dragging = null;
	private int offX;
	private int offY;

	public HudEditorScreen() {
		super(Text.literal("Edytor HUD"));
	}

	@Override
	protected void init() {
		ModuleManager.editing = true;

		int bw = 100;
		int y = this.height - 26;

		addDrawableChild(ButtonWidget.builder(Text.literal("Reset pozycji"), button -> {
			for (HudModule m : ModuleManager.HUD) {
				m.x = m.defX;
				m.y = m.defY;
			}
		}).dimensions(this.width / 2 - bw - 2, y, bw, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), button -> close())
				.dimensions(this.width / 2 + 2, y, bw, 20).build());
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		// brak rozmycia - chcemy widziec HUD wyraznie
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, this.width, this.height, 0x80000000);

		for (HudModule m : ModuleManager.HUD) {
			if (!m.enabled) continue;
			m.render(context, this.client);
			int color = (m == dragging) ? 0xFF8AB4FF : 0xFFFFFFFF;
			context.drawBorder(m.x - 1, m.y - 1, m.w + 2, m.h + 2, color);
		}

		context.drawCenteredTextWithShadow(this.textRenderer,
				"Przeciagnij elementy myszka", this.width / 2, 8, 0xFF8AB4FF);

		super.render(context, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (super.mouseClicked(mouseX, mouseY, button)) return true;
		if (button != 0) return false;

		List<HudModule> list = ModuleManager.HUD;
		for (int i = list.size() - 1; i >= 0; i--) {
			HudModule m = list.get(i);
			if (!m.enabled) continue;
			if (mouseX >= m.x && mouseX <= m.x + m.w && mouseY >= m.y && mouseY <= m.y + m.h) {
				dragging = m;
				offX = (int) mouseX - m.x;
				offY = (int) mouseY - m.y;
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if (dragging != null && button == 0) {
			int nx = (int) mouseX - offX;
			int ny = (int) mouseY - offY;
			dragging.x = Math.max(0, Math.min(nx, this.width - dragging.w));
			dragging.y = Math.max(0, Math.min(ny, this.height - dragging.h));
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		dragging = null;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public void removed() {
		ModuleManager.editing = false;
		Config.save();
		super.removed();
	}
}
