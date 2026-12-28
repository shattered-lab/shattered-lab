/*
 * Shattered Lab, content pack "Experienced: treasure & curiosities".
 * Clayball: from Experienced Pixel Dungeon (TrashboxBobylev, GPLv3, based on Shattered Pixel Dungeon).
 * Thrown weapon: everything in sight of where it lands, but the thrower, starts to take deferred damage of ten times its max health. Bosses resist (a change from the fork).
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.loot;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Point;

import java.util.ArrayList;

public class Clayball extends MissileWeapon {

	{
		image = LootSheet.CLAYBALL;
		hitSound = Assets.Sounds.HIT;
		hitSoundPitch = 1.1f;

		bones = false;

		tier = 1;
		baseUses = 1;
		sticky = false;
	}

	@Override
	public int value() {
		return 826 * quantity;
	}

	//the clay is used up by the throw, wherever it lands
	@Override
	protected void onThrow(int cell) {
		if (Dungeon.level.pit[cell]) {
			super.onThrow(cell);
			return;
		}

		Dungeon.level.pressCell(cell);

		ArrayList<Char> targets = new ArrayList<>();
		if (Actor.findChar(cell) != null) targets.add(Actor.findChar(cell));

		boolean[] FOV = new boolean[Dungeon.level.length()];
		Point c = Dungeon.level.cellToPoint(cell);
		ShadowCaster.castShadow(c.x, c.y, Dungeon.level.width(), FOV, Dungeon.level.losBlocking, 8);

		for (int i = 0; i < FOV.length; i++) {
			if (FOV[i]) {
				if (Dungeon.level.heroFOV[i] && !Dungeon.level.solid[i]) {
					Splash.at(i, 0x838d99, 25);
				}
				Char ch = Actor.findChar(i);
				if (ch != null && !targets.contains(ch)) {
					targets.add(ch);
				}
			}
		}

		for (Char target : targets) {
			if (Party.isHero(target) || target.alignment == Char.Alignment.ALLY) continue;
			if (target.properties().contains(Char.Property.BOSS)
					|| target.properties().contains(Char.Property.MINIBOSS)) continue;
			Viscosity.DeferedDamage dmg = Buff.affect(target, Viscosity.DeferedDamage.class);
			if (dmg != null) {
				dmg.extend(target.HT * 10f);
			}
		}

		WandOfBlastWave.BlastWave.blast(cell);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
	}
}
