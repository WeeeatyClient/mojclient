package pl.astraclient;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public class Tracker {
	public static boolean leftDown = false;
	public static boolean rightDown = false;
	public static double speed = 0;

	private static final Deque<Long> LEFT = new ArrayDeque<>();
	private static final Deque<Long> RIGHT = new ArrayDeque<>();
	private static boolean leftWas = false;
	private static boolean rightWas = false;
	private static double lastX;
	private static double lastZ;
	private static boolean hasLast = false;

	public static void tick(MinecraftClient mc) {
		long now = System.currentTimeMillis();
		long window = mc.getWindow().getHandle();

		leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

		if (mc.currentScreen == null) {
			if (leftDown && !leftWas) LEFT.addLast(now);
			if (rightDown && !rightWas) RIGHT.addLast(now);
		}
		leftWas = leftDown;
		rightWas = rightDown;

		if (mc.player != null) {
			double px = mc.player.getX();
			double pz = mc.player.getZ();
			if (hasLast) {
				double dx = px - lastX;
				double dz = pz - lastZ;
				double now20 = Math.sqrt(dx * dx + dz * dz) * 20.0;
				speed = speed * 0.6 + now20 * 0.4;
			}
			lastX = px;
			lastZ = pz;
			hasLast = true;
		} else {
			hasLast = false;
			speed = 0;
		}
	}

	public static int leftCps() {
		return count(LEFT);
	}

	public static int rightCps() {
		return count(RIGHT);
	}

	private static int count(Deque<Long> clicks) {
		long now = System.currentTimeMillis();
		while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) {
			clicks.pollFirst();
		}
		return clicks.size();
	}
}
