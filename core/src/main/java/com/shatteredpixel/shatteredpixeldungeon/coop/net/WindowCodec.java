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
package com.shatteredpixel.shatteredpixeldungeon.coop.net;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.Map;

/**
 * Turns a window into a list of simple drawing instructions (texts, images, frames) and controls (buttons,
 * lists, sliders), so that the other device can draw an identical copy and send back what the player does
 * with it (online coop, 4.2).
 *
 * This works for every window without knowing its class, the window logic only runs on the host.
 */
public class WindowCodec {

	public static final String WIDTH    = "w";
	public static final String HEIGHT   = "h";
	public static final String CAMERA   = "cam";
	public static final String VISUALS  = "v";
	public static final String BUTTONS  = "b";
	public static final String PANES    = "p";
	public static final String SLIDERS  = "s";
	public static final String AREAS    = "a";

	public static final String KIND = "k";

	//how much of a long list is sent, in heights of its visible part above and below it
	static final float PANE_MARGIN = 2f;

	public static class Result {
		public Bundle bundle;
		public ArrayList<Button> buttons = new ArrayList<>();
		public ArrayList<ScrollPane> panes = new ArrayList<>();
		public ArrayList<OptionSlider> sliders = new ArrayList<>();
		public ArrayList<PointerArea> areas = new ArrayList<>();
	}

	//what is drawn by one camera: the window itself, or the content of a list in it
	private static class Layer {
		final Camera camera;
		//the part of a list which is sent, null for the window
		final float[] range;
		final ArrayList<Bundle> visuals = new ArrayList<>(), buttons = new ArrayList<>(),
				panes = new ArrayList<>(), sliders = new ArrayList<>(), areas = new ArrayList<>();

		Layer( Camera camera, float[] range ){
			this.camera = camera;
			this.range = range;
		}

		Bundle into( Bundle b ){
			put( b, VISUALS, visuals );
			put( b, BUTTONS, buttons );
			put( b, PANES, panes );
			put( b, SLIDERS, sliders );
			put( b, AREAS, areas );
			return b;
		}

		private static void put( Bundle b, String key, ArrayList<Bundle> list ){
			if (!list.isEmpty()) b.put( key, list.toArray( new Bundle[0] ) );
		}

		//converts a point in a gizmo's camera to the coordinates of this layer
		float[] point( Camera cam, float x, float y ){
			if (cam == null || cam == camera) return new float[]{x, y};
			float sx = (x - cam.scroll.x) * cam.zoom + cam.x;
			float sy = (y - cam.scroll.y) * cam.zoom + cam.y;
			return new float[]{ (sx - camera.x) / camera.zoom + camera.scroll.x,
					(sy - camera.y) / camera.zoom + camera.scroll.y };
		}

		boolean shows( Camera cam, float x, float y, float w, float h ){
			if (cam == null || cam == camera) return range == null || y + h >= range[0] && y <= range[1];
			return x + w > cam.scroll.x && y + h > cam.scroll.y
					&& x < cam.scroll.x + cam.width && y < cam.scroll.y + cam.height;
		}

		Bundle rect( Camera cam, float x, float y, float w, float h ){
			float[] p = point( cam, x, y );
			Bundle b = new Bundle();
			b.put( "x", p[0] );
			b.put( "y", p[1] );
			b.put( "w", w );
			b.put( "h", h );
			return b;
		}
	}

	/**
	 * @param scrolls how far the player has scrolled the lists of this window on their device
	 */
	public static Result encode( Window wnd, Map<ScrollPane, Float> scrolls ){
		Result r = new Result();
		Layer window = new Layer( wnd.camera, null );
		walk( wnd, wnd, wnd.camera, window, r, scrolls, false );

		r.bundle = window.into( new Bundle() );
		r.bundle.put( WIDTH, wnd.windowWidth() );
		r.bundle.put( HEIGHT, wnd.windowHeight() );
		r.bundle.put( CAMERA, new float[]{ wnd.camera.width, wnd.camera.height, wnd.camera.scroll.x, wnd.camera.scroll.y } );
		return r;
	}

