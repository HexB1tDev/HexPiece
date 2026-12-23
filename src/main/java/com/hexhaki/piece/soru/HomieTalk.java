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
package com.hexhaki.piece.soru;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntUnaryOperator;

/**
 * 5.4.5 (the owner: "I also want the homies to make conversation sometimes to the user like SOMETIMES when you use an ability they send a
 * message to you saying 'Yes mama!' or 'Yes papa!' depending on the players gender (we got that in the game) and other conversation lots
 * of lines"): what the Soul-Soul eater's homies say to them, in their chat. Pure: the lines, who says which, when one is said
 * (server/HomieTalkServer says them).
 * <p>Prometheus is loud, proud and hot-headed, Zeus a soft, hungry, easily frightened cloud who adores his parent, Napoleon a stiff and
 * honourable bicorne, a Block Homie a tiny, eager block with legs. They call the eater "mama" (a female player, as chosen on the start
 * menu: PieceProfile's gender) or "papa" (a male one; "boss" before one is chosen): {@code {p}} in a line is the word, {@code {P}} the word
 * capitalised.
 * <p>SOMETIMES: a move's start is answered at {@link #CHANCE}, never twice within {@link #QUIET} ticks; with the homies out and nothing
 * going on, one of them speaks up (or two or three talk among themselves) every {@link #IDLE_LEAST} to {@link #IDLE_MOST} ticks, of the
 * moment (the night, the rain, the sea, the eater's wounds) when it fits.
 */
public final class HomieTalk {
    private HomieTalk() {
    }

    /** Who speaks: their name and its colour in the chat (Prometheus's gold, Zeus's light blue, Napoleon's pink, a Block Homie's green). */
    public enum Homie {
        PROMETHEUS('P', "Prometheus", "§6"),
        ZEUS('Z', "Zeus", "§b"),
        NAPOLEON('N', "Napoleon", "§d"),
        BLOCK('B', "Block Homie", "§a");

        public final char code;
        public final String name;
        public final String colour;

        Homie(char code, String name, String colour) {
            this.code = code;
            this.name = name;
            this.colour = colour;
        }

        static Homie of(char code) {
            for (Homie h : values()) {
                if (h.code == code) {
                    return h;
                }
            }
            throw new IllegalArgumentException("no homie " + code);
        }
    }

    /** When a word is said. */
    public enum Moment {
        /** Prometheus's fire (M1). */
        BEAM,
        /** Zeus's barrage (the right click). */
        BARRAGE,
        /** Soul Pocus begins (Z). */
        POCUS,
        /** A soul taken (Soul Pocus done). */
        SOUL,
        /** Heavenly Fire (V). */
        HEAVENLY,
        /** Heavenly Feuer Blitz (N). */
        BLITZ,
        /** Thundercloud Rider (B): Zeus under the feet. */
        RIDE,
        /** Zeus's storm while ridden. */
        STORM,
        /** Napoleon drawn as the blade (X). */
        NAPOLEON,
        /** A new Napoleon born on the head (X with none about). */
        BORN,
        /** Ikoku Sovereignty (C). */
        IKOKU,
        /** Maser Cannon (M). */
        MASER,
        /** A Block Homie given its soul. */
        BLOCK,
        /** Prometheus or Zeus lunging at a foe of their own accord. */
        GUARD,
        /** The eater badly hurt. */
        HURT,
        /** Nothing going on. */
        IDLE,
        /** Nothing going on, at night. */
        NIGHT,
        /** Nothing going on, in the rain. */
        RAIN,
        /** In the water (the sea weakens a fruit's eater). */
        WATER
    }

    /** One line: who says it and what ({@code {p}}/{@code {P}}: mama or papa). */
    public record Line(Homie who, String text) {
    }

    /** A move's start is answered this often... */
    public static final double CHANCE = 0.12;
    /** ...and an answer is the plain "Yes mama!" (the owner's own words) this often, else one of the move's own lines. */
    public static final double YES = 0.45;
    /** Never two words within this (ticks: 45 seconds), but for the lines of one exchange. */
    public static final int QUIET = 900;
    /** Idle chatter's gaps (ticks: ten to twenty minutes). */
    public static final int IDLE_LEAST = 12_000;
    public static final int IDLE_MOST = 24_000;
    /** An idle word is an exchange this often (when there are two to talk), else one line. */
    public static final double EXCHANGE = 0.4;
    /** The lines of one exchange, this far apart (ticks). */
    public static final int BEAT = 50;
    /** Below this share of their health the eater is "badly hurt". */
    public static final double HURT_BELOW = 0.3;

    // ------------------------------------------------------------------------------------------------------ the lines

