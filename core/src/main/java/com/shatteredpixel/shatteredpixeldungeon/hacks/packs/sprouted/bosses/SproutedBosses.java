/*
 * Shattered Lab, content pack "Sprouted: lairs".
 * From Sprouted Pixel Dungeon by dachhack (GPL-3.0-or-later), a fork of Shattered Pixel Dungeon 0.2.4c.
 *
 * The lairs of three kings, as boss arenas rooms: the Skeleton King with his two hands (room 16), the Crab
 * King with his lightning shell and hermit crabs (room 17) and the Thief King with his shadow bandits (room
 * 18), whose floor falls in to room 19 (ThiefCatchLevel). The boss arenas door in the Library opens them, and
 * so do the kings' trophies (inscribed bone, conch shell, ancient coin) from the main dungeon. With the rule
 * "pack loot" the trophies drop in runs as in the fork, for many kills of the key levels' monsters
 * (LairHooks). The kings drop boss gold and adamantite; the hermit crabs drop golden skeleton keys.
 * Room 20 is Shadow Yog's den (InfestBossLevel), with ten Shadow Yogs; the last drops the Orb of Zot, which
 * becomes an ally turret where it is thrown. The SanChikarah of the key levels pack opens the den too.
 * Room 11 is the Tengu den (TenguDenLevel): Tengu jumps about a loop of caves and calls assassins, and a hidden
 * room holds the rat king's chests. Tengu drops the adamantite ring; his trophy, the hideout key, drops with
 * "pack loot" for many gnoll archer kills once the deepest floor is past 10.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.sprouted.bosses;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class SproutedBosses extends ContentPack {

	public static final String ID = "sprouted_bosses";

	@Override
	public String id() {
		return ID;
	}

	@Override
	public Image icon() {
		return new ItemSprite( new Bone() );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections() {
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_trophies" )
				.rowOf( Bone.class, ConchShell.class, AncientCoin.class, TenguKey.class )
				.rowOf( GoldenSkeletonKey.class, OrbOfZot.class, Palantir.class ) );
		out.add( new LibraryCatalog.Section( "sec_adamant" )
				.rowOf( AdamantWeapon.class, AdamantArmor.class, AdamantRing.class, AdamantWand.class ) );
		return out;
	}

	//the lightning shell and the Orb of Zot's turret are not here: they are no enemies
	@Override
	public ArrayList<Class<? extends Mob>> mobs() {
		ArrayList<Class<? extends Mob>> out = new ArrayList<>();
		out.add( SkeletonKing.class );
		out.add( SkeletonHand1.class );
		out.add( SkeletonHand2.class );
		out.add( CrabKing.class );
		out.add( LairHermitCrab.class );
		out.add( ThiefKing.class );
		out.add( BanditKing.class );
		out.add( ShadowYog.class );
		out.add( TenguDen.class );
		out.add( Zot.class );
		out.add( ZotPhase.class );
		out.add( SproutedGoo.class );
		out.add( SproutedTengu.class );
		out.add( SproutedKing.class );
		out.add( SproutedKing.Undead.class );
		out.add( DwarfKingTomb.class );
		out.add( ClassicYog.class );
		out.add( ClassicYog.RottingFist.class );
		out.add( ClassicYog.BurningFist.class );
		out.add( ClassicYog.InfectingFist.class );
		out.add( ClassicYog.PinningFist.class );
		out.add( ClassicYog.Larva.class );
		out.add( SproutedDM300.class );
		out.add( SproutedTower.class );
		return out;
	}

	@Override
	public ArrayList<ModRule> rules() {
		ArrayList<ModRule> out = new ArrayList<>();
		out.add( new UpgradeLimit() );
		return out;
	}

	@Override
	public ArrayList<Item> kit() {
		ArrayList<Item> k = new ArrayList<>();
		k.add( new Bone() );
		k.add( new ConchShell() );
		k.add( new AncientCoin() );
		k.add( new TenguKey() );
		k.add( new GoldenSkeletonKey().quantity( 3 ) );
		return k;
	}
}
