package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Image;

final class FeedbackIcons {
	private static final String[] BUBBLE = {
		"..###########..",
		".#+++++++++++#.",
		"#+ooooooooooo+#",
		"#+ooooooooooo+#",
		"#+o##oo##oo##o#",
		"#+o##oo##oo##o#",
		"#+oooooooooooo#",
		"#oooooooooooo-#",
		".#oo-----ooo-#.",
		"..###ooo#####..",
		"....#oo#.......",
		"...#o##........",
		"...##.........."
	};
	private static final String[] STAR = {
		"......#......",
		".....#+#.....",
		".....#+#.....",
		"....#++o#....",
		"####++++o####",
		"#+++++oooooo#",
		".#++oooooo-#.",
		"..#oooooo-#..",
		"...#oooo-#...",
		"..#ooo-oo-#..",
		"..#oo###o-#..",
		".#o##...##-#.",
		".##.......##."
	};

	static Image bubble() {
		return icon("feedback.bubble", BUBBLE, 0xffffffff, 0xebe4caff, 0x948677ff);
	}

	static Image star(boolean lit) {
		return lit ? icon("feedback.gold", STAR, 0xfffca0ff, 0xffbf29ff, 0xc26514ff)
				: icon("feedback.dim", STAR, 0xa39e96ff, 0x696560ff, 0x423e3aff);
	}

	private static Image icon(String key, String[] rows, int light, int mid, int dark) {
		if (!TextureCache.contains(key)) {
			SmartTexture texture = TextureCache.create(key, rows[0].length(), rows.length);
			texture.filter(Texture.NEAREST, Texture.NEAREST);
			int[] colors = {0, 0x231b19ff, light, mid, dark};
			for (int y=0; y<rows.length; y++)
				for (int x=0; x<rows[y].length(); x++)
					texture.bitmap.drawPixel(x, y, colors[".#+o-".indexOf(rows[y].charAt(x))]);
		}
		return new Image(TextureCache.get(key));
	}
}
