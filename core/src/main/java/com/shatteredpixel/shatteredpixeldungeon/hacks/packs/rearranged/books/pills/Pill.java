/*
 * Shattered Lab, content pack "Re-ARranged: spellbooks & pills".
 * Pill: from Re-ARranged Pixel Dungeon (Hoto-Mocha, GPLv3), based on ARranged Pixel Dungeon.
 * A stackable one-use item with a fixed look that is always known. The fork let only its Medic class throw
 * pills at creatures; here any hero can: a thrown pill takes effect on the creature it hits (and falls to
 * the floor otherwise). It makes pills from potions in alchemy; that is not available here.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.books.pills;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class Pill extends Item {

	public static final String AC_USE = "USE";

	private static final float TIME_TO_USE = 1f;

	//true if the pill does something else to a creature that is not the hero
	protected boolean enemyAlternative = false;

	//a pill that only does harm to whoever takes it asks for confirmation
	protected boolean dangerous = false;

	{
		stackable = true;
		defaultAction = AC_USE;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);
		if (action.equals(AC_USE)) {
			if (dangerous) {
				GameScene.show(new WndOptions(new ItemSprite(this),
						Messages.get(Pill.class, "harmful"),
						Messages.get(Pill.class, "sure_take"),
						Messages.get(Pill.class, "yes"), Messages.get(Pill.class, "no")) {
					@Override
					protected void onSelect( int index ) {
						if (index == 0) apply(hero);
					}
				});
			} else {
				apply(hero);
			}
		}
	}

	public void apply( Hero hero ) {
		detach(hero.belongings.backpack);
		hero.spendAndNext(hero.heroClass == com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.MEDIC ? 0 : TIME_TO_USE); //SHD: the Medic (pack rearranged_medic) takes pills instantly
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		hero.sprite.operate(hero.pos);
		useEffect(hero);
	}

	@Override
	protected void onThrow( int cell ) {
		Char target = Actor.findChar(cell);
		if (Dungeon.level.pit[cell] || target == null || cell == curUser.pos) {
			super.onThrow(cell);
		} else {
			useEffect(target);
			Invisibility.dispel();
		}
	}

	//what the pill does to whoever it is used on: the hero who took it or a creature it was thrown at
	public void useEffect( Char appliedCh ) {
		Catalog.countUse(getClass());
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (enemyAlternative) {
			desc += "\n\n" + Messages.get(this, "enemy_desc");
		}
		return desc + "\n\n" + Messages.get(Pill.class, "throw_desc");
	}

	@Override
	public int value() {
		return 15 * quantity;
	}

	@Override
	public int energyVal() {
		return 3 * quantity;
	}
}
