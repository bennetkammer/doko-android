package de.doko.score;

import java.util.Arrays;

public final class GameTest {
    private static int checks;
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Failed check " + (checks+1));
        checks++;
    }

    private static void invalid(Runnable r) {
        try {
            r.run();
            throw new AssertionError("Invalid input accepted");
        } catch (IllegalArgumentException expected) { checks++; }
    }

    private static Game table(int count, int dealer, int offset) {
        String[] people = {"A","B","C","D","E","F"};
        return new Game("Test",0,Arrays.copyOf(people,count),dealer,offset);
    }

    private static void rotations() {
        for (int n=4; n<=6; n++) for (int dealer=0; dealer<n; dealer++) {
            for (int offset=1; offset<6; offset++) {
                Game g = table(n,dealer,offset);
                int[] turns = new int[n];
                for (int i=0; i<n; i++) {
                    int d = (dealer+i)%n;
                    check(g.dealer(i)==d);
                    check(Integer.bitCount(g.active(i))==4);
                    check(g.playing(i,d)==(n==4));
                    if (n==6) check(!g.playing(i,(d+offset)%6));
                    for (int p=0; p<n; p++) if (g.playing(i,p)) turns[p]++;
                    int mask = g.active(i);
                    int first = Integer.lowestOneBit(mask);
                    int pair = first | Integer.lowestOneBit(mask ^ first);
                    for (Game.Type type : Game.Type.values()) {
                        for (boolean bock : new boolean[]{true,false}) {
                            int winners = type.solo() ? first : pair;
                            boolean zero = type==Game.Type.ZERO;
                            if (zero) winners=0;
                            g.record(i,new Game.Round(type,winners,zero ? 0 : 7,!zero && bock));
                            int sum = 0;
                            for (int p=0; p<n; p++) {
                                int delta = g.delta(i,p);
                                sum+=delta;
                                if (!g.playing(i,p) || zero) check(delta==0);
                                else {
                                    int expected = (bock ? 14 : 7) * (type.solo() && (1<<p)==first ? 3 : 1);
                                    check(delta==((winners & (1<<p))!=0 ? expected : -expected));
                                }
                            }
                            check(sum==0);
                        }
                    }
                }
                check(g.dealer(n)==dealer);
                for (int k : turns) check(k==4);
            }
        }
    }

    public static void main(String[] args) {
        rotations();
        Game g = table(6,0,3);
        check(g.active(0)==0b110110);
        check(g.active(1)==0b101101);
        g.record(0,new Game.Round(Game.Type.NORMAL,6,3,false));
        check(Arrays.equals(g.scores(),new int[]{0,3,3,0,-3,-3}));
        g.record(1,new Game.Round(Game.Type.SOLO,0b101001,5,true));
        check(Arrays.equals(g.scores(),new int[]{10,3,-27,10,-3,7}));
        check(g.sum()==13);
        g.record(0,new Game.Round(Game.Type.WEDDING,0b100010,4,true));
        check(Arrays.equals(g.scores(),new int[]{10,8,-38,10,-8,18}));
        check(g.sum()==18 && g.count()==2 && g.dealer(2)==2);
        g.undoLast();
        check(Arrays.equals(g.scores(),new int[]{0,8,-8,0,-8,8}));
        check(g.dealer(g.count())==1);
        invalid(()->g.record(1,new Game.Round(Game.Type.NORMAL,3,3,false)));
        invalid(()->g.record(3,new Game.Round(Game.Type.ZERO,0,0,false)));
        invalid(()->new Game.Round(Game.Type.SOLO,3,1,false));
        invalid(()->new Game.Round(Game.Type.NORMAL,1,1,false));
        invalid(()->new Game.Round(Game.Type.NORMAL,3,0,false));
        invalid(()->new Game.Round(Game.Type.NORMAL,3,1000,false));
        invalid(()->new Game.Round(Game.Type.ZERO,0,0,true));
        invalid(()->Game.checkNames(new String[]{"Tom","Sue"," tom ","Bo"}));
        invalid(()->Game.checkNames(new String[]{"Tom"," ","Paul","Bo"}));
        invalid(()->table(3,0,3));
        invalid(()->table(6,0,0));
        invalid(()->table(6,6,3));
        System.out.println("Passed " + checks + " scoring, rotation and validation checks");
    }
}
