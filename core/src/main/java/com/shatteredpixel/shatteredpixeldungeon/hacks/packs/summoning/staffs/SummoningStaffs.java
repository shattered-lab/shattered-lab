/*
 * Shattered Lab, content pack "Summoning: staffs", from Summoning Pixel Dungeon by TrashboxBobylev (GPLv3),
 * a fork of Shattered Pixel Dungeon.
 *
 * Summoning staffs and their minions for any hero class, with the fork's attunement (a hero buff here, see
 * Attunement), its minion balance table and its rank window. The minions follow the hero as the game's
 * DirectableAlly does, and a COMMAND action on every staff directs them.
 *
 * Here: froggit, gray rat, sheep, slime, skeleton, gnoll hunter, chicken, magic missile sentry, frost
 * elemental, dwarf wizard, rose wraith, DM-150, goo and imp queen; the scrolls of attunement and of soul energy
 * (with its soul flame), the elixir of attunement, and the mod rule "summoning_attunement". Not ported: the
 * Conjurer class with its mana, spell book, spells and subclasses (and their Undertale and Deltarune art); the
 * Gaster Blaster, Hacatu and Chaos Saber minions (references to other works); the mimic staff (dropped by the
 * fork itself); the Stone of Targeting (the COMMAND action does its job); the elixir's alchemy recipe (packs
 * can't add recipes).
 *
 * Minions are allies, so they are not in mobs(): the bestiary summons hostile monsters.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.summoning.staffs;

import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.SummoningAttunement;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ModRule;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ContentPack;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class SummoningStaffs extends ContentPack {

	@Override
	public String id(){
		return "summoning_staffs";
	}

	@Override
	public Image icon(){
		return new ItemSprite(StaffSheet.GREY_RAT_STAFF);
	}

	@Override
	public ArrayList<LibraryCatalog.Section> sections(){
		ArrayList<LibraryCatalog.Section> out = new ArrayList<>();
		out.add(new LibraryCatalog.Section("sec_t12")
				.rowOf(FroggitStaff.class, GreyRatStaff.class, SheepStaff.class, SlimeStaff.class));
		out.add(new LibraryCatalog.Section("sec_t34")
				.rowOf(SkeletonStaff.class, GnollHunterStaff.class, ChickenStaff.class, MagicMissileStaff.class)
				.rowOf(FrostElementalStaff.class, WizardStaff.class, RoseStaff.class, RoboStaff.class));
		out.add(new LibraryCatalog.Section("sec_t5")
				.rowOf(GooStaff.class, ImpQueenStaff.class));
		out.add(new LibraryCatalog.Section("sec_items")
				.rowOf(ScrollOfAttunement.class, ScrollOfSoulEnergy.class, ElixirOfAttunement.class));
		return out;
	}

	//staffs are no category's kind (not melee weapons): they lie on floors among the regular items, rarer for
	//higher tiers, and stronger tiers only deeper down (Staff.minDepth)
	@Override
	public ArrayList<Loot> loot(){
		ArrayList<Loot> out = new ArrayList<>();
		out.add(staff(FroggitStaff.class, 0.4f));
		out.add(staff(GreyRatStaff.class, 0.3f));
		out.add(staff(SheepStaff.class, 0.3f));
		out.add(staff(SlimeStaff.class, 0.3f));
		out.add(staff(SkeletonStaff.class, 0.25f));
		out.add(staff(GnollHunterStaff.class, 0.25f));
		out.add(staff(ChickenStaff.class, 0.25f));
		out.add(staff(MagicMissileStaff.class, 0.25f));
		out.add(staff(FrostElementalStaff.class, 0.2f));
		out.add(staff(WizardStaff.class, 0.2f));
		out.add(staff(RoseStaff.class, 0.15f));
		out.add(staff(RoboStaff.class, 0.2f));
		out.add(staff(GooStaff.class, 0.15f));
		out.add(staff(ImpQueenStaff.class, 0.12f));
		out.add(Loot.anywhere(ScrollOfAttunement.class, 0.25f));
		out.add(Loot.anywhere(ScrollOfSoulEnergy.class, 0.1f).from(4));
		out.add(Loot.anywhere(ElixirOfAttunement.class, 0.08f).from(6));
		return out;
	}

	private static Loot staff(Class<? extends Staff> cls, float weight){
		return Loot.anywhere(cls, weight).from(Staff.minDepth(Reflection.newInstance(cls).tier));
	}

	@Override
	public ArrayList<ModRule> rules(){
		ArrayList<ModRule> out = new ArrayList<>();
		out.add(new SummoningAttunement());
		return out;
	}

	//the cheat menu's "summoner" kit: rank III staffs of every kind of minion, and attunement items
	@Override
	public ArrayList<Item> kit(){
		ArrayList<Item> k = new ArrayList<>();
		Class<?>[] staffs = {GooStaff.class, FroggitStaff.class, GreyRatStaff.class, SkeletonStaff.class,
				GnollHunterStaff.class, MagicMissileStaff.class, FrostElementalStaff.class, WizardStaff.class,
				RoseStaff.class, ImpQueenStaff.class};
		for (Class<?> c : staffs){
			Staff s = (Staff) Reflection.newInstance(c);
			s.level(2);
			s.cursed = false;
			s.identify(false);
			k.add(s);
		}
		k.add(new ElixirOfAttunement().quantity(5));
		k.add(new ScrollOfAttunement().quantity(5));
		k.add(new ScrollOfSoulEnergy().quantity(3));
		return k;
	}
}