    /** The plain answer to any move, said by whoever does it. */
    static final String[] YES_LINES = {
        "Yes {P}!", "Yes, {P}!!", "Yes {P}, right away!", "Right away, {P}!", "As you wish, {P}!", "On it, {P}!",
        "Yes {P}! Leave it to me!", "Yes {P}! Watch this!", "Whatever you say, {P}!", "Yes {P}, yes {P}!", "Coming, {P}!",
        "Of course, {P}!", "Yes {P}! Anything for you!", "Yes {P}! I won't let you down!", "Gladly, {P}!", "You got it, {P}!",
    };

    static final Map<Moment, String[]> LINES = new EnumMap<>(Moment.class);

    static {
        LINES.put(Moment.BEAM, new String[] {
            "P:Burn, burn, BURN!", "P:Feel the heat of the sun!", "P:Stand back, {p}, this one's hot!", "P:Fire breath coming right up, {P}!",
            "P:Hahaha! Look at them sizzle!", "P:I'm the sun! I don't do small flames!", "P:Warm enough for you, {p}?",
            "P:Point me at them and I'll do the rest!", "P:Toasty! Who's next?", "P:My flames are yours, {P}!",
            "P:Nobody burns brighter than me!", "P:Hold still, you!", "P:Into the fire with you!", "P:Say hello to the sun!",
            "P:Ooh, that smell! Something's cooking!", "P:More fuel, {P}! I can go all day!",
        });
        LINES.put(Moment.BARRAGE, new String[] {
            "Z:Thunder time, {P}!", "Z:Zeus is here! Zeus is ANGRY!", "Z:Bzzzt! Take that!", "Z:Five bolts for five baddies, {P}!",
            "Z:I'm a scary cloud now! Very scary!", "Z:Lightning, lightning, LIGHTNING!",
            "Z:Not so tight, {p}! ...Okay, a little tight.", "Z:They won't be standing after this!", "Z:Shocking, isn't it? Hehe!",
            "Z:Zap! Zap zap zap!", "Z:Purple thunder, just for you!", "Z:Watch me crackle, {P}!", "Z:Did you see that one, {p}? DID YOU?",
            "Z:Boom goes the thunder!",
        });
        LINES.put(Moment.POCUS, new String[] {
            "P:Ooh, a new soul for {P}!", "P:Take it, {P}! Take their soul!", "P:Their life is yours now, {P}!",
            "Z:Spooky! I love it when you do this, {p}!", "P:Don't let go, {p}! It's almost out!", "Z:Come on out, little soul!",
            "P:One more for the collection!", "Z:Their soul looks tasty, {P}... can I have a bite?", "P:Pull, {P}! Pull harder!",
            "Z:Eek, their face! Don't look, {p}!", "N:A firm grip, {P}. Do not waver.",
        });
        LINES.put(Moment.SOUL, new String[] {
            "P:Another soul! You're unstoppable, {P}!", "Z:Welcome to the family, little soul!", "N:A soul well earned, {P}.",
            "Z:Will it become a homie like us, {p}?", "P:Ha! They never stood a chance.", "Z:The soul bar's getting full, {p}!",
            "N:Another for the ledger, {P}.", "P:That's what happens when you mess with {P}!", "Z:Bye bye! Hehe!",
            "P:Feel that? You're getting stronger, {p}!",
        });
        LINES.put(Moment.HEAVENLY, new String[] {
            "P:Watch me grow, {P}! BIGGER! BIGGER!", "P:I'm the biggest sun you've ever seen!", "P:Throw me, {P}! Throw me hard!",
            "P:Here comes the sun! Hahaha!", "P:Wheeeee! ...BOOM!", "P:Aim true, {p}, I'll do the burning!",
            "P:Everybody down! The sun is falling!", "P:I've been waiting all day for this!", "P:Light them up, {P}!",
            "P:Heavenly fire coming through!", "P:Make way! Make WAY!", "P:They'll see this one from the next island!",
        });
        LINES.put(Moment.BLITZ, new String[] {
            "P:Zeus! Together now!", "Z:Prometheus! Don't burn my fluff!", "P:Fire and thunder, {P}! Our best trick!",
            "Z:Spin! Spin! Spin! Ugh, I'm getting dizzy...", "P:Nothing survives the storm, {P}!",
            "Z:Storm's here, {P}! Everybody hold on to something!", "P:Feel the heavens burn!",
            "Z:Thunder in the fire! Fire in the thunder!", "P:Keep them in, Zeus! Don't let anyone out!",
            "Z:I'm doing my best, you hothead!", "P:Round and round they go!", "Z:Two souls well spent, {P}!",
        });
        LINES.put(Moment.RIDE, new String[] {
            "Z:Hop on, {P}! Zeus Airlines is open!", "Z:Where to, {p}?", "Z:Hold on tight, {P}!", "Z:Wheee! Flying is the best!",
            "Z:You're not heavy at all, {p}! ...Okay, a little.", "Z:Up, up and away!", "Z:Comfy? I'm the comfiest cloud there is!",
            "Z:Don't look down, {p}! Actually, do. It's pretty!", "Z:Fluffy express, coming through!", "Z:Lean and I'll turn, {P}!",
            "Z:I'll never let you fall, {P}!", "P:Hey! Don't fly off without me!",
        });
        LINES.put(Moment.STORM, new String[] {
            "Z:Storm from below! They'll never see it coming!", "Z:Raining bolts on them, {P}!",
            "Z:I can fly AND zap at the same time! I'm amazing!", "Z:Thunder from the sky, {P}!", "Z:Look at them run! Hehe!",
            "Z:Black cloud mode! Scary mode!", "Z:Hold still down there!",
        });
        LINES.put(Moment.NAPOLEON, new String[] {
            "N:My blade is yours, {P}!", "N:En garde!", "N:At last, a worthy fight!", "N:Shall we dance, {P}?",
            "N:Point me and I shall cut.", "N:Steel and soul, {P}!", "N:Try not to drop me this time, {p}.",
            "N:A knight never refuses a duel!", "N:Let them see the edge of a sovereign!", "N:At your command, {P}!",
            "N:Mind the hat, {p}. I am the hat.", "N:Hmph. Finally some action.",
        });
        LINES.put(Moment.BORN, new String[] {
            "N:Napoleon, at your service, {P}!", "N:A fine head. I shall sit here.", "N:Born to serve you, {P}!",
            "N:Where is my sword? Ah. Inside me. Splendid.", "N:Present, {P}! Ready for anything!",
        });
        LINES.put(Moment.IKOKU, new String[] {
            "N:Ikoku Sovereignty! Bow before it!", "N:One cut, {P}! That's all it takes!", "N:Clear the road ahead!",
            "N:Kneel before the crescent!", "N:Swing with your whole soul, {P}!", "N:Nothing stands before a sovereign's blade!",
            "N:Feel the weight of a crown!", "N:For {P}!", "N:Make way for the sovereign!",
        });
        LINES.put(Moment.MASER, new String[] {
            "P:All three of us, {P}? Now we're talking!", "Z:Charging, charging, CHARGING!", "N:Hold me steady, {P}. This one is heavy.",
            "P:Fire on the blade! Hotter! HOTTER!", "Z:Thunder on the blade! Bzzzzt!", "N:Together! For {P}!",
            "P:They'll see this from the other side of the sea!", "Z:Ooh, my fluff is standing up!", "N:Fire... thunder... steel. Now!",
            "P:This is our best one, {P}!",
        });
        LINES.put(Moment.BLOCK, new String[] {
            "B:Hello {P}! I have legs now!", "B:I'm alive! I'm alive!", "B:Who do I punch, {P}?", "B:Yes {P}! Block Homie reporting!",
            "B:I used to be a block! Now I'm a homie!", "B:Look at my little legs, {p}!", "B:I'll guard you, {P}! Promise!",
            "B:Punch punch punch!", "B:Thank you for the soul, {P}!", "B:Hi hi hi!", "B:Ready to roll, {P}! Well, walk.",
            "B:Square up! Get it? Square!", "B:I'm small but I'm brave!", "B:Point me at a baddie, {p}!",
        });
        LINES.put(Moment.GUARD, new String[] {
            "P:Stay away from {P}!", "Z:Hands off my {p}!", "P:Nobody touches {P}!", "Z:Bad monster! Bad!", "P:I've got this one!",
            "Z:Zap! Go away!", "P:Burn, creep!", "Z:I saw it first, {p}!", "P:You picked the wrong one to bother!", "Z:Shoo! Shoo!",
            "P:Hot delivery!", "Z:Leave this one to me, {P}!", "P:Not on my watch!", "Z:Don't you dare come near {P}!",
        });
        LINES.put(Moment.HURT, new String[] {
            "P:{P}! You're hurt!", "Z:{P}!! Are you okay?!", "N:{P}! Fall back, we will cover you!",
            "P:Who did that to {P}?! I'll burn them to ash!", "Z:Don't die, {p}! Who would feed me?!", "N:Steady, {P}. Breathe.",
            "P:Hang in there, {p}!", "Z:Eat something, {P}! Please!", "P:Get behind me, {p}!", "Z:I'm scared, {p}... please be okay...",
        });
        LINES.put(Moment.IDLE, new String[] {
            "P:Nice day, {p}. Not as nice as me, but nice.", "P:I could really use something to burn, {P}.",
            "P:Am I glowing? I feel extra glowy today.", "P:Zeus keeps staring at me. Tell him to stop, {p}.",
            "P:I'm the sun, you know. THE sun.", "P:You're the best, {P}! Just saying!", "P:When do we fight something, {p}?",
            "P:I'd do anything for you, {P}. Anything!", "P:My flames look great today, if I say so myself.",
            "P:Let's go burn some bad guys, {P}!", "P:I'm not bored. Suns don't get bored. ...I'm bored.",
            "P:Want me to light the way, {p}?", "P:Hey {p}, what's for dinner? Something grilled? I can grill.",
            "P:You walk, I float. Teamwork!",
            "Z:{P}... I'm hungry.", "Z:Can clouds eat? I think clouds can eat.", "Z:Prometheus is being mean to me again, {p}!",
            "Z:I'm the strongest cloud in the world, right {p}? Right?", "Z:Ooh, a bird! Can I zap it? No? Okay.",
            "Z:I love you, {P}! Is that weird? I don't care!", "Z:Do you think I'm fluffy, {p}? Be honest.",
            "Z:I'm not scared of anything! ...Except the dark. And bugs.", "Z:Can we fly somewhere, {p}? Please please please?",
            "Z:I had a dream I was a rainbow. It was nice.", "Z:Hmm hmm hmm, thunder thunder...", "Z:Is it lunch yet, {p}?",
            "Z:You smell nice today, {P}. Like adventure!", "Z:I counted all the clouds in the sky. I'm the best one.",
            "N:A sovereign must always look sharp, {P}.", "N:My feather is crooked. Fix it, would you, {p}?",
            "N:I have been polishing my blade in my thoughts.", "N:Hmph. Those two never stop chattering.",
            "N:I am a hat. A hat with honour.", "N:Should you need a sword, {P}, you know where I sit.",
            "N:A fine head you have, {P}. Very comfortable.", "N:Hold your chin high, {P}. Sovereigns do.",
            "N:The wind is in my brim. Glorious.",
        });
        LINES.put(Moment.NIGHT, new String[] {
            "P:It's dark, {p}! Good thing you've got your own sun!", "Z:It's so dark... stay close, {p}...",
            "P:Night time? I'll keep you warm, {P}.", "N:The night is when sovereigns stand guard.",
            "Z:Are there monsters out? I'm not scared. You're scared.", "P:Monsters at night? Let them come. I'm the best night light there is!",
            "Z:Can we sleep soon, {p}? Clouds need sleep too.", "N:Rest if you must, {P}. I shall keep watch.",
        });
        LINES.put(Moment.RAIN, new String[] {
            "P:Rain! Ugh! I HATE rain! Keep me dry, {p}!", "Z:That's not my rain, I swear!", "Z:Rain clouds! Are they my cousins?",
            "P:Hiss... hiss... the rain stings!", "N:Rain on my brim. How undignified.",
            "Z:I could make a way better storm than this one, {p}.", "P:Find a roof, {P}! Quick! Before I fizzle!",
        });
        LINES.put(Moment.WATER, new String[] {
            "P:{P}! Not the water! You'll sink!", "Z:Careful, {p}! The sea hates us fruit people!",
            "P:Get out of the water, {P}! I can't go in there!", "N:The sea is no place for a sovereign, {P}.",
            "Z:I can't swim, {p}! Can you swim? You CAN'T swim!",
        });
    }

