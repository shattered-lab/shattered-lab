/*
 * Shattered Lab, content pack "Magic Ling: weapons II".
 * StaffofMyriadThings: from Magic Ling Pixel Dungeon (LingASDJ, GPLv3), folder spdtomlpd. Tier 4, inaccurate; grows stronger with every kind of enemy it has slain.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.magicling.weapons_b;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.warped.melee.PackWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;

public class StaffofMyriadThings extends PackWeapon {

	{
		image = WeaponsBSheet.MYRIAD_STAFF;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;

		tier = 4;
		ACC = 0.5f;
	}

	private HashSet<String> killedTypes = new HashSet<>();

	public int kinds() {
		return killedTypes.size();
	}

	@Override
	public int min(int lvl) {
		return 5 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 10 + lvl*3 + kinds();
	}

	@Override
	public String desc() {
		String desc = super.desc();
		String killed = killedTypes.isEmpty()
				? Messages.get(this, "killed_none")
				: Messages.get(this, "killed", killedTypes.size(), killedList());
		return desc + "\n\n" + killed + "\n" + Messages.get(this, "bonus", kinds());
	}

	private String killedList() {
		ArrayList<String> names = new ArrayList<>();
		for (String cls : killedTypes) {
			try {
				names.add(Messages.get(Class.forName(cls), "name"));
			} catch (Throwable t) {
				names.add(cls);
			}
		}
		Collections.sort(names);
		if (names.size() > 10) {
			return String.join(", ", names.subList(0, 10)) + Messages.get(this, "and_more", names.size() - 10);
		}
		return String.join(", ", names);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("killed_types", killedTypes.toArray(new String[0]));
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		killedTypes = new HashSet<>();
		String[] killed = bundle.getStringArray("killed_types");
		if (killed != null) Collections.addAll(killedTypes, killed);
	}

	//a kind counts once, when a blow of this weapon is seen to have killed
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		final Char def = defender;
		Actor.add(new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				if (!def.isAlive()) killedTypes.add(def.getClass().getName());
				Actor.remove(this);
				return true;
			}
		});
		return super.proc(attacker, defender, damage);
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 4;
	}

	@Override
	public String targetingPrompt() {
		return null;
	}

	//radiance of all things: invulnerable for 1 turn, and 1 more for every 13 kinds slain
	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		beforeAbilityUsed(hero, null);
		Buff.affect(hero, Invulnerability.class, 1 + kinds() / 13);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		afterAbilityUsed(hero);
	}
}
