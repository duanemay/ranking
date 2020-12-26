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

public class NflDataLoader {
    public League loadLeague() throws IOException {
        List<Team> teams = loadTeams();
        return League.builder()
                .title("NFL STANDINGS")
                .teams(teams)
                .games(loadGames(teams))
                .build();
    }

    private List<Game> loadGames(List<Team> iTeams) throws IOException {
        Map<Integer, Team> teams = iTeams.stream().collect(Collectors.toMap(Team::getId, Function.identity()));

        try (InputStream inputStream = ClassLoader.getSystemResource("score.db").openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            return reader.lines()
                    .map(l -> l.split(" +"))
                    .filter(s -> s.length == 4)
                    .map(s -> new int[]{Integer.parseInt(s[0]), Integer.parseInt(s[1]), Integer.parseInt(s[2]), Integer.parseInt(s[3])})
                    .map(f -> Game.builder()
                            .team1(teams.get(f[0]))
                            .team2(teams.get(f[2]))
                            .score1(f[1])
                            .score2(f[3])
                            .build()
                    )
                    .collect(Collectors.toList());
        }
    }

    private List<Team> loadTeams() throws IOException {
        try (InputStream inputStream = ClassLoader.getSystemResource("team.db").openStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            return reader.lines()
                    .map(l -> l.split(" {3,}"))
                    .map(f -> Team.builder()
                            .id(Integer.parseInt(f[1]))
                            .name(f[0])
                            .build()
                    )
                    .collect(Collectors.toList());
        }
    }
}