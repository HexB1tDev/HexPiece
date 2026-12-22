/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.server;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import static com.hexhaki.piece.suna.Suna.*;

/** Dimension-local surface leases. Only replace whitelisted full terrain with a solid foundation.
 * Preserve the earliest original, extend overlapping leases, never replace later edits. */
final class SunaTerrain extends SavedData {
    record Lease(int before,int expected,long until){}
    record Column(int x,int z,double d){}
    private final Map<BlockPos,Lease> leases=new LinkedHashMap<>();
    private long next=Long.MAX_VALUE;
    /** The blocks put back a tick at most: a desert is thousands, and each is a light update and a chunk redrawn on every client near. */
    static final int RESTORE_BUDGET=240;
    private static final Set<String> SOIL=Set.of("grass_block","dirt","coarse_dirt","podzol","rooted_dirt",
        "stone","granite","andesite","diorite","gravel","mycelium","sandstone","red_sandstone","terracotta","sand","red_sand");
    static final List<Column> DISK=new ArrayList<>();
    static {
        for(int x=-35;x<=35;x++)for(int z=-35;z<=35;z++)if(x*x+z*z<=1225)DISK.add(new Column(x,z,Math.hypot(x,z)));
        DISK.sort(Comparator.comparingDouble(Column::d));
    }
    static SunaTerrain of(ServerLevel l){return l.m_8895_().m_164861_(SunaTerrain::read,SunaTerrain::new,"hexpiece_suna_v1");}
    static boolean edits(ServerLevel l){return l.m_46469_().m_46207_(GameRules.f_46132_);}
    static String id(BlockState b){
        ResourceLocation k=ForgeRegistries.BLOCKS.getKey(b.m_60734_());
        return k!=null&&"minecraft".equals(k.m_135827_())?k.m_135815_():"";
    }
    static BlockState state(String id){return ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft",id)).m_49966_();}
    static BlockPos pos(Vec3 p,int x,int y,int z){
        return new BlockPos((int)Math.floor(p.f_82479_)+x,(int)Math.floor(p.f_82480_+.01)+y,(int)Math.floor(p.f_82481_)+z);
    }
    static boolean sand(ServerLevel l,Vec3 p){
        BlockPos b=pos(p,0,-1,0);if(!l.m_46749_(b))return false;
        String id=id(l.m_8055_(b));return id.equals("sand")||id.equals("red_sand");
    }
    private void set(ServerLevel l,BlockPos p,BlockState dest,long end){
        BlockState s=l.m_8055_(p);
        if(s.m_155947_())return;
        int now=Block.m_49956_(s), target=Block.m_49956_(dest);
        Lease old=leases.get(p);
        if(old!=null&&old.expected!=now)return;
        if(old!=null&&old.until>end)return;
        if(old==null&&(now==target||leases.size()>=65536))return;
        if(now!=target&&!l.m_7731_(p,dest,18))return;
        leases.put(p,new Lease(old==null?now:old.before,target,end));
        next=Math.min(next,end);m_77762_();
    }
    /** Stage 0 dries turf. Stage 1 sands it. Stage 2 drops isolated shelves by one block. */
    void surface(ServerLevel l,Vec3 base,int dx,int dz,int stage,long end){
        if(!edits(l))return;
        BlockPos top=pos(base,dx,5,dz);if(!l.m_46749_(top))return;
        for(int dy=5;dy>=-7;dy--){
            BlockPos p=pos(base,dx,dy,dz);BlockState s=l.m_8055_(p);
            if(s.m_60795_())continue;
            String name=id(s);
            if(name.equals("grass")||name.equals("fern")){
                if(stage<2)set(l,p,state(stage==0?"dead_bush":"air"),end);
                continue;
            }
            if(name.equals("dead_bush")&&leases.containsKey(p)){
                if(stage==1)set(l,p,state("air"),end);
                continue;
            }
            if(!SOIL.contains(name)||s.m_155947_()||!s.m_60838_(l,p))return;
            BlockPos under=pos(base,dx,dy-1,dz);
            BlockState support=l.m_8055_(under);
            if(!support.m_60838_(l,under)||support.m_155947_())return;
            if(stage==0){
                if(name.equals("grass_block")||name.equals("mycelium")||name.equals("podzol"))set(l,p,state("coarse_dirt"),end);
            }else if(stage==1){
                if(l.m_8055_(pos(base,dx,dy+1,dz)).m_60795_())set(l,p,state("sand"),end);
            }else if(name.equals("sand")&&leases.containsKey(p)&&SOIL.contains(id(support))){
                BlockPos bottom=pos(base,dx,dy-2,dz);
                if(l.m_8055_(bottom).m_60838_(l,bottom)&&l.m_8055_(pos(base,dx,dy+1,dz)).m_60795_()){
                    set(l,under,state("sand"),end);
                    set(l,p,state("air"),end);
                }
            }
            return;
        }
    }
    /** The leases run out, put back oldest first (from the middle outward) within {@link #RESTORE_BUDGET}; a plant once its ground is back. */
    void restore(ServerLevel l,long time){
        if(time<next)return;
        next=Long.MAX_VALUE;
        int left=RESTORE_BUDGET;
        List<Map.Entry<BlockPos,Lease>> plants=new ArrayList<>();
        for(var it=leases.entrySet().iterator();it.hasNext();){
            var pair=it.next();BlockPos pos=pair.getKey();Lease e=pair.getValue();
            if(e.until>time){next=Math.min(next,e.until);continue;}
            if(left<=0){next=time+1;break;}
            if(!l.m_46749_(pos)){next=Math.min(next,time+20);continue;}
            if(Block.m_49956_(l.m_8055_(pos))==e.expected){
                BlockState s=Block.m_49803_(e.before);
                if(!s.m_60838_(l,pos)){
                    if(leases.containsKey(new BlockPos(pos.m_123341_(),pos.m_123342_()-1,pos.m_123343_()))){next=Math.min(next,time+5);continue;}
                    plants.add(Map.entry(pos,e));
                }
                else if(l.m_8055_(pos).m_60795_()&&!l.m_6443_(net.minecraft.world.entity.LivingEntity.class,
                    new net.minecraft.world.phys.AABB(pos.m_123341_(),pos.m_123342_(),pos.m_123343_(),
                        pos.m_123341_()+1,pos.m_123342_()+1,pos.m_123343_()+1),b->b.m_6084_()).isEmpty()){
                    next=Math.min(next,time+10);continue;
                }else if(!l.m_7731_(pos,s,18)){next=Math.min(next,time+20);continue;}
            }
            it.remove();m_77762_();left--;
        }
        for(var pair:plants){
            BlockPos p=pair.getKey();
            if(l.m_8055_(new BlockPos(p.m_123341_(),p.m_123342_()-1,p.m_123343_())).m_60838_(l,p))
                l.m_7731_(p,Block.m_49803_(pair.getValue().before),18);
        }
    }
    @Override public CompoundTag m_7176_(CompoundTag n){
        int[] a=new int[leases.size()*7];int i=0;
        for(var p:leases.entrySet()){
            BlockPos b=p.getKey();Lease e=p.getValue();
            a[i++]=b.m_123341_();a[i++]=b.m_123342_();a[i++]=b.m_123343_();a[i++]=e.before;a[i++]=e.expected;
            a[i++]=(int)(e.until>>>32);a[i++]=(int)e.until;
        }n.m_128385_("surface",a);return n;
    }
    static SunaTerrain read(CompoundTag n){
        SunaTerrain d=new SunaTerrain();int[] a=n.m_128465_("surface");
        for(int i=0;i+6<a.length;i+=7){
            long end=((long)a[i+5]<<32)|(a[i+6]&0xffffffffL);
            d.leases.put(new BlockPos(a[i],a[i+1],a[i+2]),new Lease(a[i+3],a[i+4],end));
            d.next=Math.min(d.next,end);
        }return d;
    }
}
