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

    private static void add(Game g, Game.Type type, boolean trigger) {
        int mask = g.active(g.count());
        int first = Integer.lowestOneBit(mask);
        int winners = type == Game.Type.ZERO ? 0 : type.solo() ? first : first | Integer.lowestOneBit(mask ^ first);
        g.record(g.count(),new Game.Round(type,winners,type == Game.Type.ZERO ? 0 : 3,false,trigger));
    }

    private static void bockPhases() {
        for (int n=4; n<=6; n++) {
            Game g = table(n,0,3);
            add(g,Game.Type.NORMAL,true);
            check(g.value(0)==3 && !g.isBock(0) && g.bockRemaining(1)==n);
            add(g,Game.Type.NORMAL,false);
            check(g.value(1)==6 && g.bockRemaining(2)==n-1);
            add(g,Game.Type.SOLO,false);
            check(g.value(2)==6 && g.bockRemaining(3)==n-1);
            check(g.delta(2,Integer.numberOfTrailingZeros(g.active(2)))==18);
            for (int left=n-1; left>0; left--) {
                add(g,Game.Type.NORMAL,false);
                check(g.value(g.count()-1)==6 && g.bockRemaining(g.count())==left-1);
            }
            add(g,Game.Type.NORMAL,false);
            check(g.value(g.count()-1)==3);
            int oldSum=g.sum();
            Game.Round start=g.round(0);
            g.record(0,new Game.Round(start.type,start.winners,start.points,false,false));
            check(g.value(2)==3 && g.bockRemaining(g.count())==0 && g.sum()<oldSum);
            g.record(0,start);
            Game.Round solo=g.round(2);
            int first=Integer.lowestOneBit(g.active(2));
            g.record(2,new Game.Round(Game.Type.NORMAL,first|Integer.lowestOneBit(g.active(2)^first),3,false));
            check(!g.isBock(g.count()-2));
            Game queue=table(n,0,3);
            add(queue,Game.Type.NORMAL,true);
            add(queue,Game.Type.SOLO,true);
            check(queue.bockRemaining(2)==2*n);
            add(queue,Game.Type.ZERO,false);
            check(queue.value(2)==0 && queue.bockRemaining(3)==2*n-1);
            queue.undoLast();
            check(queue.bockRemaining(2)==2*n);
        }
    }

    public static void main(String[] args) {
        rotations();
        bockPhases();
        Game g = table(6,0,3);
        check(Arrays.equals(g.ranking(),new int[]{0,1,2,3,4,5}));
        check(g.active(0)==0b110110);
        check(g.active(1)==0b101101);
        g.record(0,new Game.Round(Game.Type.NORMAL,6,3,false));
        check(Arrays.equals(g.scores(),new int[]{0,3,3,0,-3,-3}));
        check(Arrays.equals(g.ranking(),new int[]{1,2,0,3,4,5}));
        g.record(1,new Game.Round(Game.Type.SOLO,0b101001,5,true));
        check(Arrays.equals(g.scores(),new int[]{10,3,-27,10,-3,7}));
        check(g.sum()==13);
        g.record(0,new Game.Round(Game.Type.WEDDING,0b100010,4,true));
        check(Arrays.equals(g.scores(),new int[]{10,8,-38,10,-8,18}));
        check(Arrays.equals(g.ranking(),new int[]{5,0,3,1,4,2}));
        check(g.dealer(g.count())==2);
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
