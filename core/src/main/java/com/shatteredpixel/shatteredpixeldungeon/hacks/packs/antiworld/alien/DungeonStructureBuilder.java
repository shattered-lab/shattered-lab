// SPDX-License-Identifier: GPL-3.0-or-later
// Ported from Antiworld Pixel Dungeon by artstrnv-code, based on Shattered Pixel Dungeon.
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien;

import java.util.*;
import java.util.function.IntUnaryOperator;
import static com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.alien.RegionalBuilder.*;

/** Geometry only: region-specific topology, tactical cover, optional dead-end rooms.
 * The main route is never gated by a lock. Required annexes are reserved before painting. */
public final class DungeonStructureBuilder {
    private DungeonStructureBuilder(){}
    public static Layout buildAlien(IntUnaryOperator rng){
        Layout l=RegionalBuilder.build(Profile.ALIEN,rng);
        tactics(l,rng,false);
        markDoors(l,rng);
        return reserve(l,rng);
    }

    public static Layout buildSaucer(IntUnaryOperator rng){
        Layout l=channels(rng);
        markDoors(l,rng);
        return reserve(l,rng);
    }
    /** Random depth-first maze of ducts, then add loops and only three service halls. */
    private static Layout channels(IntUnaryOperator r){
        int nodes=7,step=6,origin=9;Layout l=new Layout(55,55);
        boolean[] seen=new boolean[nodes*nodes];ArrayList<Integer> stack=new ArrayList<>();
        int s=r.applyAsInt(seen.length);seen[s]=true;stack.add(s);
        while(!stack.isEmpty()){
            int a=stack.get(stack.size()-1);ArrayList<Integer> next=neighbors(a,nodes);next.removeIf(b->seen[b]);
            if(next.isEmpty()){stack.remove(stack.size()-1);continue;}
            int b=next.get(r.applyAsInt(next.size()));duct(l,a,b,nodes,step,origin,r.applyAsInt(5)==0?2:1);seen[b]=true;stack.add(b);
        }
        for(int i=0;i<14;i++){int a=r.applyAsInt(seen.length);ArrayList<Integer> ns=neighbors(a,nodes);duct(l,a,ns.get(r.applyAsInt(ns.size())),nodes,step,origin,1);}
        ArrayList<Integer> halls=new ArrayList<>();for(int a=0;a<seen.length;a++)halls.add(a);
        for(int i=0;i<3;i++){
            int a=halls.remove(r.applyAsInt(halls.size())),x=origin+a%nodes*step,y=origin+a/nodes*step;
            int w=between(r,5,9),h=between(r,5,9);Chamber c=new Chamber(x-w/2,y-h/2,w,h);l.fill(c);l.rooms.add(c);
            halls.removeIf(b->Math.abs(b%nodes-a%nodes)+Math.abs(b/nodes-a/nodes)<2);
        }
        l.entry=l.rooms.get(0).center(l.width);int[] d=l.distances(l.entry);l.exit=l.entry;
        for(int a=0;a<seen.length;a++){int c=l.cell(origin+a%nodes*step,origin+a/nodes*step);if(d[c]>d[l.exit])l.exit=c;}
        tactics(l,r,false);return l;
    }
    private static ArrayList<Integer> neighbors(int a,int n){ArrayList<Integer> b=new ArrayList<>();if(a%n>0)b.add(a-1);if(a%n<n-1)b.add(a+1);if(a/n>0)b.add(a-n);if(a/n<n-1)b.add(a+n);return b;}
    private static void duct(Layout l,int a,int b,int n,int step,int origin,int width){l.line(origin+a%n*step,origin+a/n*step,origin+b%n*step,origin+b/n*step,width);}
    /** Protect resin fossil rectangles while rounding chamber corners. */
    private static void tactics(Layout l,IntUnaryOperator r,boolean garden){
        for(Chamber c:l.rooms){
            if(c.w<5||c.h<5)continue;
            int style=r.applyAsInt(4);
            if(garden){
                // Plant beds, pond courts and trim hedges. Leave a stone path through each room.
                for(int y=c.y+1;y<c.y+c.h-1;y++)for(int x=c.x+1;x<c.x+c.w-1;x++){
                    int cell=l.cell(x,y);if(!l.open[cell]||l.protectedCell(cell))continue;
                    if(x==c.cx()||y==c.cy())l.gardenPaths.add(cell);
                    else if(style==2&&Math.abs(x-c.cx())<=2&&Math.abs(y-c.cy())<=2)l.gardenPools.add(cell);
                    else if(style==0&&(x==c.x+1||x==c.x+c.w-2)||style==1&&y%2==0)l.gardenHedges.add(cell);
                }
                // Walls remain meaningful for tactical line of sight, even if a hedge is trampled.
            }
            if(style==0){for(int x=c.x+2;x<c.x+c.w-1;x+=3)for(int y=c.y+2;y<c.y+c.h-1;y+=3)l.close(l.cell(x,y));}
            else if(style==1){int x=c.cx();for(int y=c.y+1;y<c.y+c.h-1;y++)if(y!=c.cy()&&y!=c.cy()+1)l.close(l.cell(x,y));}
            else if(style==2){for(int x=c.cx()-1;x<=c.cx()+1;x++)for(int y=c.cy()-1;y<=c.cy()+1;y++)if(x!=c.cx()||y!=c.cy())l.close(l.cell(x,y));}
            else{int y=c.cy();for(int x=c.x+1;x<c.x+c.w-1;x+=2)l.close(l.cell(x,y));}
        }
    }
    private static void markDoors(Layout l,IntUnaryOperator r){
        // Only put doors in actual one-tile necks; keep them spaced apart.
        ArrayList<Integer> candidates=new ArrayList<>();int w=l.width;
        for(int c=w+1;c<l.open.length-w-1;c++)if(l.open[c]&&!l.protectedCell(c)){
            boolean ew=l.open[c-1]&&l.open[c+1]&&!l.open[c-w]&&!l.open[c+w];
            boolean ns=l.open[c-w]&&l.open[c+w]&&!l.open[c-1]&&!l.open[c+1];
            if(ew||ns)candidates.add(c);
        }
        for(int i=0;i<8&&!candidates.isEmpty();i++){
            int c=candidates.remove(r.applyAsInt(candidates.size()));l.doors.add(c);
            candidates.removeIf(b->Math.abs(b%w-c%w)+Math.abs(b/w-c/w)<5);
        }
    }
    /** Fixed content budget: puzzle, locked vault, secret, regional theme. If there
     * is insufficient unused rock, enlarge the border rather than dropping content. */
    private static Layout reserve(Layout source,IntUnaryOperator r){
        for(int pad=0;pad<=20;pad+=5){
            Layout l=copy(source,pad);boolean ok=true;
            for(int size:new int[]{9,7,7,9}){Annex a=l.annex(size,r);if(a==null){ok=false;break;}l.required.add(a);}
            if(ok){if(!l.connected())throw new IllegalStateException("structure disconnected");return l;}
        }
        throw new IllegalStateException("cannot reserve required annexes");
    }
    private static Layout copy(Layout s,int pad){
        Layout l=new Layout(s.width+pad*2,s.height+pad*2);l.spiral=s.spiral;
        for(int c=0;c<s.open.length;c++)if(s.open[c])l.open[shift(c,s,l,pad)]=true;
        for(Chamber c:s.rooms)l.rooms.add(new Chamber(c.x+pad,c.y+pad,c.w,c.h));
        for(int c:s.doors)l.doors.add(shift(c,s,l,pad));
        for(int c:s.cover)l.cover.add(shift(c,s,l,pad));
        for(int c:s.gardenPools)l.gardenPools.add(shift(c,s,l,pad));
        for(int c:s.gardenHedges)l.gardenHedges.add(shift(c,s,l,pad));
        for(int c:s.gardenPaths)l.gardenPaths.add(shift(c,s,l,pad));
        l.entry=shift(s.entry,s,l,pad);l.exit=shift(s.exit,s,l,pad);return l;
    }
    private static int shift(int c,Layout s,Layout l,int p){return l.cell(c%s.width+p,c/s.width+p);}
}