	private static void walk( Window wnd, Group group, Camera cam, Layer layer, Result r,
							  Map<ScrollPane, Float> scrolls, boolean inButton ){
		for (Gizmo g : group.membersCopy()){
			if (g == null || !g.exists || wnd.isFramePart(g)) continue;
			Camera c = g.camera != null ? g.camera : cam;

			//areas are often invisible themselves
			if (g instanceof PointerArea){
				PointerArea area = (PointerArea) g;
				if (inButton || !area.active || area.target == null) continue;
				Visual t = area.target;
				Bundle b = layer.rect( c, t.x, t.y, t.width(), t.height() );
				//a tap anywhere on the screen
				if (c == PixelScene.uiCamera) b.put( "full", true );
				b.put( "i", r.areas.size() );
				r.areas.add( area );
				layer.areas.add( b );
				continue;
			}
			if (!g.visible) continue;

			if (g instanceof Component && layer.range != null){
				Component part = (Component) g;
				if (part.height() > 0 && (part.bottom() < layer.range[0] || part.top() > layer.range[1])) continue;
			}

			if (g instanceof ScrollPane && layer.range == null){
				layer.panes.add( encodePane( wnd, (ScrollPane) g, c, layer, r, scrolls ) );
				continue;
			}

			if (g instanceof OptionSlider){
				OptionSlider o = (OptionSlider) g;
				Bundle b = layer.rect( c, o.left(), o.top(), o.width(), o.height() );
				b.put( "i", r.sliders.size() );
				b.put( "t", o.texts() );
				b.put( "r", new int[]{ o.minValue(), o.maxValue(), o.getSelectedValue() } );
				b.put( "on", o.active );
				r.sliders.add( o );
				layer.sliders.add( b );
				continue;
			}

			if (g instanceof Button && g.active){
				Button b = (Button) g;
				if (layer.shows( c, b.left(), b.top(), b.width(), b.height() )) {
					Bundle bb = layer.rect( c, b.left(), b.top(), b.width(), b.height() );
					bb.put( "i", r.buttons.size() );
					if (b.hasLongClick()) bb.put( "l", true );
					r.buttons.add( b );
					layer.buttons.add( bb );
				}
			}

			if (g instanceof Group){
				walk( wnd, (Group) g, c, layer, r, scrolls, inButton || g instanceof Button );
			} else if (g instanceof Visual){
				Visual vis = (Visual) g;
				if (!layer.shows( c, vis.x, vis.y, vis.width(), vis.height() )) continue;
				Bundle v = encodeVisual( vis );
				if (v != null){
					float[] p = layer.point( c, vis.x, vis.y );
					v.put( "x", p[0] );
					v.put( "y", p[1] );
					layer.visuals.add( v );
				}
			}
		}
	}

	//a list is sent with its content, the other device scrolls it on its own
	private static Bundle encodePane( Window wnd, ScrollPane pane, Camera cam, Layer layer, Result r,
									  Map<ScrollPane, Float> scrolls ){
		Component content = pane.content();
		Bundle b = layer.rect( cam, pane.left(), pane.top(), pane.width(), pane.height() );
		b.put( "i", r.panes.size() );
		r.panes.add( pane );
		b.put( "cw", content.width() );
		b.put( "ch", content.height() );

		//the player's own position, unless the window has moved the list since then
		Float known = scrolls.get( pane );
		float scroll = content.camera.scroll.y;
		if (known == null || Math.abs( known - scroll ) > 0.5f) b.put( "to", scroll );

		float margin = pane.height() * PANE_MARGIN;
		//in steps, so that scrolling a bit doesn't change what is sent
		float at = pane.height() > 0 ? Math.round( scroll / pane.height() ) * pane.height() : 0;
		Layer inner = new Layer( content.camera, new float[]{ at - margin, at + pane.height() + margin } );
		walk( wnd, content, content.camera, inner, r, scrolls, false );
		return inner.into( b );
	}

	private static Bundle encodeVisual( Visual v ){
		Bundle b = new Bundle();
		if (v instanceof RenderedText){
			RenderedText t = (RenderedText) v;
			if (t.text() == null || t.text().isEmpty()) return null;
			b.put(KIND, "t");
			b.put("s", t.text());
			b.put("z", t.size());
		} else if (v instanceof Image){
			Image i = (Image) v;
			String key = textureKey(i.texture);
			if (key == null) return null;
			b.put(KIND, "i");
			b.put("tx", key);
			RectF f = i.frame();
			//animations run on the other device
			MovieClip.Animation anim = i instanceof MovieClip && !((MovieClip) i).paused ? ((MovieClip) i).animation() : null;
			if (anim != null && anim.looped && anim.delay > 0 && anim.frames != null && anim.frames.length > 1){
				f = anim.frames[0];
				float[] frames = new float[anim.frames.length * 4];
				for (int n = 0; n < anim.frames.length; n++){
					frames[n*4] = anim.frames[n].left;
					frames[n*4 + 1] = anim.frames[n].top;
					frames[n*4 + 2] = anim.frames[n].right;
					frames[n*4 + 3] = anim.frames[n].bottom;
				}
				b.put("an", frames);
				b.put("ad", anim.delay);
			}
			b.put("uv", new float[]{f.left, f.top, f.right, f.bottom});
			b.put("fh", i.flipHorizontal);
			b.put("fv", i.flipVertical);
		} else if (v instanceof NinePatch){
			NinePatch n = (NinePatch) v;
			String key = textureKey(n.texture);
			if (key == null) return null;
			b.put(KIND, "n");
			b.put("tx", key);
			RectF f = n.outerUV();
			b.put("px", new int[]{ Math.round(f.left * n.texture.width), Math.round(f.top * n.texture.height),
					Math.round(f.width() * n.texture.width), Math.round(f.height() * n.texture.height)});
			b.put("m", new int[]{n.marginLeft(), n.marginTop(), n.marginRight(), n.marginBottom()});
			b.put("sw", n.width);
			b.put("sh", n.height);
			b.put("fh", n.flippedHorizontal());
			b.put("fv", n.flippedVertical());
		} else if (v instanceof BitmapText){
			BitmapText t = (BitmapText) v;
			if (t.text() == null || t.text().isEmpty()) return null;
			b.put(KIND, "b");
			b.put("s", t.text());
		} else {
			return null;
		}
		b.put("sc", new float[]{v.scale.x, v.scale.y, v.origin.x, v.origin.y, v.angle});
		ItemSprite.Glowing glow = v instanceof ItemSprite ? ((ItemSprite) v).glowing() : null;
		if (glow != null){
			b.put("gl", new float[]{glow.red, glow.green, glow.blue, glow.period});
			b.put("c", new float[]{1, 1, 1, v.am, 0, 0, 0, v.aa});
		} else {
			b.put("c", new float[]{v.rm, v.gm, v.bm, v.am, v.ra, v.ga, v.ba, v.aa});
		}
		return b;
	}

