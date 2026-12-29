/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.CramSheet;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/** Makes a monster look just like her, and all the others go for it. */
public class ThatsHer extends ArmorAbility {

    static final int TURNS = 8;

    {
        baseChargeUse = 35f;
    }

    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }

    @Override
    public int targetedPos(Char user, int dst) {
        return dst;
    }

    private static boolean fits(Char ch) {
        //everyone can tell a boss from her
        return ch instanceof Mob && KitsuneHooks.isEnemy(ch) && !Char.hasProp(ch, Char.Property.BOSS)
                && !Char.hasProp(ch, Char.Property.MINIBOSS) && !Char.hasProp(ch, Char.Property.IMMOVABLE)
                && !Char.hasProp(ch, Char.Property.OBJECT);
    }

    @Override
    protected void activate(ClassArmor armor, Hero hero, Integer target) {
        if (target == null) return;
        final Char enemy = Actor.findChar(target);
        if (!fits(enemy) || !Dungeon.level.heroFOV[target]) {
            GLog.w(Messages.get(this, KitsuneHooks.isEnemy(enemy) ? "not_this" : "no_target"));
            return;
        }
        armor.charge -= chargeUse(hero);
        armor.updateQuickslot();

        for (Mob mob : Dungeon.level.mobs) {
            final Disguise before = mob.buff(Disguise.class);
            if (before != null && before.her() == hero) before.detach();
        }
        dress(hero, (Mob) enemy, TURNS + 2 * hero.pointsInTalent(Talent.GOOD_COSTUME));
        hero.sprite.zap(target);
        Invisibility.dispel();
        hero.spendAndNext(Actor.TICK);
    }

    private static void dress(Hero hero, Mob mob, float turns) {
        final Disguise disguise = Buff.affect(mob, Disguise.class, turns);
        disguise.turns = turns;
        disguise.her = hero.id();
        //only now it's known who she is
        if (mob.sprite != null) disguise.fx(true);
        Shifted.puff(mob);
        mob.sprite.showStatus(CharSprite.WARNING, Messages.get(ThatsHer.class, "there"));
        disguise.lure();
    }

    /** The one that looked like her is dead, so it's the next one's turn. */
    private static void handDown(Hero hero, Char mob, float left) {
        final int points = hero.pointsInTalent(Talent.HAND_ME_DOWN);
        if (points == 0) return;
        final float turns = Math.max(2 * points, left);
        final int pos = mob.pos;
        KitsuneHooks.later(() -> {
            Mob next = null;
            for (Mob other : Dungeon.level.mobs) {
                if (other != mob && fits(other) && (Dungeon.level.heroFOV[other.pos] || Dungeon.level.distance(pos, other.pos) <= 4)
                        && (next == null || Dungeon.level.distance(pos, other.pos) < Dungeon.level.distance(pos, next.pos))) {
                    next = other;
                }
            }
            if (next != null) dress(hero, next, turns);
        });
    }

    @Override
    public int icon() {
        return CramSheet.ICON_THATS_HER;
    }

    @Override
    public Talent[] talents() {
        return new Talent[]{Talent.GOOD_COSTUME, Talent.EVERYONES_FAVORITE, Talent.HAND_ME_DOWN, Talent.HEROIC_ENERGY};
    }

    /** This monster looks like her. */
    public static class Disguise extends FlavourBuff {

        private float turns = TURNS;
        /** Id of the one it looks like. */
        private int her;

        Hero her() {
            final Hero hero = Party.byId(her);
            return hero != null ? hero : Dungeon.hero();
        }


        {
            type = buffType.NEGATIVE;
        }

        void lure() {
            Buff.prolong(target, StoneOfAggression.Aggression.class, Math.max(1, cooldown()));
        }

        float damageTaken() {
            return 1f + 0.1f * her().pointsInTalent(Talent.EVERYONES_FAVORITE);
        }

        @Override
        public void detach() {
            super.detach();
            Buff.detach(target, StoneOfAggression.Aggression.class);
            if (target.isAlive()) {
                Shifted.puff(target);
            } else {
                handDown(her(), target, cooldown());
            }
        }

        @Override
        public void fx(boolean on) {
            target.sprite.skin(on && KitsuneHooks.is(her()) ? FoxSkin.ofHer(her()) : null);
        }

        @Override
        public int icon() {
            return CramSheet.BUFF_THATS_HER;
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (turns - visualcooldown()) / turns);
        }

        private static final String TURNS_IN_ALL = "turns";
        private static final String HER = "her";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(TURNS_IN_ALL, turns);
            bundle.put(HER, her);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            turns = bundle.getFloat(TURNS_IN_ALL);
            her = bundle.getInt(HER);
        }
    }
}
