/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * Choco: her present for the hero has run away into the forest. Who brings it back may choose one of two thanks.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.PhaseShift;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;

public class Choco extends NPC {

	{
		spriteClass = Look.class;
		properties.add( Property.IMMOVABLE );
	}

	@Override public int defenseSkill( Char enemy ){ return INFINITE_EVASION; }
	@Override public void damage( int dmg, Object src ){}
	@Override public boolean add( Buff buff ){ return false; }
	@Override public boolean reset(){ return true; }

	@Override
	public boolean interact( Char c ){
		sprite.turnTo( pos, c.pos );
		if (c instanceof Hero){
			final Hero hero = (Hero) c;
			Game.runOnRenderThread( () -> talk( hero ) );
		}
		return true;
	}

	private void talk( Hero hero ){
		GiftQuest q = GiftQuest.get();
		ChrisGiftItem gift = hero.belongings.getItem( ChrisGiftItem.class );
		if (q == null || !q.accepted()){
			GameScene.show( new WndOptions( portrait(), Messages.titleCase( name() ), Messages.get( this, "ask" ), Messages.get( this, "accept" ), Messages.get( this, "decline" ) ){
				@Override
				protected void onSelect( int index ){
					if (index != 0) return;
					GiftQuest.start();
					say( "hint" );
				}
			} );
		} else if (q.rewarded()) say( "farewell" );
		else if (gift != null){
			GameScene.show( new WndOptions( portrait(), Messages.titleCase( name() ), Messages.get( this, "thanks", hero.name() ), Messages.get( this, "energy" ), Messages.get( this, "phase" ) ){
				@Override
				protected void onSelect( int index ){ reward( hero, index == 0 ); }
				@Override
				public void onBackPressed(){}
			} );
		} else say( q.opened() ? "opened" : "hint" );
	}

	public void reward( Hero hero, boolean energy ){
		GiftQuest q = GiftQuest.get();
		ChrisGiftItem gift = hero.belongings.getItem( ChrisGiftItem.class );
		if (q == null || q.rewarded() || gift == null) return;
		gift.detach( hero.belongings.backpack );
		q.finish();
		if (energy){
			Dungeon.energy += 10;
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			hero.sprite.emitter().burst( Speck.factory( Speck.LIGHT ), 6 );
		} else {
			Item phase = new PhaseShift().quantity( 2 );
			if (!phase.doPickUp( hero )) Dungeon.level.drop( phase, hero.pos ).sprite.drop();
		}
		say( "farewell" );
	}

	private void say( String key ){
		GameScene.show( new WndTitledMessage( portrait(), Messages.titleCase( name() ), Messages.get( this, key ) ) );
	}

	private static Image portrait(){ return new Image( MagicLingChristmas.DIR + "choco_portrait.png" ); }

	public static class Look extends MobSprite {
		public Look(){
			texture( MagicLingChristmas.DIR + "choco.png" );
			TextureFilm film = new TextureFilm( texture, 16, 16 );
			idle = new Animation( 3, true );
			idle.frames( film, 0, 0, 0, 1, 0, 0, 0, 1, 0 );
			run = idle.clone();
			attack = idle.clone();
			die = idle.clone();
			play( idle );
		}
	}
}
