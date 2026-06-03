package com.simibubi.create.content.fluids.transfer;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.infrastructure.gametest.CreateGameTestHelper;
import com.simibubi.create.infrastructure.gametest.GameTestGroup;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

@GameTestGroup(namespace = "create_regression", path = "fluids")
public class FluidDrainingBehaviourTest {

	@GameTest(template = "draining_flowing_not_infinite", timeoutTicks = CreateGameTestHelper.TEN_SECONDS)
	public static void flowingFluidsDoNotCountTowardInfiniteSources(CreateGameTestHelper helper) {
		BlockPos pulleyPos = new BlockPos(0, 2, 0);
		BlockPos root = new BlockPos(0, 1, 0);

		helper.setBlock(pulleyPos, AllBlocks.HOSE_PULLEY.getDefaultState());
		HosePulleyBlockEntity be = helper.getBlockEntity(AllBlockEntityTypes.HOSE_PULLEY.get(), pulleyPos);
		TestDrainingBehaviour drainer = new TestDrainingBehaviour(be);

		setWaterLine(helper, root, 1);
		searchFrom(helper, drainer, root);
		helper.assertFalse(drainer.isInfinite(), "Flowing water blocks were counted as an infinite source");

		drainer.reset();
		clearWaterLine(helper, root);
		setWaterLine(helper, root, 0);
		searchFrom(helper, drainer, root);
		helper.assertTrue(drainer.isInfinite(), "Source water blocks were not counted as an infinite source");

		helper.succeed();
	}

	private static void searchFrom(CreateGameTestHelper helper, TestDrainingBehaviour drainer, BlockPos root) {
		drainer.isValid = true;
		drainer.rebuildContext(helper.absolutePos(root));
		for (int i = 0; i < 5 && !drainer.frontier.isEmpty(); i++)
			drainer.tick();
	}

	private static void setWaterLine(CreateGameTestHelper helper, BlockPos root, int level) {
		for (int x = 0; x < 3; x++) {
			BlockPos pos = root.east(x);
			helper.getLevel()
				.setBlock(helper.absolutePos(pos), Blocks.WATER.defaultBlockState()
					.setValue(LiquidBlock.LEVEL, level), 2 | 16);
		}
	}

	private static void clearWaterLine(CreateGameTestHelper helper, BlockPos root) {
		for (int x = 0; x < 3; x++) {
			BlockPos pos = root.east(x);
			helper.getLevel()
				.setBlock(helper.absolutePos(pos), Blocks.AIR.defaultBlockState(), 2 | 16);
		}
	}

	private static class TestDrainingBehaviour extends FluidDrainingBehaviour {
		public TestDrainingBehaviour(HosePulleyBlockEntity be) {
			super(be);
		}

		@Override
		protected int maxRange() {
			return 16;
		}

		@Override
		protected int maxBlocks() {
			return 2;
		}

		@Override
		protected boolean canDrainInfinitely(Fluid fluid) {
			return fluid != null && fluid.isSame(Fluids.WATER);
		}
	}

}
