# PARKED by the 5.6.9 session (not applied): run with python3 from anywhere; then build, judge, push as the next version.
# The full review, step 1 (applied after 5.6.7's build): per-player tables let go at logout; old-world migrations removed.
import re, sys
B = '/home/user/HexPiece/src/main/java/com/hexhaki/piece/'
T = '/home/user/HexPiece/src/test/java/com/hexhaki/piece/'

def edit(path, old, new, count=1):
    t = open(path).read()
    assert old in t, (path, old[:80])
    t = t.replace(old, new, count)
    open(path, 'w').write(t)

# 1. ProfileServer: the 4.5.1 merit migration and the 3.5.7 Fishman Karate reset (NO OLD WORLDS)
p = B + 'server/ProfileServer.java'
t = open(p).read()
s = t.index('    /**\n     * 4.5.1: the profile from before the new ranks brought over once')
e = t.index('    @SubscribeEvent\n    public static void loggedIn(')
t = t[:s] + t[e:]
t = t.replace('''            migrate(player); // 4.5.1: merit to honor, once
            CompoundTag root = root(player);
            if (root.m_128471_("Chosen") && !FightingStyle.byCode(root.m_128451_("Style")).choice()) {
                // 3.5.7: their style is gone (Fishman Karate, the owner: "Remove FIshman karate from the game entirely"): they set
                // sail again and pick another
                root.m_128379_("Chosen", false);
                player.m_5661_(Component.m_237113_("Fishman Karate is no more: choose a new fighting style."), false);
            }
            sync(player);''', '''            sync(player);''')
open(p, 'w').write(t)

# PieceRules.honorFromMerit and its test
p = B + 'PieceRules.java'
t = open(p).read()
s = t.index('    /**\n     * 4.5.1: a marine\'s old merit')
e = t.index('\n    }\n', t.index('public static long honorFromMerit')) + len('\n    }\n')
t = t[:s] + t[e:].lstrip('\n')
open(p, 'w').write(t)
edit(T + 'StyleTests.java', '''        // the old merit, rank for rank
        long[][] merit = {{0, 0}, {10, 1}, {40, 2}, {220, 3}, {700, 4}, {2500, 5}, {4000, 6}, {7000, 7}, {100, 2}, {400, 3}, {1100, 4}, {1700, 4}};
        for (long[] m : merit) {
            Check.that(PieceRules.rank(Faction.MARINE, PieceRules.honorFromMerit(m[0])) == m[1], "merit " + m[0] + " keeps its rank as honor");
        }
''', '')

# 2. per-player tables let go at logout
edit(B + 'server/BossServer.java', '''    /** One gone with no one near: its kind rests a little (a third of the while). */''', '''    /** The full review (5.6.8): a player's look-out clock let go when they leave. */
    @SubscribeEvent
    public static void loggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        LOOKED.remove(event.getEntity().m_20148_());
    }

    /** One gone with no one near: its kind rests a little (a third of the while). */''')
print('ok')

edit(B + 'server/HakiGates.java', '''    private HakiGates() {
    }
''', '''    private HakiGates() {
    }

    /** The full review (5.6.8): a player's last refusal forgotten when they leave (server/StyleServer.loggedOut). */
    static void forget(UUID player) {
        TOLD.remove(player);
    }
''')
edit(B + 'server/StyleServer.java', '''        State gone = STATES.remove(event.getEntity().m_20148_());''', '''        State gone = STATES.remove(event.getEntity().m_20148_());
        HELPED.remove(event.getEntity().m_20148_()); // the full review (5.6.8): per-player tables let go at logout
        HakiGates.forget(event.getEntity().m_20148_());''')
edit(B + 'server/IslandEventServer.java', '''    private IslandEventServer() {
    }
''', '''    private IslandEventServer() {
    }

    /** The full review (5.6.8): a player's last island event let go when they leave. */
    @SubscribeEvent
    public static void loggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        LAST.remove(event.getEntity().m_20148_());
    }
''')
print('ok2')
