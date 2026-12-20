package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

/** Builds small leagues for the ranking tests. */
class TestLeague {
    private final League.Builder builder = League.builder().title("Test");

    Team team(String name) {
        Team team = Team.of(name);
        builder.team(team);
        return team;
    }

    TestLeague beats(Team winner, Team loser, int times) {
        for (int i = 0; i < times; i++) {
            builder.game(Game.win(winner, loser));
        }
        return this;
    }

    TestLeague ties(Team team1, Team team2, int times) {
        for (int i = 0; i < times; i++) {
            builder.game(Game.tie(team1, team2));
        }
        return this;
    }

    TestLeague game(Game game) {
        builder.game(game);
        return this;
    }

    League league() {
        return builder.build();
    }
}
