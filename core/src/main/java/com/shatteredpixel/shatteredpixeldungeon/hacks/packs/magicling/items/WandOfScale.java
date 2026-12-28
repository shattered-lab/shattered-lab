/*
 * Shattered Lab, content pack "Magic Ling: items".
 * WandOfScale: from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), a fork of Shattered Pixel Dungeon.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a cone of fear and storm cloud. Fork numbers except the maximum damage: 2*lvl was below the minimum at +0
public class WandOfScale extends DamageWand {

	{
		image = MLItemSheet.WAND_SCALE;
		collisionProperties = Ballistica.STOP_SOLID;
	}

	private ConeAOE cone;

	//1x/2x/3x damage
	public int min(int lvl){
		return (1 + lvl) * chargesPerCast();
	}

	public int max(int lvl){
		return (2 + 2 * lvl) * chargesPerCast();
	}

	private ConeAOE makeCone(Ballistica bolt){
		int maxDist = 2 + 2 * chargesPerCast();
		return new ConeAOE(bolt, maxDist, 30 + 40 * chargesPerCast(), collisionProperties | Ballistica.STOP_TARGET);
	}

	@Override
	public void onZap(Ballistica bolt) {
		if (cone == null) cone = makeCone(bolt);
		ArrayList<Char> affectedChars = new ArrayList<>();
		for (int cell : cone.cells){
			if (cell == bolt.sourcePos || com.shatteredpixel.shatteredpixeldungeon.coop.CoopRules.spared(curUser, Actor.findChar(cell))) continue;
			if (!Dungeon.level.adjacent(bolt.sourcePos, cell) || Dungeon.level.flamable[cell]){
				GameScene.add(Blob.seed(cell, 4 + chargesPerCast(), StormCloud.class));
			}
			Char ch = Actor.findChar(cell);
			if (ch != null) affectedChars.add(ch);
		}
		int charges = chargesPerCast();
		for (Char ch : affectedChars){
			wandProc(ch, charges);
			ch.damage(damageRoll(), this);
			if (ch.isAlive()){
				Buff.affect(ch, Terror.class, 4 + buffedLvl()).object = curUser.id();
				if (charges == 2) Buff.affect(ch, Cripple.class, 4f);
				else if (charges >= 3) Buff.affect(ch, Paralysis.class, 4f);
			}
		}
		cone = null;
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		Buff.affect(defender, Bleeding.class).set(4 + staff.buffedLvl());
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		int maxDist = 2 + 2 * chargesPerCast();
		int dist = Math.min(bolt.dist, maxDist);
		cone = makeCone(bolt);
		for (Ballistica ray : cone.rays){
			((MagicMissile) curUser.sprite.parent.recycle(MagicMissile.class)).reset(
					MagicMissile.SHAMAN_BLUE, curUser.sprite, ray.path.get(ray.dist), null);
		}
		MagicMissile.boltFromChar(curUser.sprite.parent, MagicMissile.FIRE_CONE, curUser.sprite,
				bolt.path.get(dist / 2), callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
	}

	//consumes 30% of the current charges, rounded up, at least one
	@Override
	public int chargesPerCast() {
		return Math.max(1, (int) Math.ceil(curCharges * 0.3f));
	}

	@Override
	public String statsDesc() {
		if (levelKnown) return Messages.get(this, "stats_desc", chargesPerCast(), min(), max());
		else return Messages.get(this, "stats_desc", chargesPerCast(), min(0), max(0));
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0x00EEEE);
		particle.am = 0.5f;
		particle.setLifespan(0.6f);
		particle.acc.set(0, -40);
		particle.setSize(0f, 3f);
		particle.shuffleXY(1.5f);
	}
}
