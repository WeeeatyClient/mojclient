package pl.astraclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;

public class AstraClient implements ClientModInitializer {
	private static KeyBinding menuKey;
	private static KeyBinding zoomKey;

	private static boolean zooming = false;
	private static int savedFov = 70;
	private static boolean fullbrightApplied = false;

	@Override
	public void onInitializeClient() {
		Config.load();

		menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.astraclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.astraclient"));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.astraclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.astraclient"));

		ClientTickEvents.END_CLIENT_TICK.register(AstraClient::tick);

		HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
			MinecraftClient mc = MinecraftClient.getInstance();
			if (mc.player == null || mc.options.hudHidden) return;
			if (mc.currentScreen instanceof HudEditorScreen) return;
			ModuleManager.renderHud(ctx, mc);
		});

		ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
			if (zooming) {
				mc.options.getFov().setValue(savedFov);
				zooming = false;
			}
			Config.save();
		});
	}

	private static void tick(MinecraftClient mc) {
		Tracker.tick(mc);

		while (menuKey.wasPressed()) {
			if (mc.currentScreen == null) {
				mc.setScreen(new AstraMenuScreen());
			}
		}

		// Zoom
		boolean wantZoom = ModuleManager.ZOOM.enabled && zoomKey.isPressed() && mc.currentScreen == null;
		if (wantZoom && !zooming) {
			savedFov = mc.options.getFov().getValue();
			mc.options.getFov().setValue(30);
			zooming = true;
		} else if (!wantZoom && zooming) {
			mc.options.getFov().setValue(savedFov);
			zooming = false;
		}

		if (mc.player == null) {
			fullbrightApplied = false;
			return;
		}

		// Fullbright (lokalny efekt widzenia w nocy)
		if (ModuleManager.FULLBRIGHT.enabled) {
			if (mc.player.getStatusEffect(StatusEffects.NIGHT_VISION) == null) {
				mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1_000_000, 0, false, false));
				fullbrightApplied = true;
			}
		} else if (fullbrightApplied) {
			mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
			fullbrightApplied = false;
		}

		// Toggle Sprint
		if (ModuleManager.SPRINT.enabled && mc.currentScreen == null
				&& mc.options.forwardKey.isPressed() && !mc.player.isSneaking()) {
			mc.options.sprintKey.setPressed(true);
		}
	}
}
