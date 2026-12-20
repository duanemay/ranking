package com.mayhoo.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Teams and the games they played. Immutable; {@link #builder()} makes one.
 *
 * @param title shown at the top of reports; may be null
 * @param teams every team, in the order added; teams with no games are allowed
 * @param games every game, in the order added
 */
public record League(String title, List<Team> teams, List<Game> games) {
    public League {
        teams = List.copyOf(new LinkedHashSet<>(teams));
        games = List.copyOf(games);
        Set<Team> known = Set.copyOf(teams);
        for (Game game : games) {
            if (!known.contains(game.team1()) || !known.contains(game.team2())) {
                throw new IllegalArgumentException("A game has a team that isn't in the league: " + game);
            }
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public TeamRecord record(Team team) {
        int wins = 0;
        int losses = 0;
        int ties = 0;
        int pointsFor = 0;
        int pointsAgainst = 0;
        for (Game game : games(team)) {
            double result = game.resultFor(team);
            if (result == 1) {
                wins++;
            } else if (result == 0) {
                losses++;
            } else {
                ties++;
            }
            if (game.scored()) {
                pointsFor += game.scoreFor(team);
                pointsAgainst += game.scoreAgainst(team);
            }
        }
        return new TeamRecord(wins, losses, ties, pointsFor, pointsAgainst);
    }

    public List<Game> games(Team team) {
        return games.stream().filter(g -> g.involves(team)).toList();
    }

    public List<Game> games(Team team, Team opponent) {
        return games.stream().filter(g -> g.involves(team) && g.involves(opponent)).toList();
    }

    /** The same league without the teams that played no games. */
    public League withoutTeamsWithNoGames() {
        return new League(title, teams.stream().filter(t -> games.stream().anyMatch(g -> g.involves(t))).toList(), games);
    }

    /** The same league with only the games on or before {@code date}; games with no date are kept. */
    public League through(LocalDate date) {
        return new League(title, teams, games.stream().filter(g -> g.date() == null || !g.date().isAfter(date)).toList());
    }

    /** Builds a league; teams named in games are added for you. */
    public static final class Builder {
        private String title;
        private final List<Team> teams = new ArrayList<>();
        private final List<Game> games = new ArrayList<>();

        private Builder() {
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder team(Team team) {
            teams.add(Objects.requireNonNull(team, "team"));
            return this;
        }

        public Builder teams(List<Team> teams) {
            teams.forEach(this::team);
            return this;
        }

        public Builder game(Game game) {
            Objects.requireNonNull(game, "game");
            teams.add(game.team1());
            teams.add(game.team2());
            games.add(game);
            return this;
        }

        public Builder games(List<Game> games) {
            games.forEach(this::game);
            return this;
        }

        public League build() {
            return new League(title, teams, games);
        }
    }
}
