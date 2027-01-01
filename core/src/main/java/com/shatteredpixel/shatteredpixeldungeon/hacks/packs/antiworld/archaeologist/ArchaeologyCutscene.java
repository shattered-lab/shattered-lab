/*
 * Shattered Lab, content pack "Antiworld: Archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * ArchaeologyCutscene: where the Amulet came from. The winged Smith of Indor forges it over the furnace and throws
 * his burning hammer at it; then it lies in a dark room, an inscription appears on the wall, and something takes it
 * away. Twelve shots, 21 seconds. Then the quest goes on (ArchaeologyQuest.finishCutscene).
 * Change from the fork: its inscription file was never published, so the wall shows the last record of the same
 * ancient script.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.Forge;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.ForgeRules;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.forge.ForgeSprites;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class ArchaeologyCutscene extends PixelScene {

	private static final int COLUMNS = 22;

	private final CutsceneDirector director = new CutsceneDirector();
	private CutsceneStage forge, voidRoom;
	private ForgeSprites.Boss smith;
	private Image core, hammer, flame, amulet, voidAmulet, glow, shadow;
	private ColorBlock fade;
	private final ArrayList<Image> glyphs = new ArrayList<>(), tentacles = new ArrayList<>();
	private final ArrayList<ColorBlock> sparks = new ArrayList<>();
	private float cx, cy, vx, vy;
	private boolean returning;
	private int lastImpact = -1;

	{
		inGameScene = true;
	}

	@Override
	public void create(){
		super.create();
		Music.INSTANCE.stop();

		cx = cy = CutsceneStage.center(ForgeRules.BOSS_W / 2);
		vx = CutsceneStage.center(11);
		vy = CutsceneStage.center(9);
		forge = CutsceneStage.forge();
		add(forge);
		voidRoom = CutsceneStage.voidRoom();
		add(voidRoom);
		voidRoom.visible = false;

		shadow = image(forge, ArchaeologistSheet.FX, 16);
		shadow.hardlight(0x271a15);
		shadow.scale.set(2f, .55f);
		shadow.alpha(.45f);
		core = image(forge, ArchaeologistSheet.CORE, 0);
		core.scale.set(2.7f);
		at(core, cx, cy);
		core.alpha(0);
		smith = new ForgeSprites.Boss();
		smith.form(4);
		smith.listener = null;
		smith.scale.set(2);
		forge.add(smith);
		at(smith, cx - 92, cy + 22);
		hammer = image(forge, Forge.SPRITES + "indor_boss_hammer.png", 0);
		hammer.scale.set(1.5f);
		hammer.origin.set(8, 8);
		hammer.visible = false;
		flame = image(forge, ArchaeologistSheet.FX, 0);
		flame.visible = false;
		flame.scale.set(1.8f);
		amulet = new ItemSprite(ItemSpriteSheet.AMULET);
		forge.add(amulet);
		at(amulet, cx, cy);
		amulet.visible = false;

		voidAmulet = new ItemSprite(ItemSpriteSheet.AMULET);
		voidRoom.add(voidAmulet);
		at(voidAmulet, vx, vy);
		glow = image(voidRoom, ArchaeologistSheet.FX, 16);
		glow.scale.set(4);
		at(glow, vx, vy);
		glow.visible = false;
		inscription(LoreFixture.tablet(LoreFixture.TABLETS - 1));
		for (int i = 0; i < 3; i++){
			Image t = image(voidRoom, ArchaeologistSheet.FX, 32);
			t.scale.set(2.5f, 3.5f);
			t.origin.set(8, 13);
			t.visible = false;
			tentacles.add(t);
		}
		for (int i = 0; i < 18; i++){
			ColorBlock spark = new ColorBlock(2, 2, 0xffffc66e);
			forge.add(spark);
			spark.visible = false;
			sparks.add(spark);
		}
		//over the screen, the camera never moves it
		fade = new ColorBlock(uiCamera.width, uiCamera.height, 0xff000000);
		fade.camera = uiCamera;
		add(fade);
		fade.alpha(1);

		Camera.main.zoom(Math.max(1, defaultZoom - 1));
		forge.follow(cx - 38, cy + 15);
		script();
	}

	private void inscription(String text){
		int col = 0, row = 0;
		for (int cp : WndAncientInscription.codePoints(text)){
			if (cp == '\n' || col == COLUMNS){
				col = 0;
				row++;
				if (cp == '\n') continue;
			}
			Image g = WndAncientInscription.sign(cp);
			if (g != null){
				voidRoom.add(g);
				g.x = vx - 88 + col * 8;
				g.y = vy - 66 + row * 9;
				g.visible = false;
				glyphs.add(g);
			}
			col++;
		}
	}

	private void script(){
		director.shot(1.7f, p -> {
			fade.alpha(1 - p);
			core.alpha(p);
			forge.follow(cx - 38 + 38 * ease(p), cy + 15 * (1 - ease(p)));
		}).shot(2.1f, p -> {
			smith.cinematicFly();
			float q = ease(p);
			fly(cx - 92 + 56 * q, cy + 22 - 58 * q, 18 + 12 * q);
			hammer.visible = true;
			at(hammer, smith.x + 29, smith.y + 19);
			forge.follow(cx - 28 * (1 - q), cy - 12 * q);
		}).shot(3.8f, p -> {
			int strike = Math.min(4, (int) (p * 5));
			float q = Math.min(1, p * 5 - strike);
			float arc = q < .65f ? q / .65f : 1 - (q - .65f) / .35f;
			fly(cx - 36 + 8 * arc, cy - 33 + 8 * arc, 28);
			hammer.angle = -110 + 155 * ease(arc);
			at(hammer, cx - 24 + 25 * arc, cy - 33 + 29 * arc);
			if (q >= .65f && lastImpact != strike){
				lastImpact = strike;
				smith.cinematicStrike();
				Camera.main.shake(2.5f, .14f);
				Sample.INSTANCE.play(Assets.Sounds.HIT);
			}
			core.frame(Math.min(2, Math.max(0, lastImpact / 2)) * 16, 0, 16, 16);
			core.tint(0xeed2aa, .22f * Math.max(0, lastImpact));
			for (int i = 0; i < sparks.size(); i++){
				ColorBlock s = sparks.get(i);
				s.visible = q > .65f;
				float t = (q - .65f) / .35f;
				double a = i * Math.PI * 2 / sparks.size();
				s.x = cx + (float) Math.cos(a) * 28 * t;
				s.y = cy + (float) Math.sin(a) * 24 * t - 8 * t;
				s.alpha(1 - t);
			}
		}).shot(.85f, p -> {
			smith.cinematicFly();
			core.alpha(1 - p);
			amulet.visible = true;
			amulet.alpha(p);
			for (ColorBlock s : sparks) s.visible = false;
			fly(cx - 36 - 58 * ease(p), cy - 33 - 10 * ease(p), 30);
			at(hammer, smith.x + 30, smith.y + 18);
		}).shot(1.3f, p -> {
			flame.visible = true;
			at(flame, hammer.x + 12, hammer.y + 10);
			flame.alpha(.65f + .3f * (float) Math.sin(p * 20));
		}).shot(.85f, p -> {
			float q = ease(p);
			float x = cx - 78 + 78 * q, y = cy - 34 + 34 * q - 32 * (float) Math.sin(Math.PI * q);
			at(hammer, x, y);
			at(flame, x - 5, y + 2);
			hammer.angle = 540 * q;
			if (p > .86f) amulet.alpha(1 - (p - .86f) / .14f);
		}).shot(.85f, p -> fade.alpha(p)
		).shot(1.1f, p -> {
			forge.visible = false;
			voidRoom.visible = true;
			voidRoom.follow(vx, vy - 12);
			fade.alpha(1 - p);
		}).shot(4.5f, p -> {
			for (int i = 0; i < glyphs.size(); i++) glyphs.get(i).visible = i < glyphs.size() * p;
		}).shot(1.2f, p -> {
			glow.visible = true;
			glow.alpha(.3f + p * .6f);
		}).shot(2.2f, p -> {
			for (int i = 0; i < 3; i++){
				Image t = tentacles.get(i);
				t.visible = true;
				t.angle = (i - 1) * 30 + (float) Math.sin(p * 13 + i) * 12;
				at(t, vx + (i - 1) * 18, vy + 70 - 60 * ease(p));
			}
			if (p > .55f){
				float q = (p - .55f) / .45f;
				at(voidAmulet, vx, vy + q * 60);
				voidAmulet.alpha(1 - q);
				glow.alpha(1 - q);
			}
		}).shot(.8f, p -> fade.alpha(p));
	}

	private static Image image(Group group, String file, int x){
		Image i = new Image(file, x, 0, 16, 16);
		group.add(i);
		return i;
	}

	private void fly(float x, float y, float altitude){
		at(smith, x, y);
		at(shadow, x, y + altitude);
	}

	private static float ease(float p){
		return p * p * (3 - 2 * p);
	}

	private static void at(Image i, float x, float y){
		CutsceneStage.at(i, x, y);
	}

	@Override
	public void update(){
		super.update();
		if (!returning && director.tick(Game.elapsed)){
			returning = true;
			ArchaeologyQuest.finishCutscene();
		}
	}

	@Override
	protected void onBackPressed(){
		//the scene is short and leads back by itself
	}
}
