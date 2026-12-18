// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Crystal Barrier (tcpd/actors/buffs/CrystalShield.kt). Crystalline Shelter gives every enemy the barrier
// and one Layer: hits up to scalingDepth/2+1 are nullified, a stronger hit breaks a layer instead of doing damage; the
// barrier reforms 10 turns after its last layer broke. Crystalline Blood gives a dying enemy five layers and marks it:
// it dies when the last one breaks.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.ShieldHalo;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

public class CrystalShield extends Buff {

	{
		type = buffType.POSITIVE;
	}

	public static final float REPAIR_TIME = 10f;

	private static boolean seen(Char target){
		return Dungeon.level != null && target.pos >= 0 && target.pos < Dungeon.level.length()
				&& Dungeon.level.heroFOV[target.pos] && target.sprite != null;
	}

	//gives the char this many layers, with the floating text over it if the hero sees it
	public static void applyShieldingLayers(Char target, int amount, String text){
		for (int i = 0; i < amount; i++) Buff.append(target, Layer.class);
		if (seen(target)){
			target.sprite.showStatusWithIcon(CharSprite.POSITIVE, text, FloatingText.SHIELDING);
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 1f, 1.5f);
		}
	}

	//true if the char's layers take this damage: the barrier nullifies it, or a layer breaks. The last layer of a
	//char with Crystalline Blood sets its HP to 0 instead (the damage then goes on and kills it).
	public static boolean blockIncomingDamage(Char target, int damage){
		Layer layer = target.buff(Layer.class);
		if (layer == null) return false;

		CrystalShield crystal = target.buff(CrystalShield.class);
		if (crystal != null && damage <= crystal.damageThreshold()){
			if (target.sprite != null) target.sprite.showStatus(CharSprite.POSITIVE, Messages.get(CrystalShield.class, "blocked"));
			return true;
		}

		layer.detach();

		boolean hasMoreLayers = target.buff(Layer.class) != null;
		if (!hasMoreLayers){
			if (target.buff(DeathMarker.class) != null){
				target.HP = 0;
				return false;
			}
			if (crystal != null) crystal.breakShield();
		} else if (seen(target)){
			Sample.INSTANCE.play(Assets.Sounds.SHATTER, 0.25f, 1.5f);
			target.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(CrystalShield.class, "layer_broken"));
		}
		return true;
	}

	public int damageThreshold(){
		return Dungeon.scalingDepth() / 2 + 1;
	}

	@Override
	public boolean act(){
		if (target.buff(Layer.class) == null){
			applyShieldingLayers(target, 1, Messages.get(this, "restored"));
		}
		diactivate();
		return true;
	}

	public boolean active(){
		return target != null && target.buff(Layer.class) != null;
	}

	public void breakShield(){
		timeToNow();
		postpone(REPAIR_TIME);

		if (seen(target)){
			Splash.at(target.sprite.center(), 0x22ffe1, 10);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			target.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(CrystalShield.class, "shattered"));
		}
	}

	@Override
	public int icon(){
		return active() ? BuffIndicator.ARMOR : BuffIndicator.VULNERABLE;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(1f, 0.5f, 1.5f);
	}

	@Override
	public String desc(){
		if (active()) return Messages.get(this, "desc", damageThreshold());
		return Messages.get(this, "desc_inactive", dispTurns(visualcooldown()));
	}

	//one layer of the barrier; while it has one, the char can't dodge
	public static class Layer extends Buff implements TcBuffs.DefSkillChange {

		{
			type = buffType.POSITIVE;
		}

		private ShieldHalo shield;

		@Override
		public void fx(boolean on){
			if (on){
				if (shield != null) shield.killAndErase();
				if (target.sprite == null || target.sprite.parent == null) return;
				shield = new LayerHalo(target.sprite);
				shield.hardlight(0.5f, 1f, 2f);
				GameScene.effect(shield);
			} else if (shield != null){
				shield.putOut();
				shield = null;
			}
		}

		//a halo that fades when its char dies (the char keeps its buffs then; the game's own shield halo is put out by
		//the sprite)
		private static class LayerHalo extends ShieldHalo {

			private final CharSprite owner;
			private boolean out = false;

			LayerHalo(CharSprite sprite){
				super(sprite);
				owner = sprite;
			}

			@Override
			public void update(){
				super.update();
				if (!out && (owner.parent == null || owner.ch == null || !owner.ch.isAlive())){
					out = true;
					putOut();
				}
			}
		}

		@Override
		public int icon(){
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0.5f, 1f, 2f);
		}

		@Override
		public String desc(){
			return target != null && target.buff(CrystalShield.class) != null ? Messages.get(this, "desc") : Messages.get(this, "desc_standalone");
		}

		@Override
		public float defRollMultiplier(Char attacker){
			return 0f;
		}
	}

	//Crystalline Blood: the char has already died once and stands only while it has layers
	public static class DeathMarker extends Buff {

		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon(){
			return BuffIndicator.CORRUPT;
		}

		@Override
		public void tintIcon(Image icon){
			icon.hardlight(0.5f, 1f, 2f);
		}
	}
}
