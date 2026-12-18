// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions.gehenna;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
/** The first-phase arena traps are concealed and cannot be searched. */
public class HarikotoFireTrap extends BurningTrap {{canBeHidden=true;canBeSearched=false;}}
