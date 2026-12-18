// The run's Blackjack tokens (TcState.tokens), shown as a hero buff: the fork shows them in its currency bar
// (tcpd/ui/TCPDCurrencyIndicator.kt). The icon is the fork's small token icon (interfaces/icons_TCPD.png) in the
// buff bar and the token item sprite in the buff window.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blackjack;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcSheet;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcState;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui.TcIcons;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class TokenPurse extends Buff {

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	@Override
	public boolean act(){
		diactivate();
		return true;
	}

	//a vanilla number so the buff bar shows it; tintIcon then puts the token picture on the icon
	@Override
	public int icon(){
		return BuffIndicator.UPGRADE;
	}

	@Override
	public void tintIcon(Image icon){
		icon.resetColor();
		if (icon.width() > BuffIndicator.SIZE_SMALL){
			icon.texture(TcSheet.SHEET.asset);
			int[] r = {0, 0, 16, 16};
			icon.frame(icon.texture.uvRect(r[0], r[1], r[0] + r[2], r[1] + r[3]));
		} else {
			icon.texture(TcIcons.ASSET);
			int[] r = TcIcons.TOKEN_SMALL;
			icon.frame(icon.texture.uvRect(r[0], r[1], r[0] + r[2], r[1] + r[3]));
		}
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString(TcState.tokens);
	}

	@Override
	public String name(){
		return Messages.get(this, "name");
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", TcState.tokens);
	}
}
