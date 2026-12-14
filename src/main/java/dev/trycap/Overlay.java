package dev.trycap;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;

/** Draws a column around every chunk that is near or over the item limit. */
public final class Overlay {
	private static final int RED = 0xFFFF2020, ORANGE = 0xFFFFA020, GRAY = 0xFF70A070;

	private Overlay() {}

	public static void emit() {
		if (Config.outline == 0) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		try {
			for (Counter.Chunk c : Counter.chunks) {
				boolean full = c.stacks >= Config.limit, near = c.stacks >= Config.warnAt();
				if (Config.outline == 1 && !near) continue;
				double y0 = c.minY - 0.6, y1 = c.maxY + 1.4;
				AABB box = new AABB(c.x * 16.0, y0, c.z * 16.0, c.x * 16.0 + 16, y1, c.z * 16.0 + 16);
				int color = full ? RED : near ? ORANGE : GRAY;
				var g = Gizmos.cuboid(box, GizmoStyle.stroke(color, full ? 3.0F : 2.0F), false);
				if (near) g.setAlwaysOnTop();
			}
		} catch (Throwable t) {
			TryCap.LOG.error("Overlay failed", t);
		}
	}
}
