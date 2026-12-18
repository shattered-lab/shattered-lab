package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Image;

public final class LabTitle {
	private static final int PORTRAIT_ROWS = 61;
	// the letters of SHATTERED start at this row of the portrait banner
	private static final int SHARD_ROWS = 15;

	private LabTitle() {}

	// Keep the original banner bounds for the torches, buttons and animated light layer.
	public static Image get(boolean landscape, boolean glow) {
		int width = landscape ? 240 : 139;
		int height = landscape ? 57 : 100;
		String key = LabTitle.class.getName() + width;
		if (!TextureCache.contains(key)) {
			Pixmap original = TextureCache.get(Assets.Interfaces.BANNERS).bitmap;
			Pixmap lab = TextureCache.get("interfaces/lab_title.png").bitmap;
			SmartTexture banner = TextureCache.create(key, width * 2, height);
			banner.filter(Texture.NEAREST, Texture.NEAREST);
			Pixmap dst = banner.bitmap;
			dst.setBlending(Pixmap.Blending.None);

			// Both sheets store the base and its glow side by side. Keep just SHATTERED.
			int split = landscape ? 21 : 37;
			dst.drawPixmap(original, 0, 0, 0, landscape ? 100 : 0, width * 2, split);
			// The portrait banner has flying shards above SHATTERED. On the dark Lab art they read as stray specks.
			if (!landscape) {
				dst.setColor(0);
				dst.fillRectangle(0, 0, width * 2, SHARD_ROWS);
			}
			int w = lab.getWidth() / 2;
			int rows = landscape ? lab.getHeight() - PORTRAIT_ROWS : PORTRAIT_ROWS;
			for (int layer = 0; layer < 2; layer++) {
				dst.drawPixmap(lab, layer * width + (width - w) / 2, split,
						layer * w, landscape ? PORTRAIT_ROWS : 0, w, rows);
			}
		}
		return new Image(TextureCache.get(key), glow ? width : 0, 0, width, height);
	}
}