    /** Idle exchanges among the homies, one line a beat. */
    static final String[][] EXCHANGES = {
        {"P:Hey Zeus, I'm brighter than you.", "Z:Yeah? Well, I'm fluffier than you!", "P:That's not a thing!", "Z:{P}, tell him it's a thing!"},
        {"Z:{P}, Prometheus took my spot on your shoulder!", "P:I did not! This is MY shoulder!", "N:Gentlemen. Please."},
        {"P:Zeus, what are you doing?", "Z:Nothing! Definitely not eating a cloud.", "P:You ARE a cloud!"},
        {"Z:Prometheus, do you ever get tired of being hot?", "P:Never. Being hot is my whole thing."},
        {"N:When I am drawn, the world trembles.", "P:When I'm thrown, the world BURNS.", "Z:When I... uh... when I zap, people go 'ow'!"},
        {"P:Who's {P}'s favourite? Me, right?", "Z:No, me!", "N:Obviously it is the hat."},
        {"Z:I'm hungry.", "P:You're always hungry.", "Z:Because I'm a growing cloud!"},
        {"P:Did you see how big I got last time, {p}?", "Z:I saw. You almost burned my fluff.", "P:Almost!"},
        {"Z:{P}, can I have a nickname?", "P:Your nickname is 'the wet one'.", "Z:{P}!! He's being mean!"},
        {"N:A toast, to {P}!", "P:To {P}!", "Z:To {P}! ...What's a toast? Can I eat it?"},
        {"P:If anyone hurts {P}...", "Z:...we zap them!", "P:...and burn them!", "N:...and cut them in two."},
        {"Z:Prometheus, why are you looking at me like that?", "P:Just thinking how good you'd look as steam.", "Z:{P}!!!"},
        {"N:Prometheus. Your flames are singeing my feather.", "P:It's called style, hat.", "N:It is called arson."},
        {"Z:I think I'm getting bigger, {p}.", "P:That's just your ego.", "Z:My ego is fluffy too!"},
        {"P:Hey {p}, let's go find a fight!", "Z:Or a snack!", "N:Or a duel of honour.", "P:...Or all three!"},
        {"Z:Prometheus, are we friends?", "P:...", "P:Fine. Yes. Don't tell anyone.", "Z:YAY!"},
        {"P:I'm the strongest homie.", "Z:No, I am!", "N:The strongest homie is the one {P} wears."},
        {"Z:{P}, what's your favourite colour?", "P:It's orange. Obviously. Like me.", "Z:I asked {P}!"},
        {"N:A sovereign needs a kingdom, {P}.", "P:We'll burn one down and build you a new one!", "N:...That is not how kingdoms work."},
        {"Z:Do you think {P} loves us?", "P:Of course! Look who we are!", "Z:Hehe. Yeah."},
        {"P:Zeus, you're dripping on me.", "Z:I'm not dripping, I'm sweating! You're so HOT!", "P:Thank you."},
        {"Z:I'm sleepy...", "P:Clouds don't sleep.", "Z:Then why am I so tired?!", "N:Silence, both of you. {P} is thinking."},
        // 5.4.8 (the owner: "add more interactions with the Prometheus, Napoleon, and Zeus ... them talking back and forth with each other
        // ... about ... the dad's or mom's strength, how strong they are, like the progress they make along the way as they have the
        // fruit. Like whenever they combine into different moves"): their parent's strength, the way they have come, the moves they share
        {"P:Have you noticed how strong {p} is getting?", "Z:Duh! {P} is the strongest in the whole sea!", "N:Not yet. But soon.", "P:See? Even the hat agrees!"},
        {"Z:Prometheus, who's stronger, {p} or a Yonko?", "P:{P}, obviously.", "N:Careful. Pride sinks more ships than cannons.", "Z:...So {p}, right?", "N:...So {p}."},
        {"P:Remember when {p} could barely hold me?", "Z:And now look! Souls everywhere!", "N:Every soul a step, {P}. You climb well."},
        {"Z:I'm getting bigger, Prometheus! Look!", "P:That's because {p} is getting stronger, fluffball.", "Z:So {P} makes me grow? I love {p}!"},
        {"N:{P}, your stance has improved.", "P:Hey, I've been telling {p} that for weeks!", "N:You have been telling {p} to burn things for weeks.", "P:Same thing!"},
        {"P:Zeus, our Maser Cannon last time... did you see it?", "Z:I was IN it! It was the best!", "N:You were both in it. I was the barrel.", "P:Best barrel ever, hat."},
        {"Z:Let's do Heavenly Fire again, {p}! Please?", "P:Yeah, {P}! Throw me! I've been practising my landing!", "N:Your landing is an explosion.", "P:Exactly!"},
        {"P:Blitz is my favourite. All that fire falling down...", "Z:It's MY favourite because I make the clouds!", "N:It is everyone's favourite but the enemy's."},
        {"N:I have counted, {P}. You have taken a great many souls.", "Z:Did you count mine too?", "N:You are not a soul, Zeus. You are a cloud with opinions."},
        {"Z:Napoleon, are you scared of anything?", "N:A sovereign fears nothing.", "P:He's scared of rain on his feather.", "N:...That is a reasonable fear."},
        {"P:{P}, if you ever lose a fight, it's because I wasn't hot enough.", "Z:And because I wasn't loud enough!", "N:And because I was not drawn. Draw me sooner."},
        {"Z:{P} is so cool when the lightning comes out.", "P:That's MY fire making it look cool.", "Z:It's MY lightning!", "N:It is {p}'s soul. Both of you hush."},
        {"P:One day {p} will rule the sea, and I'll be the sun over it.", "Z:And I'll be the clouds over the sun!", "P:You will NOT cover me!", "N:And I shall be the crown."},
        {"N:{P}. When you first made me, I was a plain hat.", "N:Now I am a sovereign. That is your doing.", "P:Aww, the hat has feelings!", "N:Silence, candle."},
        {"Z:Prometheus, do you think {p} likes me more than you?", "P:No.", "Z:...", "P:...Maybe the same. Don't tell anyone."},
        {"P:How many souls do you think we have now, Zeus?", "Z:A billion!", "N:Fewer.", "Z:A million?", "N:Fewer.", "Z:...Lots?", "N:Lots."},
        {"Z:When {p} fights, I feel all tingly.", "P:That's called being a thundercloud.", "Z:No, it's called being proud!"},
        {"N:{P}, a word of counsel: strike first, apologise never.", "P:Finally, the hat says something smart!", "N:I always say something smart. You burn through it."},
        {"P:Ikoku Sovereignty is all hat and no fire.", "N:It is ALL blade.", "Z:It's very shiny though!", "N:...Thank you, Zeus."},
        {"Z:{P}, when you're the strongest, can I be the Admiral of clouds?", "P:There's no such thing!", "N:{P} decides what there is."},
    };

