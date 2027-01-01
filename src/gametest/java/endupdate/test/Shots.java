package endupdate.test;

import com.mojang.datafixers.util.Pair;
import endupdate.EndUpdate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Flies through the mod and photographs it. Scenes are picked by the "shots" system property / file. */
public class Shots implements FabricClientGameTest {
	private ClientGameTestContext ctx;
	private TestSingleplayerContext sp;

	private void cmd(String s) {
		this.sp.getServer().runCommand(s);
	}

	private void end(String s) {
		this.cmd("execute in minecraft:the_end run " + s);
	}

	private void cam(double x, double y, double z, double yaw, double pitch) {
		this.end(String.format(Locale.ROOT, "tp @a %.2f %.2f %.2f %.1f %.1f", x, y, z, yaw, pitch));
	}

	/** Stand at (x,y,z) and look at a point. */
	private void look(double x, double y, double z, double tx, double ty, double tz) {
		double dx = tx - x;
		double dy = ty - (y + 1.62);
		double dz = tz - z;
		this.cam(x, y, z, Math.toDegrees(Math.atan2(dz, dx)) - 90, -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
	}

	private void shot(String name) {
		int waited = 0;
		int calm = 0;
		int last = -1;
		while (waited < 900 && calm < 5) {
			this.ctx.waitTicks(20);
			waited += 20;
			int now = this.ctx.computeOnClient(mc -> mc.level.getChunkSource().getLoadedChunksCount() * 10000 + mc.levelRenderer.countRenderedSections());
			calm = now == last ? calm + 1 : 0;
			last = now;
		}
		System.out.println("[shots] " + name + " waited " + waited);
		this.ctx.waitTicks(12);
		this.ctx.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withSize(1280, 720));
	}

	private int top(int x, int z) {
		return this.sp.getServer().computeOnServer(s -> {
			ServerLevel e = s.getLevel(Level.END);
			e.getChunk(x >> 4, z >> 4);
			return e.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		});
	}

