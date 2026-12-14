package dev.trycap;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Counts dropped item entities (= separate stacks) per chunk in everything the client has loaded. */
public final class Counter {
	public static final class Chunk {
		public final int x, z;
		public int stacks, items;
		public double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
		Chunk(int x, int z) { this.x = x; this.z = z; }
	}

	/** snapshot, replaced as a whole every refresh (read on the render thread, written on the client tick) */
	public static volatile List<Chunk> chunks = List.of();
	public static volatile int totalStacks, totalItems, playerChunkStacks;
	public static volatile Chunk fullest;
	public static volatile int atLimit, nearLimit;

	private Counter() {}

	public static void refresh(Minecraft mc) {
		if (mc.level == null || mc.player == null) {
			chunks = List.of(); totalStacks = totalItems = playerChunkStacks = 0; fullest = null; atLimit = nearLimit = 0;
			return;
		}
		Map<Long, Chunk> map = new HashMap<>();
		int stacks = 0, items = 0;
		for (Entity e : mc.level.entitiesForRendering()) {
			if (!(e instanceof ItemEntity ie) || ie.isRemoved()) continue;
			int cx = Mth.floor(ie.getX()) >> 4, cz = Mth.floor(ie.getZ()) >> 4;
			Chunk c = map.computeIfAbsent(ChunkPos.asLong(cx, cz), k -> new Chunk(cx, cz));
			c.stacks++;
			c.items += ie.getItem().getCount();
			c.minY = Math.min(c.minY, ie.getY());
			c.maxY = Math.max(c.maxY, ie.getY());
			stacks++;
			items += ie.getItem().getCount();
		}
		List<Chunk> list = new ArrayList<>(map.values());
		list.sort((a, b) -> Integer.compare(b.stacks, a.stacks));
		int full = 0, near = 0;
		for (Chunk c : list) {
			if (c.stacks >= Config.limit) full++;
			else if (c.stacks >= Config.warnAt()) near++;
		}
		Chunk mine = map.get(ChunkPos.asLong(mc.player.getBlockX() >> 4, mc.player.getBlockZ() >> 4));
		chunks = list;
		totalStacks = stacks;
		totalItems = items;
		playerChunkStacks = mine == null ? 0 : mine.stacks;
		fullest = list.isEmpty() ? null : list.get(0);
		atLimit = full;
		nearLimit = near;
	}
}
