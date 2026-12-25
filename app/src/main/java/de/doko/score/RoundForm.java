package de.doko.score;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import static de.doko.score.Art.Shape.*;
import static de.doko.score.Ui.*;

final class RoundForm {
    private final MainActivity a;
    private final Game game;
    private final int index;
    private Game.Type type = Game.Type.NORMAL;
    private int winners;
    private String value = "1";
    private boolean bock;
    private boolean legacyBock;
    private TextView queued;
    private TextView sum;
    private EditText input;
    private final LinearLayout[] tiles = new LinearLayout[6];
    private final TextView[] changes = new TextView[6];

    RoundForm(MainActivity a, int index, Bundle state) {
        this.a = a;
        game = a.game;
        this.index = index;
        if (state != null) {
            type = Game.Type.valueOf(state.getString("type"));
            winners = state.getInt("winners");
            value = state.getString("value");
            bock = state.getBoolean("bock");
            legacyBock = state.getBoolean("legacyBock");
        } else if (index < game.count()) {
            Game.Round round = game.round(index);
            type = round.type;
            winners = round.winners;
            if (round.points != 0) value = Integer.toString(round.points);
            bock = round.bockStart;
            legacyBock = round.bock;
        }
    }

    void save(Bundle state) {
        state.putInt("round",index);
        state.putString("type",type.name());
        state.putInt("winners",winners);
        state.putString("value",value);
        state.putBoolean("bock",bock);
        state.putBoolean("legacyBock",legacyBock);
    }

    private boolean zero() { return type == Game.Type.ZERO; }
    private int points() {
        if (zero() || value.isEmpty()) return 0;
        try { return Integer.parseInt(value); }
        catch (NumberFormatException e) { return 0; }
    }
    private int hint() { return type.solo() ? R.string.one_three : R.string.two; }

    void show() {
        boolean edit = index < game.count();
        a.page(false);
        a.bar(a.str(edit ? R.string.edit_round : R.string.round,index+1),HELP,a.str(R.string.help),a::help);
        LinearLayout body = a.body;
        a.gap(body,8);
        LinearLayout info = a.put(body,a.row());
        a.pad(info,14,12);
        info.setBackground(a.box(FAINT,12,0));
        a.put(info,a.icon(FLAG,INK),20,20);
        a.gap(info,8);
        a.grow(info,a.text(a.str(R.string.dealer)+" · "+game.names[game.dealer(index)],14,GREEN,MEDIUM));
        if (game.names.length > 4) {
            a.gap(info,10);
            a.put(info,a.normal(a.str(R.string.bench)+" ·",14),AUTO,AUTO);
            a.gap(info,7);
            TextView bench = a.text(a.seatNames(~game.active(index)),14,GREEN,MEDIUM);
            bench.setContentDescription(a.str(R.string.bench)+", "+bench.getText());
            a.grow(info,bench);
        }
        int leftBock = game.bockRemaining(index);
        if (leftBock>0) {
            a.gap(body,12);
            TextView phase = a.put(body,a.text(a.str(R.string.bock_active)+" · "+a.bockLeft(leftBock)
                    +(type.solo() ? "\n"+a.str(R.string.bock_extend) : ""),14,INK,MEDIUM));
            a.pad(phase,14,12);
            phase.setBackground(a.box(MINT,12,LINE));
        }
        LinearLayout left = body, right = body;
        if (a.tablet()) {
            LinearLayout columns = a.put(body,a.row());
            columns.setGravity(Gravity.TOP);
            left = a.grow(columns,a.stack());
            a.gap(columns,48);
            right = a.grow(columns,a.stack());
            left.setBackground(a.box(WHITE,12,LINE));
            right.setBackground(a.box(WHITE,12,LINE));
            a.pad(left,16,8);
            a.pad(right,16,8);
        }
        body = left;
        a.gap(body,a.compact() ? 12 : 20);
        a.put(body,a.bold(a.str(R.string.game_type),18,INK));
        a.gap(body,10);
        LinearLayout selector = a.put(body,a.row());
        a.pad(selector,16,a.compact() ? 11 : 15);
        a.put(selector,a.icon(FLAG,INK),22,22);
        a.gap(selector,12);
        a.grow(selector,a.bold(a.str(a.typeName(type)),16,INK));
        a.put(selector,a.icon(DOWN,MUTED),21,21);
        a.tap(selector,WHITE,15,LINE,this::chooseType);
        a.gap(body,a.compact() ? 12 : 21);

        if (zero()) a.put(body,a.normal(a.str(R.string.zero_rule),16));
        else {
            winnersGrid(body);
            pointControls(right);
        }
        body = right;
        bockControls(body);
        a.gap(body,a.compact() ? 6 : 18);
        LinearLayout total = a.put(body,a.row());
        a.pad(total,16,a.compact() ? 10 : 14);
        total.setBackground(a.box(MINT,12,0));
        a.grow(total,a.bold(a.str(R.string.sum),16,INK));
        sum = a.put(total,a.text("",21,GOLD,HEAVY),AUTO,AUTO);
        a.gap(body,10);
        a.footer(a.str(edit ? R.string.save : R.string.save_round),CHECK,this::submit);
        preview();
    }

