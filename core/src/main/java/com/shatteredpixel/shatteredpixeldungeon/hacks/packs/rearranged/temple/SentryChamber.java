package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple;

import static com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple.TempleNewLevel.CHAMBER_HEIGHT;
import static com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.temple.TempleNewLevel.CHAMBER_WIDTH;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.Point;

import java.util.ArrayList;

public class SentryChamber extends Chamber {

	{
		isBuildWithStructure = true;
	}

	@Override
	public int[] roomStructure() {
		int n = -1;
		int F = Terrain.EMPTY;
		int W = Terrain.WALL;
		int E = Terrain.EMPTY_SP;
		int S = Terrain.STATUE_SP;
		int P = Terrain.PEDESTAL;
		int M = Terrain.EMBERS;
		return new int[] {
				W, W, W, W, P, P, P, W, F, W, P, P, P, W, W, W, W,
				W, W, W, W, S, S, S, W, F, W, S, S, S, W, W, W, W,
				W, W, E, E, E, E, E, E, E, E, E, E, E, E, E, W, W,
				W, W, E, E, E, E, E, E, E, E, E, E, E, E, E, W, W,
				P, S, E, E, E, E, E, E, E, E, E, E, E, E, E, S, P,
				P, S, E, E, E, E, E, S, S, S, E, E, E, E, E, S, P,
				P, S, E, E, E, E, E, E, E, E, E, E, E, E, E, S, P,
				W, W, E, E, E, S, E, M, M, M, E, S, E, E, E, W, W,
				F, F, E, E, E, S, E, M, P, M, E, S, E, E, E, F, F,
				W, W, E, E, E, S, E, M, M, M, E, S, E, E, E, W, W,
				P, S, E, E, E, E, E, E, E, E, E, E, E, E, E, S, P,
				P, S, E, E, E, E, E, S, S, S, E, E, E, E, E, S, P,
				P, S, E, E, E, E, E, E, E, E, E, E, E, E, E, S, P,
				W, W, E, E, E, E, E, E, E, E, E, E, E, E, E, W, W,
				W, W, E, E, E, E, E, E, E, E, E, E, E, E, E, W, W,
				W, W, W, W, S, S, S, W, F, W, S, S, S, W, W, W, W,
				W, W, W, W, P, P, P, W, F, W, P, P, P, W, W, W, W,
		};
	}

	@Override
	public void build() {
		super.build();
		ArrayList<Point> sentryPoint = new ArrayList<>();

		int[] offsets = {-4, -3, -2, 2, 3, 4};
		for (int offset : offsets) {

			sentryPoint.add(new Point(center.x + offset, center.y - CHAMBER_HEIGHT / 2));
			sentryPoint.add(new Point(center.x + offset, center.y + CHAMBER_HEIGHT / 2));

			sentryPoint.add(new Point(center.x - CHAMBER_WIDTH / 2, center.y + offset));
			sentryPoint.add(new Point(center.x + CHAMBER_WIDTH / 2, center.y + offset));
		}

		for (Point p : sentryPoint) {
			int sentryCell = level.pointToCell(p);
			TempleGuard.Sentry sentry = new TempleGuard.Sentry();
			sentry.pos = sentryCell;
			sentry.initialChargeDelay = sentry.curChargeDelay = 3f + 0.1f;
			level.mobs.add( sentry );
		}

	}
}
