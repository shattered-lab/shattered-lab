/*
 * Shattered Lab, content pack "Antiworld: bonus floors".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The pack: the Antiworld door in the Library (branch 14) and the fork's two bonus floors behind it, the
 * Settling Tanks (branch 15) and the Pulsating Place (branch 16), with their monsters, hazards and statuses.
 * In the fork the Settling Tanks open on sewers 5 after Goo once Yog has been beaten in some run, and the
 * Pulsating Place on city 20 once the Barber has been; here the door offers both while the pack is on.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.bonus;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class AntiworldBonus extends ContentPack {

	public static final String ID = "antiworld_bonus";

	static {
		//registers item sheet slot 57 with the pack
		int ignored = BonusSheet.SEALED_BUBBLE;
	}

	@Override
	public String id(){
		return ID;
	}

	@Override
	public Image icon(){
		return new Image( BonusMobSprite.DIR + "drowned_rat.png", 0, 0, 16, 16 );
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add( new LibraryCatalog.Section( "sec_items" ).rowOf( SealedBubble.class ) );
		return out;
	}

	//the bestiary: the hostile ones (the snails and the phagocyte are neutral; they live on their floors only)
	@Override
	public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>( Arrays.asList(
				BonusMobs.DrownedRat.class,
				BonusMobs.GnollSkeleton.class,
				BonusMobs.SewageSlime.class,
				BonusMobs.Leukocyte.class,
				BonusMobs.RedCell.class,
				BonusMobs.ATP.class,
				BonusMobs.Virus.class
		) );
	}

	@Override
	public ArrayList<Branch> branches(){
		ArrayList<Branch> out = new ArrayList<>();
		out.add( new AntiworldDoor() );
		out.add( new BonusBranch.Tanks() );
		out.add( new BonusBranch.Pulsating() );
		return out;
	}

	//HackCheats.onLevelSwitch (from Dungeon.switchLevel): emotional damage strikes on a descent or a fall,
	//as in the fork's Dungeon.switchLevel. Nothing happens and nothing random is drawn without the buff.
	public static void onLevelSwitch( Level level ){
		if (InterlevelScene.mode != InterlevelScene.Mode.DESCEND && InterlevelScene.mode != InterlevelScene.Mode.FALL) return;
		Party.forEach( h -> {
			BonusBuffs.EmotionalDamage harm = h.buff( BonusBuffs.EmotionalDamage.class );
			if (harm != null) harm.onDescent();
		} );
	}
}
