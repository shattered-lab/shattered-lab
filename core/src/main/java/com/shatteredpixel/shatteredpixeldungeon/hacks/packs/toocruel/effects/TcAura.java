// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's CharSprite.customAura: a turning flare around a char that follows its sprite, kept apart from the game's
// own aura (champions). The fork added it to CharSprite; here the flare follows the sprite by itself.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.effects;

import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class TcAura extends Flare {

	private final CharSprite sprite;

	private TcAura(CharSprite sprite, float size){
		super(5, size);
		this.sprite = sprite;
	}

	//a flare of this colour around the sprite, sizeMod times the sprite's size (at least 16 px); null without a scene
	public static TcAura show(CharSprite sprite, int color, float sizeMod, boolean light){
		if (sprite == null || sprite.parent == null) return null;
		float size = Math.max(sprite.width(), sprite.height());
		size = Math.max(size + 4, 16);
		size *= sizeMod;
		TcAura aura = new TcAura(sprite, size);
		aura.angularSpeed = 90;
		aura.color(color, light);
		aura.show(sprite, 0);
		return aura;
	}

	@Override
	public void update(){
		super.update();
		if (sprite.parent == null){
			killAndErase();
			return;
		}
		visible = sprite.visible;
		point(sprite.center());
	}
}
