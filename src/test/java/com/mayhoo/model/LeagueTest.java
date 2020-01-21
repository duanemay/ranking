package com.mayhoo.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LeagueTest {
    Team bears;
    Team lions;
    Team cheetahs;
    Game game;
    League league;

    @BeforeEach
    public void setupTeams() {
        league = new League();

        bears = Team.builder()
                .name("Bears")
                .build();
        lions = Team.builder()
                .name("Lions")
                .build();
        cheetahs = Team.builder()
                .name("Cheetahs")
                .build();

        game = Game.builder()
                .team1(bears)
                .team2(lions)
                .score1(10)
                .score2(20)
                .build();
    }

    @Test
    public void getTeams() {
        assertThat(league.getTeams()).isEmpty();

        league.addTeam(lions);
        assertThat(league.getTeams()).hasSize(1);

        league.addTeam(bears);
        assertThat(league.getTeams()).hasSize(2);

        league.addTeam(lions);
        assertThat(league.getTeams()).hasSize(2);

        assertThat(league.getTeams().get(0)).isEqualTo(lions);
        assertThat(league.getTeams().get(1)).isEqualTo(bears);
    }

    @Test
    public void addGame() {
        league.addGame(game);
        assertThat(league.getGames()).hasSize(1);
        assertThat(bears.getPointsFor()).isEqualTo(10);
        assertThat(bears.getPointsAgainst()).isEqualTo(20);
        assertThat(lions.getPointsFor()).isEqualTo(20);
        assertThat(lions.getPointsAgainst()).isEqualTo(10);

        league.addGame(game);
        assertThat(league.getGames()).hasSize(2);
        assertThat(bears.getPointsFor()).isEqualTo(20);
        assertThat(bears.getPointsAgainst()).isEqualTo(40);
        assertThat(lions.getPointsFor()).isEqualTo(40);
        assertThat(lions.getPointsAgainst()).isEqualTo(20);

        assertThat(bears.getWins()).isEqualTo(0);
        assertThat(bears.getLoses()).isEqualTo(2);
        assertThat(lions.getWins()).isEqualTo(2);
        assertThat(lions.getLoses()).isEqualTo(0);
    }

    @Test
    public void getGames() {
        league.addGame(game);
        assertThat(league.getGames(lions)).hasSize(1);

        league.addGame(game);
        assertThat(league.getGames(bears)).hasSize(2);

        league.addGame(game);
        assertThat(league.getGames(cheetahs)).isEmpty();
    }
}