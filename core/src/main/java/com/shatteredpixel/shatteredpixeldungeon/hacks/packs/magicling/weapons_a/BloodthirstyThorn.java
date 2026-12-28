/*
 * Shattered Lab, content pack "Magic Ling: weapons I".
 * BloodthirstyThorn: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3).
 * Unique (library only). Cannot be upgraded by scrolls: the wielder pricks themselves to feed it, up to +10. Blows bleed and terrify;
 * at +10 it also drinks life. The fork's chalice alchemy and rose shield check are left out. Tier 6 in the fork, tier 5 here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_a;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;

public class BloodthirstyThorn extends MLWeapon {

	public static final String AC_PRICK = "PRICK";
	public static final int LEVEL_CAP = 10;

	{
		image = MLSheet.BLOOD_DIR;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.9f;
		ACC = 1.75f;
		tier = 5;
	}

	@Override
	public int image() {
		return level() >= 5 ? MLSheet.BLOOD_DIED : MLSheet.BLOOD_DIR;
	}

	@Override
	public float accuracyFactor( Char owner, Char target ) {
		float f = super.accuracyFactor( owner, target );
		return level() >= 5 ? f * 1.95f / 1.75f : f;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && level() < LEVEL_CAP && !cursed){
			actions.add( AC_PRICK );
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_PRICK )){
			int damage = 3 * level() * level();
			if (damage > hero.HP * 0.75){
				GameScene.show( new WndOptions( new ItemSprite( this ), Messages.titleCase( name() ),
						Messages.get( this, "prick_warn" ), Messages.get( this, "yes" ), Messages.get( this, "no" ) ) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) prick( Dungeon.hero() );
					}
				} );
			} else {
				prick( hero );
			}
		}
	}

	private void prick( Hero hero ){
		int damage = 3 * level() * level();
		Earthroot.Armor armor = hero.buff( Earthroot.Armor.class );
		if (armor != null) damage = armor.absorb( damage );
		WandOfLivingEarth.RockArmor rockArmor = hero.buff( WandOfLivingEarth.RockArmor.class );
		if (rockArmor != null) damage = rockArmor.absorb( damage );
		damage -= hero.drRoll();
		hero.sprite.operate( hero.pos );
		hero.busy();
		hero.spend( 3f );
		GLog.w( Messages.get( this, "onprick" ) );
		if (damage <= 0){
			damage = 1;
		} else {
			Sample.INSTANCE.play( Assets.Sounds.CURSED );
			hero.sprite.emitter().burst( ShadowParticle.CURSE, 4 + damage / 10 );
		}
		hero.damage( damage, this );
		if (!hero.isAlive()){
			com.shatteredpixel.shatteredpixeldungeon.Dungeon.fail( getClass() );
			GLog.n( Messages.get( this, "ondeath" ) );
		} else {
			upgrade();
		}
		hero.next();
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl * 2;
	}

	@Override
	public int max(int lvl) {
		return 6 + lvl * 4;
	}

	@Override
	public int STRReq(int lvl) {
		int req = 14;
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (level() >= LEVEL_CAP && Random.Float() <= 0.7f){
			int heal = Math.min( attacker.HT - attacker.HP, Math.min( attacker.HT, damage / 5 ) );
			if (heal > 0 && attacker.isAlive()){
				attacker.HP += heal;
				attacker.sprite.showStatus( CharSprite.POSITIVE, "+" + heal );
			}
		}
		if (Random.Float() > 0.45f){
			Buff.affect( defender, Bleeding.class ).set( Math.max( 1, level() ) );
			Buff.affect( defender, Terror.class, Math.max( 1, level() ) );
		}
		return super.proc( attacker, defender, damage );
	}

	@Override
	public String statsInfo() {
		if (isIdentified() && level() >= LEVEL_CAP){
			return Messages.get( this, "stats_desc" ) + Messages.get( this, "stats_descx" );
		} else if (isIdentified() && level() >= 5){
			return Messages.get( this, "stats_desc" );
		}
		return "";
	}

	//+(8+1.5*lvl) damage
	@Override
	protected void duelistAbility( Hero hero, Integer target ){
		Mace.heavyBlowAbility( hero, target, 1, augment.damageFactor( 8 + Math.round( 1.5f*buffedLvl() ) ), this );
	}

	@Override
	public String abilityInfo() {
		return boostInfo( levelKnown ? 8 + Math.round( 1.5f*buffedLvl() ) : 8 );
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return boostStat( level, 8 + Math.round( 1.5f*level ) );
	}
}
