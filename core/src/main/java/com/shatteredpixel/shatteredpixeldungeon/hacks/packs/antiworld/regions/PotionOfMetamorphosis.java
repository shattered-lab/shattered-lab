// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.regions;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
public class PotionOfMetamorphosis extends ExoticPotion {
    {image=ItemSpriteSheet.POTION_MAGENTA+16;}
    @Override public void reset(){image=ItemSpriteSheet.POTION_MAGENTA+16;}
    @Override public boolean isKnown(){return true;}
    @Override public void setKnown(){}
    @Override public int value(){return 60*quantity();}
    @Override public int energyVal(){return 10*quantity();}
    @Override public void apply(Hero hero){MetamorphWindow.open();}
    private static class MetamorphWindow extends ScrollOfMetamorphosis {
        static void open() { identifiedByUse = false; GameScene.show(new WndMetamorphChoose()); }
    }
}
