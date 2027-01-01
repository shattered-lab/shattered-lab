/*
 * Shattered Lab, content pack "Magic Ling: Christmas".
 * Ported from Magic Ling Pixel Dungeon by LingASDJ (GPLv3), based on Shattered Pixel Dungeon.
 * SnowScript: the small programs that draw the snow, lights and ribbons (assets/shaders/christmas). The fork had one
 * program for four of them.
 */
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.christmas;

import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.bzmdr.FxScript;

public abstract class SnowScript extends FxScript {

	@Override
	protected String dir(){ return "shaders/christmas/"; }

	public static class Flash extends SnowScript { protected String file(){ return "flash"; } }
	public static class Flake extends SnowScript { protected String file(){ return "flake"; } }
	public static class Bell extends SnowScript { protected String file(){ return "bell"; } }
	public static class Ribbon extends SnowScript { protected String file(){ return "ribbon"; } }
	public static class TrailBit extends SnowScript { protected String file(){ return "trail"; } }
	public static class Storm extends SnowScript { protected String file(){ return "storm"; } }
}
