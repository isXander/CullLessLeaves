package dev.isxander.culllessleaves.test;

import dev.isxander.culllessleaves.CullLessLeaves;
import dev.isxander.culllessleaves.Cullable;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.structure.Config;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Builds a thick shell of leaves around the player and checks which leaf faces are culled.
 */
public class CullLessLeavesClientTest implements FabricClientGameTest {
	private static final int Y = 100;
	private int failures = 0;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			sp.getServer().runCommand("gamemode spectator @a");
			sp.getServer().runCommand("time set noon");
			sp.getServer().runCommand("gamerule advance_time false");
			// A 17x17x17 cube of persistent leaves with a 5x5x5 air pocket in the middle
			sp.getServer().runCommand("fill -8 " + (Y - 8) + " -8 8 " + (Y + 8) + " 8 minecraft:oak_leaves[persistent=true]");
			sp.getServer().runCommand("fill -2 " + (Y - 2) + " -2 2 " + (Y + 2) + " 2 minecraft:air");
			sp.getServer().runCommand("tp @a 0.5 " + (Y - 1) + " 0.5 0 0");
			context.waitTicks(40);
			sp.getConnection().waitForChunksRender();

			checkCullLogic(context);
			checkSodiumOptions(context);
			checkRendering(context, sp);
		}

		log(failures == 0 ? "all checks passed" : failures + " checks failed");
		if (failures > 0) {
			throw new AssertionError(failures + " Cull Less Leaves checks failed");
		}
	}

	private void checkCullLogic(ClientGameTestContext context) {
		boolean[] r = context.computeOnClient(mc -> {
			BlockState leaves = mc.level.getBlockState(new BlockPos(0, Y, 5));
			Cullable cullable = (Cullable) leaves.getBlock();
			CullLessLeaves.getConfig().randomRejection = 0f;
			boolean deepFace = cullable.cll$shouldCullSide(leaves, mc.level, new BlockPos(0, Y, 5), Direction.SOUTH);
			boolean faceToAir = cullable.cll$shouldCullSide(leaves, mc.level, new BlockPos(0, Y, 3), Direction.NORTH);
			boolean shallowFace = cullable.cll$shouldCullSide(leaves, mc.level, new BlockPos(0, Y, 7), Direction.SOUTH);
			BlockState roots = Blocks.MANGROVE_ROOTS.defaultBlockState();
			boolean rootsDefault = ((Cullable) roots.getBlock()).cll$shouldCullSide(roots, mc.level, new BlockPos(0, Y, 5), Direction.SOUTH);
			CullLessLeaves.getConfig().randomRejection = 0.2f;
			return new boolean[] {deepFace, faceToAir, shallowFace, leaves.is(Blocks.OAK_LEAVES), rootsDefault};
		});
		check(r[3], "the test cube is made of oak leaves");
		check(r[0], "a leaf face with two leaves behind it is culled");
		check(!r[1], "a leaf face that looks into the air pocket is kept");
		check(!r[2], "a leaf face near the outside of the cube is kept (only one leaf behind it)");
		check(!r[4], "mangrove roots are not culled unless fastMangroveRootsCulling is on");
	}

	private void checkSodiumOptions(ClientGameTestContext context) {
		int[] r = context.computeOnClient(mc -> {
			Config config = ConfigManager.CONFIG;
			int found = 0;
			for (String id : new String[] {"enabled", "depth", "random_rejection", "fast_mangrove_roots_culling"}) {
				if (config.getOption(Identifier.fromNamespaceAndPath("cull-less-leaves", id)) != null) found++;
			}
			int depth = config.readIntOption(Identifier.fromNamespaceAndPath("cull-less-leaves", "depth"));
			return new int[] {found, depth, CullLessLeaves.getConfig().depth};
		});
		check(r[0] == 4, "Sodium's settings screen has the four Cull Less Leaves options (" + r[0] + ")");
		check(r[1] == r[2], "the Sodium depth option reads the mod config (" + r[1] + ")");
	}

	private void checkRendering(ClientGameTestContext context, TestSingleplayerContext sp) {
		setEnabled(context, sp, false);
		BufferedImage off = read(context.takeScreenshot("cull-less-leaves-disabled"));
		setEnabled(context, sp, true);
		BufferedImage on = read(context.takeScreenshot("cull-less-leaves-enabled"));
		int changed = changedPixels(off, on);
		log("pixels changed by culling: " + changed + " of " + (on.getWidth() * on.getHeight()));
		check(changed > 5000, "culling inner leaf faces changes what Sodium renders (" + changed + " pixels)");
		context.runOnClient(mc -> { mc.options.cutoutLeaves().set(false); Config.onRendererReload(); });
		context.waitTicks(10);
		sp.getConnection().waitForChunksRender();
		context.takeScreenshot("cull-less-leaves-opaque-leaves");
		context.runOnClient(mc -> mc.options.cutoutLeaves().set(true));
	}

	private static void setEnabled(ClientGameTestContext context, TestSingleplayerContext sp, boolean enabled) {
		context.runOnClient(mc -> {
			CullLessLeaves.getConfig().enabled = enabled;
			Config.onRendererReload();
		});
		context.waitTicks(10);
		sp.getConnection().waitForChunksRender();
		context.waitTicks(5);
	}

	private static int changedPixels(BufferedImage a, BufferedImage b) {
		int changed = 0;
		for (int y = 0; y < Math.min(a.getHeight(), b.getHeight()); y++) {
			for (int x = 0; x < Math.min(a.getWidth(), b.getWidth()); x++) {
				int pa = a.getRGB(x, y), pb = b.getRGB(x, y);
				int d = Math.abs((pa >> 16 & 255) - (pb >> 16 & 255)) + Math.abs((pa >> 8 & 255) - (pb >> 8 & 255)) + Math.abs((pa & 255) - (pb & 255));
				if (d > 60) changed++;
			}
		}
		return changed;
	}

	private static BufferedImage read(Path path) {
		try {
			return ImageIO.read(path.toFile());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	private void check(boolean ok, String what) {
		if (!ok) failures++;
		log((ok ? "ok: " : "FAIL: ") + what);
	}

	private static void log(String message) {
		System.out.println("[CullLessLeavesTest] " + message);
	}
}
