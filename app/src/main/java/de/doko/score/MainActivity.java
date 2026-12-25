package de.doko.score;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.*;
import java.text.DateFormat;
import java.util.Date;

import static de.doko.score.Art.Shape;
import static de.doko.score.Art.Shape.*;

public final class MainActivity extends Ui {
    private enum Screen { HOME, SETUP, GAME, ROUND }
    GameStore store;
    Game game;
    private Screen screen;
    private Setup setup;
    private RoundForm form;
    boolean history;
    private int historyY, homeY;
    private boolean readError;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        store = new GameStore(this);
        try {
            store.read();
        } catch (Exception e) {
            Log.e("Doko","Cannot read data",e);
            readError = true;
        }
        if (!readError && state != null) {
            homeY = state.getInt("homeY");
            historyY = state.getInt("historyY");
            history = state.getBoolean("history");
            int index = state.getInt("game",-1);
            if (index >= 0 && index < store.games.size()) game = store.games.get(index);
            Screen last = Screen.valueOf(state.getString("screen","HOME"));
            if (last == Screen.SETUP) {
                screen = last;
                setup = new Setup(this,state);
                setup.show();
            } else if (game != null && last == Screen.ROUND) {
                screen = last;
                form = new RoundForm(this,state.getInt("round"),state);
                form.show();
            } else if (game != null && last == Screen.GAME) {
                board(history);
            } else home();
            restoreScroll(state.getInt("scroll"));
        } else home();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("screen",screen.name());
        out.putInt("game",store.games.indexOf(game));
        out.putBoolean("history",history);
        out.putInt("historyY",historyY);
        out.putInt("homeY",homeY);
        out.putInt("scroll",scroll.getScrollY());
        if (screen == Screen.SETUP) setup.save(out);
        if (screen == Screen.ROUND) form.save(out);
    }

    private void restoreScroll(int y) {
        ScrollView target = scroll;
        if (y > 0) target.post(()->target.scrollTo(0,y));
    }

    boolean persist(Runnable rollback) {
        try {
            store.save();
            return true;
        } catch (Exception e) {
            rollback.run();
            Log.e("Doko","Cannot save data",e);
            alert(str(R.string.save_failed));
            return false;
        }
    }

    void alert(String message) { Toast.makeText(this,message,Toast.LENGTH_LONG).show(); }

    @Override public void onBackPressed() {
        switch (screen) {
            case HOME: super.onBackPressed(); break;
            case ROUND: board(history); break;
            case GAME:
                if (history) board(false);
                else home();
                break;
            case SETUP:
                if (game != null) board(history);
                else home();
                break;
        }
    }

    private void home() {
        screen = Screen.HOME;
        game = null;
        setup = null;
        historyY = 0;
        page(true);
        FrameLayout hero = put(body,new FrameLayout(this),FULL,
                Math.min(318,Math.max(240,getResources().getConfiguration().screenHeightDp*37/100)));
        hero.addView(icon(TABLE,FELT),new FrameLayout.LayoutParams(FULL,FULL));
        LinearLayout brand = row();
        brand.setPadding(dp(22),dp(10),dp(12),0);
        put(brand,icon(BRAND,WHITE),33,33);
        gap(brand,9);
        grow(brand,text("Doko",27,WHITE,HEAVY));
        put(brand,iconButton(HELP,WHITE,str(R.string.help),this::help),48,48);
        hero.addView(brand,new FrameLayout.LayoutParams(FULL,AUTO));
        LinearLayout content = put(body,stack());
        pad(content,22,0);
        gap(content,10);
        put(content,center(text("Doppelkopf",36,INK,SERIF)));
        gap(content,6);
        put(content,center(normal(str(R.string.subtitle),16)));
        gap(content,24);
        if (readError) {
            put(content,center(bold(str(R.string.load_failed),16,RED)));
            return;
        }
        put(content,primary(str(R.string.new_game),ADD,()->newGame(null)));
        gap(content,32);
        LinearLayout heading = put(content,row());
        grow(heading,bold(str(R.string.games),21,INK));
        if (!store.games.isEmpty()) {
            TextView n = put(heading,center(bold(Integer.toString(store.games.size()),14,GREEN)),AUTO,28);
            pad(n,10,0);
            n.setBackground(box(MINT,12,0));
        }
        gap(content,14);
        if (store.games.isEmpty()) empty(content,R.string.empty,R.string.autosave);
        for (Game g : store.games) {
            LinearLayout tile = put(content,row());
            pad(tile,16,16);
            LinearLayout details = grow(tile,stack());
            LinearLayout title = put(details,row());
            grow(title,single(bold(g.title,18,INK)));
            if (g.finished) put(title,badge(str(R.string.finished),GREEN,MINT));
            gap(details,6);
            String date = DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(g.created));
            put(details,normal(date + "   ·   " + roundCount(g.count()),14));
            gap(details,13);
            LinearLayout players = put(details,row());
            for (int i=0; i<g.names.length; i++) {
                put(players,avatar(i,g.names[i],14),32,32);
                gap(players,4);
            }
            put(tile,icon(NEXT,MUTED),22,22);
            tap(tile,WHITE,18,LINE,()->{
                homeY = scroll.getScrollY();
                game = g;
                historyY = 0;
                board(false);
            });
            gap(content,12);
        }
        gap(content,20);
        restoreScroll(homeY);
    }

    void empty(LinearLayout parent, int head, int sub) {
        LinearLayout card = put(parent,stack());
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(box(WHITE,20,LINE));
        pad(card,12,23);
        put(card,icon(BOOK,GREEN),49,49);
        gap(card,10);
        put(card,center(bold(str(head),17,INK)));
        gap(card,4);
        put(card,center(normal(str(sub),14)));
    }

    TextView badge(String label, int fg, int bg) {
        TextView v = bold(label,12,fg);
        v.setBackground(box(bg,10,0));
        pad(v,8,4);
        return v;
    }

    void help() {
        LinearLayout panel = sheet(str(R.string.help));
        int[] titles = {R.string.help_seats,R.string.help_score,R.string.solo,R.string.help_edit};
        int[] paragraphs = {R.string.seats_body,R.string.score_body,R.string.solo_body,R.string.edit_body};
        Shape[] symbols = {BENCH,CARDS,TROPHY,EDIT};
        for (int i=0; i<titles.length; i++) {
            gap(panel,10);
            LinearLayout title = put(panel,row());
            put(title,icon(symbols[i],GREEN),21,21);
            gap(title,9);
            grow(title,bold(str(titles[i]),17,GREEN));
            gap(panel,6);
            TextView t = put(panel,normal(str(paragraphs[i]),15));
            t.setLineSpacing(dp(2),1.1f);
            gap(panel,12);
        }
        put(panel,primary(str(R.string.done),null,this::dismissSheet));
        gap(panel,8);
    }

    String roundCount(int count) {
        return getResources().getQuantityString(R.plurals.round_count,count,count);
    }

    void newGame(Game copy) {
        if (screen == Screen.HOME) homeY = scroll.getScrollY();
        screen = Screen.SETUP;
        setup = new Setup(this,copy);
        setup.show();
    }

    void start(Game created) {
        store.games.add(0,created);
        store.nextNumber++;
        if (!persist(()->{ store.games.remove(created); store.nextNumber--; })) return;
        game = created;
        homeY = historyY = 0;
        board(false);
    }

    void board(boolean rounds) {
        screen = Screen.GAME;
        form = null;
        setup = null;
        history = rounds;
        new Scoreboard(this).show();
        if (rounds) restoreScroll(historyY);
    }

    void edit(int index) {
        historyY = history ? scroll.getScrollY() : 0;
        screen = Screen.ROUND;
        form = new RoundForm(this,index,null);
        form.show();
    }

    void record(int index, Game.Round round) {
        Game.Round old = index == game.count() ? null : game.round(index);
        game.record(index,round);
        if (!persist(()->{ if (old == null) game.undoLast(); else game.record(index,old); })) return;
        if (old == null) historyY = 0;
        board(history);
    }

    void menu() {
        if (history) historyY = scroll.getScrollY();
        LinearLayout panel = sheet(str(R.string.menu));
        option(panel,EDIT,str(R.string.settings),INK,this::rename);
        option(panel,HELP,str(R.string.help),INK,this::help);
        if (game.count() > 0 && !game.finished) {
            option(panel,UNDO,str(R.string.undo),INK,()->confirm(
                    str(R.string.undo),str(R.string.confirm_undo,game.count()),()->{
                        int index = game.count()-1;
                        Game.Round old = game.round(index);
                        game.undoLast();
                        if (persist(()->game.record(index,old))) board(false);
                    }));
        }
        option(panel,FLAG,str(game.finished ? R.string.resume : R.string.finish),INK,this::toggleFinished);
        option(panel,PEOPLE,str(R.string.rematch),INK,()->newGame(game));
        divider(panel);
        option(panel,TRASH,str(R.string.delete),RED,()->confirm(str(R.string.delete),
                str(R.string.confirm_delete,game.title),()->{
                    int index = store.games.indexOf(game);
                    store.games.remove(index);
                    if (persist(()->store.games.add(index,game))) home();
                }));
    }

    void toggleFinished() {
        game.finished = !game.finished;
        if (persist(()->game.finished = !game.finished)) board(false);
    }

    private void rename() {
        LinearLayout panel = sheet(str(R.string.settings));
        put(panel,caption(str(R.string.title)));
        EditText title = put(panel,input(game.title,str(R.string.title)));
        gap(panel,12);
        put(panel,normal(str(R.string.rename_hint),14));
        gap(panel,8);
        EditText[] fields = new EditText[game.names.length];
        for (int i=0; i<fields.length; i++) {
            LinearLayout line = put(panel,row());
            put(line,avatar(i,game.names[i],15),32,32);
            gap(line,12);
            fields[i] = grow(line,input(game.names[i],str(R.string.player,i+1)));
            divider(panel);
        }
        gap(panel,16);
        put(panel,primary(str(R.string.save),CHECK,()->{
            String[] names = new String[fields.length];
            for (int i=0; i<names.length; i++) names[i] = fields[i].getText().toString().trim();
            if (!validNames(names)) return;
            String oldTitle = game.title;
            String[] oldNames = game.names.clone();
            String value = title.getText().toString().trim();
            if (!value.isEmpty()) game.title = value;
            System.arraycopy(names,0,game.names,0,names.length);
            if (persist(()->{
                game.title = oldTitle;
                System.arraycopy(oldNames,0,game.names,0,names.length);
            })) board(history);
        }));
        gap(panel,8);
    }

    boolean validNames(String[] names) {
        for (String name : names) {
            if (name.trim().isEmpty()) { alert(str(R.string.required)); return false; }
        }
        try {
            Game.checkNames(names);
            return true;
        } catch (IllegalArgumentException duplicate) {
            alert(str(R.string.unique));
            return false;
        }
    }

    int typeName(Game.Type type) {
        switch (type) {
            case NORMAL: return R.string.normal;
            case WEDDING: return R.string.wedding;
            case POVERTY: return R.string.poverty;
            case SOLO: return R.string.solo;
            case LONE_WEDDING: return R.string.lone;
            case ZERO: return R.string.zero;
            default: throw new AssertionError(type);
        }
    }

    String pointsLabel(int points) {
        return getResources().getQuantityString(R.plurals.points_count,points,points);
    }

    String signed(int value) {
        return value > 0 ? "+" + value : value < 0 ? "−" + (-value) : "0";
    }

    int signColor(int value) { return value > 0 ? GREEN : value < 0 ? RED : MUTED; }

    String seatNames(int mask) {
        StringBuilder list = new StringBuilder();
        for (int i=0; i<game.names.length; i++) {
            if ((mask & (1<<i)) != 0) {
                if (list.length() > 0) list.append(", ");
                list.append(game.names[i]);
            }
        }
        return list.toString();
    }
}
