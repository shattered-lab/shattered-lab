package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.tmage;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class MagicBlood extends TargetedSpell {
    {image=MageSheet.BLOOD;}
    private static final Class<?>[] EFFECTS={WandOfMagicMissile.class,WandOfBlastWave.class,WandOfCorrosion.class,WandOfCorruption.class,WandOfDisintegration.class,WandOfFireblast.class,WandOfFrost.class,WandOfLightning.class,WandOfLivingEarth.class,WandOfPrismaticLight.class,WandOfRegrowth.class,WandOfTransfusion.class,WandOfWarding.class};
    @Override protected void affectTarget(Ballistica bolt,Hero hero){
        Wand w=(Wand)Reflection.newInstance(Random.element(EFFECTS));
        if(w!=null){w.level(3);w.curCharges=3;w.magicBloodEffect(hero,bolt.collisionPos,this::onSpellused);}else onSpellused();
    }
    @Override public int value(){return 3*quantity();}
}
