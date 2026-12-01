package de.golfgl.lightblocks.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import de.golfgl.lightblocks.state.InitGameParameters;

/**
 * Time attack: score as much as possible within a chosen number of minutes.
 * Speed increases like in Marathon, starting from the chosen beginning level.
 * Best scores are kept separately for every time limit.
 */
public class TimedModel extends GameModel {
    public static final String MODEL_TIMED_PREFIX = "timed_";
    public static final int[] TIME_LIMIT_OPTIONS_MINUTES = {2, 3, 5, 10};
    public static final int DEFAULT_TIME_LIMIT_MINUTES = 3;
    private static final int WARNING_TIME_MS = 10000;

    private int timeLimitMinutes = DEFAULT_TIME_LIMIT_MINUTES;

    public static String getModelId(int timeLimitMinutes) {
        return MODEL_TIMED_PREFIX + timeLimitMinutes;
    }

    public static boolean isValidTimeLimit(int minutes) {
        for (int option : TIME_LIMIT_OPTIONS_MINUTES)
            if (option == minutes)
                return true;
        return false;
    }

    @Override
    public String getIdentifier() {
        return getModelId(timeLimitMinutes);
    }

    @Override
    public String getGoalDescription() {
        return "goalModelTimed";
    }

    @Override
    public String[] getGoalParams() {
        return new String[]{String.valueOf(timeLimitMinutes)};
    }

    private int getTimeLimitMs() {
        return timeLimitMinutes * 60 * 1000;
    }

    @Override
    public void startNewGame(InitGameParameters newGameParams) {
        int minutes = newGameParams.getTimeLimitMinutes();
        timeLimitMinutes = isValidTimeLimit(minutes) ? minutes : DEFAULT_TIME_LIMIT_MINUTES;
        super.startNewGame(newGameParams);
    }

    @Override
    public InitGameParameters getInitParameters() {
        InitGameParameters retVal = new InitGameParameters();

        retVal.setBeginningLevel(getScore().getStartingLevel());
        retVal.setInputKey(inputTypeKey);
        retVal.setGameMode(InitGameParameters.GameMode.Timed);
        retVal.setTimeLimitMinutes(timeLimitMinutes);

        return retVal;
    }

    @Override
    public void update(float delta) {
        super.update(delta);

        if (!isGameOver() && getScore().getTimeMs() >= getTimeLimitMs())
            setGameOverWon(IGameModelListener.MotivationTypes.timeUp);
    }

    @Override
    public boolean showTime() {
        return true;
    }

    @Override
    public int getShownTimeMs() {
        return Math.max(0, getTimeLimitMs() - getScore().getTimeMs());
    }

    @Override
    public Color getShownTimeColor() {
        return getShownTimeMs() <= WARNING_TIME_MS ? app.theme.emphasizeColor : app.theme.getScoreColorOrWhite();
    }

    @Override
    public String getScoreboardParameters() {
        JsonValue root = new JsonValue(JsonValue.ValueType.object);
        root.addChild("startLevel", new JsonValue(getScore().getStartingLevel()));
        root.addChild("minutes", new JsonValue(timeLimitMinutes));
        return root.toJson(JsonWriter.OutputType.json);
    }

    @Override
    public void read(Json json, JsonValue jsonData) {
        timeLimitMinutes = jsonData.getInt("timeLimitMinutes", DEFAULT_TIME_LIMIT_MINUTES);
        super.read(json, jsonData);
    }

    @Override
    public void write(Json json) {
        super.write(json);
        json.writeValue("timeLimitMinutes", timeLimitMinutes);
    }
}