	//only textures which the other device can load itself are sent
	private static String textureKey( SmartTexture texture ){
		if (texture == null) return null;
		Object key = TextureCache.keyOf(texture);
		if (!(key instanceof String)) return null;
		String s = (String) key;
		if (s.startsWith("1x1:")) return s;
		if (s.endsWith(".png")) return s;
		if (com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.FoxSkin.isDrawn(s)) return s; //drawn from the game's own pictures, on every device
		return null;
	}

	//an image which is animated or glows like the original
	private static class LiveImage extends Image {

		private final RectF[] frames;
		private final float delay;
		private final float[] glow;
		private float time;

		LiveImage( Object texture, float[] uvs, float delay, float[] glow ){
			super( texture );
			frames = uvs == null ? null : new RectF[uvs.length / 4];
			for (int i = 0; frames != null && i < frames.length; i++){
				frames[i] = new RectF( uvs[i*4], uvs[i*4 + 1], uvs[i*4 + 2], uvs[i*4 + 3] );
			}
			this.delay = delay;
			this.glow = glow;
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			if (frames != null) frame( frames[(int) (time / delay) % frames.length] );
			if (glow != null && glow[3] > 0){
				float phase = time / glow[3] % 2;
				float value = (phase > 1 ? 2 - phase : phase) * 0.6f;
				rm = gm = bm = 1 - value;
				ra = glow[0] * value;
				ga = glow[1] * value;
				ba = glow[2] * value;
			}
		}
	}

	//creates a copy of an encoded visual, null if it can't be drawn here
	public static Visual decodeVisual( Bundle b, BitmapText.Font pixelFont, float zoom ){
		Visual v;
		float[] sc = b.getFloatArray("sc");
		switch (b.getString(KIND)){
			case "t":
				//the letters are drawn again for this screen, so that they are as sharp as in its own windows
				float height = b.getInt("z") * (sc != null && sc.length == 5 ? sc[0] : 1);
				int size = Math.max(1, Math.round(height * zoom));
				v = new RenderedText(b.getString("s"), size);
				if (sc != null && sc.length == 5) sc[0] = sc[1] = height / size;
				break;
			case "i":
				Image img = b.contains("an") || b.contains("gl")
						? new LiveImage(texture(b.getString("tx")), b.contains("an") ? b.getFloatArray("an") : null,
								b.getFloat("ad"), b.contains("gl") ? b.getFloatArray("gl") : null)
						: new Image(texture(b.getString("tx")));
				float[] uv = b.getFloatArray("uv");
				img.frame(new RectF(uv[0], uv[1], uv[2], uv[3]));
				img.flipHorizontal = b.getBoolean("fh");
				img.flipVertical = b.getBoolean("fv");
				v = img;
				break;
			case "n":
				int[] px = b.getIntArray("px");
				int[] m = b.getIntArray("m");
				NinePatch n = new NinePatch(texture(b.getString("tx")), px[0], px[1], px[2], px[3], m[0], m[1], m[2], m[3]);
				n.size(b.getFloat("sw"), b.getFloat("sh"));
				n.flipHorizontal(b.getBoolean("fh"));
				n.flipVertical(b.getBoolean("fv"));
				v = n;
				break;
			case "b":
				BitmapText t = new BitmapText(b.getString("s"), pixelFont);
				t.measure();
				v = t;
				break;
			default:
				return null;
		}
		if (sc != null && sc.length == 5){
			v.scale.set(sc[0], sc[1]);
			v.origin.set(sc[2], sc[3]);
			v.angle = sc[4];
		}
		float[] c = b.getFloatArray("c");
		if (c != null && c.length == 8){
			v.rm = c[0]; v.gm = c[1]; v.bm = c[2]; v.am = c[3];
			v.ra = c[4]; v.ga = c[5]; v.ba = c[6]; v.aa = c[7];
		}
		v.x = b.getFloat("x");
		v.y = b.getFloat("y");
		return v;
	}

	private static Object texture( String key ){
		if (key.startsWith("1x1:")){
			try {
				return TextureCache.createSolid(Integer.parseInt(key.substring(4)));
			} catch (NumberFormatException e){
				return TextureCache.createSolid(0xFFFFFFFF);
			}
		}
		com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune.FoxSkin.draw(key);
		return key;
	}
}
