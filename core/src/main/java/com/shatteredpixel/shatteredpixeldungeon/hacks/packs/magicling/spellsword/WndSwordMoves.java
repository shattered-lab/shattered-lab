/*
 * Shattered Lab, content pack "Magic Ling: the spell swordswoman".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * WndSwordMoves: which move. The fork had seven long texts as buttons; here each move is a row with its price, and its text is behind the info button, or it would not fit on a phone in every language.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.utils.Callback;

public class WndSwordMoves extends Window {

	private static final int WIDTH = 126, ROW = 18, GAP = 1;

	public WndSwordMoves( final Hero hero ){
		final MagicPower magic = MagicPower.of( hero );
		SwordWill will = Buff.affect( hero, SwordWill.class );
		SwordMoves.Cooldowns cooldowns = Buff.affect( hero, SwordMoves.Cooldowns.class );

		IconTitle title = new IconTitle( new HeroIcon( HeroSubClass.ARCANE_SWORD_SAINT ), Messages.titleCase( Messages.get( MagicPower.class, "swordmoves" ) ) );
		title.setRect( 0, 0, WIDTH, 0 );
		add( title );
		RenderedTextBlock have = PixelScene.renderTextBlock( Messages.get( this, "have", (int) will.will(), will.max(), (int) magic.magic(), magic.max() ), 6 );
		have.maxWidth( WIDTH );
		have.setPos( 0, title.bottom() + 2 );
		add( have );

		float y = have.bottom() + 3;
		String iceNo = hero.buff( MagicPower.IceCooldown.class ) != null ? Messages.get( MagicPower.class, "in_cooldown" ) : null;
		row( y, Messages.get( MagicPower.class, "icemagic" ), Messages.get( this, "mana", MagicPower.ICE_COST ),
				Messages.get( MagicPower.class, "icemagic_desc", magic.iceTurns() ),
				iceNo == null && magic.magic() >= MagicPower.ICE_COST, magic::tryIce );
		y += ROW + GAP;
		for (int i = 0; i < SwordMoves.COUNT; i++){
			final int move = i;
			int cost = SwordMoves.cost( hero, move ), left = cooldowns.left( move );
			String price = left > 0 ? Messages.get( this, "cooling", left )
					: move == SwordMoves.ULTIMATE ? Messages.get( this, SwordMoves.ultimate( hero ) ? "active" : "full_will" )
					: move == SwordMoves.ASH ? Messages.get( this, "health" )
					: cost == 0 ? Messages.get( this, "free" ) : Messages.get( this, "mana", cost );
			row( y, Messages.get( SwordMoves.class, "name_" + move ), price, SwordMoves.desc( hero, move ),
					SwordMoves.refusal( hero, move ) == null, () -> SwordMoves.use( hero, move ) );
			y += ROW + GAP;
		}
		resize( WIDTH, (int) y - GAP );
	}

	private void row( float y, final String name, String price, final String text, boolean on, final Callback use ){
		final RedButton button = new RedButton( "" ) {
			@Override
			protected void onClick(){
				hide();
				use.call();
			}
		};
		button.setRect( 0, y, WIDTH - ROW - 1, ROW );
		button.enable( on );
		add( button );
		RenderedTextBlock cost = PixelScene.renderTextBlock( price, 6 );
		cost.hardlight( on ? 0x8FD8FF : 0x888888 );
		cost.setPos( WIDTH - ROW - 4 - cost.width(), y + (ROW - cost.height()) / 2f );
		PixelScene.align( cost );
		add( cost );
		RenderedTextBlock label = PixelScene.renderTextBlock( Messages.titleCase( name ), 7 );
		if (label.width() > cost.left() - 7){
			label = PixelScene.renderTextBlock( Messages.titleCase( name ), 5 );
			label.maxWidth( (int) cost.left() - 7 );
		}
		if (!on) label.hardlight( 0x888888 );
		label.setPos( 4, y + (ROW - label.height()) / 2f );
		PixelScene.align( label );
		add( label );
		IconButton info = new IconButton( Icons.get( Icons.INFO ) ) {
			@Override
			protected void onClick(){
				GameScene.show( new WndTitledMessage( new HeroIcon( HeroSubClass.ARCANE_SWORD_SAINT ), Messages.titleCase( name ), text ) );
			}
		};
		info.setRect( WIDTH - ROW, y, ROW, ROW );
		add( info );
	}
}
