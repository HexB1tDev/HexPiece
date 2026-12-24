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

import com.hexhaki.piece.fleet.Hulls;
import java.util.*;
import com.hexhaki.fruit.*;
import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.network.*;
import com.hexhaki.fx.Impact;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static java.lang.Math.*;
import static com.hexhaki.piece.jiki.ForgeClock.*;

/**
 * The Jiki Jiki no Mi on the server: Saw Barrage (Z), Scrap Dynamo (X), Rocket Fist (C), Rocket Boots (V), Damned Punk (B, held) and the
 * Magnetism passive that turns shots back at their shooters and pushes away anyone holding metal close.
 * Timings, ranges and cooldowns are jiki/ForgeClock's; the effects travel as S2CUoFx kinds 920 to 937 to client/jiki/JikiFx. With Ryou
 * and the Conqueror's Haki on, every move throws the Conqueror's lightning (visual only): out of each blow, saw and fist where it
 * lands, out of the scrap ball's landing and its field, out of the boots' ignition, and outward from Damned Punk's final blast.
 */
@Mod.EventBusSubscriber(modid="hexhaki")
public final class JikiMoves {
    static final Vec3 NONE=new Vec3(0,0,0), UP=new Vec3(0,1,0);
    static final Map<UUID,State> all=WorldMemory.of(new HashMap<>());
    static final Map<Projectile,Boolean> bounced=WorldMemory.of(new WeakHashMap<>());
    static final class State {
        final ServerLevel level;
        int mode,hit,step;
        long start,last=-1,flightEnd;
        boolean queued,own;
        float speed;
        Vec3 aim,anchor,muzzle,landing;
        /** How far the thrown fist flies: its whole range, or to the hull in its way. */
        double fist=FIST_RANGE;
        double power;
        /** Damned Punk: how long its beam fires (ticks), and when the rock last rumbled under it. */
        int lasts,rumbled;
        final Set<Integer> struck=new HashSet<>();
        final List<Blade> saws=new ArrayList<>();
        final Map<LivingEntity,Long> bleed=new HashMap<>();
        long zone=-1;
        Vec3 field;
        State(ServerPlayer p){level=(ServerLevel)p.m_9236_();}
    }
    static long now(ServerPlayer p){return p.m_9236_().m_46467_();}
    static State state(ServerPlayer p){return all.computeIfAbsent(p.m_20148_(),k->new State(p));}
    static boolean ok(ServerPlayer p){
        return p.m_6084_()&&!p.m_5833_()&&!p.m_213877_()&&!Powers.off(p)&&FruitData.owns(p)&&FruitData.fruit(p)==Fruit.JIKI
            &&!com.hexhaki.piece.FruitSea.under(p);
    }
    static void send(ServerPlayer p,int k,int id,Vec3 at,Vec3 dir,double size,int life){send(p,k,id,at,dir,size,life,0);}
    /** As above, with {@code torn}: the radius of the ground the server tears out there (0: none), whose blocks the clients throw. */
    static void send(ServerPlayer p,int k,int id,Vec3 at,Vec3 dir,double size,int life,double torn){
        PieceNetwork.around(p,new S2CUoFx(k,id,p.m_19879_(),at.f_82479_,at.f_82480_,at.f_82481_,
            (float)dir.f_82479_,(float)dir.f_82480_,(float)dir.f_82481_,(float)torn,0,0,(float)size,life));
    }
    /** Whether a move may break the ground here (the server's terrain setting; server/Craters keeps to the game's own rules). */
    static boolean terrain(){return PieceConfig.get(PieceConfig.TERRAIN,true);}
    static void sound(ServerPlayer p,Vec3 at,String key){sound(p,at,key,.83f);}
    /** A sound heard {@code 16 x volume} blocks round (a blast far down the beam reaches the one who fired it). */
    static void sound(ServerPlayer p,Vec3 at,String key,float volume){PikaMoves.sound(p,at,"piece.jiki."+key,volume,1);}
    static void push(LivingEntity e,Vec3 v){
        if(BossGuard.immovable(e))return;
        e.m_20256_(v);e.f_19864_=true;
    }
    static Vec3 right(Vec3 d){
        Vec3 v=d.m_82537_(UP);return v.m_82556_()<1e-8?new Vec3(-1,0,0):v.m_82541_();
    }
    static double[] vec(Vec3 v){return new double[]{v.f_82479_,v.f_82480_,v.f_82481_};}
    static Vec3 mount(ServerPlayer p,Vec3 d,double side,double fwd){
        return p.m_20182_().m_82520_(0,1.375,0).m_82549_(right(d).m_82490_(side)).m_82549_(d.m_82490_(fwd));
    }
    static void pose(ServerPlayer p,State s,int k,String clip,int duration){
        s.mode=k;s.start=now(p);s.aim=p.m_20154_().m_82541_();s.struck.clear();
        PikaMoves.animate(p,"scrap_"+clip);
        send(p,k,s.hit,p.m_20182_(),s.aim,1,duration);
    }
    static void input(ServerPlayer p,int kind,int key){
        if(!ok(p)){end(p);return;}
        State s=state(p);long time=now(p);
        var moves=JikiKit.MOVES;
        if(s.mode==BOOTS){
            if(kind==0&&key==moves.get(3).slot()&&time>s.start)land(p,s);
            return;
        }
        if(s.mode==FORM&&kind==1&&key==moves.get(4).slot()){
            s.queued=true;
            if(time-s.start>=UNFOLD)fire(p,s,time-s.start);
            return;
        }
        // the attack and use buttons are the game's own (client/PieceHooks.fruitMouseActive): the punch is a plain punch
        if(s.mode!=IDLE||p.m_20159_()||kind!=0)return;
        for(int i=0;i<5;i++){
            FruitMove m=moves.get(i);
            if(key!=m.slot())continue;
            if(!FruitData.unlocked(p,m)||!PikaMoves.ready(p,m))return;
            s.hit=0;s.queued=false;
            switch(i){
                case 0 -> pose(p,s,OPEN,"open",OPEN_TICKS);
                case 1 -> {
                    s.landing=MaguMoves.ground(s.level,PikaMoves.point(p,24),1.25,28);
                    if(s.landing==null)return;
                    pose(p,s,THROW,"lob",22);
                }
                case 2 -> pose(p,s,LAUNCH,"launch",10+FIST+REBUILD+10);
                case 3 -> lift(p,s);
                case 4 -> {
                    pose(p,s,FORM,"form",HOLD+2);return; // its charge is heard on every client (client/jiki/JikiFx)
                }
            }
            PikaMoves.cool(p,m,COOLDOWN[i]);return;
        }
    }
    static void lift(ServerPlayer p,State s){
        s.mode=BOOTS;s.start=now(p);s.flightEnd=s.start+FLIGHT;
        var a=p.m_150110_();s.speed=a.m_35942_();s.own=FlightBack.own(p);
        var tag=p.getPersistentData();tag.m_128379_("jiki_flying",true);
        tag.m_128379_("jiki_own",s.own);tag.m_128350_("jiki_speed",s.speed);
        a.f_35936_=true;a.f_35935_=true;a.m_35943_(.091f);
        p.m_6885_();push(p,p.m_20184_().m_82520_(0,.32,0));
        PikaMoves.animate(p,"scrap_boots"); // the flight pose, looped until the boots land
        send(p,BOOTS,0,p.m_20182_(),p.m_20154_(),1,26);sound(p,p.m_20182_(),"boots");
        ConquerorAura.mixed(p,p.m_20182_().m_82520_(0,.2,0),1.6,5,-.2); // the Conqueror's lightning out of the ignition
    }
    static void land(ServerPlayer p,State s){
        if(s.mode!=BOOTS)return;
        FlightBack.giveBack(p,s.own,s.speed);s.mode=IDLE;p.getPersistentData().m_128473_("jiki_flying");
        send(p,BOOTS,0,p.m_20182_(),NONE,0,0);PikaMoves.animate(p,"scrap_rest");
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p){
            var n=p.getPersistentData();
            if(n.m_128471_("jiki_flying")){
                FlightBack.giveBack(p,n.m_128471_("jiki_own"),n.m_128457_("jiki_speed"));n.m_128473_("jiki_flying");
            }
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p)end(p);
    }
    static boolean metal(String key){
        if(key.contains("wooden_")||key.contains("stone_")||key.contains("bamboo_"))return false;
        for(String part:new String[]{"sword","katana","kanabo","mace","yoru","gryphon","saber","sabre","cutlass","blade","trident","rapier","naginata","halberd","dagger","scythe","iron_axe","golden_axe","netherite_axe","metal_axe","bisento"})
            if(key.contains(part))return true;
        return false;
    }
    static boolean metal(ItemStack stack){return !stack.m_41619_()&&metal(String.valueOf(ForgeRegistries.ITEMS.getKey(stack.m_41720_())));}
    static boolean bullet(String id){
        return id.contains("bullet")||id.endsWith(":musket_ball")||id.endsWith(":lead_shot")||id.endsWith(":pellet")||id.endsWith(":slug");
    }
    static void magnet(ServerPlayer p,State s,long time){
        Vec3 center=p.m_20182_().m_82520_(0,1,0);
        for(Projectile b:s.level.m_6443_(Projectile.class,new AABB(center.f_82479_-8,center.f_82480_-8,center.f_82481_-8,
            center.f_82479_+8,center.f_82480_+8,center.f_82481_+8),x->x.m_6084_())){
            Entity owner=b.m_19749_();
            if(owner==null||owner==p||owner.m_9236_()!=s.level||!owner.m_6084_()||bounced.containsKey(b))continue;
            if(!bullet(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(b.m_6095_()))))continue;
            Vec3 at=b.m_20182_(),vel=b.m_20184_(),to=center.m_82546_(at);double ahead=vel.m_82526_(to);
            if(ahead<=0||to.m_82546_(vel.m_82490_(clamp(ahead/max(.0001,vel.m_82556_())))).m_82556_()>6.25)continue;
            Vec3 dir=owner.m_20182_().m_82520_(0,owner.m_20206_()*.63,0).m_82546_(at).m_82541_();
            bounced.put(b,true);b.m_5602_(p);b.m_20256_(dir.m_82490_(max(.72,vel.m_82553_())));b.f_19864_=true;
            send(p,SHIELD,0,at,dir,1,10);sound(p,at,"return");
        }
        if(time%6!=0)return;
        for(LivingEntity b:PikaMoves.foes(p,center,3.8)){
            if(!metal(b.m_21205_())&&!metal(b.m_21206_()))continue;
            Vec3 d=b.m_20182_().m_82546_(p.m_20182_());
            if(d.m_82556_()>3.8*3.8||BossGuard.immovable(b))continue;
            Vec3 dir=new Vec3(d.f_82479_,0,d.f_82481_).m_82541_();
            if(dir.m_82556_()<.01)dir=MaguMoves.flat(p);
            push(b,dir.m_82490_(.63).m_82520_(0,max(.08,b.m_20184_().f_82480_),0));
            send(p,SHIELD,0,StyleCombat.middle(b),dir,1,7);
        }
    }
    static final class Blade{
        final Vec3 o,d;final double limit;double travelled;
        final Set<Integer> hit=new HashSet<>();
        Blade(ServerPlayer p,Vec3 o,Vec3 d,int index){
            this.o=o;this.d=d;
            Vec3 end=o.m_82549_(d.m_82490_(SAW_RANGE));
            var wall=Hulls.clip(p.m_9236_(), o, end, p);
            limit=wall.m_6662_()==HitResult.Type.BLOCK?min(SAW_RANGE,wall.m_82450_().m_82546_(o).m_82553_()):SAW_RANGE;
            send(p,SAW,index,o,d,limit,(int)ceil(limit/SAW_SPEED));sound(p,o,"saw");
        }
        boolean finished(ServerPlayer p,State s,long now){
            Vec3 from=o.m_82549_(d.m_82490_(travelled));travelled=min(limit,travelled+SAW_SPEED);
            ShipStrikes.line(p,from,o.m_82549_(d.m_82490_(travelled)),.6,5f); // the saw into a hull
            for(LivingEntity b:PikaMoves.crossed(p,from,o.m_82549_(d.m_82490_(travelled)),.6)){
                double along=StyleCombat.middle(b).m_82546_(o).m_82526_(d);
                if(along<0||along>limit||!hit.add(b.m_19879_()))continue;
                if(MaguMoves.hurt(p,b,5f)){
                    s.bleed.put(b,now+60);send(p,CUT,0,StyleCombat.middle(b),d,1,9);
                    ItoMoves.lightning(p,StyleCombat.middle(b)); // the Conqueror's lightning where the saw cuts
                }
            }
            return travelled>=limit;
        }
    }
    static void ongoing(ServerPlayer p,State s,long time){
        s.saws.removeIf(b->b.finished(p,s,time));
        var it=s.bleed.entrySet().iterator();
        while(it.hasNext()){
            var pair=it.next();LivingEntity b=pair.getKey();long left=pair.getValue()-time;
            if(left<0||b.m_9236_()!=s.level||!b.m_6084_()){it.remove();continue;}
            if(left<60&&left%15==0&&PikaMoves.foes(p,StyleCombat.middle(b),.4).contains(b)){
                MaguMoves.hurt(p,b,1.35f);send(p,CUT,0,StyleCombat.middle(b),UP,1,7);
            }
            if(left==0)it.remove();
        }
        if(s.zone>=0&&time>=s.zone){
            long dt=time-s.zone;
            if(dt>=ZONE){s.zone=-1;return;}
            if(dt==0){
                send(p,PIT,0,s.field,UP,FIELD,ZONE);sound(p,s.field,"field");
                ConquerorAura.exploded(p,s.level,s.field.m_82520_(0,.5,0),FIELD); // the Conqueror's lightning out of the scrap's landing
            }
            if(dt%20==10)ConquerorAura.mixed(p,s.field.m_82520_(0,1,0),FIELD*.8,4,-1); // and over the charged field
            if(dt%10==0){
                if(dt>0)sound(p,s.field,"pulse");
                ShipStrikes.sphere(p,s.field,FIELD,2.4f); // the charged field on a hull over it
                for(LivingEntity b:PikaMoves.foes(p,s.field,FIELD+1)){
                    Vec3 diff=b.m_20182_().m_82546_(s.field);
                    if(abs(diff.f_82480_)<2.6&&hypot(diff.f_82479_,diff.f_82481_)<=FIELD)MaguMoves.hurt(p,b,2.4f);
                }
            }
        }
    }
    static void fire(ServerPlayer p,State s,long held){
        FruitMove move=JikiKit.MOVES.get(4);
        if(!PikaMoves.ready(p,move)){end(p);return;}
        PikaMoves.cool(p,move,COOLDOWN[4]);
        // the longer it was held the longer the beam fires before it explodes
        s.power=power(held);s.lasts=lasts(held);s.rumbled=-RUMBLE;s.anchor=p.m_20182_();
        pose(p,s,FIRE,"fire",s.lasts);
        s.muzzle=mount(p,s.aim,MOUTH_SIDE,MOUTH_AHEAD);
        send(p,FLASH,0,s.muzzle,s.aim,s.power,s.lasts); // and its roar with it, for as long as it lasts (client/jiki/JikiFx)
        Impact.quake(s.level,s.muzzle,12,.35f,6); // the recoil
        push(p,NONE);p.f_19789_=0;
    }
    /** The cannon's mouth on its wearer (jiki/ScrapArt.mouth at the recoil's start): right of the shoulder line, and ahead. */
    static final double MOUTH_SIDE=.868,MOUTH_AHEAD=2.6;
    /** How often the rock rumbles under the beam (ticks), so its explosion stays the one great sound. */
    static final int RUMBLE=24;
    /** How far the beam reaches along {@code d} from {@code from} before a block stops it. */
    static double reach(ServerPlayer p,Vec3 from,Vec3 d){
        BlockHitResult hit=Hulls.clip(p.m_9236_(), from, from.m_82549_(d.m_82490_(RANGE)), p);
        return hit.m_6662_()==HitResult.Type.BLOCK?hit.m_82450_().m_82554_(from):RANGE;
    }
    static void channel(ServerPlayer p,State s,int age){
        // the beam swings after the look one step a tick (ForgeClock.turn: every client draws the same steps), from the barrel's mouth
        double[] aim=turn(new double[]{s.aim.f_82479_,s.aim.f_82480_,s.aim.f_82481_},vec(p.m_20154_()),TURN);
        s.aim=new Vec3(aim[0],aim[1],aim[2]);
        s.muzzle=mount(p,s.aim,MOUTH_SIDE,MOUTH_AHEAD);
        double reach=reach(p,s.muzzle,s.aim);
        if(age>=s.lasts){
            s.mode=RETURN;s.start=now(p);
            PikaMoves.animate(p,"scrap_fold");
            Vec3 end=s.muzzle.m_82549_(s.aim.m_82490_(max(0,reach-.3)));
            double r=4+3*s.power;
            // the blast tears the ground out round it (grown back as every crater is) and every client throws the torn blocks
            double crater=terrain()?CRATER+CRATER_GROWTH*s.power:0;
            send(p,BURST,0,end,s.aim,r,23,crater);
            if(crater>0)Craters.open(s.level,p,end,crater);
            sound(p,end,"burst",8f); // by far the loudest thing the fruit does, heard 128 blocks round
            // the floor rocked under the blast: every screen far round it shaken hard, then a long aftershock
            Impact.quake(s.level,end,64+40*s.power,(float)(1.45+.55*s.power),34);
            Impact.quake(s.level,s.anchor,24,(float)(.9+.3*s.power),20);
            ConquerorAura.exploded(p,s.level,end,r); // the Conqueror's lightning thrown outward from the blast, not the beam
            ShipStrikes.sphere(p,end,r,(float)(13+17*s.power)); // the hulls in the blast
            send(p,RETURN,0,s.anchor,s.aim,1,RECOVER);
            for(LivingEntity b:PikaMoves.foes(p,end,r)){
                Vec3 delta=StyleCombat.middle(b).m_82546_(end);
                if(MaguMoves.hurt(p,b,(float)((13+17*s.power)*(1-.45*clamp(delta.m_82553_()/r))))){
                    b.m_20254_(5);push(b,delta.m_82541_().m_82490_(1.24).m_82520_(0,.51,0));
                }
            }
            return;
        }
        if(p.m_20182_().m_82546_(s.anchor).m_82556_()>.0004)
            p.m_6021_(s.anchor.f_82479_,s.anchor.f_82480_,s.anchor.f_82481_);
        push(p,NONE);p.f_19789_=0;
        Vec3 end=s.muzzle.m_82549_(s.aim.m_82490_(min(beam(age),reach)));
        // the beam rumbles the whole time it fires, and where a block stops it, it eats its way through a little at a time
        // (the shaking eases once it has settled, so a long beam stays easy on the eye)
        double shake=1-.5*smooth((age-20)/20.);
        if(age%4==2)Impact.quake(s.level,end,28+14*s.power,(float)((.4+.3*s.power)*shake),6);
        if(reach<RANGE&&beam(age)>=reach&&age%BORE_EVERY==0&&terrain()){
            double bore=BORE_SIZE+BORE_GROWTH*s.power;
            Vec3 face=s.muzzle.m_82549_(s.aim.m_82490_(reach+.45));
            Craters.open(s.level,p,face,bore);
            send(p,BORE,0,face,s.aim,bore,BORE_EVERY,bore);
            Impact.quake(s.level,face,20+10*s.power,(float)((.5+.25*s.power)*shake),7);
            if(age-s.rumbled>=RUMBLE){s.rumbled=age;sound(p,face,"quake",4f);}
        }
        Vec3 start=s.muzzle.m_82549_(s.aim.m_82490_(-2.28));
        if(age%5==0)ShipStrikes.line(p,start,end,width(s.power),(float)(2.1+2.3*s.power)); // the beam burning into a hull
        for(LivingEntity b:PikaMoves.crossed(p,start,end,width(s.power))){
            Vec3 delta=end.m_82546_(StyleCombat.middle(b));
            if(age%5==0||!s.struck.contains(b.m_19879_())){
                if(!MaguMoves.hurt(p,b,(float)(2.1+2.3*s.power)))continue;
                b.m_20254_(4);s.struck.add(b.m_19879_());
            }
            if(s.struck.contains(b.m_19879_()))push(b,delta.m_82490_(min(.64,2.18/max(.01,delta.m_82553_()))));
        }
    }
    static void tick(ServerPlayer p){
        if(!ok(p)){end(p);return;}
        State s=state(p);
        if(s.level!=p.m_9236_()){end(p);return;}
        long time=now(p);if(s.last==time)return;s.last=time;
        int age=(int)(time-s.start);
        magnet(p,s,time);
        switch(s.mode){
            case OPEN -> {
                for(int i=0;i<3;i++)if(age==bladeTick(i)){
                    Vec3 d=s.aim.m_82549_(right(s.aim).m_82490_((1-i)*.115)).m_82541_();
                    Vec3 palm=mount(p,s.aim,.41,.82).m_82520_(0,.075,0);
                    s.saws.add(new Blade(p,palm,d,i));
                    if(i==0)ConquerorAura.mixed(p,palm,1.2,4,-1.4); // the Conqueror's lightning out of the opened palm
                }
                if(age>=OPEN_TICKS)s.mode=IDLE;
            }
            case THROW -> {
                if(age==10){
                    Vec3 at=mount(p,s.aim,.41,.85);s.field=s.landing;s.zone=time+LOB;
                    send(p,ORB,0,at,s.field.m_82546_(at),1,LOB);sound(p,at,"ram");
                    ConquerorAura.mixed(p,at,1.2,4,-1.4); // the Conqueror's lightning off the throwing hand
                }
                if(age>=22)s.mode=IDLE;
            }
            case LAUNCH -> {
                int t=age-10;
                if(t==0){
                    s.muzzle=mount(p,s.aim,.41,.65).m_82520_(0,.085,0);
                    // a hull in its way stops it, as a wall of rock would: it flies as far as her side
                    Vec3 met=Hulls.first(s.level,p,s.muzzle,s.muzzle.m_82549_(s.aim.m_82490_(FIST_RANGE)),.6);
                    s.fist=met==null?FIST_RANGE:max(1,met.m_82554_(s.muzzle));
                    send(p,ROCKET,0,s.muzzle,s.aim,s.fist,FIST);sound(p,s.muzzle,"fist");
                    ConquerorAura.mixed(p,s.muzzle,1.4,4,-1.4); // the Conqueror's lightning out of the launch
                }
                if(t>=0&&t<FIST&&s.muzzle!=null){
                    Vec3 a=s.muzzle.m_82549_(s.aim.m_82490_(t*s.fist/FIST)),b=a.m_82549_(s.aim.m_82490_(s.fist/FIST));
                    ShipStrikes.line(p,a,b,1.02,15); // the fist into a hull
                    for(LivingEntity e:PikaMoves.crossed(p,a,b,1.02))if(s.struck.add(e.m_19879_())&&MaguMoves.hurt(p,e,15)){
                        push(e,s.aim.m_82490_(1.15).m_82520_(0,.22,0));send(p,IRON,0,StyleCombat.middle(e),s.aim,1,6);
                        ItoMoves.lightning(p,StyleCombat.middle(e)); // the Conqueror's lightning where the fist lands
                    }
                }
                if(t==FIST)sound(p,p.m_20182_(),"rebuild");
                if(t>=FIST+REBUILD+10)s.mode=IDLE;
            }
            case BOOTS -> {
                if(time>=s.flightEnd||p.m_20159_()||!p.m_150110_().f_35935_)land(p,s);
                else if(age>0&&age%16==0){
                    send(p,BOOTS,0,p.m_20182_(),p.m_20154_(),1,26);sound(p,p.m_20182_(),"boots");
                }
            }
            case FORM -> {
                if(p.m_20159_()||age>=HOLD){end(p);return;}
                if(age>=UNFOLD&&s.queued)fire(p,s,age);
            }
            case FIRE -> channel(p,s,age);
            case RETURN -> {
                if(age==12)sound(p,p.m_20182_(),"rebuild");
                if(age>=RECOVER)s.mode=IDLE;
            }
        }
        ongoing(p,s,time);
    }
    static void end(ServerPlayer p){
        State s=all.remove(p.m_20148_());if(s==null)return;
        land(p,s);send(p,CLEAR,0,p.m_20182_(),NONE,0,0);
        if(s.mode!=IDLE)PikaMoves.animate(p,"scrap_rest");
    }
    static void clear(){all.clear();bounced.clear();}
}
