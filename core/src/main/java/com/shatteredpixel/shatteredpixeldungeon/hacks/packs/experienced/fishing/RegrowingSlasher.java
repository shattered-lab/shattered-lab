/*
 * Shattered Lab, content pack "Experienced: fishing & smithing".
 * RegrowingSlasher: from Experienced Pixel Dungeon by TrashboxBobylev (GPLv3), a fork of Shattered Pixel Dungeon.
  * Heals the wielder and all allies on each strike, or grants barkskin at full health; may trigger plant effects. Its Duelist ability turns visible allies into regrowth spirits.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.experienced.fishing;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.TormentedSpirit;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.plants.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class RegrowingSlasher extends BlacksmithWeapon {

	{
		image = FishingSheet.REGROWING_SLASHER;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;
	}

	static final Class<? extends Plant>[] harmfulPlants = new Class[]{Sorrowmoss.class, Stormvine.class, Firebloom.class, Blindweed.class};
	static final Class<? extends Plant>[] helpfulPlants = new Class[]{Earthroot.class, Mageroyal.class, Starflower.class, Sungrass.class};

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		int heal = Math.max(1, attacker.HT / 150);
		ArrayList<Char> affected = new ArrayList<>();
		for (Char ch: Actor.chars()){
			if (ch.alignment == attacker.alignment && ch.isAlive()){
				affected.add(ch);
			}
		}
		for (Char ch: affected){
			int previousLife = ch.HP;
			ch.HP = Math.min(ch.HP + heal, ch.HT);
			if (Dungeon.level.heroFOV[ch.pos] && ch.sprite != null) {
				ch.sprite.emitter().burst(LeafParticle.GENERAL, 4);
				if (previousLife != ch.HP) {
					ch.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				} else {
					//already healthy: the leaves harden into bark instead
					if (Barkskin.currentLevel(attacker) != heal*5 && attacker.sprite != null)
						attacker.sprite.showStatus(0x8e6629, Integer.toString(heal*5));
					Buff.affect(attacker, Barkskin.class).set(heal*5, affected.size());
				}
			}
		}

		float chance = 0.15f + 0.5f * affected.size();
		if (Random.Float() < chance){
			Plant plant = Reflection.newInstance(Random.element(harmfulPlants));
			if (plant != null) {
				plant.pos = defender.pos;
				plant.activate(defender);
			}
		}
		if (Random.Float() < chance){
			Plant plant = Reflection.newInstance(Random.element(helpfulPlants));
			if (plant != null) {
				plant.pos = attacker.pos;
				plant.activate(attacker);
			}
		}

		return super.proc(attacker, defender, damage);
	}

	@Override
	public int defenseFactor( Char owner ) {
		return 4;	//4 extra defence
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		hero.sprite.operate(hero.pos, () -> {
			ArrayList<Char> affected = new ArrayList<>();
			for (Char ch: Actor.chars()){
				if (ch.alignment == hero.alignment && ch != hero && ch.isAlive() && Dungeon.level.heroFOV[ch.pos]){
					affected.add(ch);
				}
			}
			for (Char ch: affected){
				int pos = ch.pos;
				ch.damage(ch.HT*2, hero);
				if (!ch.isAlive()){
					CellEmitter.get( pos ).burst(LeafParticle.GENERAL, 20);
					CellEmitter.get( pos ).burst( Speck.factory( Speck.STEAM ), 10 );

					hero.HP = Math.min(hero.HP + hero.HT / 10, hero.HT);
					hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 10);
					hero.sprite.emitter().burst(LeafParticle.GENERAL, 8);
					hero.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(hero.HT / 10));

					RegrowthSpirit w = new RegrowthSpirit();
					w.adjustStats( Dungeon.scalingDepth() );
					w.pos = pos;
					w.state = w.HUNTING;
					GameScene.add( w, hero.attackDelay() );
					Dungeon.level.occupyCell(w);

					w.sprite.alpha( 0 );
					w.sprite.parent.add( new AlphaTweener( w.sprite, 1, 0.5f ) );
				}
			}
			hero.sprite.idle();
			hero.spendAndNext(hero.attackDelay());
			afterAbilityUsed(hero);
		});
	}

	//a wraith of nature: 3 HP, loses 1 per hit of a creature and ignores everything else
	public static class RegrowthSpirit extends TormentedSpirit {

		{
			HP = HT = 3;

			spriteClass = RegrowthSpiritSprite.class;

			alignment = Alignment.ALLY;
		}

		@Override
		public void damage(int dmg, Object src) {
			if (src instanceof Char)
				super.damage(1, src);
		}

		@Override
		public void cleanse() {
		}
	}

	public static class RegrowthSpiritSprite extends MobSprite {

		public RegrowthSpiritSprite() {
			super();

			texture( "sprites/packs/experienced_fishing/regrowth_spirit.png" );

			TextureFilm frames = new TextureFilm( texture, 14, 15 );

			idle = new Animation( 5, true );
			idle.frames( frames, 0, 1 );

			run = new Animation( 10, true );
			run.frames( frames, 0, 1 );

			attack = new Animation( 10, false );
			attack.frames( frames, 0, 2, 3 );

			die = new Animation( 8, false );
			die.frames( frames, 0, 4, 5, 6, 7 );

			play( idle );
		}

		@Override
		public int blood() {
			return 0x8833A000;
		}
	}
}
