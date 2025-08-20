import org.sosy_lab.sv_benchmarks.Verifier;

public class Main {
    public static void main(String[] args) {
        testIsPassable();
        testConstructor();
        testSet();
    }

    public static void testConstructor() {
//        Terrain.initFlags();
        LevelOrig o = new LevelOrig();
        Verifier.assume(cex_harness(o));
        LevelNew n = new LevelNew();
        assert(updated_check(o, n));
    }

    public static void testIsPassable() {
//        Terrain.initFlags();
        LevelOrig o = nondetLevelOrig(1);
        LevelNew n = nondetLevelNew(1);
        Verifier.assume(updated_check(o, n));
        int v0 = Verifier.nondetInt();
        boolean r1 = o.isPassable(v0);
        Verifier.assume(cex_harness(o));
        boolean r2 = n.isPassable(v0);
        assert(updated_check(o, n));
        assert(r1 == r2);
    }

    public static void testSet() {
        Terrain.initFlags();
        LevelOrig o = nondetLevelOrig(0);
        LevelNew n = nondetLevelNew(0);
        Verifier.assume(updated_check(o, n));
        int v0 = nondetChar();
        int v1 = nondetChar();
        o.set(v0, v1);
        Verifier.assume(cex_harness(o));
        n.set(v0, v1);
        assert(updated_check(o, n));
    }

    public static int nondetChar() {
        int res = Verifier.nondetInt();
        Verifier.assume(0 <= res && res < 256);
        return res;
    }

    public static boolean[] nondetBoolArray() {
        boolean[] r = new boolean[LevelNew.LENGTH];
        for (int i = 0; i < r.length; i++) {
            r[i] = Verifier.nondetBoolean();
        }
        return r;
    }

    public static int[] nondetIntArray() {
        int[] r = new int[4];
        for (int i = 0; i < r.length; i++) {
            r[i] = nondetChar();
        }
        return r;
    }

    public static LevelOrig nondetLevelOrig(int depth) {
        LevelOrig r = new LevelOrig();
        int i = 0;
        while(i < depth) {
            if (Verifier.nondetBoolean()) {
                int v0 = Verifier.nondetInt();
                int v1 = Verifier.nondetInt();
                r.set(v0, v1);
            }
            i++;
        }
        return r;
    }

    public static LevelNew nondetLevelNew(int depth) {
        int[] v0 = nondetIntArray();
        boolean[] v1 = nondetBoolArray();
        boolean[] v2 = nondetBoolArray();
        boolean[] v3 = nondetBoolArray();
        boolean[] v4 = nondetBoolArray();
        boolean[] v5 = nondetBoolArray();
        boolean[] v6 = nondetBoolArray();
        boolean[] v7 = nondetBoolArray();
        boolean[] v8 = nondetBoolArray();
        boolean[] v9 = nondetBoolArray();
        return new LevelNew(v0, v1, v2, v3, v4, v5, v6, v7, v8, v9);
    }

    public static boolean cex_harness(LevelOrig o) {
        LevelNew n = nondetLevelNew(5);
        return updated_check(o, n);
    }

    public static boolean updated_check(LevelOrig o, LevelNew n) {
        if (o.map.length != n.map.length) return false;
        for (int i = 0; i < o.map.length; i++) {
            if (o.map[i] != n.map[i]) return false;
        }
        return check(o, n);
    }

    public static boolean check(LevelOrig o, LevelNew n) {
        int len = o.map.length;
        boolean lenCheck = len == n.passable.length && len == n.flamable.length && len == n.losBlocking.length
                                   && len == n.secret.length && len == n.solid.length && len == n.avoid.length
                                    && len == n.pit.length;
        if (!lenCheck) return false;
        for (int i = 0; i < n.map.length; i++) {
            int flag = Terrain.flags[n.map[i]];
            if (n.passable[i] != ((flag & Terrain.PASSABLE) != 0)) return false;
            if (n.flamable[i] != ((flag & Terrain.FLAMABLE) != 0)) return false;
            if (n.losBlocking[i] != ((flag & Terrain.LOS_BLOCKING) != 0)) return false;
            if (n.secret[i] != ((flag & Terrain.SECRET) != 0)) return false;
            if (n.solid[i] != ((flag & Terrain.SOLID) != 0)) return false;
            if (n.avoid[i] != ((flag & Terrain.AVOID) != 0)) return false;
            if (n.pit[i] != ((flag & Terrain.PIT) != 0)) return false;
        }
        return true;
    }


//    public static void testDestroy() {
//        int tile1 = Verifier.nondetInt();
//        int tile2 = Verifier.nondetInt();
//        boolean p1 = Verifier.nondetBoolean();
//        boolean p2 = Verifier.nondetBoolean();
//        boolean f1 = Verifier.nondetBoolean();
//        boolean f2 = Verifier.nondetBoolean();
//        int r1 = Verifier.nondetInt();
//        int r2 = Verifier.nondetInt();
//        int idx = Verifier.nondetInt();
//        Verifier.assume(tile1 == 0);
//        Verifier.assume(tile2 == 0);
//        Verifier.assume(idx >= 0 && idx < 2);
//        int[] map1 = genRandMap(tile1, tile2, Verifier.nondetInt(), Verifier.nondetInt());
//        int[] map2 = genRandMap(tile1, tile2, Verifier.nondetInt(), Verifier.nondetInt());
//        boolean[] pass1 = genBooleanArray(p1, p2, Verifier.nondetInt(), Verifier.nondetInt());
//        boolean[] pass2 = genBooleanArray(p1, p2, Verifier.nondetInt(), Verifier.nondetInt());
//        boolean[] flamm1 = genBooleanArray(f1, f2, Verifier.nondetInt(), Verifier.nondetInt());
//        boolean[] flamm2 = genBooleanArray(f1, f2, Verifier.nondetInt(), Verifier.nondetInt());
//
//        Level l = new Level(map1,pass1,flamm1);
//        Level l_orig = new Level(map2,pass2,flamm2);
//        Verifier.assume(l.Eq(l_orig));
//        Verifier.assume(l.consistencyCheck());
//        l_orig.destroy_original(idx);
//        l.destroy(idx);
//        assert(l.Eq(l_orig));
//        assert(l.consistencyCheck());
//
//    }

    public static int[] nondetIntArray(int tile1, int tile2, int r1, int r2) {
        int[] map = new int[2];
        if (r1 == 0)
            map[0] = tile1;
        if (r2 == 0)
            map[1] = tile2;
        return map;
    }

    public static boolean[] genBooleanArray(boolean b1, boolean b2, int r1, int r2) {
        boolean[] bool = new boolean[2];
        if (r1 == 0)
            bool[0] = b1;
        if (r2 == 0)
            bool[1] = b2;
        return bool;
    }
}