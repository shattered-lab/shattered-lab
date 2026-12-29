// Shattered Lab: credits for every mod this one takes content, code or art from, on top of the About screen.
package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class LabCredits extends Component {

	//name, author, page. The mods we port from directly.
	public static final String[][] SOURCES = {
			{"Re-ARranged Pixel Dungeon", "Hoto-Mocha", "https://github.com/Hoto-Mocha/Re-ARranged-Pixel-Dungeon"},
			{"Warped Pixel Dungeon", "GabriWar", "https://github.com/GabriWar/warpedpd"},
			{"Magic Ling Pixel Dungeon", "LingASDJ", "https://github.com/LingASDJ/Magic_Ling_Pixel_Dungeon"},
			{"Summoning Pixel Dungeon", "TrashboxBobylev", "https://github.com/TrashboxBobylev/Summoning-Pixel-Dungeon"},
			{"Experienced Pixel Dungeon", "TrashboxBobylev", "https://github.com/TrashboxBobylev/Experienced-Pixel-Dungeon-Redone"},
			{"Rat King Pixel Dungeon (RKPD2)", "Zrp200", "https://github.com/Zrp200/rkpd2"},
			{"Forged Pixel Dungeon", "DenySilver", "https://github.com/DenySilver/forged-pixel-dungeon"},
			{"Sandbox Pixel Dungeon", "AlphaDraxonis", "https://github.com/AlphaDraxonis/SandboxPixelDungeon"},
			{"Too Cruel Pixel Dungeon", "juh9870", "https://github.com/juh9870/TooCruelPixelDungeonTrials"},
			{"Antiworld Pixel Dungeon", "artstrnv-code", "https://github.com/artstrnv-code/antiworld-pixel-dungeon"},
			{"Sprouted Pixel Dungeon", "dachhack", "https://github.com/dachhack/SproutedPixelDungeon"},
			{"Cram Dungeon", "Svyyyaaat", "https://github.com/Svyyyaaat/CramDungeon"},
	};

	//mods whose work reached us through the ones above
	public static final String[][] UPSTREAM = {
			{"ARranged Pixel Dungeon", "Hoto-Mocha", "https://github.com/Hoto-Mocha/ARranged-Pixel-Dungeon"},
			{"Unleashed Pixel Dungeon", "FthrNature", "https://github.com/FthrNature/unleashed-pixel-dungeon"},
			{"SPS-PD", "hmdzl001", "https://github.com/hmdzl001/SPS-PD"},
			{"Remixed Dungeon", "NYRDS", "https://github.com/NYRDS/remixed-dungeon"},
			{"Overgrown Pixel Dungeon", "AnonymousPD", "https://github.com/AnonymousPD/OvergrownPixelDungeon"},
			{"Survival Pixel Dungeon", "Luna Moon", "https://github.com/CuteLunaMoon/Survival-Pixel-Dungeon"},
	};

	public static final String ART_URL = "https://www.artstation.com/prolichart";

	private static final int LINK_COLOR = Window.TITLE_COLOR;

	public static final String EMAIL = "shatteredlab@proton.me";
	private final RedButton email, github;
	private final RenderedTextBlock contact;
	private final RenderedTextBlock title;
	private final ArrayList<RenderedTextBlock> texts = new ArrayList<>();
	private final ArrayList<PointerArea> links = new ArrayList<>(); //null for plain text
	private final ArrayList<Float> gaps = new ArrayList<>();         //space above each text

	public LabCredits() {
		super();
		title = PixelScene.renderTextBlock(Messages.get(LabCredits.class, "title"), 9);
		title.hardlight(Window.SHPX_COLOR);
		add(title);
		contact = PixelScene.renderTextBlock(Messages.get(LabCredits.class, "contact"), 6);
		contact.align(RenderedTextBlock.CENTER_ALIGN);
		add(contact);
		email = new RedButton(Messages.get(LabCredits.class, "email"), 8) {
			@Override protected void onClick() {
				if (!ShatteredPixelDungeon.platform.openURI("mailto:" + EMAIL)) {
					ShatteredPixelDungeon.scene().addToFront(new WndOptions(
							Messages.get(LabCredits.class, "email"),
							Messages.get(LabCredits.class, "no_mail") + "\n\n" + EMAIL,
							Messages.get(LabCredits.class, "copy"), Messages.get(LabCredits.class, "close")) {
						@Override protected void onSelect(int index) {
							if (index == 0) Gdx.app.getClipboard().setContents(EMAIL);
						}
					});
				}
			}
		};
		add(email);
		github = new RedButton("GitHub", 8) {
			@Override protected void onClick() {
				LabSupport.openRepository();
			}
		};
		add(github);

		text(Messages.get(LabCredits.class, "intro"), null, 3);
		for (String[] s : SOURCES) text(Messages.get(LabCredits.class, "row", s[0], s[1]), s[2], 2);
		text(Messages.get(LabCredits.class, "upstream"), null, 6);
		for (String[] s : UPSTREAM) text(Messages.get(LabCredits.class, "row", s[0], s[1]), s[2], 2);
		text(Messages.get(LabCredits.class, "art"), ART_URL, 6);
	}

	private void text(String s, final String url, float gap) {
		RenderedTextBlock t = PixelScene.renderTextBlock(s, 6);
		t.setHightlighting(true, LINK_COLOR);
		t.align(RenderedTextBlock.CENTER_ALIGN);
		add(t);
		texts.add(t);
		gaps.add(gap);
		PointerArea area = null;
		if (url != null) {
			area = new PointerArea(0, 0, 0, 0) {
				@Override
				protected void onClick(PointerEvent event) {
					ShatteredPixelDungeon.platform.openURI(url);
				}
			};
			add(area);
		}
		links.add(area);
	}

	public int textCount() {
		return texts.size();
	}

	public String text(int i) {
		return texts.get(i).text();
	}

	@Override
	protected void layout() {
		super.layout();
		float topY = y;
		title.maxWidth((int) width);
		title.setPos(x + (width - title.width()) / 2f, topY);
		topY += title.height() + 4;
		contact.maxWidth((int) width);
		contact.setPos(x + (width - contact.width()) / 2f, topY);
		PixelScene.align(contact);
		float mailWidth = email.reqWidth()+10;
		float gitWidth = github.reqWidth()+10;
		float left = x + (width-mailWidth-gitWidth-2)/2;
		if (left >= x) {
			email.setRect(left, contact.bottom()+4, mailWidth, 18);
			github.setRect(email.right()+2, email.top(), gitWidth, 18);
		} else {
			email.setRect(x, contact.bottom()+4, width, 18);
			github.setRect(x, email.bottom()+2, width, 18);
		}
		topY = github.bottom()+3;
		for (int i = 0; i < texts.size(); i++) {
			RenderedTextBlock t = texts.get(i);
			topY += gaps.get(i);
			t.maxWidth((int) width);
			t.setPos(x + (width - t.width()) / 2f, topY);
			PixelScene.align(t);
			PointerArea a = links.get(i);
			if (a != null) {
				//a little taller than the line, so a finger hits it
				a.x = t.left() - 2;
				a.y = t.top() - 1;
				a.width = t.width() + 4;
				a.height = t.height() + 2;
			}
			topY += t.height();
		}
		height = topY - y;
	}

	/** Puts the credits at the top of the About screen's scrolling content and moves everything already there down. */
	public static LabCredits addTop(Group content, float colWidth, float top) {
		LabCredits c = new LabCredits();
		float width = Math.min(Camera.main.width - 8, colWidth + 40);
		c.setRect((Camera.main.width - width) / 2f, top + 6, width, 0);
		float shift = c.height() + 16;
		for (Gizmo g : new ArrayList<>(content.members)) {
			if (g instanceof Component) {
				Component k = (Component) g;
				k.setPos(k.left(), k.top() + shift);
			} else if (g instanceof Visual) {
				((Visual) g).y += shift;
			}
		}
		content.add(c);
		ColorBlock line = new ColorBlock(Camera.main.width, 1, 0xFF333333);
		line.y = c.bottom() + 8;
		content.add(line);
		return c;
	}
}
