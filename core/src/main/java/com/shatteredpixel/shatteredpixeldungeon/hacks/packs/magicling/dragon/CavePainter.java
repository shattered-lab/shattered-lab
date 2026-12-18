/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import static com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter.*;

final class CavePainter {
	public static void drawCircle(Level level, Point center, int radius, int terrain) {
		int cx = center.x;
		int cy = center.y;
		for (int x = cx - radius; x <= cx + radius; x++) {
			for (int y = cy - radius; y <= cy + radius; y++) {
				int dx = x - cx;
				int dy = y - cy;
				if (dx * dx + dy * dy <= radius * radius) {
					Painter.set(level, x, y, terrain);
				}
			}
		}
	}

	public static void drawRectangle(Level level, Point center, int width, int height, int terrain, boolean fillCorners, int cornerTerrain) {
		int left = center.x - width / 2;
		int right = center.x + width / 2;
		int top = center.y - height / 2;
		int bottom = center.y + height / 2;

		fill(level, left, top, width, 1, terrain);
		fill(level, left, bottom, width, 1, terrain);
		fill(level, left, top + 1, 1, height - 2, terrain);
		fill(level, right, top + 1, 1, height - 2, terrain);

		if (fillCorners) {
			set(level, left, top, cornerTerrain);
			set(level, right, top, cornerTerrain);
			set(level, left, bottom, cornerTerrain);
			set(level, right, bottom, cornerTerrain);
		}
	}

	public static void drawCrossWithOuterFill(Level level, Point center, int size, int terrain,boolean pointcenter,int pointterrain) {
		if (pointcenter) set(level, center.x, center.y, pointterrain);

		int left = center.x - size / 2;
		int right = center.x + size / 2;
		int top = center.y - size / 2;
		int bottom = center.y + size / 2;

		set(level, left, center.y, terrain);
		set(level, right, center.y, terrain);
		set(level, center.x, top, terrain);
		set(level, center.x, bottom, terrain);
	}

	public static void drawHorizontalLine(Level level, Point start, int length, int terrain) {
		for (int x = start.x; x <= start.x + length; x++) {
			set(level, x, start.y, terrain);
		}
	}

	public static void drawHorizontalLineWithGaps(Level level, Point start, int length, int terrain) {
		for (int x = start.x; x < start.x + length; x++) {
			if ((x - start.x) % 2 == 0) {
				set(level, x, start.y, terrain);
			}
		}
	}

	public static void drawVerticalLine(Level level, Point start, int length, int terrain) {
		for (int y = start.y; y <= start.y + length; y++) {
			set(level, start.x, y, terrain);
		}
	}
}
