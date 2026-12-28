/*
 * Shattered Lab, content pack "Antiworld: tarot".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * The phantom anarchist's cookbook, from the reversed Hierophant: five casts of the heretic's three basic
 * spells, for any hero. Curse: curses a chosen piece of gear or a wand. Venom: a random harmless cursed wand
 * effect at a visible cell. Devour: damage to an enemy in sight, more the hungrier the hero is (2-5 fed,
 * 5-10 hungry, 10-20 starving). Each cast takes one use and a turn; choosing never spends a use.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tarot;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PhantomCookbook extends Item {

	public static final String AC_CAST = "CAST";
	public static final int CURSE = 0, VENOM = 1, DEVOUR = 2, SPELLS = 3;
	public static final String ICONS = "sprites/packs/antiworld_tarot/cookbook_spells.png";

	private final PhantomUses uses = new PhantomUses();

	{
		image = TarotSheet.COOKBOOK;
		defaultAction = AC_CAST;
		unique = false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public String status(){
		return uses.status();
	}

	@Override
	public ArrayList<String> actions( Hero h ){
		ArrayList<String> a = super.actions( h );
		if (uses.available()) a.add( AC_CAST );
		return a;
	}

	public static Image icon( int id ){
		return new Image( ICONS, 16 * id, 0, 16, 16 );
	}

	private boolean valid( Hero h ){
		return Party.isHero(h) && h.isAlive() && h.ready && h.belongings.contains( this ) && uses.available();
	}

	@Override
	public void execute( final Hero h, String action ){
		super.execute( h, action );
		if (!AC_CAST.equals( action ) || !uses.available() || !h.belongings.contains( this )) return;
		String[] labels = new String[SPELLS];
		for (int id = 0; id < SPELLS; id++) labels[id] = Messages.get( this, "spell" + id ) + " (1)";
		GameScene.show( new WndOptions( name(), status(), labels ){
			@Override
			protected boolean hasIcon( int i ){
				return true;
			}

			@Override
			protected Image getIcon( int i ){
				return icon( i );
			}

			@Override
			protected boolean hasInfo( int i ){
				return true;
			}

			//the information never casts the spell or closes the list
			@Override
			protected void onInfo( int i ){
				GameScene.show( new WndTitledMessage( icon( i ), Messages.get( PhantomCookbook.this, "spell" + i ),
						Messages.get( PhantomCookbook.this, "spell" + i + "_desc" ) + "\n\n" + Messages.get( PhantomCookbook.this, "spell_cost", 1 ) ) );
			}

			@Override
			protected void onSelect( int i ){
				castSpell( h, i );
			}
		} );
	}

	//the curse: a weapon gets a curse enchantment, an armor a curse glyph, anything else just the curse
	public static boolean canCurse( Item i ){
		return (i instanceof EquipableItem || i instanceof Wand) && !i.cursed;
	}

	public static boolean curse( Hero h, Item i ){
		if (!canCurse( i ) || !h.belongings.contains( i )) return false;
		if (i instanceof Weapon) ((Weapon) i).enchant( Weapon.Enchantment.randomCurse() );
		else if (i instanceof Armor) ((Armor) i).inscribe( Armor.Glyph.randomCurse() );
		i.cursed = true;
		i.cursedKnown = true;
		updateQuickslot();
		return true;
	}

	public static int hungerDamage( Hero h ){
		Hunger hunger = h.buff( Hunger.class );
		if (hunger != null && hunger.isStarving()) return Random.NormalIntRange( 10, 20 );
		if (hunger != null && hunger.hunger() >= Hunger.HUNGRY) return Random.NormalIntRange( 5, 10 );
		return Random.NormalIntRange( 2, 5 );
	}

	private void finish( Hero h ){
		if (h.isAlive()){
			h.sprite.operate( h.pos );
			h.spendAndNext( 1f );
		}
	}

	private void castSpell( final Hero h, final int id ){
		if (!valid( h )) return;
		if (id == CURSE){
			GameScene.selectItem( new WndBag.ItemSelector(){
				@Override
				public String textPrompt(){
					return Messages.get( PhantomCookbook.class, "choose_item" );
				}

				@Override
				public boolean itemSelectable( Item i ){
					return canCurse( i );
				}

				@Override
				public void onSelect( Item i ){
					if (i != null && valid( h ) && curse( h, i )){
						uses.spend( PhantomCookbook.this, h );
						finish( h );
					}
				}
			} );
			return;
		}
		GameScene.selectCell( new CellSelector.Listener(){
			@Override
			public String prompt(){
				return Messages.get( PhantomCookbook.class, "choose_target" );
			}

			@Override
			public void onSelect( Integer cell ){
				if (cell == null || !valid( h ) || !Dungeon.level.insideMap( cell ) || cell == h.pos || !Dungeon.level.heroFOV[cell]) return;
				final Ballistica ray = new Ballistica( h.pos, cell, Ballistica.PROJECTILE );
				if (ray.collisionPos.intValue() != cell.intValue()) return;
				Char enemy = Actor.findChar( cell );
				if (id == DEVOUR && (enemy == null || enemy.alignment != Char.Alignment.ENEMY)) return;
				uses.spend( PhantomCookbook.this, h );
				if (id == VENOM){
					final CursedWand.CursedEffect effect = CursedWand.randomValidEffect( PhantomCookbook.this, h, ray, true );
					h.busy();
					h.sprite.zap( cell );
					effect.FX( PhantomCookbook.this, h, ray, new Callback(){
						@Override
						public void call(){
							effect.effect( PhantomCookbook.this, h, ray, true );
							finish( h );
						}
					} );
					return;
				}
				enemy.damage( hungerDamage( h ), PhantomCookbook.this );
				finish( h );
			}
		} );
	}

	@Override
	public void storeInBundle( Bundle b ){
		super.storeInBundle( b );
		uses.store( b );
	}

	@Override
	public void restoreFromBundle( Bundle b ){
		super.restoreFromBundle( b );
		uses.restore( b );
	}
}