    /**
     * 5.4.8 (the owner: "I would love if they commented about [Haki], the like dad's or mom's strength"): said in the idle talk only once the
     * eater's Conqueror's Haki has awakened (server/HomieTalkServer: ConquerorAura.conqueror).
     */
    static final String[][] HAKI = {
        {"Z:{P}... when your Haki came out just now, my fluff stood straight up!", "P:That's the Conqueror's Haki, Zeus. Kings have it.", "Z:{P} is a KING?!", "N:{P} is more than that."},
        {"P:Did you feel {p}'s Haki? Even my flames bent!", "N:A sovereign's will. The weak fall where they stand.", "Z:I didn't fall! ...I wobbled."},
        {"N:Your will has a colour now, {P}. I can feel it.", "P:It's the best colour. Obviously.", "Z:Is it my colour? Please say it's my colour!"},
        {"Z:When {p}'s Haki and my lightning go together... BZZZT!", "P:With my fire on top! Nothing is hotter!", "N:And my edge beneath. The perfect cut."},
        {"P:Everyone fainted when {p} glared at them!", "Z:I almost fainted too and I'm on {p}'s side!", "N:That is the weight of a Conqueror. Bear it with pride, {P}."},
        {"N:{P}. Coat my blade with your Haki next time.", "P:Coat ME! I'll be black fire!", "Z:Black clouds already exist, so coat me and I'll be... blacker?"},
        {"Z:{P}, your Haki is so scary. I love it.", "P:The scarier the better. Let them shake.", "N:Kings need not shout. {P} simply is."},
        {"P:{P}, the sea kings will run from you now.", "Z:Run? They'll swim backwards!", "N:Even the beasts know a Conqueror when they meet one."},
        {"Z:Prometheus, why does the air go all heavy when {p} gets mad?", "P:That's Haki, Zeus. {P}'s will, pressing on everyone.", "Z:Can I have Haki?", "P:You have fluff. Be grateful."},
        {"P:Zeus! Did you see them drop when {p} let the Haki out?", "Z:Like flies! Bzzt, bzzt, down!", "P:That's our {p}. A real Conqueror!"},
    };

