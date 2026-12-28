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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGameInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.watabou.noosa.ui.Component;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.RectF;

import java.util.ArrayList;

public class StartScene extends PixelScene {
	
	private static final int SLOT_WIDTH = 120;
	private static final int SLOT_HEIGHT = 22;

	//the list shows the coop runs, which the host continues (a new one starts from the coop menu)
	public static boolean coopGames = false;

	public static void openCoopGames(){
		coopGames = true;
		ShatteredPixelDungeon.switchScene( StartScene.class );
	}
	
	@Override
	public void create() {
		super.create();
		
		Badges.loadGlobal();
		Journal.loadGlobal();
		
		uiCamera.visible = false;

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground(w, h);
		add( BG );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;
		
		ExitButton btnExit = new ExitButton();
		btnExit.setPos( insets.left + w - btnExit.width(), insets.top );
		add( btnExit );
		
		IconTitle title = new IconTitle( Icons.ENTER.get(), Messages.get(this, "title"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);
		
		ArrayList<GamesInProgress.Info> games = coopGames ? GamesInProgress.checkCoop() : GamesInProgress.checkAll();
		float slotLeft = insets.left + (w - SLOT_WIDTH) / 2f;
		float yPos;
		
		if (coopGames) {

			//every run has its own autosave, so the list can be longer than the screen
			final int slotGap = 4;
			int slotsHeight = games.size() * (SLOT_HEIGHT + slotGap);
			float room = insets.top + h - title.bottom() - 2 - 16;
			float listHeight = Math.min( slotsHeight, room );
			yPos = title.bottom() + 2 + Math.max( 0, (room - slotsHeight) / 2f );

			final ArrayList<SaveSlotButton> rows = new ArrayList<>();
			ScrollPane list = new ScrollPane( new Component() ){
				@Override
				public void onClick( float x, float y ) {
					for (SaveSlotButton row : rows) if (row.inside( x, y )) row.choose();
				}
			};
			add( list );
			float rowY = 0;
			for (GamesInProgress.Info game : games) {
				SaveSlotButton existingGame = new SaveSlotButton();
				existingGame.set(game.slot);
				existingGame.setRect(0, rowY, SLOT_WIDTH, SLOT_HEIGHT);
				//the list handles the taps, so that it can be scrolled from everywhere
				existingGame.active = false;
				rowY += SLOT_HEIGHT + slotGap;
				list.content().add(existingGame);
				rows.add(existingGame);
			}
			list.content().setSize( SLOT_WIDTH, rowY );
			list.setRect( slotLeft, yPos, SLOT_WIDTH + 4, listHeight );
			list.scrollTo( 0, 0 );
			yPos += listHeight;

		} else {

			int slotCount = Math.min(GamesInProgress.MAX_SLOTS, games.size()+1);
			int slotGap = 10 - slotCount;
			int slotsHeight = slotCount*SLOT_HEIGHT + (slotCount-1)* slotGap;
			slotsHeight += 14;

			while (slotGap >= 2 && slotsHeight > (h-title.bottom()-2)){
				slotGap--;
				slotsHeight -= slotCount-1;
			}
		
			yPos = insets.top + (h - slotsHeight + title.bottom() + 2)/2f - 4;
			yPos = Math.max(yPos, title.bottom()+2);
		
			for (GamesInProgress.Info game : games) {
				SaveSlotButton existingGame = new SaveSlotButton();
				existingGame.set(game.slot);
				existingGame.setRect(slotLeft, yPos, SLOT_WIDTH, SLOT_HEIGHT);
				yPos += SLOT_HEIGHT + slotGap;
				align(existingGame);
				add(existingGame);
			
			}
		
			if (games.size() < GamesInProgress.MAX_SLOTS){
				SaveSlotButton newGame = new SaveSlotButton();
				newGame.set(GamesInProgress.firstEmpty());
				newGame.setRect(slotLeft, yPos, SLOT_WIDTH, SLOT_HEIGHT);
				yPos += SLOT_HEIGHT + slotGap;
				align(newGame);
				add(newGame);
			}

		}
		
		GamesInProgress.curSlot = 0;

		String sortText = "";
		switch (SPDSettings.gamesInProgressSort()){
			case "level":
				sortText = Messages.get(this, "sort_level");
				break;
			case "last_played":
				sortText = Messages.get(this, "sort_recent");
				break;
		}

		StyledButton btnSort = new StyledButton(Chrome.Type.TOAST_TR, sortText, 6){
			@Override
			protected void onClick() {
				super.onClick();

				if (SPDSettings.gamesInProgressSort().equals("level")){
					SPDSettings.gamesInProgressSort("last_played");
				} else {
					SPDSettings.gamesInProgressSort("level");
				}

				ShatteredPixelDungeon.seamlessResetScene();
			}
		};
		btnSort.textColor(0xCCCCCC);

		if (yPos + 10 > Camera.main.height) {
			btnSort.setRect(slotLeft - btnSort.reqWidth() - 6, Camera.main.height - 14, btnSort.reqWidth() + 4, 12);
		} else {
			btnSort.setRect(slotLeft, yPos, btnSort.reqWidth() + 4, 12);
		}
		if (games.size() >= 2) add(btnSort);

		fadeIn();
		
	}

	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchNoFade( TitleScene.class );
	}
	
