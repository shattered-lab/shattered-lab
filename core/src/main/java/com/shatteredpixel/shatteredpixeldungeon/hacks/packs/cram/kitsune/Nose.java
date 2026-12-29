/*
 * Shattered Lab, content pack "Cram Dungeon: Oni and Kitsune".
 * Ported from Cram Dungeon by Svyyyaaat (GPLv3), a fork of Shattered Pixel Dungeon by Evan Debenham,
 * itself based on Pixel Dungeon by Watabou.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.cram.kitsune;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;
import java.util.HashMap;

/** Fox nose: she can smell whether a potion she doesn't know is safe to drink. */
public final class Nose {

    /** Turns she has to carry it with one point. */
    static final int TURNS = 50;

    /** How long she's been carrying each kind. It's fine if this starts over with the app. */
    private static final HashMap<Hero, HashMap<Class<?>, Integer>> carriers = new HashMap<>();

    private Nose() {
    }

    /** Called every turn. */
    static void sniff(Hero hero, Tail tail) {
        final int points = hero.pointsInTalent(Talent.FOX_NOSE);
        if (points == 0) return;
        if (!carriers.containsKey(hero)) {
            //another run
            carriers.keySet().retainAll(Party.heroes);
            carriers.put(hero, new HashMap<>());
        }
        final HashMap<Class<?>, Integer> carried = carriers.get(hero);
        ArrayList<Class<?>> seen = new ArrayList<>();
        for (Potion potion : hero.belongings.getAllItems(Potion.class)) {
            final Class<?> kind = potion.getClass();
            if (potion.isKnown() || tail.smelled(kind) || seen.contains(kind)) continue;
            seen.add(kind);
            final Integer before = carried.get(kind);
            final int turns = before == null ? 1 : before + 1;
            carried.put(kind, turns);
            if (points > 1 || turns >= TURNS) {
                tail.smell(kind);
                GLog.i(Messages.get(Nose.class, potion.isHarmful() ? "bad" : "good", potion.name()));
            }
        }
    }

    /** What to add to the description of {@code potion}. */
    public static String text(Potion potion) {
        final Tail tail = Dungeon.hero() == null || potion.isKnown() ? null : Tail.of(Dungeon.hero());
        if (tail == null || !tail.smelled(potion.getClass())) return "";
        return "\n\n" + Messages.get(Nose.class, potion.isHarmful() ? "smells_bad" : "smells_good");
    }
}
