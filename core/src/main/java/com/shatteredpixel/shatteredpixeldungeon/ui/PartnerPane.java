/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopUI;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.effects.PingMark;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;

import java.util.ArrayList;

/**
 * Compact display of a partner hero in coop: portrait with level, HP and experience bars, buffs.
 * Clicking it shows the partner's details. There is one for each partner, in the order of the players.
 */
public class PartnerPane extends Component {

	public static final int HEIGHT = 18;
	private static final int WIDTH = 82;
	//more of them take less room each, the map stays visible beside them
	private static final int WIDTH_MANY = 64;

	//O outline, G the tick
	private static final String[] DONE = {
			"......OO.",
			".....OGGO",
			"OO..OGGO.",
			"OGOOGGO..",
			"OGGGGO...",
			".OGGO....",
			"..OO....."
	};

	private NinePatch bg;
	private Image avatar;
	private ColorBlock hpBg;
	private ColorBlock hp;
	private ColorBlock shield;
	private ColorBlock expBg;
	private ColorBlock exp;
	//the health in numbers, in the colour of the player
	private BitmapText health;
	private String shownHealth = "";
	private BitmapText level;
	private BuffIndicator buffs;
	private Button info;
	//in the colour of the player: this one has to act now
	private ColorBlock turnGlow;
	private ColorBlock turnBar;
	private Image doneMark;
	private float glow = 0;
	private boolean acts = false, done = false;

	//which of the partners
	private final int number;

	private Hero shown;
	private int lastTier = -1;
	private int lastLvl = -1;
	private boolean away = false;

	public PartnerPane( int number ){
		super();
		this.number = number;
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		bg = Chrome.get( Chrome.Type.TOAST_TR );
		add( bg );

		turnGlow = new ColorBlock( 1, 1, 0xFFFFFFFF );
		turnGlow.alpha( 0 );
		add( turnGlow );
		turnBar = new ColorBlock( 1, 1, 0xFFFFFFFF );
		turnBar.alpha( 0 );
		add( turnBar );

		hpBg = new ColorBlock( 1, 1, 0xFF330000 );
		add( hpBg );
		shield = new ColorBlock( 1, 1, 0xFFBBBBBB );
		add( shield );
		hp = new ColorBlock( 1, 1, 0xFFCC0000 );
		add( hp );

		//the yellow of the experience bar in the status pane
		expBg = new ColorBlock( 1, 1, 0xFF332E00 );
		add( expBg );
		exp = new ColorBlock( 1, 1, 0xFFFFDD44 );
		add( exp );

		health = new BitmapText( PixelScene.pixelFont );
		add( health );

		info = new Button(){
			@Override
			protected void onClick() {
				if (shown != null) {
					if (shown.sprite != null){
						Camera.main.panTo( shown.sprite.center(), 5f );
						//looking at the partner: the own hero's next step doesn't take the camera back
						Camera.main.userMoved = true;
					}
					GameScene.show( new WndHero( shown ) );
				}
			}
		};
		add( info );

		level = new BitmapText( PixelScene.pixelFont );
		level.hardlight( 0xFFFFAA );
		add( level );

		doneMark = new Image( PingMark.pixelArt( "coop_done", DONE, "OG", new int[]{ 0x1A2A1A, 0x55EE55 } ) );
		doneMark.visible = false;
		add( doneMark );

		width = Party.size() > 2 ? WIDTH_MANY : WIDTH;
		height = HEIGHT;
	}

	private void setHero( Hero hero ){
		shown = hero;
		if (avatar != null) avatar.killAndErase();
		avatar = HeroSprite.avatar( hero );
		avatar.scale.set( 0.75f );
		add( avatar );
		lastTier = hero.tier();
		//in front of the new avatar
		remove( level );
		add( level );
		remove( doneMark );
		add( doneMark );
		turnGlow.hardlight( CoopUI.color( hero ) );
		turnBar.hardlight( CoopUI.color( hero ) );
		lastLvl = -1;

		if (buffs == null) {
			buffs = new BuffIndicator( hero, false );
			add( buffs );
		} else {
			buffs.setTarget( hero );
		}

		health.hardlight( CoopUI.color( hero ) );
		away = false;
		showHealth();
		layout();
	}

