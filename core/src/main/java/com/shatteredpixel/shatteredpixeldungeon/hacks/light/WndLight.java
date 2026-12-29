/*
 * Shattered Lab: the choice of light in the display settings (off, partial, full, dungeon light).
 * See hacks/HackFx for what each of them is.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.light;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.HackFx;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;

public class WndLight extends WndOptions {

	private static final String[] KEYS = { "off", "partial", "full", "dungeon" };

	public WndLight() {
		super( Messages.get( HackFx.class, "lighting" ), Messages.get( HackFx.class, "lighting_desc" ), HackFx.lightingNames() );
	}

	@Override
	protected void onSelect( int index ) {
		HackFx.lighting( index );
		chosen();
	}

	protected void chosen() {
	}

	@Override
	protected boolean hasIcon( int index ) {
		return true;
	}

	@Override
	protected Image getIcon( int index ) {
		return Icons.get( index == HackFx.lighting() ? Icons.CHECKED : Icons.UNCHECKED );
	}

	@Override
	protected boolean hasInfo( int index ) {
		return true;
	}

	@Override
	protected void onInfo( int index ) {
		ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage( Icons.get( Icons.INFO ),
				HackFx.lightingNames()[index], Messages.get( HackFx.class, "lighting_" + KEYS[index] + "_desc" ) ) );
	}
}
