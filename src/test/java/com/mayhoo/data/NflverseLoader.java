package com.mayhoo.data;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads one NFL season from {@code nfl/<season>.csv}, for tests. The files come from nflverse's games data
 * (github.com/nflverse/nfldata), cut to the date, game type, both teams and scores, and whether the site was
 * neutral. Every game has a date; the home team is set unless the site was neutral, such as a Super Bowl.
 */
public class NflverseLoader {
    private static final int DATE = 0;
    private static final int TYPE = 1;
    private static final int AWAY = 2;
    private static final int AWAY_SCORE = 3;
    private static final int HOME = 4;
    private static final int HOME_SCORE = 5;
    private static final int LOCATION = 6;

    public League loadSeason(int season) throws IOException {
        return loadSeason(season, true);
    }

    /** Loads a season, with or without its playoff games. */
    public League loadSeason(int season, boolean withPlayoffs) throws IOException {
        Map<String, Team> teams = new HashMap<>();
        League.Builder league = League.builder().title(season + " NFL");
        String resource = "nfl/" + season + ".csv";
        try (InputStream inputStream = ClassLoader.getSystemResource(resource).openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            reader.readLine();
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                String[] field = line.split(",");
                if (!withPlayoffs && !"REG".equals(field[TYPE])) {
                    continue;
                }
                Team away = teams.computeIfAbsent(field[AWAY], Team::new);
                Team home = teams.computeIfAbsent(field[HOME], Team::new);
                Game game = Game.of(away, Integer.parseInt(field[AWAY_SCORE]), home, Integer.parseInt(field[HOME_SCORE]))
                        .on(LocalDate.parse(field[DATE]));
                league.game("Neutral".equals(field[LOCATION]) ? game : game.atHome(home));
            }
        }
        return league.build();
    }
}