    /**
     * 5.4.8: now and then, after a move the homies make together (or a soul taken), they talk it over instead of one line: the move's
     * own exchanges (server/HomieTalkServer.moment, at {@link #AFTER_CHANCE}).
     */
    static final Map<Moment, String[][]> AFTER = new EnumMap<>(Moment.class);
    public static final double AFTER_CHANCE = 0.4;

    static {
        AFTER.put(Moment.MASER, new String[][] {
            {"P:MASER CANNON! Did you see that, Zeus?!", "Z:I WAS that! I was the zappy part!", "N:And I was the cannon. Let us not forget the cannon."},
            {"Z:My fluff is all frizzy from the Maser Cannon...", "P:Worth it! Did you see the hole it left?", "N:A fine shot, {P}. You held us steady."},
            {"N:Fire, thunder and steel in one blow.", "P:With {p}'s soul behind it!", "Z:Can we do it again? Can we can we can we?"},
            {"P:{P}, we're getting stronger every time we do that one!", "Z:It was way bigger than last time!", "N:Because {p} is. We only follow."},
        });
        AFTER.put(Moment.HEAVENLY, new String[][] {
            {"P:Did you see me fly, {p}?! I was a falling sun!", "Z:You were a falling meatball.", "P:A FLAMING meatball!"},
            {"Z:Prometheus went BOOM! Big boom!", "P:Heavenly Fire, Zeus. Say it right.", "Z:Heavenly... boom."},
            {"N:A fine throw, {P}. Your arm grows stronger.", "P:It's my aerodynamics.", "Z:What's aero-dina-mix?", "P:Being round and on fire."},
            {"P:{P} threw me so far that time!", "N:{P} has grown. Once you landed at {p}'s feet.", "P:We don't talk about that."},
        });
        AFTER.put(Moment.BLITZ, new String[][] {
            {"Z:I made the clouds and Prometheus made them burn!", "P:Heavenly Feuer Blitz! Fire raining from the sky!", "N:And {p} called it down. Remember whose storm it is."},
            {"P:Look at it all burning, Zeus!", "Z:I'm a little bit scared of us right now.", "N:Good. So are they."},
            {"Z:That Blitz was so big, {p}!", "P:Because {p} is so strong now!", "N:Each storm bigger than the last. {P} climbs."},
            {"P:Fire from the heavens! Hahaha!", "Z:My clouds are crispy now...", "P:Crispy clouds are the best clouds."},
        });
        AFTER.put(Moment.IKOKU, new String[][] {
            {"N:Ikoku Sovereignty. Did you see the crescent, gentlemen?", "Z:It was so shiny!", "P:It was alright. Needs more fire."},
            {"P:Hey hat, that was actually pretty good.", "N:Pretty good? It split the horizon.", "Z:It split my cloud too! Ow!"},
            {"N:{P}, your swing was true.", "P:And next time put me on the blade!", "N:Next time, perhaps. If you are polite."},
        });
        AFTER.put(Moment.SOUL, new String[][] {
            {"Z:{P} took another soul!", "P:That's how {p} gets stronger, fluffball.", "N:Every soul a step, {P}. Climb."},
            {"P:Feel it, {p}? Their strength is yours now!", "Z:Ooh, can I have some of it?", "N:You are made of some of it, Zeus."},
            {"N:Another for the ledger, {P}.", "Z:Napoleon keeps a LEDGER?", "N:A sovereign keeps count. {P} is counting toward greatness."},
        });
        AFTER.put(Moment.STORM, new String[][] {
            {"Z:Did you see my storm from up here, {p}?!", "P:I saw it. It was okay.", "Z:OKAY?!", "N:It was magnificent, Zeus. Ignore the candle."},
            {"P:Zeus, you're showing off.", "Z:{P} is riding me! I HAVE to show off!"},
        });
    }

