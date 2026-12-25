package de.doko.score;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import static de.doko.score.Art.Shape.*;
import static de.doko.score.Ui.*;

final class Setup {
    private static final int[] OFFSETS = {0, R.string.next, R.string.two_after,
            R.string.opposite, R.string.two_before, R.string.before};
    private final MainActivity a;
    private String[] names = {"","","","","",""};
    private final EditText[] fields = new EditText[6];
    private int count = 6, dealer, offset = 3;

    Setup(MainActivity a, Game copy) {
        this.a = a;
        if (copy != null) {
            count = copy.names.length;
            System.arraycopy(copy.names,0,names,0,count);
            dealer = copy.dealer(copy.count());
            offset = copy.partnerOffset;
        }
    }

    Setup(MainActivity a, Bundle state) {
        this.a = a;
        count = state.getInt("count");
        names = state.getStringArray("names");
        dealer = state.getInt("dealer");
        offset = state.getInt("offset");
    }

    void save(Bundle state) {
        readFields();
        state.putStringArray("names",names);
        state.putInt("count",count);
        state.putInt("dealer",dealer);
        state.putInt("offset",offset);
    }

    private void readFields() {
        for (int i=0; i<count; i++) names[i] = fields[i].getText().toString().trim();
    }

    void show() {
        a.page(false);
        a.bar(a.str(R.string.new_game),HELP,a.str(R.string.help),a::help);
        LinearLayout body = a.body;
        a.gap(body,8);
        a.put(body,a.bold(a.str(R.string.players),20,INK));
        a.gap(body,12);
        a.segments(body,new String[]{"4","5","6"},count-4,i->resize(i+4));
        a.gap(body,22);
        LinearLayout section = a.put(body,a.row());
        a.grow(section,a.bold(a.str(R.string.order),18,INK));
        if (count < 6) {
            TextView add = a.put(section,a.bold("+ " + a.str(R.string.add),14,GREEN),AUTO,36);
            a.tap(add,0,10,0,()->resize(count+1));
        }
        a.gap(body,5);
        a.put(body,a.normal(a.str(R.string.tap_dealer),14));
        a.gap(body,13);
        LinearLayout seats = a.put(body,a.stack());
        seats.setBackground(a.box(WHITE,18,LINE));
        a.pad(seats,6,3);
        for (int i=0; i<count; i++) {
            if (i > 0) a.divider(seats);
            seat(seats,i);
        }
        if (count == 6) {
            a.gap(body,14);
            LinearLayout row = a.put(body,a.row());
            a.pad(row,14,14);
            a.put(row,a.icon(BENCH,GREEN),21,21);
            a.gap(row,10);
            a.grow(row,a.normal(a.str(R.string.second),14));
            a.gap(row,6);
            a.put(row,a.bold(a.str(OFFSETS[offset]),14,GREEN),AUTO,AUTO);
            a.gap(row,5);
            a.put(row,a.icon(DOWN,GREEN),18,18);
            a.tap(row,WHITE,15,LINE,this::chooseOffset);
        }
        a.gap(body,12);
        a.footer(a.str(R.string.start),null,this::start);
    }

    private void seat(LinearLayout seats, int index) {
        LinearLayout line = a.put(seats,a.row());
        line.setMinimumHeight(a.dp(56));
        boolean first = index == dealer;
        String label = a.str(R.string.player,index+1);
        LinearLayout chip = a.put(line,a.row(),48,48);
        chip.setGravity(android.view.Gravity.CENTER);
        TextView n = a.put(chip,a.center(a.bold(String.valueOf(index+1),15,first ? INK : MUTED)),34,34);
        n.setBackground(a.box(WHITE,3,first ? INK : LINE));
        chip.setContentDescription(a.str(R.string.first_dealer) + ", " + label);
        chip.setSelected(first);
        a.tap(chip,0,24,0,()->{ readFields(); dealer=index; show(); });
        a.gap(line,5);
        fields[index] = a.grow(line,a.input(names[index],label));
        fields[index].setId(android.view.View.generateViewId());
        if (index>0) {
            fields[index-1].setNextFocusForwardId(fields[index].getId());
            fields[index-1].setNextFocusDownId(fields[index].getId());
        }
        fields[index].setImeOptions(index == count-1 ? EditorInfo.IME_ACTION_DONE : EditorInfo.IME_ACTION_NEXT);
        if (first) a.put(line,a.badge(a.str(R.string.dealer),ORANGE,0xffffedca));
        if (!a.store.games.isEmpty()) {
            a.put(line,a.iconButton(PEOPLE,GREEN,a.str(R.string.choose),()->chooseName(index)),44,44);
        }
        a.put(line,a.iconButton(CLOSE,MUTED,a.str(R.string.remove,label),()->remove(index)),44,44);
    }

    private void resize(int size) {
        readFields();
        count = size;
        if (dealer >= count) dealer = 0;
        show();
    }

    private void remove(int index) {
        readFields();
        if (count > 4) {
            for (int i=index; i<count-1; i++) names[i] = names[i+1];
            names[--count] = "";
            if (index == dealer) dealer %= count;
            else if (dealer > index) dealer--;
        } else names[index] = "";
        show();
    }

    private void chooseName(int index) {
        readFields();
        LinearLayout panel = a.sheet(a.str(R.string.recent));
        Set<String> recent = new LinkedHashSet<>();
        for (Game g : a.store.games) recent.addAll(Arrays.asList(g.names));
        for (String name : recent) {
            a.option(panel,PEOPLE,name,INK,()->{
                for (int i=0; i<count; i++) {
                    if (i!=index && name.equalsIgnoreCase(names[i])) names[i]=names[index];
                }
                names[index]=name;
                show();
            });
        }
    }

    private void chooseOffset() {
        readFields();
        LinearLayout panel = a.sheet(a.str(R.string.second));
        for (int i=1; i<=5; i++) {
            int value = i;
            int seat = (dealer+i)%6;
            String name = names[seat].isEmpty() ? a.str(R.string.player,seat+1) : names[seat];
            a.option(panel,i==offset ? CHECK : BENCH,a.str(OFFSETS[i])+"  ·  "+name,
                    i==offset ? GREEN : INK,()->{ offset=value; show(); });
        }
    }

    private void start() {
        readFields();
        String[] table = Arrays.copyOf(names,count);
        if (!a.validNames(table)) return;
        a.start(new Game(a.str(R.string.game,a.store.nextNumber),System.currentTimeMillis(),
                table,dealer,offset));
    }
}
