/*
 * Shattered Lab
 * Switches for the optional effects, all off by default:
 * 3D sound and echo (Audio Settings); light (off, partial, full, or that of Cram Dungeon), glow, water reflections,
 * screen effects and colour saturation (Display Settings).
 * Sound: audio/SpatialSound and audio/RoomAcoustics from Warped Pixel Dungeon by GabriWar.
 * Light and shaders: com.watabou.noosa.PostFx and scenes/SceneFx, after Forged Pixel Dungeon by DenySilver.
 * Dungeon light: hacks/light, from Cram Dungeon by Svyyyaaat.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.audio.RoomAcoustics;
import com.shatteredpixel.shatteredpixeldungeon.audio.SpatialSound;
import com.shatteredpixel.shatteredpixeldungeon.hacks.light.DungeonLight;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.PostFx;

public class HackFx {

	private static final String KEY_SOUND       = "shd_fx_sound";
	private static final String KEY_LIGHTING    = "shd_fx_lighting";
	private static final String KEY_GLOW        = "shd_fx_glow";
	private static final String KEY_REFLECTIONS = "shd_fx_reflections";
	private static final String KEY_SCREEN      = "shd_fx_screen";
	private static final String KEY_COLOUR      = "shd_fx_colour";

	//the two switches of 1.2: "dynamic light" became full light, "shader effects" became glow,
	//reflections, screen effects and the saturation boost that came with them
	private static final String OLD_LIGHT   = "shd_fx_light";
	private static final String OLD_SHADERS = "shd_fx_shaders";

	//colour saturation steps of the slider; 1.0 (step 2) leaves the picture as it is
	public static final float[] COLOURS = { 0.6f, 0.8f, 1f, 1.1f, 1.25f, 1.5f };
	public static final int COLOUR_NORMAL = 2;

	//the choices for the light: off, partial and full are the light map of PostFx, the last one is hacks/light
	public static final int OWN_LIGHT = 3;

	private static boolean oldShaders(){
		return SPDSettings.getBoolean( OLD_SHADERS, false );
	}

	public static boolean sound(){
		return SPDSettings.getBoolean( KEY_SOUND, false );
	}

	public static int lighting(){
		return SPDSettings.getInt( KEY_LIGHTING, SPDSettings.getBoolean( OLD_LIGHT, false ) ? 2 : 0, 0, OWN_LIGHT );
	}

	public static boolean glow(){
		return SPDSettings.getBoolean( KEY_GLOW, oldShaders() );
	}

	public static boolean reflections(){
		return SPDSettings.getBoolean( KEY_REFLECTIONS, oldShaders() );
	}

	public static boolean screen(){
		return SPDSettings.getBoolean( KEY_SCREEN, oldShaders() );
	}

	public static int colour(){
		return SPDSettings.getInt( KEY_COLOUR, oldShaders() ? 3 : COLOUR_NORMAL, 0, COLOURS.length - 1 );
	}

	private static void applyPicture(){
		PostFx.configure( lighting() == OWN_LIGHT ? 0 : lighting(), glow(), reflections(), screen(), COLOURS[colour()] );
	}

	//at boot: only what is switched on gets loaded or created
	public static void apply(){
		if (sound()) {
			SpatialSound.on = true;
			RoomAcoustics.enable( true );
		}
		applyPicture();
	}

	public static void sound( boolean value ){
		SPDSettings.put( KEY_SOUND, value );
		SpatialSound.on = value;
		RoomAcoustics.enable( value );
		if (value) RoomAcoustics.preview();
	}

	public static void lighting( int value ){
		SPDSettings.put( KEY_LIGHTING, Math.max( 0, Math.min( OWN_LIGHT, value ) ) );
		if (value == OWN_LIGHT) DungeonLight.again();
		else DungeonLight.forget();
		applyPicture();
	}

	//how the choices are called in the settings
	public static String[] lightingNames(){
		String[] keys = { "lighting_off", "lighting_partial", "lighting_full", "lighting_dungeon" };
		String[] names = new String[keys.length];
		for (int i = 0; i < keys.length; i++) names[i] = Messages.get( HackFx.class, keys[i] );
		return names;
	}

	public static void glow( boolean value ){
		SPDSettings.put( KEY_GLOW, value );
		applyPicture();
	}

	public static void reflections( boolean value ){
		SPDSettings.put( KEY_REFLECTIONS, value );
		applyPicture();
	}

	public static void screen( boolean value ){
		SPDSettings.put( KEY_SCREEN, value );
		applyPicture();
	}

	public static void colour( int value ){
		SPDSettings.put( KEY_COLOUR, Math.max( 0, Math.min( COLOURS.length - 1, value ) ) );
		applyPicture();
	}
}