    // ------------------------------------------------------------------------------------------------------ the rules

    /** The word for the eater: "mama", "papa", or "boss" before a gender is chosen. */
    public static String parent(boolean chosen, boolean female) {
        return !chosen ? "boss" : female ? "mama" : "papa";
    }

    /** A line's text with its {p}/{P} said. */
    public static String say(String text, String parent) {
        String upper = parent.isEmpty() ? parent : Character.toUpperCase(parent.charAt(0)) + parent.substring(1);
        return text.replace("{p}", parent).replace("{P}", upper);
    }

    /** The chat line: the speaker's name in their colour, then what they say. */
    public static String chat(Line line, String parent) {
        return line.who().colour + line.who().name + "§7: §f" + say(line.text(), parent);
    }

    static Line line(String coded) {
        return new Line(Homie.of(coded.charAt(0)), coded.substring(2));
    }

    /** A moment's lines (empty for none). */
    public static List<Line> lines(Moment moment) {
        List<Line> out = new ArrayList<>();
        String[] coded = LINES.get(moment);
        if (coded != null) {
            for (String c : coded) {
                out.add(line(c));
            }
        }
        return out;
    }

    /** An exchange's lines. */
    public static List<Line> exchange(int k) {
        List<Line> out = new ArrayList<>();
        for (String c : EXCHANGES[k]) {
            out.add(line(c));
        }
        return out;
    }

