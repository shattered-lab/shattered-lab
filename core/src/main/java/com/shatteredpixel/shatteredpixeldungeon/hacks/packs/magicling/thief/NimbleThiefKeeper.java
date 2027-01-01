/*
 * Shattered Lab, content pack "Magic Ling: the nimble thief".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * NimbleThiefKeeper: the thief as a shopkeeper. The power of the place guards him: an enemy that comes into the shop is
 * burnt by a beam from above his head after two turns, which gives neither experience nor loot.
 * Changes from the fork: its beams were a program for the graphics chip, here they are the game's own rays; what he
 * says of the power once is a line over his head, not a dialogue.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.thief;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.Hits;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;

public class NimbleThiefKeeper extends Shopkeeper {

	private static final int RADIUS = 7;

	{
		spriteClass = ThiefSprites.Keeper.class;
	}

	private int charge, aim = -1;
	private boolean told;

	@Override
	protected boolean act(){
		boolean done = super.act();
		defend();
		return done;
	}

	private void defend(){
		Actor a = aim == -1 ? null : Actor.findById( aim );
		Mob intruder = a instanceof Mob && ((Mob) a).isAlive() && ((Mob) a).alignment == Alignment.ENEMY ? (Mob) a : null;
		if (intruder == null){
			charge = 0;
			for (Mob m : Dungeon.level.mobs){
				if (m == this || !m.isAlive() || m.alignment != Alignment.ENEMY || Dungeon.level.distance( pos, m.pos ) > RADIUS) continue;
				if (intruder == null || Dungeon.level.distance( pos, m.pos ) < Dungeon.level.distance( pos, intruder.pos )) intruder = m;
			}
			aim = intruder == null ? -1 : intruder.id();
			if (intruder == null) return;
		}
		if (charge++ < 2) gather();
		else {
			charge = 0;
			aim = -1;
			burn( intruder );
		}
	}

	private PointF above(){
		PointF p = DungeonTilemap.raisedTileCenterToWorld( pos );
		p.y -= DungeonTilemap.SIZE * 0.4f;
		return p;
	}

	//the four statues send their light to the point above his head
	private void gather(){
		if (sprite == null || sprite.parent == null || !sprite.visible) return;
		int w = Dungeon.level.width();
		for (int pillar : new int[]{ pos - 2 - 2 * w, pos + 2 - 2 * w, pos - 2 + 2 * w, pos + 2 + 2 * w }){
			if (!Dungeon.level.insideMap( pillar ) || Dungeon.level.map[pillar] != Terrain.STATUE) continue;
			sprite.parent.add( new Beam.LightRay( DungeonTilemap.raisedTileCenterToWorld( pillar ), above() ) );
			CellEmitter.get( pillar ).burst( SparkParticle.FACTORY, 4 );
		}
		CellEmitter.get( pos ).burst( SparkParticle.FACTORY, 8 );
	}

	private void burn( Mob enemy ){
		boolean seen = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];
		if (sprite != null && sprite.parent != null && seen){
			sprite.parent.add( new Beam.LightRay( above(), DungeonTilemap.raisedTileCenterToWorld( enemy.pos ) ) );
			Sample.INSTANCE.play( Assets.Sounds.RAY );
			CellEmitter.get( enemy.pos ).burst( SparkParticle.FACTORY, 12 );
		}
		//no experience, no loot
		enemy.EXP = 0;
		enemy.maxLvl = -5;
		enemy.damage( (int) Math.min( Integer.MAX_VALUE, enemy.HT * 100L + enemy.HP ), new Hits.True( this ) );
		if (seen && !told){
			told = true;
			yell( Messages.get( this, "power" ) );
		}
	}

	@Override
	public String chatText(){ return Messages.get( this, "chat" ); }

	private static final String TOLD = "told";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( TOLD, told );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		told = bundle.getBoolean( TOLD );
	}
}