    private void chooseType() {
        LinearLayout sheet = a.sheet(a.str(R.string.game_type));
        for (Game.Type choice : new Game.Type[]{Game.Type.NORMAL,Game.Type.SOLO,Game.Type.ZERO}) {
            LinearLayout row = a.put(sheet,a.row());
            a.pad(row,12,11);
            LinearLayout details = a.grow(row,a.stack());
            a.put(details,a.bold(a.str(a.typeName(choice)),16,INK));
            a.gap(details,4);
            a.put(details,a.normal(a.str(choice.solo() ? R.string.solo_rule :
                    choice == Game.Type.ZERO ? R.string.zero_rule : R.string.teams),13));
            boolean current = choice == type;
            if (current) a.put(row,a.icon(CHECK,GREEN),21,21);
            a.tap(row,current ? MINT : 0,14,0,()->{
                if (choice == Game.Type.ZERO || choice.solo()!=type.solo()) winners=0;
                type=choice;
                show();
            });
        }
    }

    private void winnersGrid(LinearLayout body) {
        LinearLayout heading = a.put(body,a.row());
        a.grow(heading,a.bold(a.str(R.string.winners),18,INK));
        a.gap(heading,8);
        a.put(heading,a.normal(a.str(hint()),14),AUTO,AUTO);
        if (type.solo()) {
            a.gap(body,8);
            a.put(body,a.normal(a.str(R.string.solo_choice_hint),13));
        }
        LinearLayout line = null;
        int n = 0;
        for (int i=0; i<game.names.length; i++) {
            if (!game.playing(index,i)) continue;
            if (n++ % 2 == 0) {
                a.gap(body,10);
                line = a.put(body,a.row());
            } else a.gap(line,10);
            LinearLayout tile = a.add(line,a.row(),0,AUTO,1);
            tile.setMinimumHeight(a.dp(a.compact() ? 54 : 65));
            a.pad(tile,11,a.compact() ? 6 : 10);
            a.put(tile,a.avatar(i,game.names[i],15),34,34);
            a.gap(tile,9);
            LinearLayout person = a.grow(tile,a.stack());
            a.put(person,a.bold(game.names[i],16,INK));
            changes[i] = a.put(person,a.bold("",13,GREEN));
            tiles[i] = tile;
        }
    }

