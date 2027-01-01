/*
 * Shattered Lab, content pack "Magic Ling: BZMDR".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * WarnCell: a cell that is about to be hit, in the color of the attack (the fork's ColorTargetedCell). It fades
 * and shrinks in two seconds, or stays until it is told to go.
 * Change from the fork: many cells of one attack are one call, and the other devices of a shared game see them.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.PackFx;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WarnCell extends Image {

	public static final int DANGER = 0xFF4422, WARN = 0xFFAA00, QI_BURST = 0x9400D3, METEOR = 0x5CFFD0;

	//cells that stay until the next call of release (the first round of the last gift, which teaches the rule)
	private static final ArrayList<WarnCell> held = new ArrayList<>();

	private final float fade;
	private boolean stays;
	private float left = 1f;

	private WarnCell( int pos, int color, float fade, boolean stays ){
		super( Icons.get( Icons.TARGET ) );
		hardlight( color );
		origin.set( width / 2f );
		point( DungeonTilemap.tileToWorld( pos ) );
		this.fade = fade;
		this.stays = stays;
	}

	@Override
	public void update(){
		super.update();
		if (stays) return;
		left -= Game.elapsed / fade;
		if (left > 0){
			alpha( left );
			scale.set( left );
		} else {
			killAndErase();
		}
	}

	public static void cells( int color, Iterable<Integer> cells ){
		cells( color, 2f, false, cells );
	}

	/** Only cells that a hero sees are marked, as in the fork. */
	public static void cells( int color, float fade, boolean stay, Iterable<Integer> cells ){
		ArrayList<Integer> seen = new ArrayList<>();
		for (int c : cells) if (Dungeon.level.insideMap( c ) || c >= 0 && c < Dungeon.level.length()) seen.add( c );
		if (seen.isEmpty()) return;
		float[] data = new float[seen.size() + 3];
		data[0] = color;
		data[1] = fade;
		data[2] = stay ? 1 : 0;
		for (int i = 0; i < seen.size(); i++) data[i + 3] = seen.get( i );
		PackFx.show( PackFx.WARNING, data );
	}

	/** The cells that stayed fade now. */
	public static void release(){
		PackFx.show( PackFx.WARNING, -1 );
	}

	public static void show( float[] data ){
		if (data.length == 1){
			synchronized (held){
				for (WarnCell c : held) c.stays = false;
				held.clear();
			}
			return;
		}
		if (data.length < 4 || Dungeon.level == null) return;
		for (int i = 3; i < data.length; i++){
			int cell = (int) data[i];
			if (cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.heroFOV[cell]) continue;
			WarnCell c = new WarnCell( cell, (int) data[0], Math.max( .1f, data[1] ), data[2] > 0 );
			if (c.stays) synchronized (held){ held.add( c ); }
			GameScene.effect( c );
		}
	}
}