    public static int exchanges() {
        return EXCHANGES.length;
    }

    /** Whether {@code who} can speak now: Napoleon only while the eater has him, a Block Homie only while one stands. */
    static boolean present(Homie who, boolean napoleon, boolean block) {
        return switch (who) {
            case NAPOLEON -> napoleon;
            case BLOCK -> block;
            default -> true;
        };
    }

    /** Whether a word may be said now ({@code last}: the tick of the last; Long.MIN_VALUE: none yet). */
    public static boolean quiet(long now, long last) {
        return last == Long.MIN_VALUE || now - last >= QUIET;
    }

    /** The moments a "Yes mama!" answers: the eater's own moves (never a homie's own lunge, a soul taken or the eater's wounds). */
    static final Set<Moment> ASKED = EnumSet.of(Moment.BEAM, Moment.BARRAGE, Moment.POCUS, Moment.HEAVENLY, Moment.BLITZ, Moment.RIDE,
        Moment.STORM, Moment.NAPOLEON, Moment.IKOKU, Moment.MASER, Moment.BLOCK);

    /** How often a moment is answered at all: a move's start at {@link #CHANCE}, a soul taken and a new Napoleon more often. */
    public static double chance(Moment moment) {
        return switch (moment) {
            case SOUL, HURT -> 0.6;
            case BORN -> 0.8;
            default -> CHANCE;
        };
    }