	/** Online: the game waits for this player, or they have chosen and wait for the others. */
	public void showTurn( ArrayList<Integer> thinking, ArrayList<Integer> decided ){
		int player = shown == null ? -1 : Party.indexOf( shown );
		acts = player >= 0 && thinking.contains( player );
		done = player >= 0 && decided.contains( player );
	}

	private void updateTurn(){
		glow = GameMath.gate( 0, glow + (acts ? 5 : -5) * Game.elapsed, 1 );
		turnGlow.alpha( glow * (0.25f + 0.12f * (float) Math.sin( Game.timeTotal * 4 )) );
		turnBar.alpha( glow );
		doneMark.visible = done;
	}

	//true if the text is wider or narrower than before
	private boolean showHealth(){
		String now = Math.max( 0, shown.HP ) + "/" + shown.HT;
		if (now.equals( shownHealth )) return false;
		boolean resized = now.length() != shownHealth.length();
		shownHealth = now;
		health.text( now );
		health.measure();
		return resized;
	}

	@Override
	protected void layout() {
		super.layout();

		bg.x = x;
		bg.y = y;
		bg.size( width, height );

		turnGlow.x = x + 1;
		turnGlow.y = y + 1;
		turnGlow.size( width - 2, height - 2 );
		turnBar.x = x + width;
		turnBar.y = y + 1;
		turnBar.size( 2, height - 2 );
		doneMark.x = x + width + 1;
		doneMark.y = y + (height - doneMark.height()) / 2f;
		PixelScene.align( doneMark );

		if (avatar != null) {
			avatar.x = x + 2;
			avatar.y = y + (height - avatar.height()) / 2f;
			PixelScene.align( avatar );
		}

		health.x = x + 13;
		health.y = y + 2;
		PixelScene.align( health );

		hpBg.x = hp.x = shield.x = health.x + health.width() + 2;
		hpBg.y = hp.y = shield.y = y + 3;
		hpBg.size( x + width - 3 - hpBg.x, 3 );

		expBg.x = exp.x = hpBg.x;
		expBg.y = exp.y = hpBg.y + 4;
		expBg.size( hpBg.width(), 1 );

		placeLevel();

		if (buffs != null) {
			buffs.setRect( x + 13, y + 8, width - 15, 8 );
		}

		info.setRect( x, y, width, height );
	}

	//bottom right corner of the portrait
	private void placeLevel(){
		level.x = x + 13 - level.width();
		level.y = y + height - level.height() - 1;
		PixelScene.align( level );
	}

	@Override
	public synchronized void update() {
		super.update();

		//everybody but the hero shown in the status pane
		int own = Party.indexOf( Party.local() );
		Hero partner = Party.get( number < own ? number : number + 1 );
		visible = active = partner != null;
		if (partner == null) return;

		if (partner != shown){
			setHero( partner );
		} else if (partner.tier() != lastTier){
			setHero( partner );
		}

		if (showHealth()) layout();
		updateTurn();

		float max = Math.max( 1, partner.HT );
		float hpPercent = Math.max( 0, partner.HP ) / max;
		float shieldPercent = partner.shielding() / max;
		if (hpPercent + shieldPercent > 1){
			float excess = hpPercent + shieldPercent;
			hpPercent /= excess;
			shieldPercent /= excess;
		}
		float barWidth = hpBg.width();
		hp.size( barWidth * hpPercent, 3 );
		shield.size( barWidth * (hpPercent + shieldPercent), 3 );

		exp.size( expBg.width() * Math.min( 1f, partner.exp / (float) Math.max( 1, partner.maxExp() ) ), 1 );
		if (partner.lvl != lastLvl){
			lastLvl = partner.lvl;
			level.text( Integer.toString( lastLvl ) );
			level.measure();
			placeLevel();
		}

		//a player who isn't connected right now is shown in grey
		boolean gone = CoopUI.away( Party.indexOf( partner ) );
		if (gone != away){
			away = gone;
			health.hardlight( gone ? 0x888888 : CoopUI.color( partner ) );
			hp.alpha( gone ? 0.4f : 1f );
		}

		if (gone || partner.isDowned()){
			avatar.tint( 0x000000, 0.6f );
		} else {
			avatar.resetColor();
		}
	}
}