	private static class SaveSlotButton extends Button {
		
		private NinePatch bg;
		
		private Image hero;
		private RenderedTextBlock name;
		private RenderedTextBlock lastPlayed;
		
		private Image steps;
		private BitmapText depth;
		private Image classIcon;
		private BitmapText level;
		
		private int slot;
		private boolean newGame;
		
		@Override
		protected void createChildren() {
			super.createChildren();
			
			bg = Chrome.get(Chrome.Type.TOAST_TR);
			add( bg );
			
			name = PixelScene.renderTextBlock(coopGames ? 7 : 9);
			add(name);

			lastPlayed = PixelScene.renderTextBlock(coopGames ? 5 : 6);
			add(lastPlayed);
		}
		
		public void set( int slot ){
			this.slot = slot;
			GamesInProgress.Info info = GamesInProgress.check(slot);
			newGame = info == null;
			if (newGame){
				name.text( Messages.get(StartScene.class, "new"));
				
				if (hero != null){
					remove(hero);
					hero = null;
					remove(steps);
					steps = null;
					remove(depth);
					depth = null;
					remove(classIcon);
					classIcon = null;
					remove(level);
					level = null;
				}
			} else {
				
				if (info.subClass != HeroSubClass.NONE){
					name.text(Messages.titleCase(info.subClass.title()));
				} else {
					name.text(Messages.titleCase(info.heroClass.title()));
				}
				//coop: both classes are shown (3.9)
				if (info.isCoop()){
					name.text(Messages.get(StartScene.class, "coop_slot_" + Math.min(4, info.partners.size() + 1)));
				}
				if (info.isCoop()){
					if (!info.title.isEmpty()) name.text( info.title );
					//a long title must not run into the numbers on the right
					name.setHightlighting( false );
					String shown = name.text();
					while (name.width() > SLOT_WIDTH - 68 && shown.length() > 1){
						shown = shown.substring( 0, shown.length() - 1 );
						name.text( shown + "..." );
					}
				}
				
				if (hero == null){
					hero = com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.slotImage(info.heroClass, info.armorTier); //SHD: pack classes with frames of their own
					add(hero);
					
					steps = new Image(Icons.get(Icons.STAIRS));
					add(steps);
					depth = new BitmapText(PixelScene.pixelFont);
					add(depth);
					
					classIcon = new Image(Icons.get(info.heroClass));
					add(classIcon);
					level = new BitmapText(PixelScene.pixelFont);
					add(level);
				} else {
					hero.copy(com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.slotImage(info.heroClass, info.armorTier)); //SHD
					
					classIcon.copy(Icons.get(info.heroClass));
				}
				com.shatteredpixel.shatteredpixeldungeon.hacks.packs.classes.PackClasses.fitSlotName(info.heroClass, name, SLOT_WIDTH, hero, steps); //SHD: a long pack class name stops before the depth icon

				long diff = Game.realTime - info.lastPlayed;
				if (diff > 99L * 30 * 24 * 60 * 60_000){
					lastPlayed.text(" "); //show no text for >99 months ago
				} else if (diff < 60_000){
					lastPlayed.text(Messages.get(StartScene.class, "one_minute_ago"));
				} else if (diff < 2 * 60 * 60_000){
					lastPlayed.text(Messages.get(StartScene.class, "minutes_ago", diff / 60_000));
				} else if (diff < 2 * 24 * 60 * 60_000){
					lastPlayed.text(Messages.get(StartScene.class, "hours_ago", diff / (60 * 60_000)));
				} else if (diff < 2L * 30 * 24 * 60 * 60_000){
					lastPlayed.text(Messages.get(StartScene.class, "days_ago", diff / (24 * 60 * 60_000)));
				} else {
					lastPlayed.text(Messages.get(StartScene.class, "months_ago", diff / (30L * 24 * 60 * 60_000)));
				}
				
				if (info.isCoop()){
					String when = lastPlayed.text();
					lastPlayed.text( (GamesInProgress.isAutoSlot(slot) ? Messages.get(StartScene.class, "auto_slot")
							: Messages.get(StartScene.class, "slot", GamesInProgress.slotNumber(slot))) + ", " + when );
					//must not run into the numbers on the right either, the window of the run has it in full
					if (lastPlayed.width() > SLOT_WIDTH - 68){
						lastPlayed.text( GamesInProgress.isAutoSlot(slot) ? when : "#" + GamesInProgress.slotNumber(slot) + ", " + when );
					}
				}

				depth.text(Integer.toString(info.depth));
				depth.measure();
				
				level.text(Integer.toString(info.level));
				level.measure();
				
				if (info.challenges > 0){
					name.hardlight(Window.TITLE_COLOR);
					lastPlayed.hardlight(Window.TITLE_COLOR);
					depth.hardlight(Window.TITLE_COLOR);
					level.hardlight(Window.TITLE_COLOR);
				} else {
					name.resetColor();
					lastPlayed.resetColor();
					depth.resetColor();
					level.resetColor();
				}

				if (info.daily){
					if (info.dailyReplay){
						steps.hardlight(1f, 0.5f, 2f);
					} else {
						steps.hardlight(0.5f, 1f, 2f);
					}
				} else if (!info.customSeed.isEmpty()){
					steps.hardlight(1f, 1.5f, 0.67f);
				}
				
			}
			
			layout();
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			bg.x = x;
			bg.y = y;
			bg.size( width, height );
			
			if (hero != null){
				hero.x = x+8;
				hero.y = y + (height - hero.height())/2f;
				align(hero);
				
				name.setPos(
						hero.x + hero.width() + 6,
						y + (height - name.height() - lastPlayed.height() - 2)/2f
				);
				align(name);

				lastPlayed.setPos(
						hero.x + hero.width() + 6,
						name.bottom()+2
				);
				
				classIcon.x = x + width - 24 + (16 - classIcon.width())/2f;
				classIcon.y = y + (height - classIcon.height())/2f;
				align(classIcon);
				
				level.x = classIcon.x + (classIcon.width() - level.width()) / 2f;
				level.y = classIcon.y + (classIcon.height() - level.height()) / 2f + 1;
				align(level);
				
				steps.x = x + width - 40 + (16 - steps.width())/2f;
				steps.y = y + (height - steps.height())/2f;
				align(steps);
				
				depth.x = steps.x + (steps.width() - depth.width()) / 2f;
				depth.y = steps.y + (steps.height() - depth.height()) / 2f + 1;
				align(depth);
				
			} else {
				name.setPos(
						x + (width - name.width())/2f,
						y + (height - name.height())/2f
				);
				align(name);
			}
			
			
		}
		
		@Override
		protected void onPointerDown() {
			bg.brightness(1.2f);
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			bg.resetColor();
		}

		private void choose(){
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
			onClick();
		}

		@Override
		protected void onClick() {
			if (newGame) {
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			} else {
				ShatteredPixelDungeon.scene().add( new WndGameInProgress(slot));
			}
		}
	}
}
