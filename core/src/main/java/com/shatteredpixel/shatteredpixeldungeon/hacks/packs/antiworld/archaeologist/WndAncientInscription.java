/*
 * Shattered Lab, content pack "Antiworld: Archaeologist".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * WndAncientInscription: a text in the fork's ancient script, drawn with its 25 signs in reading order, by pages.
 * Change from the fork: no button that copies the text.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.archaeologist;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WndAncientInscription extends Window {

	private static final int ROWS = 8;

	private static final int[] SIGNS = codePoints("swT\uD800\uDF50F\uD800\uDF55\uD802\uDC40\uD802\uDC5F\uD802\uDD08\uD802\uDD07\u16C3\u16D2\u16DF\u03C2\u03D8\u03A9Uu\u0169\uD800\uDF65\uD802\uDC50\uD802\uDC54\u16EB\u16EC\u16ED");

	private final ArrayList<String> lines = new ArrayList<>();
	private final ArrayList<Gizmo> content = new ArrayList<>();
	private final String title;
	private final int w;
	private int page;

	//String.codePoints() needs Android 7
	static int[] codePoints(String s){
		int[] out = new int[s.codePointCount(0, s.length())];
		for (int i = 0, n = 0; i < s.length(); i += Character.charCount(out[n++])) out[n] = s.codePointAt(i);
		return out;
	}

	//the picture of a sign, or null for a space or an unknown one
	static Image sign(int codePoint){
		for (int i = 0; i < SIGNS.length; i++) if (SIGNS[i] == codePoint){
			Image g = new Image(ArchaeologistSheet.GLYPHS, i * 16, 0, 16, 16);
			g.scale.set(.5f);
			return g;
		}
		return null;
	}

	public WndAncientInscription(String title, String text){
		this.title = title;
		w = Math.max(100, Math.min(184, PixelScene.uiCamera.width - 12));
		int columns = (w - 8) / 8;
		for (String line : text.split("\n", -1)){
			StringBuilder b = new StringBuilder();
			int count = 0;
			for (int cp : codePoints(line)){
				if (count == columns){
					lines.add(b.toString());
					b.setLength(0);
					count = 0;
				}
				b.appendCodePoint(cp);
				count++;
			}
			lines.add(b.toString());
		}
		showPage();
	}

	int pages(){
		return Math.max(1, (lines.size() + ROWS - 1) / ROWS);
	}

	private void put(Gizmo g){
		content.add(g);
		add(g);
	}

	private void turn(int by){
		page = Math.max(0, Math.min(pages() - 1, page + by));
		showPage();
	}

	private void showPage(){
		for (Gizmo g : content){
			remove(g);
			g.destroy();
		}
		content.clear();

		RenderedTextBlock t = PixelScene.renderTextBlock(title, 7);
		t.maxWidth(w - 8);
		t.setPos(4, 3);
		put(t);
		int base = (int) t.bottom() + 4;
		for (int row = 0; row < ROWS && page * ROWS + row < lines.size(); row++){
			int col = 0;
			for (int cp : codePoints(lines.get(page * ROWS + row))){
				Image g = sign(cp);
				if (g != null){
					g.x = 4 + col * 8;
					g.y = base + row * 10;
					put(g);
				}
				col++;
			}
		}
		int y = base + ROWS * 10 + 3;
		RedButton prev = new RedButton("<"){
			@Override
			protected void onClick(){
				turn(-1);
			}
		};
		prev.setRect(2, y, 22, 16);
		prev.enable(page > 0);
		put(prev);
		RedButton next = new RedButton(">"){
			@Override
			protected void onClick(){
				turn(1);
			}
		};
		next.setRect(w - 24, y, 22, 16);
		next.enable(page + 1 < pages());
		put(next);
		RenderedTextBlock n = PixelScene.renderTextBlock((page + 1) + "/" + pages(), 6);
		n.setPos((w - n.width()) / 2, y + 5);
		put(n);
		resize(w, y + 19);
	}
}
