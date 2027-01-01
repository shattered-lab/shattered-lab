/*
 * Shattered Lab, content pack "Antiworld: Archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * LoreFixture: what stands in the strange rooms (LoreRoom), the three golden statues of the memory and the red
 * spikes of the Archaeologist's quest. Things to read or touch: nothing hurts or moves them.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;

public class LoreFixture extends NPC {

	public static final int TABLET = 0, PILGRIM = 1, TERMINAL = 2, RACK = 3, GOLD_STATUE = 4, NOTE = 5, MEMORY_STATUE = 6, RED_SPIKE = 7;
	private static final String[] KEYS = {"tablet", "pilgrim", "terminal", "rack", "statue", "note", "memory", "spike"};

	//the fork's records 18 to 35, the later of its two periods
	public static final int TABLETS = 18;

	public int kind, number, left, top, right, bottom;
	public boolean activated;

	{
		spriteClass = Art.class;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.OBJECT);
	}

	public LoreFixture(){}

	public LoreFixture(int kind, int number){
		this.kind = kind;
		this.number = number;
	}

	public boolean insideRoom(Level l, int c){
		int x = c % l.width(), y = c / l.width();
		return kind <= NOTE && x > left && x < right && y > top && y < bottom;
	}

	private String msg(String key){
		return Messages.get(LoreFixture.class, key);
	}

	@Override
	public String name(){
		return msg(KEYS[kind]);
	}

	@Override
	public String description(){
		return msg(KEYS[kind] + "_desc");
	}

	public static String tablet(int number){
		return new JsonReader().parse(Gdx.files.internal(ArchaeologistSheet.PROPHECY)).getString(number);
	}

	@Override
	public boolean interact(Char ch){
		if (!(ch instanceof Hero)) return true;
		final Hero h = (Hero) ch;
		Game.runOnRenderThread(() -> {
			if (kind == MEMORY_STATUE || kind == RED_SPIKE){
				GameScene.show(new WndOptions(Messages.titleCase(name()), description(), msg("touch"), msg("leave")){
					@Override
					protected void onSelect(int index){
						if (index == 0) ArchaeologyQuest.touch(h, LoreFixture.this);
					}
				});
			} else if (kind == TABLET){
				GameScene.show(new WndAncientInscription(Messages.titleCase(name()), tablet(number)));
			} else if (kind == TERMINAL){
				GameScene.show(new WndMessage(msg("log_" + number)));
			} else {
				GameScene.show(new WndMessage(description()));
			}
		});
		return true;
	}

	@Override public boolean isInvulnerable(Class effect){ return true; }
	@Override public void damage(int dmg, Object source){}
	@Override public void die(Object cause){}
	@Override public boolean reset(){ return true; }

	@Override
	protected boolean act(){
		spend(TICK);
		return true;
	}

	public void refreshSprite(){
		if (sprite instanceof Art) ((Art) sprite).refresh(this);
	}

	//the spikes go once one of them has been touched
	public void vanish(){
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public void storeInBundle(Bundle b){
		super.storeInBundle(b);
		b.put("kind", kind);
		b.put("number", number);
		b.put("bounds", new int[]{left, top, right, bottom});
		b.put("activated", activated);
	}

	@Override
	public void restoreFromBundle(Bundle b){
		super.restoreFromBundle(b);
		kind = b.getInt("kind");
		number = b.getInt("number");
		int[] a = b.getIntArray("bounds");
		if (a != null && a.length == 4){
			left = a[0];
			top = a[1];
			right = a[2];
			bottom = a[3];
		}
		activated = b.getBoolean("activated");
	}

	public static class Art extends MobSprite {

		public Art(){
			texture(ArchaeologistSheet.LORE_FIXTURES);
			refresh(null);
		}

		void refresh(LoreFixture f){
			TextureFilm film = new TextureFilm(texture, 16, 16);
			idle = new Animation(1, true);
			idle.frames(film, f == null ? 0 : f.kind);
			run = idle.clone();
			attack = idle.clone();
			die = idle.clone();
			play(idle);
			if (f != null && f.activated) hardlight(0x887744);
			else resetColor();
		}

		@Override
		public void link(Char ch){
			super.link(ch);
			refresh((LoreFixture) ch);
		}
	}
}