    /**
     * A moment's word, or null for none that can be said: the yes (a move asked for, at {@link #YES}) in the mouth of whoever does it, or
     * one of the moment's own lines, of a homie who is there ({@code napoleon}, {@code block}), never the line just said ({@code last}).
     * {@code pick} is a die over n.
     */
    public static Line word(Moment moment, double yesRoll, IntUnaryOperator pick, boolean napoleon, boolean block, String last) {
        return word(moment, yesRoll, pick, napoleon, block, last, null);
    }

    /** {@link #word}, said by {@code only} (null: whoever): the homie who lunged speaks for his own lunge. */
    public static Line word(Moment moment, double yesRoll, IntUnaryOperator pick, boolean napoleon, boolean block, String last,
        Homie only) {
        List<Line> own = new ArrayList<>();
        for (Line l : lines(moment)) {
            if (present(l.who(), napoleon, block) && !l.text().equals(last) && (only == null || l.who() == only)) {
                own.add(l);
            }
        }
        if (own.isEmpty()) {
            return null;
        }
        if (yesRoll < YES && ASKED.contains(moment)) {
            Homie who = own.get(pick.applyAsInt(own.size())).who();
            String yes = YES_LINES[pick.applyAsInt(YES_LINES.length)];
            if (!yes.equals(last)) {
                return new Line(who, yes);
            }
        }
        return own.get(pick.applyAsInt(own.size()));
    }

    /** The idle moment that fits: the sea, the eater's wounds, the rain, the night (each when its die says so), else plain. */
    public static Moment idle(boolean water, boolean hurt, boolean raining, boolean night, double roll) {
        if (water) {
            return Moment.WATER;
        }
        if (hurt) {
            return Moment.HURT;
        }
        if (raining && roll < 0.6) {
            return Moment.RAIN;
        }
        if (night && roll < 0.45) {
            return Moment.NIGHT;
        }
        return Moment.IDLE;
    }

    /** An idle exchange the homies about can hold ({@code start} a die over the exchanges), or null. */
    public static List<Line> talk(int start, boolean napoleon) {
        for (int i = 0; i < EXCHANGES.length; i++) {
            List<Line> ex = exchange((start + i) % EXCHANGES.length);
            boolean ok = true;
            for (Line l : ex) {
                ok &= present(l.who(), napoleon, false);
            }
            if (ok) {
                return ex;
            }
        }
        return null;
    }

    /** 5.4.8: a Conqueror's exchange (see {@link #HAKI}), the first from {@code start} whose speakers are all there; null for none. */
    public static List<Line> haki(int start, boolean napoleon) {
        return first(HAKI, start, napoleon);
    }

    /** 5.4.8: one of a move's after-exchanges (see {@link #AFTER}), the first from {@code start} whose speakers are there; null for none. */
    public static List<Line> after(Moment moment, int start, boolean napoleon) {
        String[][] set = AFTER.get(moment);
        return set == null ? null : first(set, start, napoleon);
    }

    /** How many after-exchanges {@code moment} has (0: none). */
    public static int afters(Moment moment) {
        String[][] set = AFTER.get(moment);
        return set == null ? 0 : set.length;
    }

    public static int hakis() {
        return HAKI.length;
    }

    static List<Line> first(String[][] set, int start, boolean napoleon) {
        for (int i = 0; i < set.length; i++) {
            List<Line> ex = new ArrayList<>();
            boolean ok = true;
            for (String c : set[Math.floorMod(start + i, set.length)]) {
                Line l = line(c);
                ok &= present(l.who(), napoleon, false);
                ex.add(l);
            }
            if (ok) {
                return ex;
            }
        }
        return null;
    }

    /** The next idle word's gap (ticks), from a die in [0, 1). */
    public static int gap(double roll) {
        return IDLE_LEAST + (int) (roll * (IDLE_MOST - IDLE_LEAST));
    }

    /** Every line there is, for the tests and the count. */
    public static int count() {
        int n = YES_LINES.length;
        for (String[] l : LINES.values()) {
            n += l.length;
        }
        for (String[] e : HAKI) {
            n += e.length;
        }
        for (String[][] set : AFTER.values()) {
            for (String[] e : set) {
                n += e.length;
            }
        }
        for (String[] e : EXCHANGES) {
            n += e.length;
        }
        return n;
    }
}
