/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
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
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.CoopInvite;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetHost;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetLink;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.NetSession;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.StartScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.PartySeats;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;

import java.nio.charset.StandardCharsets;

/**
 * Online coop lobby of the host: the invite to share and who has joined.
 */
public class WndNetHost extends Window {

	private static final int WIDTH = 130;
	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;

	private PartySeats seats;
	private RenderedTextBlock status;
	private RedButton btnShare;
	private RedButton btnAnswer;
	private RedButton btnOpenAnswer;
	private RedButton btnRenew;
	private RedButton btnNew;
	private RedButton btnContinue;
	//only coop runs can be continued online (StartScene)
	private boolean coopSave = false;
	private RedButton btnCancel;

	private String lastStatus = "";
	private float sinceStart = 0;

	public WndNetHost(){
		super();
		//nothing chosen yet, the others wait for it
		NetHost.choice = -1;
		//closing the lobby ends the connection, so only the buttons and the back key do that
		ignoreOutsideTaps();

		if (!Net.isHost()) NetHost.start(Net.DEFAULT_PORT);

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(WIDTH);
		title.setPos((WIDTH - title.width())/2f, 0);
		add(title);

		RenderedTextBlock info = PixelScene.renderTextBlock(Messages.get(this, "invite_info"), 6);
		info.maxWidth(WIDTH);
		info.setPos(0, title.bottom() + 2*GAP);
		add(info);

		seats = new PartySeats(false, false);
		seats.setPos((WIDTH - seats.width()) / 2f, info.bottom() + 2*GAP);
		add(seats);

		status = PixelScene.renderTextBlock(6);
		status.maxWidth(WIDTH);
		status.setPos(0, seats.bottom() + 2*GAP);
		add(status);

		btnShare = new RedButton(Messages.get(this, "share")){
			@Override
			protected void onClick() {
				share();
			}
		};
		add(btnShare);

		btnAnswer = new RedButton(Messages.get(this, "paste_answer"), 7){
			@Override
			protected void onClick() {
				String text = Game.platform.clipboardText();
				String msg;
				if (!CoopInvite.isAnswer(text)){
					msg = Messages.get(WndNetHost.class, "no_answer");
				} else if (NetHost.receiveAnswer(text)){
					msg = Messages.get(NetHost.class, "answer_ok");
				} else {
					//an old answer or one to another invite simply does nothing
					return;
				}
				ShatteredPixelDungeon.scene().addToFront(new WndMessage(msg));
			}
		};
		add(btnAnswer);

		//the answer file as saved from the messenger, the content arrives like a file opened with the game
		btnOpenAnswer = new RedButton(Messages.get(this, "open_answer"), 7){
			@Override
			protected void onClick() {
				CoopInvite.openFile();
			}
		};
		add(btnOpenAnswer);

		btnRenew = new RedButton(Messages.get(this, "renew"), 7){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront(new WndOptions(
						Messages.get(WndNetHost.class, "renew"),
						Messages.get(WndNetHost.class, "renew_info"),
						Messages.get(WndNetHost.class, "renew_yes"),
						Messages.get(WndNetHost.class, "renew_no")){
					@Override
					protected void onSelect( int index ) {
						if (index == 0){
							NetHost.renewInvite();
							sinceStart = 0;
						}
					}
				});
			}
		};
		add(btnRenew);

		btnNew = new RedButton(Messages.get(this, "new_game")){
			@Override
			protected void onClick() {
				//a new game gets an autosave slot of its own when it starts (GamesInProgress.useAutoSlot)
				GamesInProgress.curSlot = 0;
				NetHost.tellContinuing(false);
				HeroSelectScene.startOnlineHostSetup();
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			}
		};
		add(btnNew);

		for (GamesInProgress.Info g : GamesInProgress.checkCoop()) if (g.isCoop()) coopSave = true;
		btnContinue = new RedButton(Messages.get(this, "continue")){
			@Override
			protected void onClick() {
				//the heroes are in the save, nobody needs to choose
				NetHost.tellContinuing(true);
				StartScene.openCoopGames();
			}
		};
		add(btnContinue);

		btnCancel = new RedButton(Messages.get(this, "cancel")){
			@Override
			protected void onClick() {
				NetHost.stop();
				hide();
			}
		};
		add(btnCancel);

		refresh();
		layout();
	}

	//hands the invite to a messenger (Android) or saves it and copies it (desktop)
	private void share(){
		CoopInvite invite = NetHost.invite();
		if (invite == null) return;
		Net.debug("sharing invite with " + invite.candidates);
		String text = Messages.get(this, "share_text", invite.encode());
		String result = Game.platform.shareFile(CoopInvite.INVITE_FILE, CoopInvite.MIME_TYPE,
				text.getBytes(StandardCharsets.UTF_8), text);
		if (result != null){
			String msg = result.isEmpty() ? Messages.get(this, "copied") : Messages.get(this, "saved", result);
			ShatteredPixelDungeon.scene().addToFront(new WndMessage(msg));
		}
	}

	private static String diagnosis(){
		NetLink link = NetSession.link();
		if (link == null) return "";
		return Messages.get(WndNetHost.class, "diagnosis", link.relaysConnected(), link.relayCount(),
				link.publicCandidate() == null ? "-" : link.publicCandidate())
				+ (link.symmetricNat() ? "\n" + Messages.get(WndNetHost.class, "nat_symmetric") : "");
	}

	private void layout(){
		float y = status.bottom() + 3*GAP;
		btnShare.setRect(0, y, WIDTH, BTN_HEIGHT);
		float half = (WIDTH - GAP) / 2f;
		btnAnswer.setRect(0, btnShare.bottom() + GAP, half, BTN_HEIGHT);
		btnOpenAnswer.setRect(half + GAP, btnShare.bottom() + GAP, half, BTN_HEIGHT);
		btnRenew.setRect(0, btnAnswer.bottom() + GAP, WIDTH, BTN_HEIGHT);
		btnNew.setRect(0, btnRenew.bottom() + 3*GAP, WIDTH, BTN_HEIGHT);
		btnContinue.setRect(0, btnNew.bottom() + GAP, WIDTH, BTN_HEIGHT);
		btnCancel.setRect(0, btnContinue.bottom() + GAP, WIDTH, BTN_HEIGHT);
		resize(WIDTH, (int)btnCancel.bottom());
	}

	private void refresh(){
		boolean inviteReady = NetHost.inviteReady() || sinceStart > 4;
		String text;
		if (!NetHost.listening){
			text = Messages.get(this, "no_port", Net.DEFAULT_PORT);
		} else if (!NetHost.anybodyHere()){
			//the public address takes a moment, without internet it never comes
			text = Messages.get(this, inviteReady ? "waiting" : "searching") + "\n" + diagnosis();
		} else {
			text = Messages.get(this, NetHost.full() ? "full" : "connected");
		}
		if (!text.equals(lastStatus)){
			lastStatus = text;
			status.text(text);
			layout();
		}
		boolean open = NetHost.listening && !NetHost.full();
		btnShare.enable(open && inviteReady);
		btnAnswer.enable(open);
		btnOpenAnswer.enable(open);
		btnRenew.enable(!NetHost.anybodyHere());
		//the others choose their heroes after "new game", the start waits for that
		btnNew.enable(NetHost.anybodyHere());
		btnContinue.enable(NetHost.anybodyHere() && coopSave);
	}

	@Override
	public synchronized void update() {
		super.update();
		sinceStart += Game.elapsed;
		refresh();
	}

	@Override
	public void onBackPressed() {
		NetHost.stop();
		super.onBackPressed();
	}
}
