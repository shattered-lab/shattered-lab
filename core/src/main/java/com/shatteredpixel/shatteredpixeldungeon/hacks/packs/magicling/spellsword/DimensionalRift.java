/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * DimensionalRift: through the walls in one step, then a little stopped time. On floors where the game forbids teleporting she can't pass walls with it.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class DimensionalRift extends ArmorAbility {

	{ baseChargeUse = 35f; }

	@Override
	public String targetingPrompt(){ return Messages.get( this, "prompt" ); }

	@Override
	public int targetedPos( Char user, int dst ){ return dst; }

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ){
		if (target == null) return;
		if (hero.rooted){
			PixelScene.shake( 1, 1f );
			GLog.w( Messages.get( this, "no_target" ) );
			return;
		}
		int swift = hero.pointsInTalent( Talent.SWIFT_RIFT ), curved = hero.pointsInTalent( Talent.CURVED_RIFT );
		int far = Math.max( 2, Math.round( hero.speed() * (2f + 0.5f * swift) ) );
		//a sealed fight: no way out of it
		boolean walls = !Dungeon.level.locked && !Dungeon.bossLevel();
		int from = hero.pos;
		int to = landing( hero, target, far, walls );
		Char there = to == from ? null : Actor.findChar( to );
		if (there != null){
			int push = canPush( there ) ? beside( to, from, there ) : -1;
			if (push >= 0){
				there.pos = push;
				if (there.sprite != null) there.sprite.place( push );
				Dungeon.level.occupyCell( there );
			} else {
				to = beside( to, from, hero );
			}
		}
		if (to == from || to < 0){
			GLog.w( Messages.get( this, "no_target" ) );
			return;
		}
		hero.pos = to;
		SpellFx.rift( hero, from, to, swift, curved, hero.pointsInTalent( Talent.KINETIC_CHARGE ) );
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
		Dungeon.level.occupyCell( hero );
		Dungeon.observe();
		GameScene.updateFog();
		Splash.at( to, 0x8A6BFF, 10 );
		Invisibility.dispel();
		armor.charge -= chargeUse( hero );
		armor.updateQuickslot();
		hero.spendAndNext( Actor.TICK );
		//a longer bubble stays as it is
		Swiftthistle.TimeBubble bubble = hero.buff( Swiftthistle.TimeBubble.class );
		if (bubble == null || bubble.left() < 1 + curved) Buff.affect( hero, Swiftthistle.TimeBubble.class ).reset( 1 + curved );
	}

	/** The last free cell on the way, or the cell of the first creature in it. */
	static int landing( Hero hero, int target, int far, boolean walls ){
		Ballistica way = new Ballistica( hero.pos, target, (walls ? 0 : Ballistica.STOP_SOLID) | Ballistica.STOP_CHARS );
		int to = hero.pos;
		for (int i = 1; i < way.path.size() && i <= far; i++){
			int cell = way.path.get( i );
			if (!Dungeon.level.insideMap( cell )) break;
			if (!walls && Dungeon.level.solid[cell]) break;
			//as in the fork she doesn't stop at the chosen cell; here she does
			if (Dungeon.level.passable[cell] || Dungeon.level.avoid[cell] || Actor.findChar( cell ) != null) to = cell;
			if (cell == target || Actor.findChar( cell ) != null) break;
		}
		return to;
	}

	private static boolean canPush( Char ch ){
		return !ch.rooted && !(ch instanceof NPC) && !(ch instanceof Hero) && !Char.hasProp( ch, Char.Property.IMMOVABLE );
	}

	private static int beside( int cell, int not, Char moving ){
		for (int n : PathFinder.NEIGHBOURS8){
			int c = cell + n;
			if (c == not || !Dungeon.level.insideMap( c ) || !Dungeon.level.passable[c] || Actor.findChar( c ) != null) continue;
			if (Char.hasProp( moving, Char.Property.LARGE ) && !Dungeon.level.openSpace[c]) continue;
			return c;
		}
		return -1;
	}

	@Override
	public int icon(){ return SpellSheet.ICON_RIFT; }

	@Override
	public Talent[] talents(){
		return new Talent[]{ Talent.SWIFT_RIFT, Talent.CURVED_RIFT, Talent.KINETIC_CHARGE, Talent.HEROIC_ENERGY };
	}

	/** Kinetic charge: a percent of armor charge for every 25, 23, 20 or 18 steps. */
	public static class Kinetic extends CounterBuff {
		{ revivePersists = true; }

		static void step( Hero hero ){
			int points = hero.pointsInTalent( Talent.KINETIC_CHARGE );
			if (points <= 0) return;
			Kinetic steps = Buff.count( hero, Kinetic.class, 1 );
			int need = points == 1 ? 25 : points == 2 ? 23 : points == 3 ? 20 : 18;
			if (steps.count() < need) return;
			steps.countDown( need );
			if (!(hero.belongings.armor() instanceof ClassArmor)) return;
			ClassArmor armor = (ClassArmor) hero.belongings.armor();
			if (armor.charge >= 100) return;
			armor.charge = Math.min( 100, armor.charge + 1 );
			armor.updateQuickslot();
			if (hero.sprite != null) hero.sprite.showStatus( 0x66CCEE, "+1%" );
		}
	}
}
