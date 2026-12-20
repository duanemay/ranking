package com.mayhoo.data;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Loads the 2015 college football file "cfootball", for tests. Each game has a date and a score, and the home team
 * unless the last column names a neutral site.
 */
public class CollegeFootballLoader {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MMM-yy", Locale.US);
    private static final int VISITOR = 10;
    private static final int HOME = 41;
    private static final int SITE = 72;

    public League loadLeague() throws IOException {
        Map<String, Team> teams = new HashMap<>();
        League.Builder league = League.builder().title("2015 COLLEGE FOOTBALL");
        try (InputStream inputStream = ClassLoader.getSystemResource("cfootball").openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            for (String line : reader.lines().map(String::stripTrailing).toList()) {
                if (line.length() < HOME + 3 || !Character.isDigit(line.charAt(0))) {
                    continue;
                }
                LocalDate date = LocalDate.parse(line.substring(0, 9), DATE);
                String[] visitor = nameAndScore(line.substring(VISITOR, HOME));
                String[] home = nameAndScore(line.substring(HOME, Math.min(SITE, line.length())));
                boolean neutral = line.length() > SITE && !line.substring(SITE).isBlank();
                Team visitorTeam = teams.computeIfAbsent(visitor[0], Team::new);
                Team homeTeam = teams.computeIfAbsent(home[0], Team::new);
                Game game = Game.of(visitorTeam, Integer.parseInt(visitor[1]), homeTeam, Integer.parseInt(home[1])).on(date);
                league.game(neutral ? game : game.atHome(homeTeam));
            }
        }
        return league.build();
    }

    private static String[] nameAndScore(String field) {
        String trimmed = field.trim();
        int space = trimmed.lastIndexOf(' ');
        return new String[]{trimmed.substring(0, space).trim(), trimmed.substring(space + 1)};
    }
}
