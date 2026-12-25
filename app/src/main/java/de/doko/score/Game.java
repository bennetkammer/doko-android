package de.doko.score;

import java.util.ArrayList;
import java.util.List;

/** Player IDs are seat indices, so changing a name never invalidates a round. */
final class Game {
    enum Type {
        NORMAL, WEDDING, POVERTY, SOLO, LONE_WEDDING, ZERO;

        boolean solo() {
            return this == SOLO || this == LONE_WEDDING;
        }

        boolean validCount(int won) {
            if (this == ZERO) return won == 0;
            return solo() ? won == 1 || won == 3 : won == 2;
        }
    }

    static final class Round {
        final Type type;
        final int winners; // bit mask of winning seats
        final int points;
        final boolean bock; // Existing single-round multipliers remain unchanged.
        final boolean bockStart;

        Round(Type type, int winners, int points, boolean bock) {
            this(type,winners,points,bock,false);
        }

        Round(Type type, int winners, int points, boolean bock, boolean bockStart) {
            if (type == null || !type.validCount(Integer.bitCount(winners))) {
                throw new IllegalArgumentException("Invalid winning side");
            }
            if (type == Type.ZERO ? (points != 0 || bock) : (points < 1 || points > 999)) {
                throw new IllegalArgumentException("Invalid game points");
            }
            this.type = type;
            this.winners = winners;
            this.points = points;
            this.bock = bock;
            this.bockStart = bockStart;
        }

        int value() {
            return points * (bock ? 2 : 1);
        }

        boolean won(int seat) {
            return (winners & (1 << seat)) != 0;
        }

        int delta(int seat) {
            return delta(seat,bock);
        }

        int delta(int seat, boolean doubled) {
            int amount = points * (doubled ? 2 : 1);
            boolean win = won(seat);
            if (type.solo() && win == (Integer.bitCount(winners) == 1)) amount *= 3;
            return win ? amount : -amount;
        }
    }

    String title;
    final long created;
    final String[] names;
    final int firstDealer;
    final int partnerOffset;
    boolean finished;
    private final List<Round> rounds = new ArrayList<>();

    Game(String title, long created, String[] names, int firstDealer, int partnerOffset) {
        if (names.length < 4 || names.length > 6 || firstDealer < 0 || firstDealer >= names.length ||
                (names.length == 6 && (partnerOffset < 1 || partnerOffset > 5))) {
            throw new IllegalArgumentException("Invalid table");
        }
        checkNames(names);
        this.title = title;
        this.created = created;
        this.names = names.clone();
        this.firstDealer = firstDealer;
        this.partnerOffset = partnerOffset;
    }

    static void checkNames(String[] names) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].trim().isEmpty()) throw new IllegalArgumentException("Missing name");
            for (int j = 0; j < i; j++) {
                if (names[j].trim().equalsIgnoreCase(names[i].trim())) {
                    throw new IllegalArgumentException("Duplicate name");
                }
            }
        }
    }

    int count() { return rounds.size(); }
    Round round(int index) { return rounds.get(index); }

    int dealer(int index) {
        return (firstDealer + index) % names.length;
    }

    int active(int index) {
        int mask = (1 << names.length) - 1;
        if (names.length >= 5) mask ^= 1 << dealer(index);
        if (names.length == 6) mask ^= 1 << ((dealer(index) + partnerOffset) % 6);
        return mask;
    }

    boolean playing(int index, int seat) {
        return (active(index) & (1 << seat)) != 0;
    }

    void record(int index, Round result) {
        if (index < 0 || index > count() || (result.winners & ~active(index)) != 0) {
            throw new IllegalArgumentException("Invalid round or benched winner");
        }
        if (index == count()) rounds.add(result);
        else rounds.set(index, result);
    }

    void undoLast() {
        rounds.remove(count() - 1);
    }

    int delta(int index, int seat) {
        return playing(index, seat) ? round(index).delta(seat,isBock(index)) : 0;
    }

    int[] scores() {
        int[] scores = new int[names.length];
        for (int r = 0; r < count(); r++) {
            for (int s = 0; s < names.length; s++) scores[s] += delta(r, s);
        }
        return scores;
    }

    int[] ranking() {
        int[] totals = scores();
        Integer[] order = new Integer[names.length];
        for (int i=0; i<order.length; i++) order[i]=i;
        java.util.Arrays.sort(order,(a,b)->Integer.compare(totals[b],totals[a]));
        int[] result = new int[order.length];
        for (int i=0; i<order.length; i++) result[i]=order[i];
        return result;
    }

    int bockRemaining(int index) {
        int left = 0;
        for (int i=0; i<index; i++) {
            Round round = round(i);
            if (left>0) {
                if (round.type.solo()) left++;
                left--;
            }
            if (round.bockStart) left+=names.length;
        }
        return left;
    }

    boolean isBock(int index) {
        return bockRemaining(index)>0 || (index<count() && round(index).bock);
    }

    int value(int index) {
        return round(index).points * (isBock(index) ? 2 : 1);
    }

    int sum() {
        int total = 0;
        for (int i=0; i<count(); i++) total += value(i);
        return total;
    }
}
