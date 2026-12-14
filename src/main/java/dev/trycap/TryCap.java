package dev.trycap;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class TryCap implements ClientModInitializer {
	public static final Logger LOG = LoggerFactory.getLogger("TryCap");
	private static final String[] OUTLINE_NAMES = {"Off", "Near limit", "All chunks"};

	private static KeyMapping hudKey, outlineKey;
	private static int tick = 0;
	private static boolean wasFull = false;
	private static long lastAlert = 0;

	@Override
	public void onInitializeClient() {
		Config.load();
		KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("trycap", "main"));
		hudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.trycap.hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));
		outlineKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.trycap.outline", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));
		ClientTickEvents.END_CLIENT_TICK.register(TryCap::onTick);
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("trycap", "hud"), (g, dt) -> renderHud(g));
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, ctx) -> {
			dispatcher.register(build("stacks"));
			dispatcher.register(build("trycap"));
		});
	}

	private static void onTick(Minecraft mc) {
		while (hudKey.consumeClick()) { Config.hud = !Config.hud; Config.save(); note(mc, "HUD: " + (Config.hud ? "on" : "off")); }
		while (outlineKey.consumeClick()) { Config.outline = (Config.outline + 1) % 3; Config.save(); note(mc, "Outlines: " + OUTLINE_NAMES[Config.outline]); }
		if (++tick % 5 != 0) return;
		Counter.refresh(mc);
		boolean full = Counter.atLimit > 0;
		long now = System.currentTimeMillis();
		if (full && (!wasFull || now - lastAlert > 60_000) && mc.player != null) {
			// alert when a chunk reaches the limit, then at most once a minute while it stays full
			lastAlert = now;
			Counter.Chunk c = Counter.fullest;
			if (Config.chat && c != null) {
				mc.player.displayClientMessage(Component.literal("[TryCap] ").withStyle(ChatFormatting.RED)
					.append(Component.literal("Chunk " + c.x + ", " + c.z + " is full (" + c.stacks + "/" + Config.limit
						+ "). New items are removed." + (Counter.atLimit > 1 ? " " + (Counter.atLimit - 1) + " more full." : "")).withStyle(ChatFormatting.GRAY)), false);
			}
			if (Config.sound) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 0.6F));
		}
		wasFull = full;
	}

	private static int color(int stacks) {
		if (stacks >= Config.limit) return 0xFFFF4040;
		if (stacks >= Config.warnAt()) return 0xFFFFB030;
		return 0xFF70E070;
	}

	private static void renderHud(GuiGraphics g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.options.hideGui || !Config.hud) return;
		if (mc.getDebugOverlay().showDebugScreen()) return;
		int x = Config.hudX, y = Config.hudY, lh = 11;
		Counter.Chunk f = Counter.fullest;
		g.drawString(mc.font, "Stacks: " + Counter.totalStacks + " (" + String.format("%,d", Counter.totalItems) + " items in " + Counter.chunks.size() + " chunks)", x, y, 0xFFFFFFFF, true);
		y += lh;
		g.drawString(mc.font, "This chunk: " + Counter.playerChunkStacks + "/" + Config.limit, x, y, color(Counter.playerChunkStacks), true);
		y += lh;
		if (f != null) {
			double dx = (f.x * 16 + 8) - mc.player.getX(), dz = (f.z * 16 + 8) - mc.player.getZ();
			g.drawString(mc.font, "Fullest: " + f.stacks + "/" + Config.limit + " at " + f.x + ", " + f.z + " (" + (int) Math.sqrt(dx * dx + dz * dz) + "m)", x, y, color(f.stacks), true);
			y += lh;
			// bar of the fullest chunk
			int w = 120, fill = Math.min(w, (int) Math.round(w * f.stacks / (double) Config.limit));
			g.fill(x, y, x + w, y + 3, 0x80000000);
			g.fill(x, y, x + fill, y + 3, color(f.stacks));
			y += 7;
		}
		if (Counter.atLimit > 0) {
			boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
			String s = "Full chunks: " + Counter.atLimit;
			g.drawString(mc.font, s, x, y, blink ? 0xFFFF4040 : 0xFFFFA0A0, true);
		} else if (Counter.nearLimit > 0) {
			g.drawString(mc.font, "Chunks near limit: " + Counter.nearLimit, x, y, 0xFFFFB030, true);
		}
	}

	private static void note(Minecraft mc, String s) {
		if (mc.player != null) mc.player.displayClientMessage(Component.literal("[TryCap] ").withStyle(ChatFormatting.GREEN).append(Component.literal(s).withStyle(ChatFormatting.GRAY)), true);
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> build(String name) {
		return literal(name)
			.executes(TryCap::help)
			.then(literal("hud").executes(c -> { Config.hud = !Config.hud; Config.save(); msg(c, "HUD: " + (Config.hud ? "on" : "off")); return 1; }))
			.then(literal("outline").executes(c -> {
				Config.outline = (Config.outline + 1) % 3; Config.save();
				msg(c, "Outlines: " + OUTLINE_NAMES[Config.outline]); return 1;
			}))
			.then(literal("limit").then(argument("n", IntegerArgumentType.integer(1, 10000)).executes(c -> {
				Config.limit = IntegerArgumentType.getInteger(c, "n"); Config.save();
				msg(c, "Limit set to " + Config.limit + " (warning at " + Config.warnAt() + ")"); return 1;
			})))
			.then(literal("warn").then(argument("percent", IntegerArgumentType.integer(1, 100)).executes(c -> {
				Config.warnPercent = IntegerArgumentType.getInteger(c, "percent"); Config.save();
				msg(c, "Warning at " + Config.warnAt() + "/" + Config.limit + " (" + Config.warnPercent + "%)"); return 1;
			})))
			.then(literal("sound").executes(c -> { Config.sound = !Config.sound; Config.save(); msg(c, "Alert sound: " + (Config.sound ? "on" : "off")); return 1; }))
			.then(literal("chat").executes(c -> { Config.chat = !Config.chat; Config.save(); msg(c, "Chat alert: " + (Config.chat ? "on" : "off")); return 1; }))
			.then(literal("pos").then(argument("x", IntegerArgumentType.integer(0, 4000)).then(argument("y", IntegerArgumentType.integer(0, 4000)).executes(c -> {
				Config.hudX = IntegerArgumentType.getInteger(c, "x"); Config.hudY = IntegerArgumentType.getInteger(c, "y"); Config.save();
				msg(c, "HUD position: " + Config.hudX + ", " + Config.hudY); return 1;
			}))))
			.then(literal("top").executes(c -> {
				StringBuilder sb = new StringBuilder();
				int n = 0;
				for (Counter.Chunk ch : Counter.chunks) { if (n++ >= 5) break; sb.append("\n").append(ch.x).append(", ").append(ch.z).append(": ").append(ch.stacks).append(" stacks"); }
				msg(c, Counter.chunks.isEmpty() ? "No items nearby." : "Fullest chunks:" + sb);
				return 1;
			}));
	}

	private static int help(CommandContext<FabricClientCommandSource> c) {
		msg(c, Counter.totalStacks + " stacks in " + Counter.chunks.size() + " chunks (limit " + Config.limit + ")");
		msg(c, "/stacks <hud|outline|sound|chat>: toggle");
		msg(c, "/stacks limit <n>: item limit per chunk");
		msg(c, "/stacks warn <percent>: warning threshold");
		msg(c, "/stacks top: five fullest chunks");
		msg(c, "/stacks pos <x> <y>: move the HUD");
		return 1;
	}

	private static void msg(CommandContext<FabricClientCommandSource> c, String s) {
		MutableComponent prefix = Component.literal("[TryCap] ").withStyle(ChatFormatting.GREEN);
		c.getSource().sendFeedback(prefix.append(Component.literal(s).withStyle(ChatFormatting.GRAY)));
	}
}