    private void pointControls(LinearLayout body) {
        a.gap(body,a.compact() ? 12 : 22);
        a.put(body,a.bold(a.str(R.string.points),18,INK));
        a.gap(body,5);
        a.put(body,a.normal(a.str(R.string.game_value_hint),14));
        a.gap(body,a.compact() ? 7 : 13);
        LinearLayout controls = a.put(body,a.row());
        controls.setBackground(a.box(WHITE,17,LINE));
        a.pad(controls,8,a.compact() ? 4 : 7);
        step(controls,-1);
        input = a.grow(controls,a.input(value,"0"));
        input.setGravity(Gravity.CENTER);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(3) });
        input.setContentDescription(a.str(R.string.points));
        input.setTextSize(26);
        input.setTypeface(HEAVY);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            @Override public void onTextChanged(CharSequence s,int start,int before,int count) {}
            @Override public void afterTextChanged(Editable s) { value=s.toString(); preview(); }
        });
        step(controls,1);
    }

    private void bockControls(LinearLayout body) {
        a.gap(body,16);
        LinearLayout multiplier = a.put(body,a.row());
        a.pad(multiplier,12,6);
        multiplier.setBackground(a.box(FAINT,12,0));
        multiplier.setMinimumHeight(a.dp(48));
        LinearLayout label = a.grow(multiplier,a.stack());
        a.put(label,a.bold(a.str(R.string.bock_start),15,INK));
        a.gap(label,5);
        a.put(label,a.normal(a.str(R.string.bock_next,game.names.length),12));
        a.gap(multiplier,12);
        Switch toggle = a.put(multiplier,new Switch(a),AUTO,48);
        toggle.setChecked(bock);
        toggle.setContentDescription(a.str(R.string.bock_start));
        toggle.setOnCheckedChangeListener((button,checked)->{ bock=checked; preview(); });
        a.tap(multiplier,FAINT,12,0,toggle::toggle);
        queued = a.put(body,a.normal("",12));
        a.margin(queued,0,8,0,0);
        if (game.bockRemaining(index)>0) a.put(body,a.normal(a.str(R.string.bock_help),12));
        if (legacyBock) a.put(body,a.normal(a.str(R.string.bock_legacy_hint),12));
    }

    private void step(LinearLayout controls, int amount) {
        Runnable adjust = ()->{
            a.keyboardOff();
            input.clearFocus();
            input.setText(String.format(java.util.Locale.getDefault(),"%d",Math.min(999,Math.max(1,points()+amount))));
        };
        Art button = a.put(controls,a.iconButton(amount>0 ? ADD : MINUS,GREEN,
                a.str(amount>0 ? R.string.more_points : R.string.less_points),adjust),46,46);
        a.tap(button,MINT,14,0,adjust);
    }

    private void toggle(int seat) {
        int mask = winners ^ (1<<seat);
        if (Integer.bitCount(mask) > (type.solo() ? 3 : 2)) {
            a.alert(a.str(hint()));
            return;
        }
        winners = mask;
        preview();
    }

    private void preview() {
        if (sum == null) return;
        boolean doubled = !zero() && (legacyBock || game.bockRemaining(index)>0);
        int total = points() * (doubled ? 2 : 1);
        sum.setText(doubled ? a.str(R.string.bock_sum,points(),a.pointsLabel(total)) : a.pointsLabel(total));
        if (queued != null) {
            queued.setText(bock ? a.str(R.string.bock_queued,game.names.length) : "");
            queued.setVisibility(bock ? TextView.VISIBLE : TextView.GONE);
        }
        if (zero()) return;
        Game.Round result = type.validCount(Integer.bitCount(winners)) && total>0
                ? new Game.Round(type,winners,points(),legacyBock,bock) : null;
        for (int i=0; i<game.names.length; i++) {
            if (!game.playing(index,i)) continue;
            int seat = i;
            boolean selected = (winners & (1<<i)) != 0;
            LinearLayout tile = tiles[i];
            tile.setSelected(selected);
            a.tap(tile,selected ? MINT : WHITE,16,selected ? GREEN : LINE,()->toggle(seat));
            TextView delta = changes[i];
            String detail = selected ? "✓ " + a.str(R.string.won) : "";
            if (result != null) detail += (selected ? "  " : "") + a.signed(result.delta(i,doubled));
            delta.setText(detail);
            delta.setTextColor(result == null ? INK : a.signColor(result.delta(i,doubled)));
            delta.setVisibility(detail.isEmpty() ? TextView.GONE : TextView.VISIBLE);
            tile.setContentDescription(game.names[i] + (detail.isEmpty() ? "" : ", " + detail));
        }
    }

    private void submit() {
        if (!type.validCount(Integer.bitCount(winners))) { a.alert(a.str(hint())); return; }
        if (!zero() && points() == 0) { a.alert(a.str(R.string.valid_points)); return; }
        a.record(index,new Game.Round(type,winners,points(),!zero() && legacyBock,bock));
    }
}
