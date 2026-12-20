package com.mayhoo.data;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Loads the 1998 NFL season from team.db and score.db, for tests. Games have scores but no dates or sites. */
public class NflDataLoader {
    public League loadLeague() throws IOException {
        List<Team> teams = loadTeams();
        return League.builder()
                .title("NFL STANDINGS")
                .teams(teams)
                .games(loadGames(teams))
                .build();
    }

    private List<Game> loadGames(List<Team> teamList) throws IOException {
        Map<String, Team> teams = teamList.stream().collect(Collectors.toMap(Team::id, Function.identity()));
        try (InputStream inputStream = ClassLoader.getSystemResource("score.db").openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            return reader.lines()
                    .map(l -> l.trim().split(" +"))
                    .filter(s -> s.length == 4)
                    .map(f -> Game.of(teams.get(f[0]), Integer.parseInt(f[1]), teams.get(f[2]), Integer.parseInt(f[3])))
                    .toList();
        }
    }

    private List<Team> loadTeams() throws IOException {
        try (InputStream inputStream = ClassLoader.getSystemResource("team.db").openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            return reader.lines()
                    .map(l -> l.split(" {3,}"))
                    .map(f -> new Team(f[1].trim(), f[0].trim()))
                    .toList();
        }
    }
}
