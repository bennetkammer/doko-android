package de.doko.score;

import android.content.Context;
import android.util.AtomicFile;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** A single small, atomic, app-private file. No network or storage permissions. */
final class GameStore {
    private final AtomicFile file;
    final List<Game> games = new ArrayList<>();
    int nextNumber = 1;

    GameStore(Context context) {
        file = new AtomicFile(new File(context.getFilesDir(), "games.json"));
    }

    void read() throws IOException, JSONException {
        if (!file.getBaseFile().exists()) return;
        JSONObject data = new JSONObject(new String(file.readFully(), StandardCharsets.UTF_8));
        JSONArray list = data.getJSONArray("games");
        nextNumber = data.getInt("nextNumber");
        for (int i = 0; i < list.length(); i++) games.add(decode(list.getJSONObject(i)));
    }

    void save() throws IOException, JSONException {
        JSONArray list = new JSONArray();
        for (Game game : games) list.put(encode(game));
        String data = new JSONObject().put("games", list).put("nextNumber", nextNumber).toString();
        FileOutputStream out = file.startWrite();
        try {
            out.write(data.getBytes(StandardCharsets.UTF_8));
            file.finishWrite(out);
        } catch (IOException | RuntimeException e) {
            file.failWrite(out);
            throw e;
        }
    }

    private static JSONObject encode(Game game) throws JSONException {
        JSONArray rounds = new JSONArray();
        for (int i = 0; i < game.count(); i++) {
            Game.Round round = game.round(i);
            rounds.put(new JSONObject().put("type", round.type.name()).put("winners", round.winners)
                    .put("points", round.points).put("bock", round.bock).put("bockStart", round.bockStart));
        }
        return new JSONObject().put("title", game.title).put("created", game.created)
                .put("names", new JSONArray(game.names)).put("firstDealer", game.firstDealer)
                .put("partnerOffset", game.partnerOffset).put("finished", game.finished)
                .put("rounds", rounds);
    }

    private static Game decode(JSONObject data) throws JSONException {
        JSONArray players = data.getJSONArray("names");
        String[] names = new String[players.length()];
        for (int i = 0; i < names.length; i++) names[i] = players.getString(i);
        Game game = new Game(data.getString("title"), data.getLong("created"), names,
                data.getInt("firstDealer"), data.getInt("partnerOffset"));
        if (game.title.matches("Game [0-9]+")) game.title = "Spiel " + game.title.substring(5);
        game.finished = data.getBoolean("finished");
        JSONArray rounds = data.getJSONArray("rounds");
        for (int i = 0; i < rounds.length(); i++) {
            JSONObject r = rounds.getJSONObject(i);
            game.record(i, new Game.Round(Game.Type.valueOf(r.getString("type")),
                    r.getInt("winners"), r.getInt("points"), r.getBoolean("bock"), r.optBoolean("bockStart",false)));
        }
        return game;
    }
}
