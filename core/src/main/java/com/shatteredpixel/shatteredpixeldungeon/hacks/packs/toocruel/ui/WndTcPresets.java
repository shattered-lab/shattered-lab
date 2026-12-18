// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's trial picker (tcpd/windows/WndTrials.kt) for its 32 bundled trials only, in its three groups. Picking
// one chooses its modifiers and challenges (and its hero). A trial with modifiers this version lacks would say so;
// with all of them ported none does.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.ui;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.ButtonPane;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.Tc;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcChoice;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.TcPresets;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;

public class WndTcPresets extends Window {

	private static final int WIDTH_P = 130;
	private static final int WIDTH_L = 200;
	private static final int BTN_H = 16;
	private static final int GREY = 0x888888;

	private ButtonPane pane;

	public WndTcPresets(){
		super();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(width);
		title.setPos((width - title.width()) / 2f, 2);
		add(title);

		RenderedTextBlock intro = PixelScene.renderTextBlock(Messages.get(this, "intro"), 6);
		intro.maxWidth(width);
		intro.setPos(0, title.bottom() + 3);
		add(intro);
		float top = intro.bottom() + 3;

		pane = new ButtonPane();
		add(pane);
		Component content = pane.content();

		TcPresets.Preset current = TcChoice.currentPreset();
		float pos = 0;
		for (String group : TcPresets.GROUPS){
			RenderedTextBlock head = PixelScene.renderTextBlock(TcPresets.groupTitle(group), 8);
			head.hardlight(TITLE_COLOR);
			head.setPos(0, pos + 2);
			content.add(head);
			pos = head.bottom() + 2;
			for (final TcPresets.Preset p : TcPresets.ALL){
				if (!p.group.equals(group)) continue;
				int missing = p.missing().size();
				String label = p.title();
				if (missing > 0) label += " " + Messages.get(this, "missing_count", missing);
				RedButton b = new RedButton(label, 7){
					@Override
					protected void onClick() {
						confirm(p);
					}
				};
				if (p == current) b.textColor(TITLE_COLOR);
				else if (missing > 0) b.textColor(GREY);
				b.setRect(0, pos, width, BTN_H);
				content.add(b);
				pos = b.bottom() + 1;
			}
		}
		content.setSize(width, pos);

		int maxH = (int) (PixelScene.uiCamera.height * 0.8f);
		int height = (int) Math.min(maxH, top + pos);
		resize(width, height);
		pane.setRect(0, top, width, height - top);
	}

	public static String presetInfo(TcPresets.Preset p){
		StringBuilder sb = new StringBuilder();
		ArrayList<String> ok = new ArrayList<>();
		for (Tc t : p.modifiers) if (t.available()) ok.add(t.title());
		sb.append(Messages.get(WndTcPresets.class, "modifiers", String.join(", ", ok)));
		List<Tc> missing = p.missing();
		if (!missing.isEmpty()){
			ArrayList<String> names = new ArrayList<>();
			for (Tc t : missing) names.add(t.title());
			sb.append("\n\n").append(Messages.get(WndTcPresets.class, "not_ported", String.join(", ", names)));
		}
		if (p.lockedClass != null){
			sb.append("\n\n").append(Messages.get(WndTcPresets.class, "hero", p.lockedClass.title()));
		}
		return sb.toString();
	}

	private void confirm(final TcPresets.Preset p){
		ShatteredPixelDungeon.scene().addToFront(new WndOptions(p.title(), presetInfo(p),
				Messages.get(WndTcPresets.class, "apply"), Messages.get(WndTcPresets.class, "cancel")){
			@Override
			protected void onSelect(int index) {
				if (index != 0) return;
				TcChoice.applyPreset(p);
				WndTcPresets.this.hide();
				onApplied();
			}
		});
	}

	protected void onApplied(){}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (pane != null) pane.setPos(pane.left(), pane.top());
	}
}
