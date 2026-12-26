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

import com.hexhaki.fruit.*;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.network.*;
import com.hexhaki.piece.suna.DuneArt;
import com.hexhaki.piece.suna.Suna;
import com.hexhaki.piece.suna.SandFloor;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static java.lang.Math.*;
import static com.hexhaki.piece.suna.Suna.*;

/**
 * The Suna Suna no Mi's moves and passives on the server. A held Z or C becomes the stronger variant at {@link Suna#HOLD} ticks and is
 * released on its own at {@link Suna#AUTO}; each cast steps every tick (Cast) until it ends. Sand Body scatters and reforms under the
 * Logia dodge, unless soaked ({@link #soaked}: water or rain, and three seconds after). Dehydration stacks up to five on what the sand
 * strikes, slowing it and cutting its healing and fruit energy refill until water washes it off. Sand underfoot or Ground Death's desert
 * strengthens the moves and cuts their energy. A cut cast in the air, or up at the sky, flies along the look instead of running along the
 * floor; C and V pressed again let the vortex go and make the pit erupt. Every move throws the Conqueror's lightning with Ryou on (out of Pesado's burst and Ground
 * Death's collapse).
 */
@Mod.EventBusSubscriber(modid="hexhaki")
public final class SunaMoves {
    private SunaMoves(){}
    static final Vec3 ZERO=new Vec3(0,0,0);
    static final class State {
        int held=-1; long since,busy,wet,land,queued=-1,reflight;
        boolean flight,own;float previous;
    }
    record Dry(int stacks,long until){}
    record Field(ServerLevel level,Vec3 at,long expires){}
    static final Map<UUID,State> states=WorldMemory.of(new HashMap<>());
    static final Map<LivingEntity,Dry> dry=WorldMemory.of(new WeakHashMap<>());
    static final Map<LivingEntity,Double> sinking=WorldMemory.of(new WeakHashMap<>());
    static final List<Cast> active=WorldMemory.of(new ArrayList<>());
    static final List<Field> fields=WorldMemory.of(new ArrayList<>());
    static int sequence;
    static State state(ServerPlayer p){return states.computeIfAbsent(p.m_20148_(),k->new State());}
    static long now(LivingEntity p){return p.m_9236_().m_46467_();}
    static boolean wet(LivingEntity e){return e.m_20072_()||e.m_9236_().m_46758_(e.m_20183_());}
    public static boolean soaked(ServerPlayer p){
        State s=state(p);if(wet(p))s.wet=now(p)+60;
        return s.wet>now(p);
    }
    /** Sables Pesado's burst: how far it reaches with no Haki, with Armament, with Ryou. */
    static final double[] BURST_REACH={8.5,10.5,13};
    /** Whether {@code p}'s Armament Haki is on. */
    static boolean armed(ServerPlayer p){
        try{return com.hexhaki.data.HakiData.flag(p,"armamentOn");}catch(RuntimeException failure){return false;}
    }
    static double distance(Vec3 a,Vec3 b){return hypot(a.f_82479_-b.f_82479_,a.f_82481_-b.f_82481_);}
    /**
     * The ground under {@code at}: the moves that run along the floor start on it even when cast in mid-air (up to 24 blocks above it);
     * with no ground that near, where {@code at} is.
     */
    static Vec3 footing(ServerLevel l,Vec3 at){
        double y=SandFloor.at(l,at.f_82479_,at.f_82480_+.25,at.f_82481_,2,24);
        return Double.isNaN(y)?at:new Vec3(at.f_82479_,y,at.f_82481_);
    }
    /** A line along the floor for a move that travels on it (a cut, the vortex): it climbs steps of up to 3 blocks, drops of up to 12. */
    static SandFloor.Path path(ServerLevel l,Vec3 from,Vec3 way){
        return new SandFloor.Path(SandFloor.cells(l),from.f_82479_,from.f_82480_,from.f_82481_,way.f_82479_,way.f_82481_,3,12);
    }
    static boolean marked(ServerLevel l,Vec3 at){
        for(Field f:fields)if(f.level==l&&l.m_46467_()<f.expires&&distance(at,f.at)<=35&&abs(at.f_82480_-f.at.f_82480_)<=8)return true;
        return false;
    }
    static boolean sandy(ServerPlayer p){
        ServerLevel l=(ServerLevel)p.m_9236_();
        return marked(l,p.m_20182_())||p.m_20096_()&&SunaTerrain.sand(l,p.m_20182_());
    }
    static double haste(ServerPlayer p,FruitMove m){
        return m!=null&&m.cooldown()!=null&&m.cooldown().startsWith("suna_")&&sandy(p)?.75:1;
    }
    static int stacks(LivingEntity b){
        Dry d=dry.get(b);return d!=null&&d.until>now(b)&&!wet(b)?d.stacks:0;
    }
    /** How fast a dehydrated body's Energy comes back (server/EnergyServer). */
    static double recovery(ServerPlayer p){return regen(stacks(p));}
    static void send(LivingEntity subject,int kind,int id,Vec3 at,Vec3 way,double size,int life){
        send(subject,kind,id,at,way,size,life,false);
    }
    static void send(LivingEntity subject,int kind,int id,Vec3 at,Vec3 way,double size,int life,boolean flying){
        PieceNetwork.around(subject,new S2CUoFx(kind,id,subject.m_19879_(),at.f_82479_,at.f_82480_,at.f_82481_,
            (float)way.f_82479_,(float)way.f_82480_,(float)way.f_82481_,flying?1:0,0,0,(float)size,life));
    }
    static void dry(LivingEntity b,int amount){
        if(wet(b)||amount<=0)return;
        int n=min(5,stacks(b)+amount);
        dry.put(b,new Dry(n,now(b)+120));
        send(b,DRY,n,b.m_20182_(),ZERO,n,120);
    }
    @SubscribeEvent public static void heal(LivingHealEvent e){
        if(!(e.getEntity().m_9236_() instanceof ServerLevel))return;
        int n=stacks(e.getEntity());if(n>0)e.setAmount((float)(e.getAmount()*Suna.heal(n)));
    }
    @SubscribeEvent public static void jump(LivingEvent.LivingJumpEvent e){
        LivingEntity b=e.getEntity();if(!(b.m_9236_() instanceof ServerLevel))return;Double depth=sinking.get(b);
        if(depth!=null){Vec3 v=b.m_20184_();b.m_20334_(v.f_82479_,v.f_82480_*Suna.jump(depth),v.f_82481_);b.f_19864_=true;}
    }
    static void slow(LivingEntity b,int n){b.m_7292_(new MobEffectInstance(MobEffects.f_19597_,6,n,false,false,false));}
    static void move(LivingEntity b,Vec3 v){
        if(BossGuard.immovable(b))return;
        b.m_20256_(v);b.f_19864_=true;b.f_19789_=0;
    }
    static void sound(ServerPlayer p,Vec3 at,String key,float volume){
        PikaMoves.sound(p,at,"piece.suna."+key,volume,1f);
    }
    static void dodge(ServerPlayer p,DamageSource source){
        if(!soaked(p)){
            sound(p,p.m_20182_(),"scatter",.61f);send(p,SCATTER,++sequence,p.m_20182_(),MaguMoves.flat(p),1,11);
            if(state(p).busy<=now(p)&&state(p).held<0)PikaMoves.animate(p,"suna_reform");
        }
    }
    static void flight(ServerPlayer p,State s,boolean on){
        if(on==s.flight)return;
        s.flight=on;
        if(on){
            s.own=FlightBack.own(p);s.previous=p.m_150110_().m_35942_();
            var data=p.getPersistentData();data.m_128379_("suna_flying",true);
            data.m_128379_("suna_own",s.own);data.m_128350_("suna_speed",s.previous);
            p.m_150110_().f_35936_=true;p.m_150110_().f_35935_=true;p.m_150110_().m_35943_(.091f);
            p.m_6885_();move(p,p.m_20184_().m_82520_(0,.36,0));s.land=now(p)+7;
            PikaMoves.animate(p,"suna_flight");sound(p,p.m_20182_(),"flight",.7f);
            send(p,STREAM,0,p.m_20182_(),MaguMoves.flat(p),1,28);
        }else{
            FlightBack.giveBack(p,s.own,s.previous);p.getPersistentData().m_128473_("suna_flying");
            send(p,STREAM,0,p.m_20182_(),ZERO,0,0);
            // the looping flight pose settled, unless a move's own clip is playing (it ends on its own)
            if(s.reflight==0&&s.held<0)PikaMoves.animate(p,"suna_recover");
            s.reflight=0;
        }
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p){
            var n=p.getPersistentData();
            if(n.m_128471_("suna_flying")){
                FlightBack.giveBack(p,n.m_128471_("suna_own"),n.m_128457_("suna_speed"));n.m_128473_("suna_flying");
            }
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p){end(p);dry.remove(p);}
    }
    static void tick(ServerPlayer p){
        State s=state(p);long t=now(p);boolean wet=soaked(p);
        if(s.flight){
            if(wet||!p.m_6084_()||p.m_20159_()||!p.m_150110_().f_35935_||t>s.land&&p.m_20096_())flight(p,s,false);
            else if(t%16==0)send(p,STREAM,0,p.m_20182_(),MaguMoves.flat(p),1,28);
        }
        if(s.held>=0&&(t-s.since>=AUTO||s.queued>=0&&t>=s.queued))release(p,s,s.held);
        // a move cast in flight plays its own clip; once it is over the flight pose comes back
        if(s.flight&&s.reflight>0&&t>=s.reflight&&s.held<0){s.reflight=0;PikaMoves.animate(p,"suna_flight");}
    }
    /** How long each Suna clip plays (ticks, its endTick): a move cast in flight hands the flight pose back after it. */
    static final Map<String,Integer> CLIP_TICKS=Map.of("suna_spada",15,"suna_la_spada",20,"suna_barjan",23,"suna_throw",16,
        "suna_pesado",21,"suna_girasole",44,"suna_ground_death",98,"suna_recover",3);
    static void input(ServerPlayer p,int kind,int ability){
        if(!p.m_6084_()||p.m_5833_()||Powers.off(p)||!FruitData.owns(p)||FruitData.fruit(p)!=Fruit.SUNA)return;
        State s=state(p);long time=now(p);
        if(ability==FLIGHT&&kind==0){
            if(s.flight)flight(p,s,false);
            else if(time>=s.busy&&s.held<0&&!p.m_20159_()&&!soaked(p))flight(p,s,true);
            return;
        }
        for(int i=0;i<5;i++){
            FruitMove m=SunaKit.MOVES.get(i);
            if(m.slot()!=ability)continue;
            if(kind==1){
                if(i==s.held&&s.queued<0){
                    long earliest=s.since+(i==0?5:7);
                    if(time<earliest)s.queued=earliest;
                    else release(p,s,i);
                }
                return;
            }
            if(kind==0&&s.held<0&&(i==2||i==3)&&again(p,i,time))return;
            if(kind!=0||s.held>=0||time<s.busy||!FruitData.unlocked(p,m)||!PikaMoves.ready(p,m))return;
            if(i==4&&(!p.m_20096_()||s.flight))return;
            s.since=time;
            if(i==0||i==2){
                s.held=i;s.queued=-1;sound(p,p.m_20182_(),"gather",.48f);PikaMoves.animate(p,i==0?"suna_gather":"suna_sables");
                send(p,i==0?WIND:PALM,0,p.m_20182_(),MaguMoves.flat(p),1,72);
            }else release(p,s,i);
            return;
        }
    }
    /** The key of a vortex or a pit still going pressed again: the vortex is let go, the pit erupts. */
    static boolean again(ServerPlayer p,int key,long time){
        for(Cast c:active)if(c.p==p&&c.key==key&&!c.heavy&&!c.loosed&&time-c.start>=(key==2?LOOSE:ERUPT)){
            c.loosed=true;return true;
        }
        return false;
    }
    static void release(ServerPlayer p,State s,int i){
        long time=now(p);int held=(int)(time-s.since);
        boolean strong=i==0&&heavy(held)||i==2&&held>=CHARGE;s.held=-1;
        FruitMove move=SunaKit.MOVES.get(i);
        if(!PikaMoves.ready(p,move)||Powers.off(p)||!FruitData.owns(p)||!FruitData.unlocked(p,move)){
            send(p,CANCEL,0,p.m_20182_(),ZERO,0,0);PikaMoves.animate(p,"suna_recover");
            if(s.flight)s.reflight=time+CLIP_TICKS.get("suna_recover");
            return;
        }
        int delay=STRIKE[i]+(strong?1:0);
        Vec3 aim=i==3?PikaMoves.point(p,32):p.m_20182_();
        ServerLevel l=(ServerLevel)p.m_9236_();
        if(i==3){
            aim=MaguMoves.ground(l,aim,1.5,13);
            if(aim==null)return;
        }
        String clip=switch(i){case 0->strong?"la_spada":"spada";case 1->"barjan";case 2->strong?"pesado":"throw";case 3->"girasole";default->"ground_death";};
        PikaMoves.cool(p,move,COOLDOWN[i]);PikaMoves.animate(p,"suna_"+clip);
        if(s.flight)s.reflight=time+CLIP_TICKS.getOrDefault("suna_"+clip,20);
        s.busy=time+(i==4?80:i==3?17:delay+5);
        if(i==0||i==2)send(p,i==0?WIND:PALM,(strong?2:1),p.m_20182_(),MaguMoves.flat(p),strong?2:1,delay+7);
        if(i==1)send(p,WRAP,0,p.m_20182_(),MaguMoves.flat(p),1,16);
        Cast c=new Cast(p,l,i,strong,aim,time+delay);active.add(c);
        if(i==4)send(p,DEATH,c.id,c.origin,c.dir,35,DEATH_SHOWN);
    }
    static final class Cast {
        final ServerPlayer p;final ServerLevel l; final int key,id;final boolean heavy;final long start;
        Vec3 origin,dir,point;double boost;int a,b,collapse;boolean launched,flying,loosed;
        SandFloor.Path route;final SandFloor.Path[] blades=new SandFloor.Path[FAN_ANGLES.length];
        final Set<Integer> struck=new HashSet<>();
        final Map<LivingEntity,Integer> grabbed=new HashMap<>();
        Cast(ServerPlayer p,ServerLevel l,int key,boolean heavy,Vec3 target,long start){
            this.p=p;this.l=l;this.key=key;this.heavy=heavy;id=++sequence;this.start=start;
            origin=target;dir=MaguMoves.flat(p);point=target;
            boost=power(sandy(p),marked(l,p.m_20182_()));
            if(key==3)boost=max(boost,power(SunaTerrain.sand(l,origin),marked(l,origin)));
        }
        void fx(int kind,Vec3 o,Vec3 d,double size,int life){send(p,kind,id,o,d,size,life);}
        void hit(LivingEntity e,double amount,int n){
            if(MaguMoves.hurt(p,e,(float)(amount*boost))){
                dry(e,n);
                ItoMoves.lightning(p,e.m_20182_().m_82520_(0,e.m_20206_()*.6,0)); // the Conqueror's lightning where the sand strikes
            }
        }
        boolean step(long time){
            int t=(int)(time-start);
            if(t<0)return true;
            if(!p.m_6084_()||p.m_9236_()!=l||p.m_213877_()||FruitData.fruit(p)!=Fruit.SUNA)return false;
            if(!launched){
                launched=true;
                if(key!=4)dir=MaguMoves.flat(p);
                // A sound louder than 1 is sent 16 blocks a unit of volume away: the pit's reaches its caster up to 35 blocks off.
                if(key<4)sound(p,origin,switch(key){case 0->"spada";case 1->"barjan";case 2->heavy?"barjan":"sables";default->"girasole";},
                    key==3?2.2f:heavy?1.32f:1f);
                if(key==0||key==2)fx(CANCEL,origin,dir,0,0);
                if(key==0){
                    Vec3 feet=p.m_20182_(),look=p.m_20154_();
                    origin=footing(l,feet);
                    flying=state(p).flight||feet.f_82480_-origin.f_82480_>3||look.f_82480_>.5||!p.m_20096_()&&origin==feet;
                    if(flying){origin=p.m_146892_().m_82549_(look.m_82490_(.8)).m_82520_(0,-.5,0);dir=look;}
                }
                if(key==1)origin=p.m_20182_();
                if(key==2){
                    origin=PikaMoves.fingertip(p);
                    dir=heavy?p.m_20154_().m_82490_(1.28):dir.m_82490_(.395);
                    if(!heavy){origin=footing(l,new Vec3(origin.f_82479_,p.m_20186_(),origin.f_82481_));route=path(l,origin,dir);}
                    point=origin;
                    fx(heavy?ORB:STORM,origin,dir,heavy?1.13:1,heavy?34:88);
                }
                if(key==1)fx(ARC,origin,dir,6.5,15);
                if(key==3)fx(PIT,origin,dir,12,PIT_LIFE);
                // the Conqueror's lightning as each move forms (visual only): off the cut, the sweep's crescent, the thrown sand
                if(key==0)ConquerorAura.mixed(p,origin.m_82549_(dir.m_82490_(2)).m_82520_(0,1.2,0),heavy?2.4:1.6,heavy?6:5,-1.2);
                if(key==1)ConquerorAura.mixed(p,origin.m_82549_(dir.m_82490_(3)).m_82520_(0,1.2,0),3.0,6,-1.2);
                if(key==2)ConquerorAura.mixed(p,origin.m_82520_(0,heavy?0:.8,0),1.4,4,-1.0,true);
                if(key==3)ConquerorAura.exploded(p,l,origin.m_82520_(0,.6,0),6);
            }
            return switch(key){case 0->spada(t);case 1->barjan(t);case 2->heavy?orb(t):storm(t);case 3->pit(t);default->death(t);};
        }
        boolean spada(int t){
            double[] angles=heavy?FAN_ANGLES:new double[]{0};
            for(int k=0;k<angles.length;k++){
                double angle=angles[k];
                Vec3 d=new Vec3(dir.f_82479_*cos(angle)-dir.f_82481_*sin(angle),flying?dir.f_82480_:0,dir.f_82481_*cos(angle)+dir.f_82479_*sin(angle));
                if(flying){soar(t,k,d);continue;}
                if(t==0)fx(heavy?FAN:CUT,origin,d,1,CUT_SHOWN);
                // The cut runs along the floor: up steps, down slopes, over water; it ends where the floor cannot be followed.
                if(blades[k]==null)blades[k]=path(l,origin,d);
                SandFloor.Path floor=blades[k];
                double reach=min(blade(t),floor.end(blade(t)));
                Vec3 c=origin.m_82549_(d.m_82490_(reach));c=new Vec3(c.f_82479_,floor.height(reach),c.f_82481_);
                if(reach>=blade(t))ShipStrikes.sphere(p,c.m_82520_(0,1.2,0),1.6,(float)((heavy?15:11)*boost)); // the cut into a hull
                for(LivingEntity e:PikaMoves.foes(p,c,7.8)){
                    Vec3 diff=e.m_20182_().m_82546_(origin);
                    double along=diff.m_82526_(d),side=diff.f_82479_*d.f_82481_-diff.f_82481_*d.f_82479_;
                    double rise=e.m_20186_()-floor.height(max(0,min(along,reach)));
                    if(along>=max(0,blade(t)-1.9)&&along<=reach+.5&&along<=30&&abs(side)<(heavy?1.24:.9)+e.m_20205_()*.5
                      &&rise>=-2.5&&rise<=6&&struck.add(e.m_19879_()))hit(e,heavy?15:11,1);
                }
            }return t<20;
        }
        /** How far each blade in the air flies before the wall it bursts on. */
        final double[] ends=new double[FAN_ANGLES.length];
        /** One blade of a cut cast in the air: straight along {@code d}, standing on its edge, until a wall or {@link Suna#RANGE}. */
        void soar(int t,int k,Vec3 d){
            if(t==0){
                BlockHitResult wall=Hulls.clip(l,origin,origin.m_82549_(d.m_82490_(RANGE)),p);
                ends[k]=wall.m_6662_()==HitResult.Type.BLOCK?wall.m_82450_().m_82554_(origin):RANGE;
                send(p,heavy?FAN:CUT,id,origin,d,ends[k],CUT_SHOWN,true);
            }
            double from=blade(t)-1.9,reach=min(blade(t),ends[k]);
            if(from>ends[k])return;
            Vec3 c=origin.m_82549_(d.m_82490_(reach));
            ShipStrikes.sphere(p,c,1.6,(float)((heavy?15:11)*boost));
            double flat=max(1e-4,hypot(d.f_82479_,d.f_82481_));
            Vec3 up=new Vec3(-d.f_82479_*d.f_82480_/flat,flat,-d.f_82481_*d.f_82480_/flat);
            for(LivingEntity e:PikaMoves.foes(p,c,7.8)){
                Vec3 diff=e.m_20182_().m_82520_(0,e.m_20206_()*.5,0).m_82546_(origin);
                double along=diff.m_82526_(d),high=diff.m_82526_(up);
                double side=sqrt(max(0,diff.m_82556_()-along*along-high*high));
                if(along>=max(0,from)&&along<=reach+1&&abs(high)<4+e.m_20206_()*.5&&side<(heavy?1.24:.9)+e.m_20205_()*.5&&struck.add(e.m_19879_()))
                    hit(e,heavy?15:11,1);
            }
        }
        boolean barjan(int t){
            if(t==2)ShipStrikes.sphere(p,origin.m_82549_(dir.m_82490_(3.4)).m_82520_(0,1,0),3.2,(float)(9*boost)); // the sweep on a hull
            for(LivingEntity e:PikaMoves.foes(p,origin,7.5)){
                Vec3 r=e.m_20182_().m_82546_(origin);
                double ahead=r.m_82526_(dir),right=r.f_82481_*dir.f_82479_-r.f_82479_*dir.f_82481_;
                if(abs(r.f_82480_)>2||!arc(ahead,right,6.5)||atan2(ahead,right)>PI*ease((t+1)/6.)||!struck.add(e.m_19879_()))continue;
                Vec3 v=e.m_20184_();hit(e,9,3);move(e,v.m_82549_(dir.m_82490_(.06)));
            }return t<6;
        }
        /** Sand bursting at {@code at}: {@code up} from 0 (to every side) to 1 (a column straight up). */
        void burst(Vec3 at,double reach,double up,int haki){
            send(p,BURST,haki,at,new Vec3(0,up,0),reach,(int)DuneArt.burstLife(reach));
        }
        boolean orb(int t){
            Vec3 to=point.m_82549_(dir);
            BlockHitResult wall=Hulls.clip(l, point, to, p);
            boolean end=wall.m_6662_()==HitResult.Type.BLOCK;
            point=end?wall.m_82450_():to;
            if(!end&&t<31&&PikaMoves.foes(p,point,1.35).isEmpty())return true;
            // Haki hardens the sand: with Armament on the burst reaches further and throws a second column, with Ryou further still and
            // rings out a second shock (the effect's id carries which: 0 none, 1 Armament, 2 Ryou)
            int haki=ConquerorAura.ryou(p)?2:armed(p)?1:0;
            double reach=BURST_REACH[haki];
            sound(p,point,"pesado",2.5f); // heard as far as the sphere flies (16 blocks a unit of volume)
            fx(STOP,point,dir,0,0);burst(point,reach,.15,haki);
            ConquerorAura.exploded(p,l,point,reach); // the Conqueror's lightning thrown out of the burst
            ShipStrikes.sphere(p,point,reach,(float)(19*boost)); // the hulls in the burst
            for(LivingEntity e:PikaMoves.foes(p,point,reach)){
                Vec3 r=e.m_20182_().m_82546_(point);
                hit(e,19-7*sat(r.m_82553_()/reach),2);
                move(e,r.m_82541_().m_82490_(1.03).m_82520_(0,.47,0));
            }return false;
        }
        boolean storm(int t){
            point=origin.m_82549_(dir.m_82490_(t));
            if(route!=null)point=new Vec3(point.f_82479_,route.height(t*dir.m_82553_()),point.f_82481_); // the vortex rides the floor
            double r=stormRadius(t);
            if(t%12==6)ConquerorAura.mixed(p,point.m_82520_(0,r*1.2,0),r*1.1,4,-r*1.2); // the Conqueror's lightning round the vortex
            if(t%10==0)ShipStrikes.sphere(p,point.m_82520_(0,r,0),r+.6,(float)(2.4*boost)); // the vortex grinding at a hull
            for(LivingEntity e:PikaMoves.foes(p,point.m_82520_(0,r*.91,0),r*1.93+1)){
                Vec3 b=e.m_20182_();if(distance(point,b)>r+1.25||b.f_82480_<point.f_82480_-1||b.f_82480_>point.f_82480_+r*2.7)continue;
                if((t+e.m_19879_())%10==0)hit(e,2.4,1);
                if(!BossGuard.immovable(e))grabbed.putIfAbsent(e,t);
            }
            for(var it=grabbed.entrySet().iterator();it.hasNext();){
                var item=it.next();LivingEntity e=item.getKey();
                if(!e.m_6084_()||e.m_9236_()!=l||distance(point,e.m_20182_())>r+3){it.remove();continue;}
                double a=t*.27+e.m_19879_()*2.42,u=sat((t-item.getValue())/38.),d=r*(.25+.41*u);
                Vec3 aim=point.m_82520_(cos(a)*d,.48+u*r*1.46,sin(a)*d);
                Vec3 v=aim.m_82546_(e.m_20182_()).m_82490_(.53).m_82549_(dir);
                if(v.m_82553_()>1.24)v=v.m_82541_().m_82490_(1.24);
                move(e,loosed||t>=85?new Vec3(cos(a)*.56,1.06,sin(a)*.56):v);
                if(loosed)hit(e,6,1);
            }
            if(!loosed)return t<85;
            // let go: everything it holds is thrown up and out of it as it bursts
            Vec3 mid=point.m_82520_(0,r*.8,0);
            fx(STOP,point,dir,0,0);burst(mid,r+2.4,.5,0);sound(p,mid,"pesado",1.3f);
            ConquerorAura.exploded(p,l,mid,r+2.4);
            return false;
        }
        boolean pit(int t){
            double radius=12*ease((t+1)/11.);
            if(t%20==10)ConquerorAura.mixed(p,origin.m_82520_(0,.8,0),radius*.6,5,-.8); // the Conqueror's lightning over the funnel
            Set<LivingEntity> seen=new HashSet<>();
            for(LivingEntity e:PikaMoves.foes(p,origin,13)){
                Vec3 pos=e.m_20182_();double dist=distance(origin,pos),h=pos.f_82480_-origin.f_82480_;
                if(dist>radius||h>1.3||h< -2.5||BossGuard.immovable(e))continue;
                seen.add(e);int entry=grabbed.computeIfAbsent(e,x->t);
                double depth=sat((t-entry)*boost/72.),force=(.10+.23*depth)*boost*(boost>1?1.23:1);
                sinking.merge(e,depth,Math::max);
                Vec3 pull=new Vec3(origin.f_82479_-pos.f_82479_,0,origin.f_82481_-pos.f_82481_).m_82541_();
                Vec3 v=e.m_20184_();
                move(e,new Vec3(pull.f_82479_*force-pull.f_82481_*.064+v.f_82479_*.27,
                    min(0,v.f_82480_)-.036*depth,pull.f_82481_*force+pull.f_82479_*.064+v.f_82481_*.27));
                if(t%4==0){slow(e,(int)(depth*3));send(e,SINK,id,pos,ZERO,depth,8);}
                if(dist<1.6&&struck.add(e.m_19879_()))hit(e,17,2);
                else if(dist<1.6&&t%20==0)hit(e,3,1);
            }
            grabbed.keySet().retainAll(seen);
            if(!loosed)return t<PIT_LIFE-1;
            // made to erupt: a column of sand out of its throat, everyone still in it thrown up with it
            for(LivingEntity e:seen){
                Vec3 way=e.m_20182_().m_82546_(origin);
                hit(e,11,1);move(e,new Vec3(way.f_82479_,0,way.f_82481_).m_82541_().m_82490_(.3).m_82520_(0,1.25,0));
                sinking.remove(e);send(e,SINK,id,e.m_20182_(),ZERO,0,0);
            }
            fx(STOP,origin,dir,0,0);burst(origin.m_82520_(0,.4,0),9,1,0);sound(p,origin,"collapse",2.2f);
            ConquerorAura.exploded(p,l,origin.m_82520_(0,1,0),9);
            ShipStrikes.sphere(p,origin.m_82520_(0,1,0),9,(float)(11*boost)); // the hulls over it
            return false;
        }
        boolean death(int t){
            if(t==13)sound(p,origin,"secco",1.5f);
            if(t==20)sound(p,origin,"wave",1.8f);
            if(t==77)sound(p,origin,"collapse",2.3f);
            if(t==2)ConquerorAura.mixed(p,origin.m_82520_(0,.4,0),2.2,6,-.4); // the Conqueror's lightning out of the planted hand
            if(t==80)ConquerorAura.exploded(p,l,origin.m_82520_(0,.8,0),12); // and out of the collapse
            if(t==80)ShipStrikes.sphere(p,origin.m_82520_(0,1,0),35,(float)(24*boost)); // the desert closing on every hull in it
            if(t<80&&distance(p.m_20182_(),origin)>.16)move(p,origin.m_82546_(p.m_20182_()).m_82490_(.27));
            long end=start+DEATH_CAST+DESERT;
            var terrain=SunaTerrain.of(l);var disk=SunaTerrain.DISK;
            if(t>=13)while(a<disk.size()&&disk.get(a).d()<=secco(t)){
                var c=disk.get(a++);terrain.surface(l,origin,c.x(),c.z(),0,end);
            }
            if(t>=20)while(b<disk.size()&&disk.get(b).d()<=front(t)){
                var c=disk.get(b++);terrain.surface(l,origin,c.x(),c.z(),1,end);
            }
            if(t>=72)while(collapse<disk.size()&&disk.get(collapse).d()<=35*(t-71)/9.){
                var c=disk.get(collapse++);
                if(c.d()>3&&(Math.floorMod((c.x()*73856093)^(c.z()*19349663),67)<4))terrain.surface(l,origin,c.x(),c.z(),2,end);
            }
            if(t>=20&&t%2==0)for(LivingEntity e:PikaMoves.foes(p,origin,37)){
                Vec3 at=e.m_20182_();
                if(!e.m_20096_()||distance(origin,at)>front(t)||abs(at.f_82480_-origin.f_82480_)>7)continue;
                if(t==80){hit(e,24,5);e.m_7292_(new MobEffectInstance(MobEffects.f_19613_,120,2,false,false,true));}
                else if(struck.add(e.m_19879_()))hit(e,5,2);
            }
            if(t==80)fields.add(new Field(l,origin,end));return t<80;
        }
    }
    @SubscribeEvent public static void level(TickEvent.LevelTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.level instanceof ServerLevel l))return;
        long time=l.m_46467_();fields.removeIf(f->f.level==l&&time>=f.expires);
        sinking.keySet().removeIf(x->x.m_9236_()==l||x.m_213877_());
        for(var it=dry.entrySet().iterator();it.hasNext();){
            var pair=it.next();LivingEntity b=pair.getKey();
            if(b.m_213877_()){it.remove();continue;}
            if(b.m_9236_()!=l)continue;
            if(!b.m_6084_()||wet(b)||time>=pair.getValue().until){
                it.remove();send(b,DRY,0,b.m_20182_(),ZERO,0,0);
            }else if(time%4==0)slow(b,(pair.getValue().stacks-1)/2);
        }
        for(Cast c:new ArrayList<>(active))if(c.l==l&&!c.step(time))active.remove(c);
        SunaTerrain.of(l).restore(l,time);
    }
    static void end(ServerPlayer p){
        State s=states.remove(p.m_20148_());
        if(s!=null){flight(p,s,false);send(p,CANCEL,0,p.m_20182_(),ZERO,0,0);}
        for(Cast c:new ArrayList<>(active))if(c.p==p){c.fx(STOP,c.point,c.dir,0,0);active.remove(c);}
    }
    static void clear(){active.clear();states.clear();dry.clear();fields.clear();sinking.clear();}
    @SubscribeEvent public static void shutdown(ServerStoppingEvent e){clear();}
}
