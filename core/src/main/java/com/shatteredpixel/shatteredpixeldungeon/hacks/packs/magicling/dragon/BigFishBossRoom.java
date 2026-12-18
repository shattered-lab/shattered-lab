/* Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon. */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.dragon;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

public class BigFishBossRoom extends SpecialRoom {

	@Override
	public boolean canMerge(Level l, Room other, Point p, int mergeTerrain) {
		return false;
	}

	@Override
	public int minWidth() {
		return 27;
	}

	@Override
	public int minHeight() {
		return 27;
	}

	@Override
	public int maxWidth() {
		return 27;
	}

	@Override
	public int maxHeight() {
		return 27;
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );

		Painter.fillEllipse( level, this, 1 , EMPTY_DECO );

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
			if (door.x == left || door.x == right){
				Painter.drawInside(level, this, door, width()/2, WATER);
			} else {
				Painter.drawInside(level, this, door, height()/2, WATER);
			}
		}

		Painter.fillEllipse( level, this, 3, WATER);

		int centerX = left + width() / 2;
		int centerY = top + height() / 2;

		Painter.set(level, centerX, centerY, WATER);
		CavePainter.drawRectangle(level, new Point(centerX, centerY),3,3, WATER,true, WATER);
		CavePainter.drawRectangle(level, new Point(centerX, centerY),5,5, EMPTY_SP,true, STATUE_SP);

		CavePainter.drawRectangle(level, new Point(centerX, centerY),6,6, WATER,false,0);
		CavePainter.drawRectangle(level, new Point(centerX, centerY),10,11, EMPTY_SP,true, STATUE);

		CavePainter.drawCrossWithOuterFill(level, new Point(centerX, centerY),4, WATER,false,0);

		CavePainter.drawHorizontalLine(level, new Point(centerX-10, centerY),7,EMPTY_SP);

		CavePainter.drawHorizontalLine(level, new Point(centerX+3, centerY),7,EMPTY_SP);

		CavePainter.drawVerticalLine(level, new Point(centerX, centerY+3),7,EMPTY_SP);
		CavePainter.drawVerticalLine(level, new Point(centerX, centerY-10),7,EMPTY_SP);

		Point e = new Point(centerX, centerY);
		int LXDPos = (left + right) - e.x + e.y * level.width();

		PirahaKing n = new PirahaKing();
		n.pos = LXDPos;
		level.mobs.add(n);

	}
}
