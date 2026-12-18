package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.RectF;

/**
 * The open-chest loop from the Lab intro, without its titles or soundtrack. The video only keeps the torches, the
 * ring and the light: the open chest is drawn like the game's own chest, and the book is one crisp sprite that floats
 * in whole pixels (the video moved it by fractions of a pixel, which blurred it).
 */
public final class LabMenu extends Group {

	private static final int WIDTH = 216, HEIGHT = 136, FRAME_TOP = 116;

	public final float titleCenter, titleY, titleScale, buttonCenter, buttonTop;

	public LabMenu(int width, int height, RectF insets, boolean landscape) {
		float w = width - insets.left - insets.right;
		float h = height - insets.top - insets.bottom;
		float middle = insets.left + w / 2;
		float center, top, zoom;
		if (!landscape) {
			// Reserve all five rows and the arrow. The chest ends at row 277 of the clip.
			buttonTop = Math.min(h - 132, h * 0.625f);
			buttonCenter = titleCenter = center = middle;
			zoom = Math.min(w / 176, buttonTop / 282);
			top = insets.top + (buttonTop - 282 * zoom) / 2;
			titleScale = Math.min(1, zoom * 1.55f);
			titleY = top + 69 * zoom - 53 * titleScale;
		} else if (w >= PixelScene.MIN_WIDTH_L + 0.6f * h) {
			// A wide window has room for the full movie beside the controls.
			zoom = h / 360;
			top = insets.top - 12 * zoom;
			center = middle + PixelScene.MIN_WIDTH_L / 2;
			buttonCenter = titleCenter = middle - WIDTH * zoom / 2;
			buttonTop = h * 0.45f;
			titleScale = 1;
			titleY = insets.top + (buttonTop - 57) / 2;
		} else {
			// Short landscape screens keep the full button width below the two subjects.
			buttonCenter = middle;
			buttonTop = Math.min(h - 86, h * 0.55f);
			zoom = Math.min(buttonTop / 206, w / 490);
			top = insets.top + buttonTop - 284 * zoom;
			center = middle + w * 0.27f;
			titleCenter = middle - w * 0.2f;
			titleScale = Math.min(1, w / 298);
			titleY = insets.top + (buttonTop - 57 * titleScale) / 2;
		}

		add(new ColorBlock(width, height, 0xFF02010A));
		Image sides = new Image("interfaces/lab_sides.png");
		sides.scale.set(zoom);
		sides.x = center - sides.width() / 2;
		sides.y = top;
		add(sides);

		// Only rows 116 to 251 move. The rest of the video stays in the background texture.
		MovieClip movie = new LibraryClip();
		TextureFilm film = new TextureFilm(movie.texture, WIDTH, HEIGHT);
		RectF[] frames = new RectF[135];
		for (int i = 0; i < frames.length; i++) frames[i] = film.get(i);
		movie.play(new MovieClip.Animation(60, true).frames(frames));
		movie.scale.set(zoom);
		movie.x = center - WIDTH * zoom / 2;
		movie.y = top + FRAME_TOP * zoom;
		add(movie);

		// the chest is drawn at half the scene's pixel density, like a game sprite
		Image chest = new Image("interfaces/lab_chest.png");
		chest.scale.set(zoom * 2);
		chest.x = snap(center + (CHEST_X - 540) * zoom);
		chest.y = snap(top + CHEST_Y * zoom);
		add(chest);

		add(new Book(snap(center + (BOOK_X - 540) * zoom), snap(top + BOOK_Y * zoom), zoom));
	}

	// the art's coordinates in the 1080x384 background
	private static final int CHEST_X = 505, CHEST_Y = 214, BOOK_X = 520, BOOK_Y = 161;

	private static float snap(float v) {
		return Math.round(v * Camera.main.zoom) / Camera.main.zoom;
	}

	private static final class LibraryClip extends MovieClip {
		LibraryClip() {
			super("interfaces/lab_menu.png");
		}

		@Override
		public void frame(RectF next) {
			if (frame == null) {
				width = WIDTH;
				height = HEIGHT;
				frame = new RectF(0, 0, WIDTH, HEIGHT);
				updateFrame();
				updateVertices();
			}
			frame = next;
		}

		@Override
		protected NoosaScript script() {
			LibraryScript script = Script.use(LibraryScript.class);
			script.resetCamera();
			script.region.value4f(Math.round(frame.left * texture.width), Math.round(frame.top * texture.height),
					1f / texture.width, 1f / texture.height);
			return script;
		}
	}

	public static final class LibraryScript extends NoosaScript {
		private final Uniform region = uniform("uRegion");

		@Override
		protected String shader() {
			return super.shader()
					.replace("precision mediump float;", "#ifdef GL_FRAGMENT_PRECISION_HIGH\nprecision highp float;\n#else\nprecision mediump float;\n#endif")
					.replace("uniform sampler2D uTex;", "uniform sampler2D uTex;\nuniform vec4 uRegion;")
					.replace("texture2D( uTex, vUV )", "texture2D(uTex, (uRegion.xy + floor(clamp(vUV, vec2(0.0), vec2(215.0, 135.0))) + 0.5) * uRegion.zw)");
		}
	}

	private static class Book extends Image {
		// the same 2.25 s loop as the video, 3 pixels up and down
		private static final float PERIOD = 2.25f, RISE = 3;
		private final float baseY, step;
		private float time;

		Book(float x, float y, float zoom) {
			super("interfaces/lab_book.png");
			scale.set(zoom);
			this.x = x;
			baseY = y;
			// one art pixel in whole screen pixels, so every position draws the book the same way
			step = Math.max(1, Math.round(zoom * Camera.main.zoom)) / Camera.main.zoom;
			this.y = y;
		}

		@Override
		public void update() {
			super.update();
			time = (time + Game.elapsed) % PERIOD;
			y = baseY - Math.round(RISE * Math.sin(time / PERIOD * 2 * Math.PI)) * step;
		}
	}
}
