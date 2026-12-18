// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// The fork's Saint Aura buff (tcpd/actors/buffs/PatronSaints.kt): an enemy standing in the saints' area attacks
// x1.3 per stack and takes x(1 - min(sqrt(stacks / 9.8765), 0.9)) damage; it leaves when the area under it is gone.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.blobs.PatronSaintsBlob;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.effects.TcAura;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class PatronSaints extends Buff implements TcBuffs.AttackAmplification, TcBuffs.DamageAmplification {

	public static final int COLOR = 0xFFA500;

	private int lastShownStacks = 0;
	private TcAura aura;

	@Override
	public int icon(){
		return BuffIndicator.LIGHT;
	}

	@Override
	public void tintIcon(Image icon){
		icon.hardlight(COLOR);
	}

	@Override
	public boolean act(){
		int stacks = stacks();
		if (stacks == 0){
			detach();
			return true;
		} else if (stacks != lastShownStacks){
			fx(true);
		}
		spend(TICK);
		return true;
	}

	public int stacks(){
		if (Dungeon.level == null) return 0;
		PatronSaintsBlob b = (PatronSaintsBlob) Dungeon.level.blobs.get(PatronSaintsBlob.class);
		return b == null ? 0 : b.stacksAt(target.pos);
	}

	@Override
	public float damageMultiplier(Object source){
		return 1f - Math.min((float) Math.sqrt(stacks() / 9.8765f), 0.90f);
	}

	@Override
	public float attackMultiplier(){
		return (float) Math.pow(1.3f, stacks());
	}

	@Override
	public void fx(boolean on){
		if (aura != null){
			aura.killAndErase();
			aura = null;
		}
		if (on){
			lastShownStacks = stacks();
			aura = TcAura.show(target.sprite, COLOR, 0.5f + (1.5f * lastShownStacks) / 8, true);
		}
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", stacks(),
				Messages.decimalFormat("##", (attackMultiplier() - 1) * 100.0),
				Messages.decimalFormat("##", (1 - damageMultiplier(null)) * 100.0));
	}
}
