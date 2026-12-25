package de.doko.score;

import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import static de.doko.score.Art.Shape.*;
import static de.doko.score.Ui.*;

final class Scoreboard {
    private final MainActivity a;
    private final Game game;

    Scoreboard(MainActivity a) {
        this.a = a;
        game = a.game;
    }

    void show() {
        a.page(false);
        a.bar(game.title,MORE,a.str(R.string.menu),a::menu);
        LinearLayout tabs = a.stack();
        a.pad(tabs,20,0);
        a.segments(tabs,new String[]{a.str(R.string.scores),a.str(R.string.rounds)+"  "+game.count()},
                a.history ? 1 : 0,i->a.board(i==1));
        a.gap(tabs,14);
        a.root.addView(tabs,1,new LinearLayout.LayoutParams(FULL,AUTO));
        if (a.history) rounds();
        else scores();

        if (game.finished) a.footer(a.str(R.string.rematch),PEOPLE,()->a.newGame(game));
        else a.footer(a.str(R.string.record),ADD,()->a.edit(game.count()));
    }

    private void banner() {
        FrameLayout top = a.put(a.body,new FrameLayout(a));
        top.setBackground(a.box(FELT,21,0));
        top.setClipToOutline(true);
        top.setMinimumHeight(a.dp(a.compact() ? 84 : 104));
        int artWidth = a.getResources().getConfiguration().screenWidthDp < 360 ? 104 : 143;
        top.addView(a.icon(FAN,WHITE),new FrameLayout.LayoutParams(a.dp(artWidth),a.dp(a.compact() ? 74 : 88),
                Gravity.END | Gravity.BOTTOM));
        LinearLayout details = a.stack();
        int pad = a.dp(a.compact() ? 9 : 16);
        details.setPadding(a.dp(18),pad,a.dp(artWidth+2),pad);
        int round = game.count();
        String title = game.finished ? a.str(R.string.final_scores) : a.str(R.string.round,round+1);
        a.put(details,a.text(title,27,WHITE,HEAVY));
        a.gap(details,8);
        LinearLayout dealer = a.put(details,a.row());
        a.put(dealer,a.icon(game.finished ? FLAG : CARDS,GOLD),19,19);
        a.gap(dealer,6);
        String label = game.finished ? a.roundCount(round)
                : a.str(R.string.dealer)+"  ·  "+game.names[game.dealer(round)];
        a.grow(dealer,a.text(label,15,0xffffdfa1,MEDIUM));
        top.addView(details,new FrameLayout.LayoutParams(FULL,AUTO,Gravity.CENTER_VERTICAL));
    }

    private TextView number(LinearLayout row, TextView v, int width) {
        v.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        v.setFontFeatureSettings("tnum");
        int max = Math.round(v.getTextSize());
        int min = a.dp(11);
        if (max > min) {
            v.setAutoSizeTextTypeUniformWithConfiguration(min,max,1,android.util.TypedValue.COMPLEX_UNIT_PX);
        }
        v.setMaxLines(1);
        return a.put(row,v,width,32);
    }

