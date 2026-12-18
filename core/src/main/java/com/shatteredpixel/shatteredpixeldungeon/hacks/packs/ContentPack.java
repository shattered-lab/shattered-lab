/*
 * Shattered Lab
 * A content pack: items and monsters ported from another Pixel Dungeon mod.
 *
 * Pack code is always compiled in, so saves that hold its items keep loading; the pack's switch
 * (Packs, Lab grimoire > Content packs) only decides whether its content is offered: in its
 * library catalog, in item search and in the bestiary.
 *
 * A pack lives in hacks/packs/<id>/ with its classes, its own sprite sheet (PackSheet) and its own
 * message bundle (messages/packs/<id>.properties, _ru, _uk). Its texts are keyed by class, as in
 * the rest of the game: Messages.get(this, "title") in the pack class reads
 * hacks.packs.<id>.<packclass>.title.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.hacks.LibraryCatalog;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public abstract class ContentPack {

	//stable id, used in settings keys; never change it once released
	public abstract String id();

	public java.util.List<Recipe> recipes(){
		return java.util.Collections.emptyList();
	}

	public boolean usableInRecipe(Item item){
		return false;
	}

	//icon for the pack list
	public abstract Image icon();

	//catalog sections, built like the library's (LibraryCatalog.Section)
	public abstract ArrayList<LibraryCatalog.Section> sections();

	//Working traps to demonstrate in the Library. Each has a localized "sign" key.
	public java.util.List<Class<? extends Trap>> libraryTraps(){
		return java.util.Collections.emptyList();
	}

	//Extra wells for the Library garden. Plant seeds are picked up from sections automatically.
	public java.util.List<Class<? extends com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater>> libraryWells(){
		return java.util.Collections.emptyList();
	}

	//monsters this pack adds to the bestiary
	public ArrayList<Class<? extends Mob>> mobs(){
		return new ArrayList<>();
	}

	//items that can drop in the dungeon when the run has the "pack loot" rule (PackLoot)
	public ArrayList<Loot> loot(){
		return new ArrayList<>();
	}

	//enchantments, glyphs and curses that random rolls can give when the run has the "pack loot" rule
	public ArrayList<Magic> magic(){
		return new ArrayList<>();
	}

	//monsters that can spawn in the dungeon when the run has the "pack monsters" rule (PackMobs)
	public ArrayList<Spawn> spawns(){
		return new ArrayList<>();
	}

	//gameplay rules of this pack, offered when a new run starts (ModRules)
	public ArrayList<ModRule> rules(){
		return new ArrayList<>();
	}

	//a ready-made gear set of this pack for the cheat menu's kits (WndKits), or null for none. Made anew each
	//call; the first item is the kit's icon. Its name is the pack bundle's "kit" key.
	public ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> kit(){
		return null;
	}

	public String kitName(){
		return Messages.get(this, "kit");
	}

	//levels of this pack that hang off the dungeon (hacks/branches/Branch): each has its own branch id and,
	//while the pack is on, a gate in the Library. Read once, when the game first needs a branch.
	public ArrayList<com.shatteredpixel.shatteredpixeldungeon.hacks.branches.Branch> branches(){
		return new ArrayList<>();
	}

	//hero classes this pack adds (classes/PackClass). While the pack is off they are not offered at hero
	//select; saves of them keep loading and playing.
	public ArrayList<com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClass> heroClasses(){
		return new ArrayList<>();
	}

	//its message bundle, an assets path without extension; packs from one mod can share one
	public String messages(){
		return "messages/packs/" + id();
	}

	public String title(){
		return Messages.get(this, "title");
	}

	public String desc(){
		return Messages.get(this, "desc");
	}

	//who made the content (the source mod and the mods it took it from)
	public String credits(){
		return Messages.get(this, "credits");
	}

	public int itemCount(){
		int n = 0;
		for (LibraryCatalog.Section s : sections()){
			for (ArrayList<LibraryCatalog.Maker> row : s.rows) n += row.size();
		}
		return n;
	}

	//an item that can replace a regular drop of a category. Weight 1 makes it about as common as one
	//regular item of that category. For ARMOR, tier is the armor tier (1-5) it stands in for; for
	//weapons pick the category of the tier (WEP_T1..WEP_T5, MIS_T1..MIS_T5).
	//An item of no category's kind (not a Potion, Scroll, Wand...) uses anywhere(): it can lie on any
	//floor among the regular items, about as often as one kind of potion with weight 1.
	//from(depth) keeps an item off the floors above that depth (e.g. strong items off the first floors).
	public static class Loot {

		public static Loot anywhere(Class<? extends Item> item){
			return new Loot(null, item, 1f, 0);
		}

		public static Loot anywhere(Class<? extends Item> item, float weight){
			return new Loot(null, item, weight, 0);
		}

		public final Generator.Category category;
		public final Class<? extends Item> item;
		public final float weight;
		public final int tier;
		//the first floor it can drop on (0: any)
		public final int minDepth;

		public Loot(Generator.Category category, Class<? extends Item> item){
			this(category, item, 1f, 0);
		}

		public Loot(Generator.Category category, Class<? extends Item> item, float weight, int tier){
			this(category, item, weight, tier, 0);
		}

		public Loot(Generator.Category category, Class<? extends Item> item, float weight, int tier, int minDepth){
			this.category = category;
			this.item = item;
			this.weight = weight;
			this.tier = tier;
			this.minDepth = minDepth;
		}

		//the same loot, but only from this floor down
		public Loot from(int depth){
			return new Loot(category, item, weight, tier, depth);
		}

		//whether it can drop on this floor
		public boolean dropsAt(int depth){
			return depth >= minDepth;
		}
	}

	//a monster that can take the place of a regular one on floors minDepth..maxDepth
	//With a parent it is a rare variant of that monster instead: each place of the parent in a floor's spawn
	//rotation may become this monster (PackMobs). The parent can be a game monster or a pack monster.
	public static class Spawn {
		public final Class<? extends Mob> mob;
		public final int minDepth, maxDepth;
		public final float chance;
		//null for a monster that takes any place
		public final Class<? extends Mob> parent;

		public Spawn(Class<? extends Mob> mob, int minDepth, int maxDepth){
			this(mob, minDepth, maxDepth, 0.25f);
		}

		//chance: how likely the monster takes a place in a floor's spawn rotation
		public Spawn(Class<? extends Mob> mob, int minDepth, int maxDepth, float chance){
			this(mob, null, minDepth, maxDepth, chance);
		}

		//a variant of parent: chance is per place of the parent in the rotation (the game's own rare variants,
		//e.g. the albino rat, use 1/50)
		public Spawn(Class<? extends Mob> mob, Class<? extends Mob> parent, int minDepth, int maxDepth, float chance){
			this.mob = mob;
			this.parent = parent;
			this.minDepth = minDepth;
			this.maxDepth = maxDepth;
			this.chance = chance;
		}
	}

	//a weapon enchantment or curse (Weapon.Enchantment) or an armor glyph or curse (Armor.Glyph), and the
	//pool it joins: COMMON, UNCOMMON or RARE for good ones (as in Weapon.Enchantment.common etc.), CURSE
	public static class Magic {
		public static final int COMMON = 0, UNCOMMON = 1, RARE = 2, CURSE = 3;

		public final Class<?> magic;
		public final int rarity;

		public Magic(Class<?> magic, int rarity){
			this.magic = magic;
			this.rarity = rarity;
		}
	}
}
