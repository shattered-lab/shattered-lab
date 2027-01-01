/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * ManaPane: how much mana she has, beside the health bar: a small frame under it on phones, at the left edge above the status pane with the large interface.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.ColorMath;

public class ManaPane extends Component {

	private static final int W = 48, H = 6, BAR = 41;

	private Image frame, bar;
	private BitmapText text;
	private String shown = "";
	private float blink;

	/** GameScene.create: for everyone, it shows only while the hero on the screen has mana. */
	public static void attach( GameScene scene, Camera camera, StatusPane status, boolean large ){
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas.XmasLook.attach( scene );
		if (!PackClasses.available( HeroClass.SPELLSWORD ) && !Party.anyHero( h -> MagicPower.of( h ) != null )) return;
		ManaPane pane = new ManaPane();
		pane.camera = camera;
		if (large) pane.setPos( status.left() + 2, status.top() - H - 3 );
		else pane.setPos( status.left() + 30 + StatusPane.heroPaneExtraWidth - 4, status.top() + 9 );
		scene.add( pane );
	}

	/** StatusPane.layout: on phones her buffs are a bit lower, under the mana. */
	public static int room(){
		return Party.local() != null && MagicPower.of( Party.local() ) != null ? 6 : 0;
	}

	@Override
	protected void createChildren(){
		frame = new Image( SpellSheet.DIR + "mana.png", 0, 0, W, H );
		add( frame );
		bar = new Image( SpellSheet.DIR + "mana.png", 0, 8, BAR, 4 );
		add( bar );
		text = new BitmapText( PixelScene.pixelFont );
		text.alpha( 0.75f );
		add( text );
		width = W;
		height = H;
	}

	@Override
	protected void layout(){
		frame.x = x;
		frame.y = y;
		bar.x = x + 5;
		bar.y = y + 1;
		text.scale.set( PixelScene.align( 0.5f ) );
		text.x = x + 6;
		text.y = bar.y + (4 - (text.baseLine() + text.scale.y)) / 2f - 0.001f;
		PixelScene.align( text );
	}

	@Override
	public void update(){
		super.update();
		MagicPower magic = MagicPower.of( Party.local() );
		visible = magic != null;
		if (magic == null) return;
		int now = (int) magic.magic(), max = magic.max();
		bar.scale.x = Math.max( 0f, Math.min( 1f, magic.magic() / max ) );
		String s = now + "/" + max;
		if (!s.equals( shown )){
			shown = s;
			text.text( s );
			text.measure();
			layout();
		}
		if (now < 0.16f * max){
			blink += Game.elapsed;
			text.hardlight( ColorMath.interpolate( 0xECFAFF, 0x14D4E3, (float) (.5 + .5 * Math.sin( blink * 4 )) ) );
		} else {
			blink = 0;
			text.hardlight( 0xECFAFF );
		}
	}
}
