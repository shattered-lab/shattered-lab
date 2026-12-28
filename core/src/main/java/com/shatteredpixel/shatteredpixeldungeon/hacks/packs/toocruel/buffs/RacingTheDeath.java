// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's RacingTheDeath (tcpd/actors/buffs/RacingTheDeath.kt): a trail of the hero's last 10 cells follows him as
// dark copies of himself. Each action that ends on the trail hurts (twice, or four times on the copy 4 steps behind),
// and so does staying on one cell for more than 3 actions. It can't be taken away.
// It rests in the Library (no trail there, nothing hurts); the trail starts over on another floor, also another
// branch at the same depth (the fork looked at the depth only).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.Collections;

public class RacingTheDeath extends Buff implements Hero.Doom {

	public static final int TRAIL_LENGTH = 10;

	private static final String TRAIL_CELLS = "trail_cells";
	private static final String DEPTH = "last_depth";
	private static final String BRANCH = "last_branch";

	{
		type = buffType.NEUTRAL;
	}

	private ArrayList<Integer> trailCells = new ArrayList<>();
	private ArrayList<Image> trail = null;
	private int lastDepth = -1;
	private int lastBranch = 0;
	private boolean fx = false;

	public RacingTheDeath(){
		resetTrail();
	}

	//it can't be taken away
	@Override
	public void detach(){
	}

	@Override
	public boolean attachTo(Char target){
		if (target instanceof Hero) return super.attachTo(target);
		return false;
	}

	public int[] trailCells(){
		int[] out = new int[TRAIL_LENGTH];
		for (int i = 0; i < TRAIL_LENGTH; i++) out[i] = trailCells.get(i);
		return out;
	}

	private boolean otherFloor(){
		return Dungeon.depth != lastDepth || Dungeon.branch != lastBranch;
	}

	private void rememberFloor(){
		lastDepth = Dungeon.depth;
		lastBranch = Dungeon.branch;
	}

	//each action of the hero (Hero.spendConstant with time)
	public void tick(){
		if (otherFloor()){
			resetTrail();
			rememberFloor();
		}

		int damage = (Statistics.deepestFloor + 1) * 3;

		trailCells.remove(TRAIL_LENGTH - 1);

		int pos = target.pos;
		if (trailCells.contains(pos) && trailCells.indexOf(pos) != 0){
			if (trailCells.get(3) == pos){
				damage *= 4;
				burst(pos, 30);
			} else {
				damage *= 2;
				burst(pos, 15);
			}
		} else {
			int frequency = Collections.frequency(trailCells, pos);
			damage = (frequency - 3) * damage * 3 / 2;
			if (damage > 0) burst(pos, 7 * (frequency - 3));
		}

		trailCells.add(0, pos);
		addTrailSegment(pos);

		updateTrail();

		if (damage > 0) target.damage(damage, this);
	}

	@Override
	public void fx(boolean on){
		fx = on;
		if (on){
			createTrail();
		} else {
			eraseTrail();
		}
	}

	private void burst(int pos, int amount){
		if (trail == null) return;
		int i = trailCells.indexOf(pos);
		if (i == -1) return;

		Image sprite = trail.get(i);
		Emitter emitter = GameScene.emitter();
		if (emitter == null) return;
		emitter.pos(new PointF(sprite.x + sprite.width / 2, sprite.y + sprite.height / 2));
		emitter.burst(PurpleParticle.BURST, amount);

		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
	}

	private void resetTrail(){
		trailCells = new ArrayList<>();
		for (int i = 0; i < TRAIL_LENGTH; i++) trailCells.add(0);
		createTrail();
	}

	private void updateTrail(){
		if (trail == null) return;
		for (int i = 0; i < TRAIL_LENGTH; i++){
			Image segment = trail.get(i);
			int pos = trailCells.get(i);

			segment.invert();
			segment.alpha(i == 4 ? 0.9f : 0.3f);
			if (Actor.findChar(pos) != null) segment.alpha(segment.alpha() / 2);

			segment.visible = pos != Party.of(this).pos && pos >= 0 && pos < Dungeon.level.length() && Dungeon.level.visited[pos];
		}
	}

	private void createTrail(){
		if (!fx) return;
		if (trail != null) eraseTrail();
		//not in the Library
		if (TooCruel.paused() || Party.of(this) == null || Dungeon.level == null) return;

		if (otherFloor()){
			rememberFloor();
			resetTrail();
			return;
		}
		trail = new ArrayList<>();
		for (int i = 0; i < TRAIL_LENGTH; i++) trail.add(new Image());
		for (int i = 0; i < TRAIL_LENGTH; i++){
			int pos = trailCells.get(i);
			if (pos != 0) setTrailSegment(i, pos);
		}

		updateTrail();
	}

	private Image avatar(){
		return HeroSprite.avatar(Party.of(this).heroClass, Party.of(this).tier());
	}

	private void addTrailSegment(int pos){
		if (trail == null) return;
		Image segment = avatar();
		trail.remove(TRAIL_LENGTH - 1).killAndErase();
		segment.point(worldToCamera(pos, segment));
		GameScene.effect(segment);
		trail.add(0, segment);
	}

	private void setTrailSegment(int i, int pos){
		if (trail == null) return;
		Image segment = avatar();
		trail.remove(i).killAndErase();
		segment.point(worldToCamera(pos, segment));
		GameScene.effect(segment);
		trail.add(i, segment);
	}

	private void eraseTrail(){
		if (trail == null) return;
		for (Image img : trail) img.killAndErase();
		trail = null;
	}

	private PointF worldToCamera(int cell, Image segment){
		float csize = DungeonTilemap.SIZE;
		int w = Dungeon.level.width();
		return new PointF(
				PixelScene.align(Camera.main, ((cell % w) + 0.5f) * csize - segment.width * 0.5f),
				PixelScene.align(Camera.main, ((cell / w) + 1.0f) * csize - segment.height - csize * (6 / 16f)));
	}

	@Override
	public void storeInBundle(Bundle bundle){
		super.storeInBundle(bundle);
		bundle.put(TRAIL_CELLS, trailCells());
		bundle.put(DEPTH, lastDepth);
		bundle.put(BRANCH, lastBranch);
	}

	@Override
	public void restoreFromBundle(Bundle bundle){
		super.restoreFromBundle(bundle);
		int[] cells = bundle.getIntArray(TRAIL_CELLS);
		trailCells = new ArrayList<>();
		for (int i = 0; i < TRAIL_LENGTH; i++) trailCells.add(cells != null && i < cells.length ? cells[i] : 0);
		lastDepth = bundle.getInt(DEPTH);
		lastBranch = bundle.getInt(BRANCH);
	}

	@Override
	public void onDeath(){
		Dungeon.fail(getClass());
		GLog.n(Messages.get(this, "ondeath"));
	}
}