	private BlockPos biome(String name) {
		return this.sp.getServer().computeOnServer(s -> {
			ServerLevel e = s.getLevel(Level.END);
			for (int r = 1200; r < 9000; r += 48) {
				for (int a = 0; a < 96; a++) {
					int x = (int) (Math.cos(a * Math.PI / 48) * r);
					int z = (int) (Math.sin(a * Math.PI / 48) * r);
					boolean ok = true;
					for (int i = -1; i <= 1 && ok; i++) {
						for (int j = -1; j <= 1 && ok; j++) {
							ok = e.getUncachedNoiseBiome((x + i * 36) >> 2, 16, (z + j * 36) >> 2).is(name.contains(":") ? net.minecraft.resources.Identifier.parse(name) : EndUpdate.id(name));
						}
					}
					if (ok && e.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, e, e.getChunkSource().randomState()) > 50) {
						return new BlockPos(x, 0, z);
					}
				}
			}
			return null;
		});
	}

	@Override
	public void runTest(ClientGameTestContext ctx) {
		this.ctx = ctx;
		List<String> want = new ArrayList<>();
		try {
			for (String s : java.nio.file.Files.readString(java.nio.file.Path.of(System.getenv().getOrDefault("SHOTS_FILE", "shots"))).split("\\s+")) {
				want.add(s);
			}
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
		ctx.runOnClient(mc -> mc.options.renderDistance().set(3));
		this.sp = ctx.worldBuilder().adjustSettings(s -> {
			s.setSeed("20270101");
			s.setGenerateStructures(true);
		}).create();
		ctx.runOnClient(mc -> {
			mc.options.renderDistance().set(want.contains("far") ? 16 : 11);
			mc.options.simulationDistance().set(5);
			mc.options.hideGui = true;
			mc.options.fov().set(80);
			mc.options.gamma().set(0.5);
		});
		try {
			this.cmd("gamemode spectator @a");
			this.cmd("difficulty normal");
			this.cmd("gamerule spawn_mobs false");
			this.cam(1300, 140, 0, 0, 20);
			ctx.waitTicks(40);
			for (String w : want) {
				try {
					this.scene(w);
				} catch (RuntimeException | AssertionError e) {
					System.out.println("[shots] scene " + w + " failed: " + e);
					e.printStackTrace(System.out);
				}
			}
		} finally {
			this.sp.close();
		}
	}

	private void scene(String w) {
		String[] p = w.split(":");
		switch (p[0]) {
			case "biome" -> {
				BlockPos c = this.biome(p[1]);
				System.out.println("[shots] biome " + p[1] + " at " + c);
				if (c == null) {
					return;
				}
				int h = this.top(c.getX(), c.getZ());
				this.look(c.getX() - 62, h + 42, c.getZ() - 62, c.getX(), h + 4, c.getZ());
				this.shot(p[1] + "_wide");
				int g = this.top(c.getX() - 14, c.getZ() - 14);
				this.look(c.getX() - 14, g + 1.2, c.getZ() - 14, c.getX() + 20, g + 8, c.getZ() + 12);
				this.shot(p[1] + "_ground");
				int g2 = this.top(c.getX() + 20, c.getZ() - 20);
				this.look(c.getX() + 20, g2 + 9, c.getZ() - 20, c.getX() - 30, g2 + 3, c.getZ() + 20);
				this.shot(p[1] + "_mid");
			}
			case "site" -> {
				long began = System.currentTimeMillis();
				BlockPos at = this.sp.getServer().computeOnServer(s -> {
					ServerLevel e = s.getLevel(Level.END);
					Holder<Structure> st = e.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, EndUpdate.id(p[1])));
					Pair<BlockPos, Holder<Structure>> f = e.getChunkSource().getGenerator().findNearestMapStructure(e, HolderSet.direct(st), new BlockPos(1400, 60, 1400), 10, false);
					return f == null ? null : f.getFirst();
				});
				System.out.println("[shots] site " + p[1] + " at " + at + " in " + (System.currentTimeMillis() - began) + " ms");
				if (at == null) {
					return;
				}
				double d = Double.parseDouble(p[2]);
				double dy = Double.parseDouble(p[3]);
				double ty = Double.parseDouble(p[4]);
				int[] c = this.sp.getServer().computeOnServer(s -> {
					ServerLevel e = s.getLevel(Level.END);
					Structure st = e.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, EndUpdate.id(p[1]))).value();
					var bb = e.getChunk(at.getX() >> 4, at.getZ() >> 4).getStartForStructure(st).getBoundingBox();
					int cx = bb.getCenter().getX();
					int cz = bb.getCenter().getZ();
					for (int i = -5; i <= 5; i++) {
						for (int j = -5; j <= 5; j++) {
							e.getChunk((cx >> 4) + i, (cz >> 4) + j);
						}
					}
					double best = -1;
					int pick = 0;
					net.minecraft.world.phys.Vec3 t = new net.minecraft.world.phys.Vec3(cx, bb.minY() + ty, cz);
					for (int k = 0; k < 16; k++) {
						double a = k * Math.PI / 8;
						net.minecraft.world.phys.Vec3 f = new net.minecraft.world.phys.Vec3(cx + Math.cos(a) * d, bb.minY() + dy, cz + Math.sin(a) * d);
						double clear = e.clip(new net.minecraft.world.level.ClipContext(f, t, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getLocation().distanceTo(f);
						if (clear > best) {
							best = clear;
							pick = k;
						}
					}
					return new int[] {cx, bb.minY(), cz, pick};
				});
				double a = c[3] * Math.PI / 8;
				this.look(c[0] + Math.cos(a) * d, c[1] + dy, c[2] + Math.sin(a) * d, c[0], c[1] + ty, c[2]);
				this.shot("site_" + p[1]);
				this.look(c[0] + Math.cos(a + 0.5) * d * 0.72, c[1] + dy * 0.8, c[2] + Math.sin(a + 0.5) * d * 0.72, c[0], c[1] + ty, c[2]);
				this.shot("site_" + p[1] + "_b");
			}
			case "holders" -> {
				this.stage();
				String[] it = {"riftblade", "starcaller", "moonring", "graviton_maul", "prism_bow", "last_eclipse"};
				for (int i = 0; i < it.length; i++) {
					this.end("summon minecraft:zombie " + (3994 + i * 2.4) + " 200 4 {NoAI:1b,Silent:1b,Rotation:[-60f,0f],equipment:{mainhand:{id:\"endupdate:" + it[i] + "\",count:1},head:{id:\"endupdate:stellarite_helmet\",count:1},chest:{id:\"endupdate:stellarite_chestplate\",count:1},legs:{id:\"endupdate:stellarite_leggings\",count:1},feet:{id:\"endupdate:stellarite_boots\",count:1}}}");
				}
				this.cmd("gamemode spectator @a");
				this.look(4000, 200.4, -1.5, 4000, 201.2, 4);
				this.ctx.waitTicks(25);
				this.ctx.takeScreenshot(TestScreenshotOptions.of("holders").disableCounterPrefix().withSize(1280, 720));
				this.look(3996.5, 200.4, 0.6, 3996.5, 201.3, 4);
				this.ctx.waitTicks(15);
				this.ctx.takeScreenshot(TestScreenshotOptions.of("holders_b").disableCounterPrefix().withSize(1280, 720));
				this.look(4003.5, 200.4, 0.6, 4003.5, 201.3, 4);
				this.ctx.waitTicks(15);
				this.ctx.takeScreenshot(TestScreenshotOptions.of("holders_c").disableCounterPrefix().withSize(1280, 720));
			}
			case "spawn" -> {
				this.cmd("gamerule spawn_mobs true");
				this.cmd("difficulty hard");
				this.cmd("difficulty normal");
				for (String b : new String[] {"amber_steppe", "inkfen", "prism_wastes"}) {
					BlockPos at = this.biome(b);
					this.cmd("gamemode creative @a");
					this.end("kill @e[type=!player]");
					this.cam(at.getX(), this.top(at.getX(), at.getZ()) + 3, at.getZ(), 0, 10);
					this.end("setblock ~ ~-1 ~ stone");
					this.ctx.runOnClient(mc -> mc.player.getAbilities().flying = true);
					this.ctx.waitTicks(700);
					System.out.println("[shots] spawn " + b + " " + this.sp.getServer().computeOnServer(s -> {
						java.util.Map<String, Integer> n = new java.util.TreeMap<>();
						for (var e : s.getLevel(Level.END).getAllEntities()) {
							n.merge(net.minecraft.world.entity.EntityType.getKey(e.getType()).toString(), 1, Integer::sum);
						}
						return n.toString();
					}));
					this.ctx.takeScreenshot(TestScreenshotOptions.of("spawn_" + b.replace(':', '_')).disableCounterPrefix().withSize(1280, 720));
				}
				this.cmd("gamemode spectator @a");
				this.cmd("gamerule spawn_mobs false");
			}
			case "why" -> {
				BlockPos at = this.biome("inkfen");
				this.cmd("gamerule spawn_mobs true");
				this.cam(at.getX(), 180, at.getZ(), 0, 10);
				this.ctx.waitTicks(100);
				this.sp.getServer().runOnServer(s -> {
					ServerLevel e = s.getLevel(Level.END);
					int[] n = new int[7];
					for (var type : new net.minecraft.world.entity.EntityType<?>[] {endupdate.ModEntities.GLOOMSTALKER, net.minecraft.world.entity.EntityType.ENDERMAN}) {
						java.util.Arrays.fill(n, 0);
						for (int i = 0; i < 400; i++) {
							int x = at.getX() + e.random.nextInt(60) - 30;
							int z = at.getZ() + e.random.nextInt(60) - 30;
							BlockPos q = new BlockPos(x, e.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
							if (net.minecraft.world.entity.SpawnPlacements.isSpawnPositionOk(type, e, q)) n[0]++;
							if (net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(type, e, net.minecraft.world.entity.EntitySpawnReason.NATURAL, q, e.random)) n[1]++;
							var m = (net.minecraft.world.entity.Mob) type.create(e, net.minecraft.world.entity.EntitySpawnReason.NATURAL);
							m.snapTo(x + 0.5, q.getY(), z + 0.5, 0, 0);
							if (m.checkSpawnRules(e, net.minecraft.world.entity.EntitySpawnReason.NATURAL)) n[2]++;
							if (m.checkSpawnObstruction(e)) n[3]++;
							if (e.noCollision(type.getSpawnAABB(x + 0.5, q.getY(), z + 0.5))) n[4]++;
							if (e.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, q) == 0) n[5]++;
						}
						System.out.println("[shots] why " + type + " pos=" + n[0] + " rules=" + n[1] + " mob=" + n[2] + " obstr=" + n[3] + " space=" + n[4] + " dark=" + n[5] + " monsters=" + e.isSpawningMonsters() + " diff=" + e.getDifficulty() + " mobs=" + e.getBiome(new BlockPos(at.getX(), 60, at.getZ())).value().getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap());
					}
				});
			}
			case "altar" -> {
				this.stage();
				this.cmd("gamerule spawn_mobs false");
				this.cmd("gamemode survival @a");
				this.end("setblock 4000 200 -3 endupdate:astral_altar");
				this.cmd("item replace entity @a weapon.mainhand with endupdate:celestial_key 2");
				this.look(4000.5, 200, -5.5, 4000.5, 200.6, -2.5);
				this.ctx.waitTicks(15);
				this.ctx.getInput().pressMouse(1);
				this.ctx.waitTicks(40);
				this.ctx.takeScreenshot(TestScreenshotOptions.of("altar").disableCounterPrefix().withSize(1280, 720));
				System.out.println("[shots] altar " + this.sp.getServer().computeOnServer(s -> s.getLevel(Level.END).getEntitiesOfClass(endupdate.entity.Astronomer.class, new net.minecraft.world.phys.AABB(3950, 150, -60, 4050, 250, 60)).size() + " boss, keys left " + s.getPlayerList().getPlayers().get(0).getMainHandItem().getCount()));
				this.end("kill @e[type=!player]");
				this.ctx.waitTicks(120);
				for (String q : new String[] {"head:helmet", "chest:chestplate", "legs:leggings", "feet:boots"}) {
					this.cmd("item replace entity @a armor." + q.split(":")[0] + " with endupdate:stellarite_" + q.split(":")[1]);
				}
				this.cam(4000.5, 200, -8.5, 0, 0);
				this.ctx.waitTicks(30);
				this.cam(4060, 20, 0, 0, 0);
				this.ctx.waitTicks(110);
				System.out.println("[shots] void grace " + this.sp.getServer().computeOnServer(s -> s.getPlayerList().getPlayers().get(0).position() + " health " + s.getPlayerList().getPlayers().get(0).getHealth()));
				this.cmd("gamemode spectator @a");
			}
			case "ride" -> {
				this.stage();
				this.cmd("gamemode survival @a");
				this.cmd("effect clear @a");
				this.look(4000, 200, -6, 4000, 201.5, 4);
				this.end("summon endupdate:skyray 4000 201 -3");
				this.sp.getServer().runOnServer(s -> {
					var pl = s.getPlayerList().getPlayers().get(0);
					var ray = s.getLevel(Level.END).getEntitiesOfClass(endupdate.entity.Skyray.class, new net.minecraft.world.phys.AABB(3980, 190, -20, 4020, 220, 20)).get(0);
					ray.tame(pl);
					pl.startRiding(ray);
				});
				this.ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
				this.ctx.waitTicks(10);
				this.ctx.getInput().holdKey(o -> o.keyUp);
				this.ctx.getInput().holdKey(o -> o.keyJump);
				this.ctx.waitTicks(25);
				this.ctx.getInput().releaseKey(o -> o.keyJump);
				this.ctx.takeScreenshot(TestScreenshotOptions.of("ride_a").disableCounterPrefix().withSize(1280, 720));
				String before = this.sp.getServer().computeOnServer(s -> s.getPlayerList().getPlayers().get(0).position().toString());
				this.ctx.waitTicks(40);
				this.ctx.takeScreenshot(TestScreenshotOptions.of("ride_b").disableCounterPrefix().withSize(1280, 720));
				System.out.println("[shots] ride " + before + " -> " + this.sp.getServer().computeOnServer(s -> s.getPlayerList().getPlayers().get(0).position() + " riding " + s.getPlayerList().getPlayers().get(0).isPassenger()));
				this.ctx.getInput().releaseKey(o -> o.keyUp);
				this.cmd("gamemode spectator @a");
				this.ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
			}
			case "tpl" -> { // a template on its own, over the void
				int x = 3000 + Math.floorMod(p[1].hashCode(), 50) * 64;
				this.cam(x, 190, 40, 0, 0);
				this.ctx.waitTicks(30);
				this.end("place template endupdate:" + p[1] + " " + x + " 190 0");
				double d = Double.parseDouble(p[2]);
				double cx = Double.parseDouble(p[3]);
				double cz = Double.parseDouble(p[4]);
				double cy = Double.parseDouble(p[5]);
				this.look(x + cx - d * 0.55, 190 + cy * 1.5, cz + d * 0.85, x + cx, 190 + cy, cz);
				this.ctx.waitTicks(20);
				this.shot("tpl_" + p[1]);
				if (p.length > 6) {
					this.look(x + cx - 12, 194, cz - 10, x + cx + 4, 201, cz + 4);
					this.shot("tpl_" + p[1] + "_in");
				}
			}
			case "stats" -> this.sp.getServer().runOnServer(srv -> {
				ServerLevel e = srv.getLevel(Level.END);
				var gen = e.getChunkSource().getGenerator();
				var rs = e.getChunkSource().randomState();
				for (String n : new String[] {"wayfarer_shrine", "observatory", "leviathan", "halo_gate"}) {
					Structure st = e.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, EndUpdate.id(n))).value();
					int ok = 0;
					int biome = 0;
					int land = 0;
					for (int i = 0; i < 900; i++) {
						net.minecraft.world.level.ChunkPos c = new net.minecraft.world.level.ChunkPos(80 + (i % 30) * 4, 80 + (i / 30) * 4);
						int h = gen.getFirstOccupiedHeight(c.getMiddleBlockX(), c.getMiddleBlockZ(), Heightmap.Types.WORLD_SURFACE_WG, e, rs);
						if (h > 30) {
							land++;
							if (st.biomes().contains(gen.getBiomeSource().getNoiseBiome(c.getMiddleBlockX() >> 2, h >> 2, c.getMiddleBlockZ() >> 2, rs.sampler()))) {
								biome++;
							}
						}
						var g = new Structure.GenerationContext(e.registryAccess(), gen, gen.getBiomeSource(), rs, srv.getStructureManager(), e.getSeed(), c, e, st.biomes()::contains);
						if (st.findValidGenerationPoint(g).isPresent()) {
							ok++;
						}
					}
					System.out.println("[shots] stats " + n + " land=" + land + " biome=" + biome + " ok=" + ok + " of 900, template " + srv.getStructureManager().get(EndUpdate.id(n)).map(t -> t.getSize().toString()).orElse("MISSING"));
				}
			});
			case "stage" -> this.stage();
			case "mobs" -> {
				this.stage();
				String[] m = {"lumoth", "drift_jelly", "shardling", "glimmerhart", "gloomstalker", "void_sentinel"};
				for (int i = 0; i < m.length; i++) {
					this.end("summon endupdate:" + m[i] + " " + (4000 + i * 3 - 7) + " " + (i < 2 ? 202 : 200) + " 0 {NoAI:1b,Rotation:[160f,0f]}");
				}
				this.look(4000.5, 200.6, -7.5, 4000.5, 201.3, 0);
				this.ctx.waitTicks(25);
				this.shot("mobs_a");
				this.look(3995, 201.2, -3.2, 3993.5, 201.2, 0);
				this.shot("mobs_b");
				this.look(4003.5, 200.8, -4, 4003.8, 201, 0);
				this.shot("mobs_c");
				this.end("kill @e[type=!player]");
				this.end("summon endupdate:skyray 4000 204 2 {NoAI:1b,Rotation:[150f,0f]}");
				this.look(3996, 205.5, -2.5, 4000, 204, 2);
				this.ctx.waitTicks(20);
				this.shot("skyray");
				this.end("kill @e[type=!player]");
			}
			case "boss" -> {
				this.stage();
				this.end("summon endupdate:astronomer 4000 201 4 {NoAI:1b,Rotation:[180f,0f]}");
				this.look(3996.5, 201.2, -7, 4000, 203.6, 4);
				this.ctx.waitTicks(25);
				this.shot("boss");
				this.look(4007, 203, 9, 4000, 203.6, 4);
				this.shot("boss_back");
				this.end("kill @e[type=!player]");
				this.ctx.waitTicks(130);
			}
			case "fight" -> {
				this.stage();
				this.cmd("gamemode survival @a");
				this.cmd("effect give @a resistance infinite 255 true");
								this.look(4000, 200, -8, 4000, 203, 4);
				this.end("summon endupdate:astronomer 4000 203 4");
				this.ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
				for (int i = 0; i < 9; i++) {
					this.ctx.waitTicks(37);
					this.ctx.takeScreenshot(TestScreenshotOptions.of("fight_" + i).disableCounterPrefix().withSize(1280, 720));
				}
				this.end("damage @e[type=endupdate:astronomer,limit=1] 2000 minecraft:out_of_world");
				this.ctx.waitTicks(60);
				this.ctx.takeScreenshot(TestScreenshotOptions.of("fight_end").disableCounterPrefix().withSize(1280, 720));
				this.ctx.waitTicks(50);
				this.cmd("say items " + this.sp.getServer().computeOnServer(s -> s.getLevel(Level.END).getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(3960, 180, -40, 4040, 240, 40)).stream().map(x -> x.getItem().toString()).toList()));
				this.cmd("gamemode spectator @a");
				this.ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
			}
			case "weapons" -> {
				this.stage();
				this.cmd("gamemode creative @a");
				this.look(4000, 200, -6, 4000, 202, 6);
				this.ctx.runOnClient(mc -> {
					mc.options.hideGui = false;
					mc.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN);
				});
				for (String i : new String[] {"riftblade", "starcaller", "moonring", "graviton_maul", "prism_bow", "last_eclipse", "stellarite_sword", "stellarite_spear"}) {
					this.cmd("item replace entity @a weapon.mainhand with endupdate:" + i);
					this.ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
					this.ctx.waitTicks(14);
					this.ctx.takeScreenshot(TestScreenshotOptions.of("fp_" + i).disableCounterPrefix().withSize(640, 360));
					this.ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
					this.ctx.waitTicks(4);
					this.ctx.takeScreenshot(TestScreenshotOptions.of("tp_" + i).disableCounterPrefix().withSize(640, 360));
				}
				for (String s : new String[] {"head:helmet", "chest:chestplate", "legs:leggings", "feet:boots"}) {
					this.cmd("item replace entity @a armor." + s.split(":")[0] + " with endupdate:stellarite_" + s.split(":")[1]);
				}
				this.ctx.waitTicks(10);
				this.ctx.takeScreenshot(TestScreenshotOptions.of("armor").disableCounterPrefix().withSize(640, 360));
				this.ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
			}
			case "powers" -> {
				this.stage();
				this.cmd("gamemode creative @a");
				for (int i = 0; i < 5; i++) {
					this.end("summon zombie " + (3995 + i * 2.5) + " 200 12 {NoAI:0b,PersistenceRequired:1b}");
				}
				this.look(4000, 200, -6, 4000, 201, 12);
				this.use("starcaller", new int[] {22, 30});
				this.use("graviton_maul", new int[] {25, 64});
				this.use("moonring", new int[] {9});
				this.use("last_eclipse", new int[] {30, 70, 124});
				this.use("riftblade", new int[] {2});
				this.ctx.waitTicks(20);
			}
			case "sky" -> {
				this.cam(6000, 200, 6000, -120, -12);
				this.shot("sky_planet");
				this.cam(6000, 200, 6000, 56, -38);
				this.shot("sky_eclipse");
			}
			case "gui" -> this.ctx.runOnClient(mc -> mc.options.hideGui = false);
			default -> {
			}
		}
	}

	private void use(String item, int[] at) {
		this.cmd("item replace entity @a weapon.mainhand with endupdate:" + item);
		this.look(4000, 200, -6, 4000, 201, 12);
		this.ctx.waitTicks(12);
		this.ctx.getInput().pressMouse(1);
		int t = 0;
		for (int a : at) {
			this.ctx.waitTicks(a - t);
			t = a;
			this.ctx.takeScreenshot(TestScreenshotOptions.of("use_" + item + "_" + a).disableCounterPrefix().withSize(1280, 720));
		}
		this.ctx.waitTicks(30);
	}

	private void stage() {
		this.cam(4000, 205, -6, 0, 10);
		this.ctx.waitTicks(20);
		this.end("fill 3985 199 -12 4015 199 18 endupdate:starmarble_bricks");
		this.end("fill 3984 200 -13 4016 203 19 minecraft:air");
		for (String w : new String[] {"3984 200 -13 3984 203 19", "4016 200 -13 4016 203 19", "3984 200 -13 4016 203 -13", "3984 200 19 4016 203 19"}) {
			this.end("fill " + w + " minecraft:barrier");
		}
		this.end("kill @e[type=!player]");
		this.ctx.waitTicks(5);
	}
}
