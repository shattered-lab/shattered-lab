/*
 * Shattered Lab, content pack "Summoning: staffs".
 * Ported from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon
 * (items/weapon/melee/staffs/MinionBalanceTable.java). Numbers as in the fork; the rows of the minions that
 * are not ported (Gaster Blaster, Hacatu, the Dog Breeding talent) are left out.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

//per rank I / II / III of a staff: minion HP, damage min-max, attunement cost
public enum MinionBalanceTable {
	FROGGIT(15, 3, 8, 1.0f,
			20, 4, 9, 1.5f,
			25, 6, 11, 2.0f),
	GREY_RAT(35, 5, 12, 1.5f,
			23, 10, 16, 1.5f,
			12, 15, 25, 1.5f),
	SLIME(20, 1, 5, 1.0f,
			30, 0, 3, 1.5f,
			32, 0, 0, 2.0f),
	SHEEP(50, 0, 1, 1f,
			50, 0, 1, 2f,
			50, 0, 1, 3f),
	SKELETON(90, 5, 10, 1.0f,
			45, 6, 15, 1.0f,
			20, 7, 20, 1.0f),
	GNOLL_HUNTER(25, 6, 12, 1.0f,
			40, 7, 12, 2.0f,
			66, 9, 12, 5.0f),
	CHICKEN(2, 4, 8, 0.25f,
			2, 3, 6, 0.5f,
			2, 1, 4, 1.0f),
	MAGIC_MISSILE(85, 12, 24, 1.0f,
			125, 12, 24, 3.0f,
			160, 12, 24, 5.0f),
	FROST_ELEMENTAL(70, 18, 30, 1.5f,
			92, 23, 40, 2.0f,
			123, 28, 50, 3.0f),
	WIZARD(35, 4, 15, 2f,
			28, 2, 8, 1.5f,
			19, 0, 5, 0.75f),
	DARK_ROSE(45, 15, 26, 1.5f,
			110, 20, 32, 2.5f,
			10, 7, 10, 1.0f),
	ROBOT(120, 25, 50, 1.5f,
			175, 30, 55, 2.5f,
			225, 35, 60, 4.25f),
	GOO(45, 20, 35, 1.75f,
			55, 15, 26, 3f,
			65, 8, 17, 5f),
	IMP_QUEEN(200, 12, 30, 3.0f,
			300, 8, 23, 3.5f,
			400, 5, 12, 4.0f);

	public final int[] hp, min, max;
	public final float[] att;

	MinionBalanceTable(int hp1, int min1, int max1, float att1,
	                   int hp2, int min2, int max2, float att2,
	                   int hp3, int min3, int max3, float att3){
		hp = new int[]{hp1, hp2, hp3};
		min = new int[]{min1, min2, min3};
		max = new int[]{max1, max2, max3};
		att = new float[]{att1, att2, att3};
	}
}