    private void scores() {
        banner();
        int n = game.count();
        int[] scores = game.scores();
        int leader = scores[0];
        for (int value : scores) leader = Math.max(value,leader);

        a.gap(a.body,a.compact() ? 6 : 16);
        LinearLayout head = a.put(a.body,a.row());
        a.pad(head,12,0);
        a.grow(head,a.caption(a.str(R.string.players)));
        number(head,a.caption(a.str(R.string.last)),54);
        number(head,a.caption(a.str(R.string.total)),66);
        a.gap(a.body,4);
        LinearLayout table = a.put(a.body,a.stack());
        table.setBackground(a.box(WHITE,19,LINE));
        a.pad(table,12,3);
        for (int i=0; i<scores.length; i++) {
            if (i!=0) a.divider(table);
            LinearLayout row = a.put(table,a.row());
            row.setMinimumHeight(a.dp(a.compact() ? 49 : 58));
            a.pad(row,0,a.compact() ? 4 : 6);
            a.put(row,a.avatar(i,game.names[i],16),36,36);
            a.gap(row,10);
            LinearLayout person = a.grow(row,a.stack());
            a.put(person,a.bold(game.names[i],16,INK));
            if (!game.finished && !game.playing(n,i)) {
                LinearLayout role = a.put(person,a.row());
                a.put(role,a.icon(BENCH,MUTED),15,15);
                a.gap(role,4);
                a.put(role,a.text(a.str(R.string.bench),12,MUTED,MEDIUM),AUTO,AUTO);
            } else if (game.finished && scores[i]==leader && leader > 0) {
                a.put(person,a.icon(TROPHY,ORANGE),17,17);
            }
            boolean last = n > 0 && game.playing(n-1,i);
            int delta = last ? game.delta(n-1,i) : 0;
            number(row,a.text(last ? a.signed(delta) : "–",15,last ? a.signColor(delta) : 0xff9aa9a2,MEDIUM),54);
            number(row,a.bold(a.signed(scores[i]),21,scores[i]==0 ? INK : a.signColor(scores[i])),66);
        }
        a.gap(a.body,a.compact() ? 4 : 10);
        LinearLayout sums = a.put(a.body,a.row());
        a.pad(sums,12,0);
        a.grow(sums,a.bold(a.str(R.string.sum),15,MUTED));
        number(sums,a.bold(n>0 ? Integer.toString(game.round(n-1).value()) : "–",15,MUTED),54);
        number(sums,a.bold(Integer.toString(game.sum()),18,INK),66);
        a.gap(a.body,6);
    }

    private void rounds() {
        if (game.count() == 0) {
            a.empty(a.body,R.string.no_rounds,R.string.round_hint);
            return;
        }
        LinearLayout summary = a.put(a.body,a.row());
        a.pad(summary,4,4);
        a.grow(summary,a.normal(a.str(R.string.sum_all),15));
        a.put(summary,a.bold(a.pointsLabel(game.sum()),17,GREEN),AUTO,AUTO);
        a.gap(a.body,12);
        for (int i=game.count()-1; i>=0; i--) result(i);
    }

    private void result(int index) {
        Game.Round round = game.round(index);
        LinearLayout card = a.put(a.body,a.stack());
        a.pad(card,16,15);
        LinearLayout title = a.put(card,a.row());
        a.grow(title,a.bold(a.str(R.string.round,index+1),18,INK));
        a.put(title,a.badge(a.pointsLabel(round.value()),GREEN,MINT));
        a.gap(title,12);
        Art pencil = a.put(title,a.icon(EDIT,GREEN),19,19);
        pencil.setContentDescription(a.str(R.string.edit_round,index+1));
        a.gap(card,5);
        String description = a.str(a.typeName(round.type));
        if (round.bock) description += "  ·  " + a.str(R.string.bock) + "  " + round.points + " × 2";
        a.put(card,a.normal(description,14));
        a.gap(card,12);
        a.divider(card);
        a.gap(card,8);
        int active = game.active(index);
        if (round.type == Game.Type.ZERO) side(card,index,active);
        else {
            side(card,index,round.winners);
            side(card,index,active & ~round.winners);
        }
        a.gap(card,8);
        a.divider(card);
        a.gap(card,10);
        String seats = a.str(R.string.dealer)+" · "+game.names[game.dealer(index)];
        if (game.names.length > 4) seats += "     "+a.str(R.string.bench)+" · "+a.seatNames(~active);
        a.put(card,a.normal(seats,13));
        a.tap(card,WHITE,18,LINE,()->a.edit(index));
        a.gap(a.body,12);
    }

    // Members of one side score the same amount, including in a solo.
    private void side(LinearLayout card, int index, int mask) {
        int delta = game.delta(index,Integer.numberOfTrailingZeros(mask));
        int color = a.signColor(delta);
        LinearLayout side = a.put(card,a.row());
        side.setMinimumHeight(a.dp(32));
        a.grow(side,a.text(a.seatNames(mask),15,INK,MEDIUM));
        a.gap(side,8);
        a.put(side,a.bold(a.signed(delta),17,color),AUTO,AUTO);
    }
}
