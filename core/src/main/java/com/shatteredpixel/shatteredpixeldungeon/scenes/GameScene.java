/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetEvents;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGameLog;
import com.shatteredpixel.shatteredpixeldungeon.coop.AutoPilot;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetHost;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetClient;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.ui.FastForwardIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.NetGraph;
import com.shatteredpixel.shatteredpixeldungeon.ui.ChatButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.PingButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.PingIndicator;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetChat;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetBag;
import com.shatteredpixel.shatteredpixeldungeon.coop.BalanceParam;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopSaves;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNetJoin;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.PlayerPrompts;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopInput;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopUI;
import com.shatteredpixel.shatteredpixeldungeon.coop.EarlyChoice;
import com.shatteredpixel.shatteredpixeldungeon.coop.TurnTimer;
import com.shatteredpixel.shatteredpixeldungeon.ui.TurnBanner;
import com.shatteredpixel.shatteredpixeldungeon.ui.PartnerPane;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.hacks.light.DungeonLight; //SHD
import com.shatteredpixel.shatteredpixeldungeon.hacks.light.LitGroup; //SHD
import com.shatteredpixel.shatteredpixeldungeon.hacks.light.LitLayer; //SHD
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.coop.CoopOverlay;
import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CheckedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.EmoIcon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Ripple;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DiscardedItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonWallsTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.FogOfWar;
import com.shatteredpixel.shatteredpixeldungeon.tiles.GridTileMap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.RaisedTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.WallBlockingTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.WallOcclusionTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Banner;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.CharHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.GameLog;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventoryPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.LootIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.MenuPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ResumeIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.RightClickMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toast;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoCell;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoPlant;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoTrap;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade;
import com.watabou.gltextures.TextureCache;
import com.watabou.input.ControllerHandler;
import com.watabou.input.KeyBindings;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class GameScene extends PixelScene {

	static GameScene scene;

	private SkinnedBlock water;
	private DungeonTerrainTilemap tiles;
	private GridTileMap visualGrid;
	private WallOcclusionTilemap occlusion;
	private DungeonLight light; //SHD: the light of Cram Dungeon (Settings, Display), null unless it is chosen
	private TerrainFeaturesTilemap terrainFeatures;
	private RaisedTerrainTilemap raisedTerrain;
	private DungeonWallsTilemap walls;
	private WallBlockingTilemap wallBlocking;
	private ArrayList<Tilemap> customTilemaps = new ArrayList<>();
	private FogOfWar fog;
	//sprite of the hero the camera follows
	private HeroSprite hero;

	private MenuPane menu;
	private StatusPane status;
	private final ArrayList<PartnerPane> partnerPanes = new ArrayList<>();

	private BossHealthBar boss;

	private GameLog log;
	private PointerArea logArea;
	//online coop: response times, bottom left
	private NetGraph netGraph;
	private ChatButton chatButton;
	private PingButton pingButton;

	private static CellSelector cellSelector;

	private RenderedTextBlock partnerTurnHint;
	private RenderedTextBlock ownTurnHint;
	private NinePatch hintBack;
	private float hintTop;
	private ColorBlock clockBar, clockBack;
	private RenderedTextBlock clockText;
	//with a turn timer the plate stays the same for a moment instead of flickering between two turns
	private float hintKept;
	private static final float HINT_KEEP = 1.2f;
	private static final int HINT_WIDTH = 118;
	private boolean hintSingle;
	private float plateTop, plateHeight;
	private boolean clockWarned;
	
	private Group terrain;
	private Group customTiles;
	private Group levelVisuals;
	//online coop client: the cells the level's visuals depend on, see doRebindSnapshot
	private int levelVisualsKey;
	private Group customTerrain;
	private Group levelWallVisuals;
	private Group customWalls;
	private LitLayer litRaised; //SHD: what is above the characters, only with the dungeon light
	private Group ripples;
	private Group plants;
	private Group traps;
	private Group heaps;
	private Group mobs;
	private Group floorEmitters;
	private Group emitters;
	private Group effects;
	private Group gases;
	private Group spells;
	private Group statuses;
	private Group emoicons;
	private Group overFogEffects;
	private Group checkedCells;
	private Group targetedCells;
	private Group healthIndicators;

	private InventoryPane inventory;
	private static boolean invVisible = true;

	private Toolbar toolbar;
	private Toast prompt;

	private AttackIndicator attack;
	private LootIndicator loot;
	private ActionIndicator action;
	private ResumeIndicator resume;
	private com.shatteredpixel.shatteredpixeldungeon.hacks.GrimoireTag grimoireTag; //SHD
	private FastForwardIndicator fastForward;
	private PingIndicator pingIndicator;

	{
		inGameScene = true;
	}

	@Override
	public void create() {

		if (!Party.inRun() || Dungeon.level == null){
			ShatteredPixelDungeon.switchNoFade(TitleScene.class);
			return;
		}
		levelLength = Dungeon.level.length();

		Dungeon.level.playLevelMusic();

		SPDSettings.lastClass(Party.local().heroClass.ordinal());
		com.shatteredpixel.shatteredpixeldungeon.hacks.HackReports.onGameScene(); //SHD
		
		super.create();
		Camera.main.zoom( GameMath.gate(minZoom, defaultZoom + SPDSettings.zoom(), maxZoom));
		Camera.main.edgeScroll.set(1);

		switch (SPDSettings.cameraFollow()) {
			case 4: default:    Camera.main.setFollowDeadzone(0);      break;
			case 3:             Camera.main.setFollowDeadzone(0.2f);   break;
			case 2:             Camera.main.setFollowDeadzone(0.5f);   break;
			case 1:             Camera.main.setFollowDeadzone(0.9f);   break;
		}

		RectF insets = getCommonInsets();
		//we want to check if large is the same as blocking here
		float largeInsetTop = Game.platform.getSafeInsets(PlatformSupport.INSET_LRG).scale(1f/defaultZoom).top;

		scene = this;

		//SHD: tiles, characters and items get their light in groups of their own, without it all is as before
		if (DungeonLight.enabled()) { //SHD
			DungeonTileSheet.setupVariance(Dungeon.level.map.length, Dungeon.seedCurDepth());
			tiles = new DungeonTerrainTilemap();
			light = DungeonLight.of( Dungeon.level, tiles );
		}
		terrain = light != null ? new LitLayer( light, false ) : new World(); //SHD
		add( terrain );

		water = new SkinnedBlock(
			Dungeon.level.width() * DungeonTilemap.SIZE,
			Dungeon.level.height() * DungeonTilemap.SIZE,
			Dungeon.level.waterTex() ){

			@Override
			protected NoosaScript script() {
				if (NoosaScript.lit != null) return NoosaScript.get(); //SHD: into the picture that gets the light
				//SHD: water with reflections while they are on (Settings, Display)
				if (com.watabou.noosa.PostFx.reflectionsReady()) {
					com.watabou.noosa.WaterScript ws = com.watabou.noosa.WaterScript.get();
					ws.prepare();
					return ws;
				}
				return NoosaScriptNoLighting.get();
			}

			@Override
			public void draw() {
				//water has no alpha component, this improves performance
				Blending.disable();
				super.draw();
				Blending.enable();
			}
		};
		water.autoAdjust = true;
		terrain.add( water );

		ripples = light != null ? new LitGroup( null ) : new World(); //SHD
		terrain.add( ripples );
		if (light != null) terrain.add( light.shore( ripples ) ); //SHD

		DungeonTileSheet.setupVariance(Dungeon.level.map.length, Dungeon.seedCurDepth());
		
		Camera.longestStep = Net.isClient() ? 0.034f : 1f;
		if (light == null) tiles = new DungeonTerrainTilemap(); //SHD
		terrain.add( tiles );
		if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.Flood.active(Dungeon.level)) { tiles.tint(0x398CBD, .3f); water.tint(0x398CBD, .3f); } //SHD

		customTiles = new World();
		terrain.add(customTiles);
		if (light != null) terrain.add( light.onWalls() ); //SHD

		visualGrid = new GridTileMap();
		terrain.add( visualGrid );

		occlusion = new WallOcclusionTilemap();
		occlusion.visible = light == null; //SHD: the dungeon light has shadows of its own
		terrain.add( occlusion );

		terrainFeatures = new TerrainFeaturesTilemap(Dungeon.level.plants, Dungeon.level.traps);
		if (light != null) terrain.add( light.sway( DungeonLight.FEATURES, terrainFeatures ) ); //SHD
		terrain.add(terrainFeatures);
		if (light != null) terrain.add( light.sway( DungeonLight.NONE, null ) ); //SHD

		customTerrain = new World();
		terrain.add(customTerrain);

		levelVisuals = Dungeon.level.addVisuals();
		levelVisualsKey = visualsKey();
		if (light != null) { //SHD
			terrain.add( levelVisuals );
			terrain.add( light.doors().onGround() );
			terrain.add( light.litter() );
			terrain.add( light.grit().onGround() );
			add( light.wakes() );
			add( light.shining( levelVisuals ) );
		} else
		add(levelVisuals);

		floorEmitters = new World();
		add(floorEmitters);

		heaps = light != null ? new LitGroup( light ) : new World(); //SHD
		add( heaps );
		
		for ( Heap heap : Dungeon.level.heaps.valueList() ) {
			addHeapSprite( heap );
		}

		//coop: reach until the partner's turn and the partner's chosen action, on the floor below the characters
		if (Party.isCoop()) add( new CoopOverlay() );
		NetChat.clearPings();
		NetHost.onGameShown();

		emitters = new World();
		effects = light != null ? new LitGroup( null ) : new World(); //SHD
		healthIndicators = new Group();
		emoicons = new World();
		overFogEffects = new World();
		
		mobs = light != null ? new LitGroup( light ) : new World(); //SHD
		add( mobs );

		for (Hero h : Party.heroes) {
			HeroSprite sprite = new HeroSprite(h);
			sprite.place( h.pos );
			sprite.updateArmor();
			mobs.add( sprite );
			if (h == Party.local()) hero = sprite;
		}
		if (hero == null) hero = (HeroSprite) Party.local().sprite;
		
		for (Mob mob : Dungeon.level.mobs) {
			addMobSprite( mob );
		}
		
		Group raised = this; //SHD: what is drawn above the characters
		if (light != null) { //SHD
			raised = litRaised = new LitLayer( light, true );
			add( raised );
		}

		raisedTerrain = new RaisedTerrainTilemap();
		if (light != null) raised.add( light.sway( DungeonLight.RAISED, raisedTerrain ) ); //SHD
		raised.add( raisedTerrain ); //SHD

		walls = new DungeonWallsTilemap();
		if (light != null) raised.add( light.sway( DungeonLight.WALLS, walls ) ); //SHD
		raised.add(walls); //SHD
		if (light != null) raised.add( light.sway( DungeonLight.NONE, null ) ); //SHD

		customWalls = new World();
		raised.add(customWalls); //SHD

		levelWallVisuals = Dungeon.level.addWallVisuals();
		raised.add( levelWallVisuals ); //SHD
		if (light != null) { //SHD
			raised.add( light.doors().above() );
			add( light.shining( levelWallVisuals ) );
			add( light.torches() );
			add( light.grit().inAir() );
		}

		wallBlocking = new WallBlockingTilemap();
		add (wallBlocking);

		add( emitters );
		add( effects );

		gases = new World();
		add( gases );

		for (Blob blob : Dungeon.level.blobs.values()) {
			blob.emitter = null;
			addBlobSprite( blob );
		}


		fog = new FogOfWar( Dungeon.level.width(), Dungeon.level.height() );
		add( fog );
		if (light != null) { //SHD
			fog.soften( light );
			add( light.air() );
		}

		spells = new World();
		add( spells );

		add(overFogEffects);

		checkedCells = new Group();
		add(checkedCells);

		targetedCells = new Group();
		add(targetedCells);
		for (TargetedCell cell : TargetedCell.cells.valueList()){
			cell.reset(cell.pos, cell.time);
			targetedCells.add(cell);
		}

		//set these up later so that they can influence previous tilemaps if needed
		for( CustomTilemap visual : Dungeon.level.customTiles){
			addCustomTile(visual);
		}

		for( CustomTilemap visual : Dungeon.level.customTerrain){
			addCustomTerrain(visual);
		}

		for( CustomTilemap visual : Dungeon.level.customWalls){
			addCustomWall(visual);
		}
		
		statuses = new Group();
		add( statuses );
		
		add( healthIndicators );
		//always appears ontop of other health indicators
		add( new TargetHealthIndicator() );
		
		add( emoicons );
		if (light != null) light.shines( levelVisuals, floorEmitters, levelWallVisuals, emitters, effects, gases, spells, overFogEffects, emoicons ); //SHD
		
		add( cellSelector = new CellSelector( tiles ) );

		int uiSize = SPDSettings.interfaceSize();

		//display cutouts can obstruct various UI elements, so we need to adjust for that sometimes
		float heroPaneExtraWidth = insets.left;
		float menuBarMaxLeft = uiCamera.width-insets.right-MenuPane.WIDTH;
		int hpBarMaxWidth = 50; //default max width
		float[] buffBarRowLimits = new float[9];
		float[] buffBarRowAdjusts = new float[9];

		if (largeInsetTop == 0 && insets.top > 0){
				//smaller non-notch cutouts are of varying size and may obstruct various UI elements
				// some are small hole punches, some are huge dynamic islands
				RectF cutout = Game.platform.getDisplayCutout().scale(1f / defaultZoom);
				//if the cutout is positioned to obstruct the hero portrait in the status pane
				if (cutout.top < 30
						&& cutout.left < 20
						&& cutout.right > 12) {
					heroPaneExtraWidth = Math.max(heroPaneExtraWidth, cutout.right-12);
					//make sure we have space to actually move it though
					heroPaneExtraWidth = Math.min(heroPaneExtraWidth, uiCamera.width - PixelScene.MIN_WIDTH_P);
				}
				//if the cutout is positioned to obstruct the menu bar
				else if (cutout.top < 20
						&& cutout.left < menuBarMaxLeft + MenuPane.WIDTH
						&& cutout.right > menuBarMaxLeft) {
					menuBarMaxLeft = Math.min(menuBarMaxLeft, cutout.left - MenuPane.WIDTH);
					//make sure we have space to actually move it though
					menuBarMaxLeft = Math.max(menuBarMaxLeft, PixelScene.MIN_WIDTH_P-MenuPane.WIDTH);
				}
				//if the cutout is positioned to obstruct the HP bar
				else if (cutout.left < 78
						&& cutout.top < 4
						&& cutout.right > 32) {
					//subtract starting position, but add a bit back due to end of bar
					hpBarMaxWidth = Math.round(cutout.left - 32 + 4);
					hpBarMaxWidth = Math.max(hpBarMaxWidth, 21); //cannot go below 21 (30 effective)
				}
				//if the cutout is positioned to obstruct the buff bar
				if (cutout.left < 84
						&& cutout.top < 10
						&& cutout.right > 32
						&& cutout.bottom > 11) {
					int i = 1;
					int rowTop = 11;
					//in most cases this just obstructs one row, but dynamic island can block more =S
					while (cutout.bottom > rowTop){
						if (i == 1 || cutout.bottom > rowTop+2 ) { //always shorten first row
							//subtract starting position, add a bit back to allow slight overlap
							buffBarRowLimits[i] = cutout.left - 32 + 3;
						} else {
							//if row is only slightly cut off, lower it instead of limiting width
							buffBarRowAdjusts[i] = cutout.bottom - rowTop + 1;
							rowTop += buffBarRowAdjusts[i];
						}
						i++;
						rowTop += 8;
					}
				}
		}

		float screentop = largeInsetTop;
		if (screentop == 0 && uiSize == 0){
			screentop--; //on mobile UI, if we render in fullscreen, clip the top 1px;
		}

		menu = new MenuPane();
		menu.camera = uiCamera;
		menu.setPos( menuBarMaxLeft, screentop);
		add(menu);

		float extraRight = uiCamera.width - (menuBarMaxLeft + MenuPane.WIDTH);
		if (extraRight > 0){
			SkinnedBlock bar = new SkinnedBlock(extraRight, 20, TextureCache.createSolid(0x88000000));
			bar.x = uiCamera.width - extraRight;
			bar.camera = uiCamera;
			add(bar);

			PointerArea blocker = new PointerArea(uiCamera.width - extraRight, 0, extraRight, 20);
			blocker.camera = uiCamera;
			add(blocker);
		}

		status = new StatusPane( SPDSettings.interfaceSize() > 0 );
		status.camera = uiCamera;
		StatusPane.heroPaneExtraWidth = heroPaneExtraWidth;
		StatusPane.hpBarMaxWidth = hpBarMaxWidth;
		StatusPane.buffBarRowMaxWidths = buffBarRowLimits;
		StatusPane.buffBarRowAdjusts = buffBarRowAdjusts;
		status.setRect(insets.left, uiSize > 0 ? uiCamera.height-39-insets.bottom : screentop, uiCamera.width - insets.left - insets.right, 0 );
		add(status);
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.TemporalAnomaly.attach(this, uiCamera, insets.left + 5, screentop + 29); //SHD
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.spellsword.ManaPane.attach(this, uiCamera, status, uiSize > 0); //SHD: the mana of the spell swordswoman

		if (Party.isCoop()){
			//below the status pane on mobile UI, otherwise in the top left corner
			float partnerY = uiSize > 0 ? Math.max(screentop, 0) + 1 : status.bottom() + 1;
			for (int i = 0; i < Party.size() - 1; i++){
				PartnerPane pane = new PartnerPane(i);
				pane.camera = uiCamera;
				pane.setPos(insets.left + 1, partnerY);
				add(pane);
				partnerPanes.add(pane);
				partnerY += pane.height() + 1;
			}
		}

		if (uiSize < 2 && largeInsetTop != 0) {
			SkinnedBlock bar = new SkinnedBlock(uiCamera.width, largeInsetTop, TextureCache.createSolid(0x88000000));
			bar.camera = uiCamera;
			add(bar);

			PointerArea blocker = new PointerArea(0, 0, uiCamera.width, largeInsetTop);
			blocker.camera = uiCamera;
			add(blocker);
		}

		if (Net.isOnline() && Party.isCoop()){
			hintTop = screentop + (landscape() ? 2 : 22);
			//keeps the hints readable in front of signs and bright floors
			hintBack = Chrome.get(Chrome.Type.TOAST_TR);
			hintBack.camera = uiCamera;
			hintBack.visible = false;
			add(hintBack);
			clockBack = new ColorBlock(1, 1, 0xFF000000);
			clockBack.camera = uiCamera;
			clockBack.visible = false;
			add(clockBack);
			clockBar = new ColorBlock(1, 1, 0xFFFFFFFF);
			clockBar.camera = uiCamera;
			clockBar.visible = false;
			add(clockBar);

			clockText = PixelScene.renderTextBlock(" ", 9);
			clockText.camera = uiCamera;
			clockText.visible = false;
			add(clockText);

			partnerTurnHint = PixelScene.renderTextBlock(" ", 7);
			partnerTurnHint.align(RenderedTextBlock.CENTER_ALIGN);
			partnerTurnHint.camera = uiCamera;
			partnerTurnHint.setPos((uiCamera.width - partnerTurnHint.width())/2f, screentop + (landscape() ? 2 : 22));
			align(partnerTurnHint);
			partnerTurnHint.visible = false;
			add(partnerTurnHint);

			//and a clear hint while it is this player's turn
			ownTurnHint = PixelScene.renderTextBlock(Messages.get(CoopUI.class, "own_turn"), 9);
			ownTurnHint.hardlight(CoopUI.color(Party.viewer()));
			ownTurnHint.camera = uiCamera;
			ownTurnHint.setPos((uiCamera.width - ownTurnHint.width())/2f, screentop + (landscape() ? 2 : 22));
			align(ownTurnHint);
			ownTurnHint.visible = false;
			add(ownTurnHint);
		}

		boss = new BossHealthBar();
		boss.camera = uiCamera;
		boss.setPos( (uiCamera.width - boss.width())/2, screentop + (landscape() ? 7 : 26));
		if (buffBarRowLimits[2] != 0){
			//if we potentially have a 3rd buff bar row, lower by 7px
			boss.setPos(boss.left(), boss.top() + 7);
		} else if (buffBarRowAdjusts[2] != 0){
			//
			boss.setPos(boss.left(), boss.top() + buffBarRowAdjusts[2]);
		}
		add(boss);

		resume = new ResumeIndicator();
		resume.camera = uiCamera;
		add( resume );

		//coop: fast forward for long walks, beside the resume button
		if (Party.isCoop()) {
			fastForward = new FastForwardIndicator();
			fastForward.camera = uiCamera;
			add( fastForward );
		}

		//online: jumps to the partner's ping mark
		if (Net.isOnline()) {
			pingIndicator = new PingIndicator();
			pingIndicator.camera = uiCamera;
			add( pingIndicator );
		}

		action = new ActionIndicator();
		action.camera = uiCamera;
		add( action );

		loot = new LootIndicator();
		loot.camera = uiCamera;
		add( loot );

		attack = new AttackIndicator();
		attack.camera = uiCamera;
		add( attack );

		grimoireTag = new com.shatteredpixel.shatteredpixeldungeon.hacks.GrimoireTag(); //SHD
		grimoireTag.camera = uiCamera;
		add( grimoireTag );

		log = new GameLog();
		log.camera = uiCamera;
		log.newLine();
		add( log );

		//coop: tapping the log shows all of it, its size follows the text (see update)
		if (Party.isCoop()) {
			logArea = new PointerArea( 0, 0, 0, 0 ){
				@Override
				protected void onClick( PointerEvent event ) {
					if (!showingWindow()) showLocal( new WndGameLog() );
				}
			};
			logArea.camera = uiCamera;
			add( logArea );
		} else {
			logArea = null;
		}

		if (Net.isOnline()) {
			netGraph = new NetGraph();
			netGraph.camera = uiCamera;
			add( netGraph );

			chatButton = new ChatButton();
			chatButton.camera = uiCamera;
			add( chatButton );

			pingButton = new PingButton();
			pingButton.camera = uiCamera;
			add( pingButton );
		}

		if (uiSize > 0){
			bringToFront(status);
		}

		toolbar = new Toolbar();
		toolbar.camera = uiCamera;
		add( toolbar );

		if (uiSize == 2) {
			inventory = new InventoryPane();
			inventory.camera = uiCamera;
			inventory.setPos(uiCamera.width - inventory.width() - insets.right, uiCamera.height - inventory.height() - insets.bottom);
			add(inventory);

			toolbar.setRect( insets.left, uiCamera.height - toolbar.height() - inventory.height() - insets.bottom, uiCamera.width - insets.right, toolbar.height() );
		} else {
			toolbar.setRect( insets.left, uiCamera.height - toolbar.height() - insets.bottom, uiCamera.width - insets.right, toolbar.height() );
		}

		if (insets.bottom > 0){
			SkinnedBlock bar = new SkinnedBlock(uiCamera.width, insets.bottom, TextureCache.createSolid(0x88000000));
			bar.camera = uiCamera;
			bar.y = uiCamera.height - insets.bottom;
			add(bar);

			PointerArea blocker = new PointerArea(0, uiCamera.height - insets.bottom, uiCamera.width, insets.bottom);
			blocker.camera = uiCamera;
			add(blocker);
		}

		layoutTags();

		switch (InterlevelScene.mode) {
			case RESURRECT:
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				ScrollOfTeleportation.appearVFX( Party.local() );
				SpellSprite.show(Party.local(), SpellSprite.ANKH);
				new Flare( 5, 16 ).color( 0xFFFF00, true ).show( hero, 4f ) ;
				break;
			case RETURN:
				if (Dungeon.level.pit[Party.local().pos] && !Party.local().flying){
					//delay this so falling into the chasm processes properly
					ShatteredPixelDungeon.runOnRenderThread(new Callback() {
						@Override
						public void call() {
							ScrollOfTeleportation.appearVFX(Party.local());
						}
					});
				} else {
					ScrollOfTeleportation.appearVFX(Party.local());
				}
				break;
			case DESCEND:
			case FALL:
				if (!Party.allDowned()) {
					Badges.validateNoKilling();
				}
				break;
		}

		//online clients only show the host's game, all of the following logic happens on the host
		boolean runLogic = !Net.isClient();

		ArrayList<Item> dropped = runLogic ? Dungeon.droppedItems.get( Dungeon.depth ) : null;
		if (dropped != null) {
			for (Item item : dropped) {
				int pos = Dungeon.level.randomRespawnCell( null );
				if (pos == -1) pos = Dungeon.level.entrance();
				if (item instanceof Potion) {
					((Potion) item).shatter(pos);
				} else if (item instanceof Plant.Seed && !Dungeon.isChallenged(Challenges.NO_HERBALISM)) {
					Dungeon.level.plant((Plant.Seed) item, pos);
				} else if (item instanceof Honeypot) {
					Dungeon.level.drop(((Honeypot) item).shatter(null, pos), pos);
				} else {
					Dungeon.level.drop(item, pos);
				}
			}
			Dungeon.droppedItems.remove( Dungeon.depth );
		}

		if (runLogic) {
			for (Hero h : Party.heroes) {
				h.next();
			}
		}

		switch (InterlevelScene.mode){
			case FALL: case DESCEND: case CONTINUE:
				Camera.main.snapTo(hero.center().x, hero.center().y - DungeonTilemap.SIZE * (defaultZoom/Camera.main.zoom));
				break;
			case ASCEND:
				Camera.main.snapTo(hero.center().x, hero.center().y + DungeonTilemap.SIZE * (defaultZoom/Camera.main.zoom));
				break;
			default:
				Camera.main.snapTo(hero.center().x, hero.center().y);
		}
		Camera.main.panTo(hero.center(), 2.5f);

		if (!runLogic) InterlevelScene.mode = InterlevelScene.Mode.NONE;
		//online client: no game logic here, the arrival on a floor is shown by itself (in its own language)
		if (!runLogic && Dungeon.depth != NetClient.arrivalShownDepth){
			boolean deeper = Dungeon.depth > NetClient.arrivalShownDepth
					&& !(NetClient.arrivalShownDepth == 0 && (NetClient.joinedRunning || NetClient.hostContinues));
			NetClient.arrivalShownDepth = Dungeon.depth;
			if (Dungeon.depth > 0) GLog.h(Messages.get(this, deeper ? "descend" : "return"), Dungeon.depth);
		}
		if (InterlevelScene.mode != InterlevelScene.Mode.NONE) {
			//the client shows its own arrival message (above)
			GLog.localOnly = true;
			if (Dungeon.depth == Statistics.deepestFloor
					&& (InterlevelScene.mode == InterlevelScene.Mode.DESCEND || InterlevelScene.mode == InterlevelScene.Mode.FALL)) {
				if (Dungeon.depth > 0) GLog.h(Messages.get(this, "descend"), Dungeon.depth); //SHD: the library is no depth
				Sample.INSTANCE.play(Assets.Sounds.DESCEND);
				
				for (Char ch : Actor.chars()){
					if (ch instanceof DriedRose.GhostHero){
						((DriedRose.GhostHero) ch).sayAppeared();
					}
				}

				int spawnersAbove = Statistics.spawnersAlive;
				if (spawnersAbove > 0 && Dungeon.depth <= 25) {
					for (Mob m : Dungeon.level.mobs) {
						if (m instanceof DemonSpawner && ((DemonSpawner) m).spawnRecorded) {
							spawnersAbove--;
						}
					}

					if (spawnersAbove > 0) {
						GLog.newLine();
						if (Dungeon.bossLevel()) {
							GLog.n(Messages.get(this, "spawner_warn_final"));
						} else {
							GLog.n(Messages.get(this, "spawner_warn"));
						}
					}
				}
				
			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESET) {
				GLog.h(Messages.get(this, "warp"));
			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESURRECT) {
				GLog.h(Messages.get(this, "resurrect"), Dungeon.depth);
			} else {
				if (Dungeon.depth > 0) GLog.h(Messages.get(this, "return"), Dungeon.depth); //SHD
			}
			GLog.localOnly = false;

			if (Party.local().hasTalent(Talent.ROGUES_FORESIGHT)
					&& Dungeon.level instanceof RegularLevel && Dungeon.branch == 0){
				int reqSecrets = Dungeon.level.feeling == Level.Feeling.SECRETS ? 2 : 1;
				for (Room r : ((RegularLevel) Dungeon.level).rooms()){
					if (r instanceof SecretRoom) reqSecrets--;
				}

				//75%/100% chance, use level's seed so that we get the same result for the same level
				//offset seed slightly to avoid output patterns
				Random.pushGenerator(Dungeon.seedCurDepth()+1);
					if (reqSecrets <= 0 && Random.Int(4) < 2+Party.local().pointsInTalent(Talent.ROGUES_FORESIGHT)){
						GLog.p(Messages.get(this, "secret_hint"));
					}
				Random.popGenerator();
			}

			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.archer.ArcherClass.foresight(); //SHD: the archer's foresight shows traps
			boolean unspentTalents = false;
			for (int i = 1; i <= Party.local().talents.size(); i++){
				if (Party.local().talentPointsAvailable(i) > 0){
					unspentTalents = true;
					break;
				}
			}
			if (unspentTalents){
				GLog.newLine();
				GLog.w( Messages.get(Party.local(), "unspent") );
				StatusPane.blinkTalents( Party.local() );
				WndHero.lastIdx = 1;
			}

			switch (Dungeon.level.feeling) {
				case CHASM:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.CHASM_FLOOR);
					break;
				case WATER:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.WATER_FLOOR);
					break;
				case GRASS:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.GRASS_FLOOR);
					break;
				case DARK:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.DARK_FLOOR);
					break;
				case LARGE:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.LARGE_FLOOR);
					break;
				case TRAPS:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.TRAPS_FLOOR);
					break;
				case SECRETS:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.SECRETS_FLOOR);
					break;
			}
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rules.FloorFeelings.announce(Dungeon.level.feeling); //SHD

			for (Mob mob : Dungeon.level.mobs) {
				if (!mob.buffs(ChampionEnemy.class).isEmpty()) {
					GLog.w(Messages.get(ChampionEnemy.class, "warn"));
				}
			}

			if (Party.local().buff(AscensionChallenge.class) != null){
				Party.local().buff(AscensionChallenge.class).saySwitch();
			}

			DimensionalSundial.sundialWarned = true;
			if (DimensionalSundial.spawnMultiplierAtCurrentTime() > 1){
				GLog.w(Messages.get(DimensionalSundial.class, "warning"));
			} else {
				DimensionalSundial.sundialWarned = false;
			}
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.CramHooks.arrived(); //SHD

			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.rearranged.extras.ExtrasHooks.onSwitchLevel(); //SHD: magical compass and crystal ball trinkets

			InterlevelScene.mode = InterlevelScene.Mode.NONE;

			
		}

		//Tutorial
		if (SPDSettings.intro()){

			if (Document.ADVENTURERS_GUIDE.isPageFound(Document.GUIDE_INTRO)){
				GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_INTRO);
			} else if (ControllerHandler.isControllerConnected()) {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_controller"));
			} else if (SPDSettings.interfaceSize() == 0) {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_mobile"));
			} else {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_desktop"));
			}
			toolbar.visible = toolbar.active = false;
			status.visible = status.active = false;
			if (inventory != null) inventory.visible = inventory.active = false;
		}

		if (!SPDSettings.intro() &&
				Rankings.INSTANCE.totalNumber > 0 &&
				!Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_DIEING)){
			GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_DIEING);
		}

		TrinketCatalyst cata = Party.local().belongings.getItem(TrinketCatalyst.class);
		if (runLogic && cata != null && cata.hasRolledTrinkets()){
			addToFront(new TrinketCatalyst.WndTrinket(cata));
		}

		if (!invVisible) toggleInvPane();
		fadeIn();

		//online client: the new sprites take over the host's monster poses
		if (!runLogic) NetClient.applyPoses();

		//online clients get the state from the host and only calculate what their heroes see
		if (!runLogic){
			Dungeon.observe();
			afterObserve();
			Party.local().refreshVisibleEnemies();
			AttackIndicator.updateState();
			if (Party.local().ready) clientReady();
			//the map takes taps right away: a hero who rests or walks is never asked, only a tap stops them
			else if (cellSelector.listener == null) selectCellLocal( defaultCellListener );
			NetClient.requestResync();
		}

		//re-show WndResurrect if needed
		if (runLogic && Party.allDowned()){
			//check if hero has an unblessed ankh
			Ankh ankh = null;
			for (Ankh i : Party.local().belongings.getAllItems(Ankh.class)){
				if (!i.isBlessed()){
					ankh = i;
				}
			}
			if (ankh != null && GamesInProgress.gameExists(GamesInProgress.curSlot)) {
				add(new WndResurrect(ankh));
			} else {
				gameOver();
			}
		}

	}
	
	//SHD: optional light and shader effects (com.watabou.noosa.PostFx, Settings, Display).
	//The game draws the scene in parts only while one of them is on.
	private final SceneFx fx = new SceneFx();

	@Override
	public boolean postFx() {
		return true;
	}

	//SHD: the dungeon light works out its pictures before anything is drawn. PostFx calls this too
	private boolean prepared;

	@Override
	public void prepareWorld() {
		if (light == null || !shows()) return;
		light.prepare( fog, mobs, (LitLayer) terrain, litRaised );
		if (!light.works()) lightGone();
		prepared = true;
	}

	//it was too slow, or something went wrong: all of its groups are like any other from here on
	private void lightGone() {
		if (occlusion.visible) return;
		occlusion.visible = true;
		fog.harden();
	}

	@Override
	public void drawWorld() {
		SceneFx.drawPart( this, true );
	}

	@Override
	public void drawUI() {
		SceneFx.drawPart( this, false );
	}

	@Override
	public void drawLightSources() {
		fx.drawLights( mobs );
	}

	@Override
	public void drawReflections() {
		fx.drawReflections( mobs );
	}

	@Override
	public void drawBloomObjects() {
		fx.drawBloom();
	}

	//a glowing effect (beams, lightning, magic missiles, fire): it gets a glow while glow is on
	public static void addBloomObject( Gizmo g ) {
		GameScene s = scene;
		if (s != null) s.fx.addBloom( g );
	}

	public void destroy() {

		fx.destroy(); //SHD
		
		//tell the actor thread to finish, then wait for it to complete any actions it may be doing.
		if (!waitForActorThread( 4500, true )){
			Throwable t = new Throwable();
			t.setStackTrace(actorThread.getStackTrace());
			throw new RuntimeException("timeout waiting for actor thread! ", t);
		}

		Emitter.freezeEmitters = false;
		
		scene = null;
		Badges.saveGlobal();
		Journal.saveGlobal();
		
		super.destroy();
		if (light != null) light.destroy(); //SHD
	}
	
	public static void endActorThread(){
		if (actorThread != null && actorThread.isAlive()){
			Actor.keepActorThreadAlive = false;
			actorThread.interrupt();
		}
	}

	public boolean waitForActorThread(int msToWait, boolean interrupt){
		if (actorThread == null || !actorThread.isAlive()) {
			return true;
		}
		synchronized (actorThread) {
			if (interrupt) actorThread.interrupt();
			try {
				actorThread.wait(msToWait);
			} catch (InterruptedException e) {
				ShatteredPixelDungeon.reportException(e);
			}
			return !Actor.processing();
		}
	}
	
	@Override
	public synchronized void onPause() {
		try {
			if (!Party.local().ready) waitForActorThread(500, false);
			Dungeon.saveAll();
			Badges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}

	//a layer of the dungeon itself: animation callbacks in here belong to the turn of whoever acts, see Party.current()
	private static class World extends Group {
		@Override
		public synchronized void update() {
			Party.beginWorldUpdate();
			try {
				super.update();
			} finally {
				Party.endWorldUpdate();
			}
		}
	}

	private static Thread actorThread;
	
	//sometimes UI changes can be prompted by the actor thread.
	// We queue any removed element destruction, rather than destroying them in the actor thread.
	private ArrayList<Gizmo> toDestroy = new ArrayList<>();

	//the actor thread processes at a maximum of 60 times a second
	//this caps the speed of resting for higher refresh rate displays
	private float notifyDelay = 1/60f;

	public static boolean updateItemDisplays = false;

	public static boolean tagDisappeared = false;
	public static boolean updateTags = false;

	private static float waterOfs = 0;

	//online: the graph of response times stays right above the log, which grows with its lines,
	//the chat and ping buttons above it
	private void placeNetGraph(){
		if (netGraph == null || log == null) return;
		float gx = log.left() + 1;
		float gy = log.textTop() - NetGraph.HEIGHT - 2;
		if (netGraph.left() != gx || netGraph.top() != gy){
			netGraph.setRect(gx, gy, NetGraph.WIDTH, NetGraph.HEIGHT);
		}
		float by = (netGraph.visible ? gy : log.textTop()) - ChatButton.HEIGHT - 2;
		if (chatButton.left() != gx || chatButton.top() != by){
			chatButton.setPos(gx, by);
			//with the bot there is no chat button, the ping button takes its place
			pingButton.setPos(gx, NetHost.bot ? by : by - ChatButton.HEIGHT - 2);
		}
	}

	@Override
	public synchronized void update() {
		if (logArea != null && log != null){
			float logTop = log.textTop();
			logArea.x = log.left();
			logArea.y = logTop;
			logArea.width = log.width();
			logArea.height = log.top() - logTop;
		}
		lastOffset = null;
		placeNetGraph();
		AutoPilot.update();
		NetBag.update();

		if (com.watabou.noosa.PostFx.screenFx) fx.updateScreen( Game.elapsed ); //SHD

		if (updateItemDisplays){
			updateItemDisplays = false;
			QuickSlotButton.refresh();
			InventoryPane.refresh();
			if (ActionIndicator.action instanceof MeleeWeapon.Charger) {
				//Champion weapon swap uses items, needs refreshing whenever item displays are updated
				ActionIndicator.refresh();
			}
		}

		if (!Party.inRun() || scene == null) {
			return;
		}

		super.update();

		if (notifyDelay > 0) notifyDelay -= Game.elapsed;
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.rules.Flood.animate(Dungeon.level); //SHD

		if (!Emitter.freezeEmitters) {
			waterOfs -= 5 * Game.elapsed;
			water.offsetTo( 0, waterOfs );
			waterOfs = water.offsetY(); //re-assign to account for auto adjust
		}

		//SHD: HP wrapped below zero by an int overflow stops the game: put it back before checking
		if (!Net.isClient()) for (Hero h : Party.heroes) if (h.HP < -Hero.HT_CAP) h.repairOverflowHP(); //SHD

		if (!Net.isClient() && !Actor.processing() && !Party.allDowned()) {
			if (actorThread == null || !actorThread.isAlive()) {
				
				actorThread = new Thread() {
					@Override
					public void run() {
						Actor.process();
					}
				};

				//if cpu cores are limited, game should prefer drawing the current frame
				if (Runtime.getRuntime().availableProcessors() == 1) {
					actorThread.setPriority(Thread.NORM_PRIORITY - 1);
				}
				actorThread.setName("SHPD Actor Thread");
				Thread.currentThread().setName("SHPD Render Thread");
				Actor.keepActorThreadAlive = true;
				actorThread.start();
			} else if (notifyDelay <= 0f) {
				notifyDelay += 1/60f;
				synchronized (actorThread) {
					actorThread.notify();
				}
			}
		}

		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor.ReactorClock.frame(com.badlogic.gdx.Gdx.graphics.getDeltaTime(), showingWindow(), this, uiCamera); //SHD
		if (Party.local().ready && Party.local().paralysed == 0) {
			log.newLine();
		}

		//online: a hint while the other player is choosing their action (4.6)
		if (partnerTurnHint != null){
			//(bots choose at once, this would only flicker)
			Hero me = Party.viewer();
			ArrayList<Integer> thinking = CoopUI.thinking();
			//several have their turn at the same time: each player sees who has chosen and who hasn't
			boolean chosen = me != null && EarlyChoice.chosen( me );
			boolean mine = me != null && me.isAlive() && !me.isDowned() && !chosen
					&& (!Net.partnerTurn() && me.ready || EarlyChoice.open( me ));
			ArrayList<Integer> decided = CoopUI.decided();
			//"your turn" is over once the choice is made
			if (chosen && turnBanner != null && turnBanner.parent == this) turnBanner.killAndErase();
			if (!mine){
				if (Net.isOnline() && turnBanner != null && turnBanner.parent == this) turnBanner.killAndErase();
			} else if (bannerDue > 0 && (bannerDue -= Game.elapsed) <= 0){
				bannerDue = 0;
				showBannerNow( Messages.get( CoopUI.class, "your_turn" ), me );
			}
			if (settled( mine, mine + "|" + chosen + "|" + thinking + "|" + decided )){
				for (PartnerPane p : partnerPanes) p.showTurn( thinking, decided );
				if (mine){
					partnerHint( "partner_has_chosen", decided );
				} else {
					partnerHint( chosen ? thinking.size() > 1 ? "partners_turn_chosen" : "partner_turn_chosen"
							: thinking.size() > 1 ? "partners_turn" : "partner_turn", thinking );
				}
				if (mine || partnerTurnHint.visible){
					hintKept = TurnTimer.mode() == TurnTimer.Mode.OFF ? 0 : HINT_KEEP;
				} else if (hintKept > 0){
					hintKept -= Game.elapsed;
					String text = Messages.get( CoopUI.class, "turn_runs" );
					if (!text.equals( shownHint )){
						shownHint = text;
						partnerTurnHint.text( text );
						partnerTurnHint.hardlight( 0x999999 );
						hintBelowBoss = null;
					}
					partnerTurnHint.visible = true;
				}
				//stays as long as this player has to choose, gently pulsing
				if (mine != ownTurnHint.visible) hintBelowBoss = null;
				ownTurnHint.visible = mine;
				placeHints();
				placeHintBack();
				showClock( mine, me, thinking );
			}
			if (ownTurnHint.visible) ownTurnHint.alpha(0.88f + 0.12f * (float) Math.sin(Game.timeTotal * 4));
		}

		if (updateTags){
			tagPing = pingIndicator != null && pingIndicator.visible;
			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;

			layoutTags();

		} else if (tagPing != (pingIndicator != null && pingIndicator.visible) ||
				tagAttack != attack.active ||
				tagLoot != loot.visible ||
				tagAction != action.visible ||
				tagResume != resume.visible) {

			boolean tagAppearing = (pingIndicator != null && pingIndicator.visible && !tagPing) ||
									(attack.active && !tagAttack) ||
									(loot.visible && !tagLoot) ||
									(action.visible && !tagAction) ||
									(resume.visible && !tagResume);

			tagPing = pingIndicator != null && pingIndicator.visible;
			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;

			//if a new tag appears, re-layout tags immediately
			//otherwise, wait until the hero acts, so as to not suddenly change their position
			if (tagAppearing)   layoutTags();
			else                tagDisappeared = true;

		}

		cellSelector.enable(Party.local().ready);

		if (!toDestroy.isEmpty()) {
			for (Gizmo g : toDestroy) {
				g.destroy();
			}
			toDestroy.clear();
		}
	}

	private int levelLength;

	//online client: the next floor may be here already while the scene of the old one is still to be replaced
	private boolean shows() {
		return !Net.isClient() || Dungeon.level == null || Dungeon.level.length() == levelLength;
	}

	@Override
	public synchronized void draw() {
		if (!shows()) return;
		if (!prepared) prepareWorld(); //SHD
		prepared = false; //SHD
		super.draw();
	}

	//between two steps of a walk the turn passes back and forth within moments, the plate must not flicker with it
	private static final float HINT_SETTLE = 0.35f;
	private String settledTurn = "";
	private float unsettled = 0;

	private boolean settled( boolean mine, String turn ){
		if (mine || TurnTimer.mode() != TurnTimer.Mode.OFF || turn.equals( settledTurn )
				|| (unsettled += Game.elapsed) >= HINT_SETTLE){
			settledTurn = turn;
			unsettled = 0;
			return true;
		}
		return false;
	}

	private String shownHint = "";

	private void partnerHint( String key, ArrayList<Integer> players ){
		partnerTurnHint.visible = !players.isEmpty();
		String text = players.isEmpty() ? "" : Messages.get( CoopUI.class, key, CoopUI.names( players ) );
		if (players.isEmpty() || text.equals( shownHint )) return;
		shownHint = text;
		partnerTurnHint.text( text );
		partnerTurnHint.hardlight( players.size() == 1 ? CoopUI.logColor( players.get( 0 ) ) : 0xCCCCCC );
		hintBelowBoss = null;
	}

	private Boolean hintBelowBoss = null;
	private static final int HINT_EDGE = 38;

	//at the top, but below the health bar of a boss. There the partners' panes are beside it in portrait
	private void placeHints(){
		boolean low = BossHealthBar.isAssigned();
		//with a turn timer the plate always has the size for two lines, a single one is in the middle
		boolean timed = TurnTimer.mode() != TurnTimer.Mode.OFF;
		boolean single = timed && !(ownTurnHint.visible && partnerTurnHint.visible);
		if (hintBelowBoss != null && hintBelowBoss == low && single == hintSingle) return;
		hintSingle = single;
		hintBelowBoss = low;
		float left = low && !landscape() && !partnerPanes.isEmpty() ? partnerPanes.get( 0 ).right() + 1 : 0;
		//beside the hero's portrait, not on top of it
		float edge = Math.max( left, landscape() ? 0 : HINT_EDGE );
		float top = low ? boss.bottom() + 2 : hintTop;
		plateTop = top - 3;
		plateHeight = timed ? ownTurnHint.height() + partnerTurnHint.height() + 8 : 0;
		if (single) top += (plateHeight - 6 - (ownTurnHint.visible ? ownTurnHint : partnerTurnHint).height()) / 2f;
		//the plate of the turn timer is wider than its text, all of it has to be beside the portrait
		float middle = left + (uiCamera.width - left) / 2f;
		if (timed) middle = Math.max( middle, edge + plateWidth() / 2f );
		ownTurnHint.setPos( Math.max( edge, middle - ownTurnHint.width() / 2f ), top );
		align( ownTurnHint );
		partnerTurnHint.maxWidth( (int) (uiCamera.width - edge - 6) );
		//below the hint for the own turn, or in its place
		partnerTurnHint.setPos( Math.max( edge, middle - partnerTurnHint.width() / 2f ),
				ownTurnHint.visible ? ownTurnHint.bottom() + 2 : top );
		align( partnerTurnHint );
	}

	//on a narrow screen as wide as there is room beside the portrait
	private float plateWidth(){
		return landscape() ? HINT_WIDTH : Math.min( HINT_WIDTH, uiCamera.width - HINT_EDGE - 5 );
	}

	private void placeHintBack(){
		RenderedTextBlock first = ownTurnHint.visible ? ownTurnHint : partnerTurnHint;
		RenderedTextBlock last = partnerTurnHint.visible ? partnerTurnHint : ownTurnHint;
		boolean timed = TurnTimer.mode() != TurnTimer.Mode.OFF;
		hintBack.visible = first.visible;
		if (!hintBack.visible) return;
		float left = Math.min( first.left(), last.left() ), right = Math.max( first.right(), last.right() );
		if (timed && right - left < plateWidth() - 8){
			float center = (left + right) / 2f;
			left = center - plateWidth() / 2f + 4;
			right = center + plateWidth() / 2f - 4;
		}
		hintBack.x = left - 4;
		hintBack.y = timed ? plateTop : first.top() - 3;
		hintBack.size( right - left + 8, timed ? plateHeight : last.bottom() - first.top() + 6 );
	}

	//how long the players may still think: the own time, or the shortest of those everybody waits for
	private void showClock( boolean mine, Hero me, ArrayList<Integer> thinking ){
		int seat = mine ? Party.indexOf( me ) : -1;
		if (!mine) for (int i : thinking){
			float left = TurnTimer.left( i );
			if (left >= 0 && (seat < 0 || left < TurnTimer.left( seat ))) seat = i;
		}
		float left = TurnTimer.left( seat );
		clockBar.visible = clockBack.visible = left >= 0 && hintBack.visible;
		if (!mine || left < 0) clockWarned = false;
		if (!clockBar.visible){
			clockText.visible = false;
			return;
		}
		float part = Math.min( 1, left / TurnTimer.total( seat ) );
		boolean soon = part < 0.34f;
		//right below the plate
		clockBack.size( hintBack.width() - 2, 5 );
		clockBack.x = hintBack.x + 1;
		clockBack.y = hintBack.y + hintBack.height() - 1;
		clockBar.size( Math.max( 1, (hintBack.width() - 4) * part ), 3 );
		clockBar.x = clockBack.x + 1;
		clockBar.y = clockBack.y + 1;
		clockBar.hardlight( soon ? 0xFF4433 : CoopUI.color( Party.get( seat ) ) );
		clockText.visible = mine;
		if (mine){
			String seconds = Integer.toString( (int) Math.ceil( left ) );
			if (!seconds.equals( clockText.text() )) clockText.text( seconds );
			clockText.hardlight( soon ? 0xFF4433 : 0xFFFFFF );
			clockText.setPos( hintBack.x + hintBack.width() - 5 - clockText.width(), ownTurnHint.top() );
			align( clockText );
		}
		//(with a turn every second or two it would never be quiet)
		if (mine && soon && !clockWarned && TurnTimer.total( seat ) > 2.5f){
			clockWarned = true;
			Sample.INSTANCE.play( Assets.Sounds.CLICK, 1f, 0.7f );
			if (SPDSettings.vibration()) Game.vibrate( 60 );
		}
	}

	private static Point lastOffset = null;

	@Override
	public synchronized Gizmo erase (Gizmo g) {
		Gizmo result = super.erase(g);
		if (result instanceof Window){
			lastOffset = ((Window) result).getOffset();
		}
		return result;
	}

	private boolean tagPing      = false;
	private boolean tagAttack    = false;
	private boolean tagLoot      = false;
	private boolean tagAction    = false;
	private boolean tagResume    = false;

	public static void layoutTags() {

		updateTags = false;

		if (scene == null) return;

		//move the camera center up a bit if we're on full UI and it is taking up lots of space
		if (scene.inventory != null && scene.inventory.visible
				&& (uiCamera.width < 460 && uiCamera.height < 300)){
			Camera.main.setCenterOffset(0, Math.min(300-uiCamera.height, 460-uiCamera.width) / Camera.main.zoom);
		} else {
			Camera.main.setCenterOffset(0, 0);
		}
		//Camera.main.panTo(Party.local().sprite.center(), 5f);

		//adjust spacing for elements based on display cutouts
		// We use ALL here as some elements can be a fair but up the side of the screen
		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_ALL );
		insets = insets.scale(1f / uiCamera.zoom);

		boolean tagsOnLeft = SPDSettings.flipTags();
		float tagWidth = Tag.SIZE + (tagsOnLeft ? insets.left : insets.right);
		float tagLeft = tagsOnLeft ? 0 : uiCamera.width - tagWidth;

		float y = SPDSettings.interfaceSize() == 0 ? scene.toolbar.top()-2 : scene.status.top()-2;
		if (SPDSettings.interfaceSize() == 0){
			if (tagsOnLeft) {
				scene.log.setRect(tagWidth, y, uiCamera.width - tagWidth - insets.right, 0);
			} else {
				scene.log.setRect(insets.left, y, uiCamera.width - tagWidth - insets.left, 0);
			}
		} else {
			if (tagsOnLeft) {
				scene.log.setRect(tagWidth, y, 160 - tagWidth, 0);
			} else {
				scene.log.setRect(insets.left, y, 160 - insets.left, 0);
			}
		}

		float pos = scene.toolbar.top();
		if (tagsOnLeft && SPDSettings.interfaceSize() > 0){
			pos = scene.status.top();
		}

		//online: the partner's ping, at the very bottom
		if (scene.tagPing){
			scene.pingIndicator.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.pingIndicator.flip(tagsOnLeft);
			pos = scene.pingIndicator.top();
		}

		//SHD: grimoire button always at the bottom of the tag stack
		if (scene.grimoireTag != null){
			scene.grimoireTag.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.grimoireTag.flip(tagsOnLeft);
			pos = scene.grimoireTag.top();
		}

		if (scene.tagAttack){
			scene.attack.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.attack.flip(tagsOnLeft);
			pos = scene.attack.top();
		}

		if (scene.tagLoot) {
			scene.loot.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.loot.flip(tagsOnLeft);
			pos = scene.loot.top();
		}

		if (scene.tagAction) {
			scene.action.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.action.flip(tagsOnLeft);
			pos = scene.action.top();
		}

		if (scene.tagResume) {
			scene.resume.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.resume.flip(tagsOnLeft);
			pos = scene.resume.top();
		}

		//always there in coop, so it sits on top of the others
		if (scene.fastForward != null) {
			scene.fastForward.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.fastForward.flip(tagsOnLeft);
		}
	}
	
	@Override
	protected void onBackPressed() {
		if (!cancel()) {
			add( new WndGame() );
		}
	}

	public void addCustomTile( CustomTilemap visual){
		Tilemap t = visual.create();
		customTiles.add( t );
		customTilemaps.add( t );
	}

	public void addCustomTerrain(CustomTilemap visual){
		Tilemap t = visual.create();
		customTerrain.add( t );
		customTilemaps.add( t );
	}

	public void addCustomWall( CustomTilemap visual){
		Tilemap t = visual.create();
		customWalls.add( t );
		customTilemaps.add( t );
	}

	public static void addToFloor( com.watabou.noosa.Visual sprite ) { if (scene != null && scene.heaps != null) scene.heaps.add( sprite ); } //SHD: something lying there that isn't an item

	private void addHeapSprite( Heap heap ) {
		ItemSprite sprite = heap.sprite = (ItemSprite)heaps.recycle( ItemSprite.class );
		sprite.revive();
		sprite.link( heap );
		heaps.add( sprite );
	}
	
	private void addDiscardedSprite( Heap heap ) {
		heap.sprite = (DiscardedItemSprite)heaps.recycle( DiscardedItemSprite.class );
		heap.sprite.revive();
		heap.sprite.link( heap );
		heaps.add( heap.sprite );
	}
	
	private void addBlobSprite( final Blob gas ) {
		if (gas.emitter == null) {
			BlobEmitter e = new BlobEmitter( gas ); //SHD: fire and magic glow while glow is on
			gases.add( e );
			if (gas instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire
					|| gas instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno
					|| gas instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire
					|| gas instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity
					|| gas instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy
					|| gas instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater
					|| gas instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom.EternalFire) {
				fx.addBloom( e );
			}
		}
	}
	
	private synchronized void addMobSprite( Mob mob ) {
		CharSprite sprite = mob.sprite();
		sprite.visible = sprite.visibleOutOfFFOV || Dungeon.level.heroFOV[mob.pos] || com.shatteredpixel.shatteredpixeldungeon.hacks.MultiCellBody.visible(mob, Dungeon.level, Dungeon.level.heroFOV); //SHD
		mobs.add( sprite );
		sprite.link( mob );
		sortMobSprites();
	}

	//ensures that mob sprites are drawn from top to bottom, in case of overlap
	public static void sortMobSprites(){
		if (scene != null){
			synchronized (scene) {
				scene.mobs.sort(new Comparator() {
					@Override
					public int compare(Object a, Object b) {
						//elements that aren't visual go to the end of the list
						if (a instanceof Visual && b instanceof Visual) {
							return (int) Math.signum((((Visual) a).y + ((Visual) a).height())
									- (((Visual) b).y + ((Visual) b).height()));
						} else if (a instanceof Visual){
							return -1;
						} else if (b instanceof Visual){
							return 1;
						} else {
							return 0;
						}
					}
				});
			}
		}
	}
	
	private synchronized void prompt( String text ) {
		
		if (prompt != null) {
			prompt.killAndErase();
			toDestroy.add(prompt);
			prompt = null;
		}
		
		if (text != null) {
			prompt = new Toast( text ) {
				@Override
				protected void onClose() {
					cancel();
				}
			};
			prompt.camera = uiCamera;
			prompt.setPos( (uiCamera.width - prompt.width()) / 2, uiCamera.height - 60 );

			if (inventory != null && inventory.visible && prompt.right() > inventory.left() - 10){
				prompt.setPos(inventory.left() - prompt.width() - 10, prompt.top());
			}

			add( prompt );
		}
	}
	
	private void showBanner( Banner banner ) {
		banner.camera = uiCamera;

		float offset = Camera.main.centerOffset.y;
		banner.x = align( uiCamera, (uiCamera.width - banner.width) / 2 );
		banner.y = align( uiCamera, (uiCamera.height - banner.height) / 2 - 32 - offset );

		addToFront( banner );
	}
	
	// -------------------------------------------------------
	
	public static void add( Blob gas ) {
		Actor.add( gas );
		if (scene != null) {
			scene.addBlobSprite( gas );
		}
	}
	
	public static void add( Heap heap ) {
		if (scene != null) {
			//heaps that aren't added as part of levelgen don't count for exploration bonus
			heap.autoExplored = true;
			scene.addHeapSprite( heap );
		}
	}
	
	public static void discard( Heap heap ) {
		if (scene != null) {
			scene.addDiscardedSprite( heap );
		}
	}
	
	public static void add( Mob mob ) {
		add( mob, 0);
	}

	public static void addSprite( Mob mob ) {
		scene.addMobSprite( mob );
	}
	
	public static void add( Mob mob, float delay ) {
		Dungeon.level.mobs.add( mob );
		//mobs added on partial turns wait until next full turn to act
		delay = (float)Math.ceil(Actor.now() + delay) - Actor.now();
		if (scene != null) {
			scene.addMobSprite(mob);
			Actor.addDelayed(mob, delay);
			mob.spendToWhole();
		}
	}
	
	public static void add( EmoIcon icon ) {
		scene.emoicons.add( icon );
	}
	
	public static void add( CharHealthIndicator indicator ){
		if (scene != null) scene.healthIndicators.add(indicator);
	}
	
	public static void add( CustomTilemap t, boolean wall ){
		if (scene == null) return;
		if (wall){
			scene.addCustomWall(t);
		} else {
			scene.addCustomTile(t);
		}
	}
	
	public static void effect( Visual effect ) {
		if (scene != null) scene.effects.add( effect );
	}

	public static void effectOverFog( Visual effect ) {
		if (scene != null) scene.overFogEffects.add( effect );
	}
	
	public static CheckedCell checkedCell( int pos, int source ){
		if (Net.isHost()) NetEvents.cell( "chk", pos, source );
		if (scene != null) {
			CheckedCell check = (CheckedCell) scene.checkedCells.recycle(CheckedCell.class);
			check.reset(pos, source);
			return check;
		} else {
			return null;
		}
	}

	public static TargetedCell targetedCell(int pos, float delay){
		GameScene current = scene;
		if (current == null || current.targetedCells == null) return null;
		Group group = current.targetedCells;
		synchronized (group) { //SHD
			synchronized (TargetedCell.cells) {
				TargetedCell cell = TargetedCell.cells.get(pos);
				if (cell == null) cell = (TargetedCell) group.recycle(TargetedCell.class);
				cell.reset(pos, Actor.now() + delay);
				return cell;
			}
		}
	}

	public static Ripple ripple( int pos ) {
		if (Net.isHost()) NetEvents.cell( "rip", pos, -1 );
		if (scene != null) {
			Ripple ripple = (Ripple) scene.ripples.recycle(Ripple.class);
			ripple.reset(pos);
			return ripple;
		} else {
			return null;
		}
	}
	
	public static synchronized SpellSprite spellSprite() {
		return (SpellSprite)scene.spells.recycle( SpellSprite.class );
	}
	
	public static synchronized Emitter emitter() {
		if (scene != null) {
			Emitter emitter = (Emitter)scene.emitters.recycle( Emitter.class );
			emitter.revive();
			scene.fx.addBloom( emitter ); //SHD
			return emitter;
		} else {
			return null;
		}
	}

	public static synchronized Emitter floorEmitter() {
		if (scene != null) {
			Emitter emitter = (Emitter)scene.floorEmitters.recycle( Emitter.class );
			emitter.revive();
			return emitter;
		} else {
			return null;
		}
	}
	
	public static FloatingText status() {
		return scene != null ? (FloatingText)scene.statuses.recycle( FloatingText.class ) : null;
	}
	
	public static void pickUp( Item item, int pos ) {
		if (scene != null) scene.toolbar.pickup( item, pos );
	}

	public static void pickUpJournal( Item item, int pos ) {
		if (scene != null) scene.menu.pickup( item, pos );
	}

	public static void flashForDocument( Document doc, String page ){
		if (scene != null) {
			if (doc == Document.ADVENTURERS_GUIDE){
				if (!page.equals(Document.GUIDE_INTRO)) {
					if (SPDSettings.interfaceSize() == 0) {
						GLog.p(Messages.get(Guidebook.class, "hint_mobile"));
					} else {
						GLog.p(Messages.get(Guidebook.class, "hint_desktop", KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(SPDAction.JOURNAL, ControllerHandler.isControllerConnected()))));
					}
				}
				Party.local().sprite.showStatus(CharSprite.POSITIVE, Messages.get(Guidebook.class, "hint_status"));
			}
			scene.menu.flashForPage( doc, page );
		}
	}

	public static void endIntro(){
		if (scene != null){
			SPDSettings.intro(false);
			scene.add(new Tweener(scene, 2f){
				@Override
				protected void updateValues(float progress) {
					if (progress <= 0.5f) {
						scene.status.alpha(2*progress);
						scene.status.visible = scene.status.active = true;
						scene.toolbar.visible = scene.toolbar.active = false;
						if (scene.inventory != null) scene.inventory.visible = scene.inventory.active = false;
					} else {
						scene.status.alpha(1f);
						scene.status.visible = scene.status.active = true;
						scene.toolbar.alpha((progress - 0.5f)*2);
						scene.toolbar.visible = scene.toolbar.active = true;
						if (scene.inventory != null){
							scene.inventory.visible = scene.inventory.active = true;
							scene.inventory.alpha((progress - 0.5f)*2);
						}
					}
				}
			});
			GameLog.wipe();
			if (SPDSettings.interfaceSize() == 0){
				GLog.p(Messages.get(GameScene.class, "tutorial_ui_mobile"));
			} else {
				GLog.p(Messages.get(GameScene.class, "tutorial_ui_desktop",
						KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(SPDAction.HERO_INFO, ControllerHandler.isControllerConnected())),
						KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(SPDAction.INVENTORY, ControllerHandler.isControllerConnected()))));
			}

			//clear hidden doors, it's floor 1 so there are only the entrance ones
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (Dungeon.level.map[i] == Terrain.SECRET_DOOR){
					Dungeon.level.discover(i);
					discoverTile(i, Terrain.SECRET_DOOR);
				}
			}
		}
	}
	
	public static void updateKeyDisplay(){
		if (scene != null && scene.menu != null) scene.menu.updateKeys();
	}

	public static void showlevelUpStars(){
		if (scene != null && scene.status != null) scene.status.showStarParticles();
	}

	public static void updateAvatar(){
		if (scene != null && scene.status != null) scene.status.updateAvatar();
	}

	public static void resetMap() {
		if (scene != null) {
			if (scene.light != null) scene.light.mapReplaced( Dungeon.level ); //SHD
			scene.tiles.map(Dungeon.level.map, Dungeon.level.width() );
			scene.occlusion.map(Dungeon.level.map, Dungeon.level.width() );
			scene.visualGrid.map(Dungeon.level.map, Dungeon.level.width() );
			scene.terrainFeatures.map(Dungeon.level.map, Dungeon.level.width() );
			scene.raisedTerrain.map(Dungeon.level.map, Dungeon.level.width() );
			scene.walls.map(Dungeon.level.map, Dungeon.level.width() );
		}
		updateFog();
	}

	//updates the whole map
	public static void updateMap() {
		if (scene != null) {
			if (scene.light != null) scene.light.mapChanged( Dungeon.level ); //SHD
			scene.tiles.updateMap();
			scene.occlusion.updateMap();
			scene.visualGrid.updateMap();
			scene.terrainFeatures.updateMap();
			scene.raisedTerrain.updateMap();
			scene.walls.updateMap();
			for (Tilemap cust : scene.customTilemaps){
				cust.updateMap();
			}
			updateFog();
		}
	}
	
	//SHD: a door of the dungeon light isn't on its way any more
	public static void updateDoor( int cell ) {
		if (scene != null) {
			scene.tiles.updateMapCell( cell );
			scene.visualGrid.updateMapCell( cell );
			scene.walls.updateMapCell( cell );
		}
	}

	public static void updateMap( int cell ) {
		if (scene != null) {
			if (scene.light != null) scene.light.mapChanged( Dungeon.level, cell ); //SHD
			scene.tiles.updateMapCell( cell );
			scene.occlusion.updateMapCell( cell );
			scene.visualGrid.updateMapCell( cell );
			scene.terrainFeatures.updateMapCell( cell );
			scene.raisedTerrain.updateMapCell( cell );
			scene.walls.updateMapCell( cell );
			for (Tilemap cust : scene.customTilemaps){
				cust.updateMapCell( cell );
			}
			//update adjacent cells too
			updateFog( cell, 1 );
		}
	}

	public static void plantSeed( int cell ) {
		if (scene != null) {
			scene.terrainFeatures.growPlant( cell );
		}
	}

	public static void discoverTile( int pos, int oldValue ) {
		if (scene != null) {
			scene.tiles.discover( pos, oldValue );
		}
	}
	
	public static void show( Window wnd ) {
		//coop: windows for a remote player are sent to their device (4.2)
		if (PlayerPrompts.isRemoteTarget()) {
			PlayerPrompts.remote().show(PlayerPrompts.target(), wnd);
			return;
		}
		showLocal( wnd );
	}

	public static void showLocal( Window wnd ) {
		if (scene != null) {
			cancel();

			//If a window is already present (or was just present)
			// then inherit the offset it had
			if (scene.inventory != null && scene.inventory.visible){
				Point offsetToInherit = null;
				for (Gizmo g : scene.members){
					if (g instanceof Window) offsetToInherit = ((Window) g).getOffset();
				}
				if (lastOffset != null) {
					offsetToInherit = lastOffset;
				}
				if (offsetToInherit != null && !offsetToInherit.isZero()) {
					wnd.offset(offsetToInherit);
					wnd.boundOffsetWithMargin(3);
				}
			}

			scene.addToFront(wnd);
		}
	}

	public static boolean showingWindow(){
		return showingWindow( Window.class );
	}

	public static boolean showingWindow( Class<? extends Window> type ){
		if (scene == null) return false;

		for (Gizmo g : scene.members){
			if (type.isInstance(g)) return true;
		}

		return false;
	}

	public static boolean interfaceBlockingHero(){
		if (scene == null) return false;

		if (showingWindow()) return true;

		if (scene.inventory != null && scene.inventory.isSelecting()){
			return true;
		}

		return false;
	}

	public static void toggleInvPane(){
		if (scene != null && scene.inventory != null){
			if (scene.inventory.visible){
				scene.inventory.visible = scene.inventory.active = invVisible = false;
				scene.toolbar.setPos(scene.toolbar.left(), uiCamera.height-scene.toolbar.height());
			} else {
				scene.inventory.visible = scene.inventory.active = invVisible = true;
				scene.toolbar.setPos(scene.toolbar.left(), scene.inventory.top()-scene.toolbar.height());
			}
			layoutTags();
		}
	}

	public static void centerNextWndOnInvPane(){
		if (scene != null && scene.inventory != null && scene.inventory.visible){
			lastOffset = new Point((int)scene.inventory.centerX() - uiCamera.width/2,
					(int)scene.inventory.centerY() - uiCamera.height/2);
		}
	}

	public static void nextWndOffset(Point ofs){
		if (scene != null){
			lastOffset = ofs;
		}
	}

	public static void updateFog(){
		if (scene != null) {
			scene.fog.updateFog();
			scene.wallBlocking.updateMap();
		}
	}

	public static void updateFog(int x, int y, int w, int h){
		if (scene != null) {
			scene.fog.updateFogArea(x, y, w, h);
			scene.wallBlocking.updateArea(x, y, w, h);
		}
	}
	
	public static void updateFog( int cell, int radius ){
		if (scene != null) {
			scene.fog.updateFog( cell, radius );
			scene.wallBlocking.updateArea( cell, radius );
		}
	}
	
	public static void afterObserve() {
		if (scene != null) {
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob.sprite != null) {
					mob.sprite.visible = mob.sprite.visibleOutOfFFOV || Dungeon.level.heroFOV[mob.pos] || com.shatteredpixel.shatteredpixeldungeon.hacks.MultiCellBody.visible(mob, Dungeon.level, Dungeon.level.heroFOV); //SHD
				}
				if (mob instanceof Ghoul){
					for (Ghoul.GhoulLifeLink link : mob.buffs(Ghoul.GhoulLifeLink.class)){
						link.updateVisibility();
					}
				}
			}
		}
	}

	public static void flash( int color ) {
		flash( color, true);
	}

	public static void flash( int color, boolean lightmode ) {
		if (Net.isHost()) NetEvents.flash( color, lightmode );
		if (scene != null) {
			//don't want to do this on the actor thread
			ShatteredPixelDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					//greater than 0 to account for negative values (which have the first bit set to 1)
					if (scene != null) {
						if (color > 0 && color < 0x01000000) {
							scene.fadeIn(0xFF000000 | color, lightmode);
						} else {
							scene.fadeIn(color, lightmode);
						}
					}
				}
			});
		}
	}

	public static void gameOver() {
		if (scene == null) return;
		if (Net.isHost()) NetHost.gameOver();
		showGameOver( false );
	}

	//online client: the same screen as on the host, the host decides about a new game
	public static void clientGameOver() {
		if (scene == null) return;
		showGameOver( true );
	}

	private static void showGameOver( final boolean onlineClient ) {
		Banner gameOver = new Banner( BannerSprites.get( BannerSprites.Type.GAME_OVER ) );
		gameOver.show( 0x000000, 2f );
		scene.showBanner( gameOver );

		//coop: a new run starts from the coop menu, the title ends the online game
		final boolean coop = Party.isCoop() || Net.isOnline();
		StyledButton restart = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
				coop ? Messages.get(NetClient.class, "to_title") : Messages.get(StartScene.class, "new"), 9){
			@Override
			protected void onClick() {
				if (coop) {
					Net.stopAll();
					ShatteredPixelDungeon.switchNoFade(TitleScene.class);
				} else {
					GamesInProgress.selectedClass = Party.first().heroClass;
					GamesInProgress.curSlot = GamesInProgress.firstEmpty();
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
				}
			}

			@Override
			public void update() {
				alpha((float)Math.pow(gameOver.am, 2));
				super.update();
			}
		};
		restart.icon(Icons.get(Icons.ENTER));
		restart.alpha(0);
		restart.camera = uiCamera;
		float offset = Camera.main.centerOffset.y;
		restart.setSize(Math.max(80, restart.reqWidth()), 20);
		restart.setPos(
				align(uiCamera, (restart.camera.width - restart.width()) / 2),
				align(uiCamera, (restart.camera.height - restart.height()) / 2 + 8 - offset)
		);
		scene.add(restart);

		StyledButton menu = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(WndKeyBindings.class, "menu"), 9){
			@Override
			protected void onClick() {
				GameScene.show(new WndGame());
			}

			@Override
			public void update() {
				alpha((float)Math.pow(gameOver.am, 2));
				super.update();
			}
		};
		menu.icon(Icons.get(Icons.PREFS));
		menu.alpha(0);
		menu.camera = uiCamera;
		menu.setSize(Math.max(80, menu.reqWidth()), 20);
		menu.setPos(
				align(uiCamera, (menu.camera.width - menu.width()) / 2),
				restart.bottom() + 2
		);
		//the game menu of a client has nothing left to do after the game
		if (!onlineClient) scene.add(menu);

		//coop: back to the last save instead of starting over. Online the host loads it and stays the host,
		//the client joins again and waits in the lobby until the host is back in the game.
		final int slot = GamesInProgress.curSlot;
		final String invite = SPDSettings.coopLastInvite();
		boolean rejoin = onlineClient && invite != null && !invite.isEmpty();
		boolean load = Net.isHost() && Party.isCoop() && BalanceParam.savingAllowed() && CoopSaves.hasBackup(slot);
		if (rejoin || load) {
			StyledButton again = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
					Messages.get(CoopSaves.class, rejoin ? "rejoin" : "load"), 9){
				@Override
				protected void onClick() {
					if (rejoin){
						WndNetJoin.joinWith(invite);
					} else if (CoopSaves.restore(slot)){
						GamesInProgress.curSlot = slot;
						Party.reset();
						Dungeon.daily = Dungeon.dailyReplay = false;
						ActionIndicator.clearAction();
						InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
						ShatteredPixelDungeon.switchScene(InterlevelScene.class);
					}
				}

				@Override
				public void update() {
					alpha((float)Math.pow(gameOver.am, 2));
					super.update();
				}
			};
			again.icon(Icons.get(Icons.REPEAT));
			again.alpha(0);
			again.camera = uiCamera;
			again.setSize(Math.max(80, again.reqWidth()), 20);
			again.setPos(
					align(uiCamera, (again.camera.width - again.width()) / 2),
					(onlineClient ? restart : menu).bottom() + 2
			);
			scene.add(again);
		}
	}
	
	/**
	 * Called on the render thread when the controlled hero changes in coop.
	 */
	public static void onHeroSwitch( Hero hero ){
		if (scene == null) return;

		if (hero.sprite instanceof HeroSprite) Camera.main.panFollow(hero.sprite, 5f);
		refreshHeroUI( hero );
		showTurnBanner( hero );

	}

	public static Group effectsGroup(){
		return scene != null ? scene.effects : null;
	}

	private static boolean toldEarly = false;
	//only the latest one is shown
	private static TurnBanner turnBanner;

	public static void showTurnBanner( Hero hero ){
		if (scene == null) return;
		NetChat.onTurn( hero );
		if (NetHost.bot && hero != Party.viewer()) return;
		//with a turn timer it would never be gone, the hint at the top is enough
		if (TurnTimer.mode() != TurnTimer.Mode.OFF) return;
		//both have their turn at the same time: said once, not again when the game asks this hero
		if (hero != Party.viewer()){
			toldEarly = EarlyChoice.open( Party.viewer() );
			if (toldEarly) hero = Party.viewer();
		} else if (toldEarly){
			toldEarly = false;
			return;
		}
		//viewer, not local: on the host local() is the partner's hero while their turn is handled
		String text = hero == Party.viewer() && Net.isOnline()
				? Messages.get(CoopUI.class, "your_turn")
				: Messages.get(CoopUI.class, "turn", CoopUI.name(hero));
		if (Net.isOnline()){
			//the plate at the top says it all the time. The big one is only for a player who doesn't notice it,
			//between the steps of a walk it would flash all the time
			bannerDue = hero == Party.viewer() ? BANNER_AFTER : 0;
			return;
		}
		showBannerNow( text, hero );
	}

	private static final float BANNER_AFTER = 1.5f;
	//seconds until the big "your turn", 0 if none is due
	private static float bannerDue = 0;

	private static void showBannerNow( String text, Hero hero ){
		if (turnBanner != null && turnBanner.parent == scene) turnBanner.killAndErase();
		TurnBanner banner = turnBanner = new TurnBanner(text, CoopUI.color(hero));
		banner.camera = uiCamera;
		//lower with three or four heroes, their panes take that place
		banner.setPos((uiCamera.width - banner.width())/2f, uiCamera.height / (Party.size() > 2 && !landscape() ? 3f : 4f));
		align(banner);
		scene.addToFront(banner);
	}

	//points all hero related UI at a hero, the camera stays where it is
	public static void refreshHeroUI( Hero hero ){
		if (scene == null) return;

		if (hero.sprite instanceof HeroSprite){
			scene.hero = (HeroSprite) hero.sprite;
		}

		ActionIndicator.onHeroSwitch();
		BuffIndicator.refreshHero();
		AttackIndicator.updateState();
		updateItemDisplays = true;
		updateTags = true;
	}

	private static int visualsKey(){
		Level l = Dungeon.level;
		int key = l.length();
		for (int i = 0; i < l.length(); i++){
			int t = l.map[i];
			if (t == Terrain.WALL_DECO || t == Terrain.REGION_DECO || t == Terrain.REGION_DECO_ALT
					|| (l.pit != null && l.pit[i]) || (l.water != null && l.water[i])){
				key = 31 * key + i * 64 + t;
			}
		}
		return key;
	}

	/**
	 * Online coop client: shows a new state of the current level, received from the host.
	 * Instead of rebuilding the scene, existing sprites are handed over to the new characters,
	 * characters which moved one cell are animated.
	 */
	public static void rebindSnapshot( ArrayList<Char> oldChars, Level shown, boolean[][] seen ){
		if (scene != null) scene.doRebindSnapshot( oldChars, shown, seen );
		WndBag.refreshForNewState();
	}

	//debug interface: what is shown compared to the level
	public static String outdated(){
		if (scene == null || Dungeon.level == null) return "none";
		int shown = 0, wrong = 0, heapsWrong = 0;
		for (Gizmo g : scene.heaps.membersCopy()) if (g != null && g.alive && g.exists) shown++;
		for (Heap h : Dungeon.level.heaps.valueList()) if (h.sprite == null || h.sprite.parent != scene.heaps || !h.sprite.alive || h.sprite.heap != h) heapsWrong++;
		String layers = "";
		for (DungeonTilemap t : new DungeonTilemap[]{scene.tiles, scene.occlusion, scene.visualGrid, scene.raisedTerrain, scene.walls, scene.terrainFeatures}) layers += t.outdated() + " ";
		return "layers " + layers + "heaps " + Dungeon.level.heaps.size + " shown " + shown + " wrong " + heapsWrong;
	}

	//the terrain which the layers of the map draw, they keep this array
	private boolean takeOverTerrain( Level shown ){
		Level now = Dungeon.level;
		boolean same = Arrays.equals( shown.map, now.map )
				&& Arrays.equals( shown.passable, now.passable ) && Arrays.equals( shown.solid, now.solid )
				&& Arrays.equals( shown.avoid, now.avoid ) && Arrays.equals( shown.water, now.water )
				&& Arrays.equals( shown.pit, now.pit );
		System.arraycopy( now.map, 0, shown.map, 0, now.map.length );
		now.map = shown.map;
		return same;
	}

	private static boolean sameObjects( ArrayList<CustomTilemap> a, ArrayList<CustomTilemap> b ){
		if (a.size() != b.size()) return false;
		for (int i = 0; i < a.size(); i++) if (a.get(i) != b.get(i)) return false;
		return true;
	}

	//the fog around the own heroes is always updated by Dungeon.observe(), this is for the rest
	private void updateChangedFog( boolean[][] seen ){
		Level now = Dungeon.level;
		int w = now.width(), left = w, right = -1, top = now.height(), bottom = -1;
		for (int i = 0; i < now.length(); i++){
			if (seen[0][i] != now.heroFOV[i] || seen[1][i] != now.visited[i] || seen[2][i] != now.mapped[i]){
				int x = i % w, y = i / w;
				left = Math.min( left, x );
				right = Math.max( right, x );
				top = Math.min( top, y );
				bottom = y;
			}
		}
		if (right < 0) return;
		//a cell more on each side, the walls beside it look different too
		left = Math.max( 0, left - 1 );
		top = Math.max( 0, top - 1 );
		right = Math.min( w - 1, right + 1 );
		bottom = Math.min( now.height() - 1, bottom + 1 );
		updateFog( left, top, right - left + 1, bottom - top + 1 );
	}

	private void rebindFloor( Level shown, boolean sameTerrain ){
		if (light != null) light.follow( Dungeon.level ); //SHD: before the tiles are looked up again
		if (!sameTerrain){
			for (DungeonTilemap layer : new DungeonTilemap[]{tiles, occlusion, visualGrid, raisedTerrain, walls}) layer.refresh();
		}
		terrainFeatures.setFeatures( Dungeon.level.plants, Dungeon.level.traps );
		terrainFeatures.refresh();

		//torches, wind, water flow: rebuilt only if the cells they depend on changed (e.g. tengu's arena),
		//on the host the level does that itself when it changes its map
		int key = visualsKey();
		if (key != levelVisualsKey){
			levelVisualsKey = key;
			Group fresh = Dungeon.level.addVisuals();
			levelVisuals.parent.replace( levelVisuals, fresh );
			if (light != null) light.replaced( levelVisuals, fresh ); //SHD
			levelVisuals.destroy();
			levelVisuals = fresh;
		}

		if (!sameTerrain || !sameObjects( shown.customTiles, Dungeon.level.customTiles )
				|| !sameObjects( shown.customTerrain, Dungeon.level.customTerrain )
				|| !sameObjects( shown.customWalls, Dungeon.level.customWalls )){
			//groups keep empty slots where members were erased
			for (Group g : new Group[]{customTiles, customTerrain, customWalls}){
				for (Gizmo m : g.membersCopy()) if (m != null) m.destroy();
				g.clear();
			}
			customTilemaps.clear();
			for( CustomTilemap visual : Dungeon.level.customTiles) addCustomTile(visual);
			for( CustomTilemap visual : Dungeon.level.customTerrain) addCustomTerrain(visual);
			for( CustomTilemap visual : Dungeon.level.customWalls) addCustomWall(visual);
		}

		//cells where an attack lands soon: they come with the level, but are only shown when a scene is built
		for (Gizmo g : targetedCells.membersCopy()) if (g != null) g.killAndErase();
		targetedCells.clear();
		for (TargetedCell cell : TargetedCell.cells.valueList()){
			cell.reset(cell.pos, cell.time);
			targetedCells.add(cell);
		}

		//items on the floor
		HashSet<Gizmo> kept = new HashSet<>();
		ArrayList<Heap> fresh = new ArrayList<>();
		for (Heap heap : Dungeon.level.heaps.valueList()){
			if (heap.sprite != null && heap.sprite.heap == heap && heap.sprite.parent == heaps && heap.sprite.alive) kept.add( heap.sprite );
			else fresh.add( heap );
		}
		for (Gizmo g : heaps.membersCopy()) if (g != null && !kept.contains( g )) g.killAndErase();
		for (Heap heap : fresh) addHeapSprite( heap );
	}

	private synchronized void doRebindSnapshot( ArrayList<Char> oldChars, Level shown, boolean[][] seen ){
		//only the characters are new, see StateDiff
		boolean sameTerrain = shown == Dungeon.level || takeOverTerrain( shown );
		if (shown != Dungeon.level) rebindFloor( shown, sameTerrain );

		//characters
		HashMap<Integer, Char> previous = new HashMap<>();
		for (Char ch : oldChars) previous.put( ch.id(), ch );
		HashSet<CharSprite> used = new HashSet<>();

		ArrayList<Char> current = new ArrayList<>(Party.heroes);
		current.addAll(Dungeon.level.mobs);
		for (Char ch : current){
			Char old = previous.get( ch.id() );
			CharSprite s = old != null ? old.sprite : null;
			//SHD: a hero who has become another class or a ghost looks different
			boolean newLook = ch instanceof Hero && old instanceof Hero && !com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue.RogueForm.texture((Hero) old)
					.equals(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.trogue.RogueForm.texture((Hero) ch));
			if (newLook) updateAvatar();
			if (s != null && old.getClass() == ch.getClass() && !newLook && s.parent == mobs && !used.contains(s)){
				used.add(s);
				//the old character is gone, its counters must not keep an effect (a cloak which ended) on the sprite
				old.invisible = 0;
				old.paralysed = 0;
				for (Buff b : old.buffs()) b.fx(false);
				s.hideSleep();
				s.hideAlert();
				s.hideLost();
				//a step which only came with the state (two of them with haste). The sprite walks there from where it is
				//now, before it is placed at the new cell by link()
				boolean walks = old.pos != ch.pos && s.visible && Dungeon.level.distance(old.pos, ch.pos) <= 2;
				if (walks) s.move( old.pos, ch.pos );
				boolean flip = s.flipHorizontal;
				if (s instanceof HeroSprite) ((HeroSprite) s).linkHoldingCamera( ch );
				else s.link( ch );
				s.flipHorizontal = flip;
				if (!walks && old.pos != ch.pos && s instanceof HeroSprite && ((HeroSprite) s).isCameraTarget()
						&& !Camera.main.userMoved){
					//the own hero was moved (e.g. teleported, or two steps in one state with haste), the only reason for
					//the camera to follow. Not if the player moved the camera away by hand (E80).
					Camera.main.panFollow( s, 5f );
				}
				boolean down = !ch.isAlive() || (ch instanceof Hero && ((Hero) ch).isDowned());
				if (down && !s.showsDeath()) s.die();
				else if (!down && s.showsDeath()) s.revive();
				for (Buff b : ch.buffs()) b.fx(true);
				if (s instanceof HeroSprite) ((HeroSprite) s).updateLook();
			} else if (ch instanceof Hero){
				HeroSprite sprite = new HeroSprite((Hero) ch);
				sprite.place( ch.pos );
				sprite.updateArmor();
				mobs.add( sprite );
				used.add( sprite );
			} else {
				addMobSprite( (Mob) ch );
				used.add( ch.sprite );
			}
		}
		for (Char old : oldChars){
			CharSprite s = old.sprite;
			if (s == null || used.contains(s) || s.parent != mobs) continue;
			if (s.visible && !(old instanceof Hero) && !s.showsDeath()){
				s.die();
			} else {
				s.killAndErase();
			}
		}
		//sprites of characters the state doesn't know (e.g. made by an effect): gone with their bars
		for (Gizmo g : mobs.membersCopy()){
			if (g instanceof CharSprite && !used.contains(g) && ((CharSprite) g).ch != null
					&& !((CharSprite) g).showsDeath() && !current.contains(((CharSprite) g).ch)){
				((CharSprite) g).killAndErase();
			}
		}
		sortMobSprites();

		//gases
		boolean sameGases = true;
		for (Blob blob : Dungeon.level.blobs.values()) if (blob.emitter == null || blob.emitter.parent != gases) sameGases = false;
		if (!sameGases || Dungeon.level.blobs.isEmpty()){
			for (Gizmo g : gases.membersCopy()) if (g != null) g.destroy();
			gases.clear();
			for (Blob blob : Dungeon.level.blobs.values()) {
				blob.emitter = null;
				addBlobSprite( blob );
			}
		}

		Dungeon.observe();
		if (sameTerrain) updateChangedFog( seen );
		else updateFog();
		afterObserve();

		refreshHeroUI( Party.local() );
		AttackIndicator.target( null );
		QuickSlotButton.refresh();
		InventoryPane.refresh();
	}

	public static void bossSlain() {
		if (!Party.allDowned()) {
			com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TooCruel.bossSlain(); //SHD
			Banner bossSlain = new Banner( BannerSprites.get( BannerSprites.Type.BOSS_SLAIN ) );
			bossSlain.show( 0xFFFFFF, 0.3f, 5f );
			scene.showBanner( bossSlain );
			
			Sample.INSTANCE.play( Assets.Sounds.BOSS );
		}
	}
	
	//debug interface: where a tap hits the game log, in screen coordinates
	public static Point logTapPoint(){
		if (scene == null || scene.logArea == null || scene.logArea.height <= 0) return null;
		return uiCamera.cameraToScreen( scene.logArea.x + scene.logArea.width / 2f, scene.logArea.y + scene.logArea.height / 2f );
	}

	public static void handleCell( int cell ) {
		cellSelector.select( cell, PointerEvent.LEFT );
	}

	//the window in front, if any (testing: coop autopilot)
	public static Window topWindow(){
		if (scene == null) return null;
		Window top = null;
		for (Gizmo g : scene.members.toArray(new Gizmo[0])){
			if (g instanceof Window && g.alive && g.visible) top = (Window) g;
		}
		return top;
	}

	//true while a cell has to be chosen for something (a target), not for a normal move
	public static boolean cellPromptActive(){
		return cellSelector != null && cellSelector.listener != null && cellSelector.listener != defaultCellListener;
	}
	
	public static void selectCell( CellSelector.Listener listener ) {
		if (listener != defaultCellListener && EarlyChoice.answer( listener )) return;
		if (listener != defaultCellListener && PlayerPrompts.isRemoteTarget()) {
			PlayerPrompts.remote().selectCell(PlayerPrompts.target(), listener);
			return;
		}
		selectCellLocal( listener );
	}

	public static void selectCellLocal( CellSelector.Listener listener ) {
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener){
			cellSelector.listener.onSelect(null);
		}
		cellSelector.listener = listener;
		cellSelector.enabled = Party.local().ready || listener instanceof CellSelector.AnytimeListener;
		if (scene != null) {
			scene.prompt(listener.prompt());
		}
	}
	
	public static boolean cancelCellSelector() {
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener) {
			cellSelector.resetKeyHold();
			cellSelector.cancel();
			return true;
		} else {
			return false;
		}
	}
	
	public static WndBag selectItem( WndBag.ItemSelector listener ) {
		if (PlayerPrompts.isRemoteTarget()) {
			PlayerPrompts.remote().selectItem(PlayerPrompts.target(), listener);
			return null;
		}
		return selectItemLocal( listener );
	}

	public static WndBag selectItemLocal( WndBag.ItemSelector listener ) {
		cancel();

		if (scene != null) {
			//TODO can the inventory pane work in these cases? bad to fallback to mobile window
			if (scene.inventory != null && scene.inventory.visible && !showingWindow()){
				scene.inventory.setSelector(listener);
				return null;
			} else {
				WndBag wnd = WndBag.getBag( listener );
				show(wnd);
				return wnd;
			}
		}

		return null;
	}

	//logic for preserving inventory selection windows on scene reset (e.g. via auto-rotate)
	private static WndBag.ItemSelector savedSelector;

	@Override
	public synchronized void saveWindows() {
		if (members == null) return;

		super.saveWindows();
		if (scene != null && scene.inventory != null && scene.inventory.getSelector() != null){
			savedSelector = scene.inventory.getSelector();
		} else {
			for (Gizmo g : members.toArray(new Gizmo[0])){
				if (g instanceof WndBag){
					savedSelector = ((WndBag) g).getSelector();
				//also keeps selector active over inventory scroll cancel and upgrade window
				} else if (g instanceof InventoryScroll.WndConfirmCancel){
					savedSelector = ((InventoryScroll.WndConfirmCancel) g).getItemSelector();
				} else if (g instanceof WndUpgrade){
					savedSelector = ((WndUpgrade) g).getItemSelector();
				}
			}
		}
	}

	@Override
	public synchronized void restoreWindows() {
		super.restoreWindows();
		if (savedSelector != null){
			if (scene != null && scene.inventory != null){
				scene.inventory.setSelector(savedSelector);
			} else {
				addToFront(new WndBag(Party.local().belongings.backpack, savedSelector));
			}
			savedSelector = null;
		}
	}

	public static boolean cancel() {
		cellSelector.resetKeyHold();
		//coop: the way this player has already chosen is only replaced by another choice
		if (Party.inRun() && !Party.local().ready && EarlyChoice.open( Party.local() )) return cancelCellSelector();
		if (Party.inRun() && (Party.local().curAction != null || Party.local().resting)) {
			
			Party.local().curAction = null;
			Party.local().resting = false;
			return true;
			
		} else {
			
			return cancelCellSelector();
			
		}
	}
	
	public static void ready() {
		selectCell( defaultCellListener );
		QuickSlotButton.cancel();
		InventoryPane.cancelTargeting();
		if (scene != null && scene.toolbar != null) scene.toolbar.examining = false;
		if (tagDisappeared) {
			tagDisappeared = false;
			updateTags = true;
		}
	}
	
	//a hero's turn starts: a selection which is possible at any time (examine, ping) stays active
	public static void heroReady() {
		if (cellSelector != null && cellSelector.listener instanceof CellSelector.AnytimeListener){
			return;
		}
		ready();
	}

	//online coop client: it is this player's turn. A target selection the host asked for stays active.
	public static void clientReady(){
		if (cellSelector == null) return;
		if (cellSelector.listener == null || cellSelector.listener == defaultCellListener){
			ready();
		} else {
			cellSelector.enabled = true;
		}
	}

	public static void checkKeyHold(){
		cellSelector.processKeyHold();
	}
	
	public static void resetKeyHold(){
		cellSelector.resetKeyHold();
	}

	public static void examineCell( Integer cell ) {
		if (cell == null
				|| cell < 0
				|| cell > Dungeon.level.length()
				|| (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell])) {
			return;
		}

		ArrayList<Object> objects = getObjectsAtCell(cell);

		if (objects.isEmpty()) {
			GameScene.show(new WndInfoCell(cell));
		} else if (objects.size() == 1){
			examineObject(objects.get(0));
		} else {
			String[] names = getObjectNames(objects).toArray(new String[0]);

			GameScene.show(new WndOptions(Icons.get(Icons.INFO),
					Messages.get(GameScene.class, "choose_examine"),
					Messages.get(GameScene.class, "multiple_examine"),
					names){
				@Override
				protected void onSelect(int index) {
					examineObject(objects.get(index));
				}
			});

		}
	}

	private static ArrayList<Object> getObjectsAtCell( int cell ){
		ArrayList<Object> objects = new ArrayList<>();

		Char ch = Actor.findChar(cell);
		if (ch != null && ch != Party.local()){
			if (Dungeon.level.heroFOV[cell] || Char.hasProp(ch, Char.Property.OBJECT)){
				objects.add(ch);
			}
		}

		if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.OniHooks.ballAt(Party.local(), cell) != null) objects.add(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.oni.OniHooks.ballAt(Party.local(), cell)); //SHD
		Heap heap = Dungeon.level.heaps.get(cell);
		if (heap != null && heap.seen) objects.add(heap);

		Plant plant = Dungeon.level.plants.get( cell );
		if (plant != null) objects.add(plant);

		if (cell == Party.local().pos) {
			objects.add(Party.local());
		}

		Trap trap = Dungeon.level.traps.get( cell );
		if (trap != null && trap.visible) objects.add(trap);

		return objects;
	}

	private static ArrayList<String> getObjectNames( ArrayList<Object> objects ){
		ArrayList<String> names = new ArrayList<>();
		for (Object obj : objects){
			if (obj instanceof Hero)        names.add(((Hero) obj).className().toUpperCase(Locale.ENGLISH));
			else if (obj instanceof Mob)    names.add(Messages.titleCase( ((Mob)obj).name() ));
			else if (obj instanceof Heap)   names.add(Messages.titleCase( ((Heap)obj).title() ));
			else if (obj instanceof Plant)  names.add(Messages.titleCase( ((Plant) obj).name() ));
			else if (obj instanceof Trap)   names.add(Messages.titleCase( ((Trap) obj).name() ));
		}
		return names;
	}

	public static void examineObject(Object o){
		if (o instanceof Hero){
			GameScene.show( new WndHero((Hero) o) );
		} else if ( o instanceof Mob && ((Mob) o).isActive() ){
			GameScene.show(new WndInfoMob((Mob) o));
			if (o instanceof Snake && !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_SURPRISE_ATKS)){
				GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_SURPRISE_ATKS);
			}
		} else if ( o instanceof Heap && !((Heap) o).isEmpty() ){
			GameScene.show(new WndInfoItem((Heap)o));
		} else if ( o instanceof Plant ){
			GameScene.show( new WndInfoPlant((Plant) o) );
			//plants can be harmful to trample, so let the player ID just by examine
			Bestiary.setSeen(o.getClass());
		} else if ( o instanceof Trap ){
			GameScene.show( new WndInfoTrap((Trap) o));
			//traps are often harmful to trigger, so let the player ID just by examine
			Bestiary.setSeen(o.getClass());
		} else {
			GameScene.show( new WndMessage( Messages.get(GameScene.class, "dont_know") ) ) ;
		}
	}

	
	public static boolean isDefaultListener( CellSelector.Listener listener ){
		return listener == defaultCellListener;
	}

	private static final CellSelector.Listener defaultCellListener = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			CoopInput.cell( cell );
		}

		@Override
		public void onRightClick(Integer cell) {
			if (cell != null && com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots.RobotTaps.rightClick(cell)) return; //SHD
			if (cell == null
					|| cell < 0
					|| cell > Dungeon.level.length()
					|| (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell])) {
				return;
			}

			ArrayList<Object> objects = getObjectsAtCell(cell);
			ArrayList<String> textLines = getObjectNames(objects);

			//determine title and image
			String title = null;
			Image image = null;
			if (objects.isEmpty()) {
				title = WndInfoCell.cellName(cell);
				image = WndInfoCell.cellImage(cell);
			} else if (objects.size() > 1){
				title = Messages.get(GameScene.class, "multiple");
				image = Icons.get(Icons.INFO);
			} else if (objects.get(0) instanceof Hero) {
				title = textLines.remove(0);
				image = HeroSprite.avatar((Hero) objects.get(0));
			} else if (objects.get(0) instanceof Mob) {
				title = textLines.remove(0);
				image = ((Mob) objects.get(0)).sprite();
			} else if (objects.get(0) instanceof Heap) {
				title = textLines.remove(0);
				image = new ItemSprite((Heap) objects.get(0));
			} else if (objects.get(0) instanceof Plant) {
				title = textLines.remove(0);
				image = TerrainFeaturesTilemap.tile(cell, Dungeon.level.map[cell]);
			} else if (objects.get(0) instanceof Trap) {
				title = textLines.remove(0);
				image = TerrainFeaturesTilemap.tile(cell, Dungeon.level.map[cell]);
			}

			//determine first text line
			if (objects.isEmpty()) {
				textLines.add(0, Messages.get(GameScene.class, "go_here"));
			} else if (objects.get(0) instanceof Hero) {
				textLines.add(0, Messages.get(GameScene.class, "cancel"));
			} else if (objects.get(0) instanceof Mob) {
				if (((Mob) objects.get(0)).alignment != Char.Alignment.ENEMY) {
					textLines.add(0, Messages.get(GameScene.class, "interact"));
				} else {
					textLines.add(0, Messages.get(GameScene.class, "attack"));
				}
			} else if (objects.get(0) instanceof Heap) {
				switch (((Heap) objects.get(0)).type) {
					case HEAP:
						textLines.add(0, Messages.get(GameScene.class, "pick_up"));
						break;
					case FOR_SALE:
						textLines.add(0, Messages.get(GameScene.class, "purchase"));
						break;
					default:
						textLines.add(0, Messages.get(GameScene.class, "interact"));
						break;
				}
			} else if (objects.get(0) instanceof Plant) {
				textLines.add(0, Messages.get(GameScene.class, "trample"));
			} else if (objects.get(0) instanceof Trap) {
				textLines.add(0, Messages.get(GameScene.class, "interact"));
			}

			//final text formatting
			if (objects.size() > 1){
				textLines.add(0, "_" + textLines.remove(0) + ":_ " + textLines.get(0));
				for (int i = 1; i < textLines.size(); i++){
					textLines.add(i, "_" + Messages.get(GameScene.class, "examine") + ":_ " + textLines.remove(i));
				}
			} else {
				textLines.add(0, "_" + textLines.remove(0) + "_");
				textLines.add(1, "_" + Messages.get(GameScene.class, "examine") + "_");
			}

			RightClickMenu menu = new RightClickMenu(image,
					title,
					textLines.toArray(new String[0])){
				@Override
				public void onSelect(int index) {
					if (index == 0){
						handleCell(cell);
					} else {
						if (objects.size() == 0){
							GameScene.show(new WndInfoCell(cell));
						} else {
							examineObject(objects.get(index-1));
						}
					}
				}
			};
			scene.addToFront(menu);
			menu.camera = PixelScene.uiCamera;
			PointF mousePos = PointerEvent.currentHoverPos();
			mousePos = menu.camera.screenToCamera((int)mousePos.x, (int)mousePos.y);
			menu.setPos(mousePos.x-3, mousePos.y-3);

		}

		@Override
		public String prompt() {
			return null;
		}
	};
}
