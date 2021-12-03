package com.mayhoo.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameTest {
    Team bears;
    Team lions;
    Team cheetahs;
    Game game;

    @BeforeEach
    void setup() {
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
    void isTeamInvolved() {
        assertThat(game.isTeamInvolved(lions)).isTrue();
        assertThat(game.isTeamInvolved(bears)).isTrue();
        assertThat(game.isTeamInvolved(cheetahs)).isFalse();
    }

    @Test
    void isBetweenTeams() {
        assertThat(game.isBetweenTeams(bears, lions)).isTrue();
        assertThat(game.isBetweenTeams(lions, bears)).isTrue();

        assertThat(game.isBetweenTeams(cheetahs, lions)).isFalse();
        assertThat(game.isBetweenTeams(lions, lions)).isFalse();
        assertThat(game.isBetweenTeams(cheetahs, cheetahs)).isFalse();
    }
}