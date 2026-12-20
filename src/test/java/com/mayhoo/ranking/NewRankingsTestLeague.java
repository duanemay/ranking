package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

/** Builds small win/loss/tie leagues for the ranking tests. */
class NewRankingsTestLeague {
    final League league = new League();

    Team team(String name) {
        Team team = Team.builder().name(name).build();
        league.addTeam(team);
        return team;
    }

    NewRankingsTestLeague beats(Team winner, Team loser, int times) {
        for (int i = 0; i < times; i++) {
            league.addGame(Game.builder().team1(winner).team2(loser).score1(1).score2(0).build());
        }
        return this;
    }

    NewRankingsTestLeague ties(Team team1, Team team2, int times) {
        for (int i = 0; i < times; i++) {
            league.addGame(Game.builder().team1(team1).team2(team2).score1(1).score2(1).build());
        }
        return this;
    }
}
