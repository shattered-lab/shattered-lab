package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.reactor;

import com.shatteredpixel.shatteredpixeldungeon.coop.Party;
import com.shatteredpixel.shatteredpixeldungeon.coop.net.Net;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

/** Action resets the clock. Windows, other actors' turns and inactive floors pause it. */
public final class ReactorClock {
    private static java.lang.ref.WeakReference<com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock> label=new java.lang.ref.WeakReference<>(null);
    private ReactorClock(){}
    public static void frame(float elapsed,boolean window,com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene scene,com.watabou.noosa.Camera camera){
        update(elapsed,window);
        com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock text=label.get();
        if(!(Dungeon.level instanceof ReactorLevel)||!((ReactorLevel)Dungeon.level).timed()){
            if(text!=null&&text.parent==scene)text.visible=false;
            return;
        }
        if(text==null||text.parent!=scene){
            text=com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.renderTextBlock(8);
            text.camera=camera;scene.add(text);label=new java.lang.ref.WeakReference<>(text);
        }
        float left=((ReactorLevel)Dungeon.level).remaining();
        int tenths=(int)Math.ceil(left*10);
        String value=(tenths/10)+"."+(tenths%10)+"s";
        if(!value.equals(text.text()))text.text(value);
        text.hardlight(left<2?0xFF8844:0x80DFFF);text.visible=!window;
        text.setPos(camera.width-text.width()-4,camera.height/2f);
    }
    public static void heroAction(Hero hero,float time){
        if(time<=0||!Party.isHero(hero)||!hero.isAlive()||!(Dungeon.level instanceof ReactorLevel))return;
        ReactorLevel l=(ReactorLevel)Dungeon.level;
        if(l.timed())l.afterAction();
    }
    public static void update(float elapsed,boolean window){
        if(!(Dungeon.level instanceof ReactorLevel)||window)return;
        Hero h=Party.waiting();
        if(h==null)return;
        ReactorLevel l=(ReactorLevel)Dungeon.level;
        //the host's clock decides, the other device only shows it running
        if(l.timed()&&l.tickClock(elapsed)&&!Net.isClient())Party.about(h,()->h.rest(false));
    }
}
