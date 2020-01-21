package com.mayhoo.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class GameTest {
    Team bears;
    Team lions;
    Team cheetahs;
    Game game;

    @BeforeEach
    public void setup() {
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
    public void isTeamInvolved() {
        assertThat(game.isTeamInvolved(lions)).isTrue();
        assertThat(game.isTeamInvolved(bears)).isTrue();
        assertThat(game.isTeamInvolved(cheetahs)).isFalse();
    }

    @Test
    public void isBetweenTeams() {
        assertThat(game.isBetweenTeams(bears, lions)).isTrue();
        assertThat(game.isBetweenTeams(lions, bears)).isTrue();

        assertThat(game.isBetweenTeams(cheetahs, lions)).isFalse();
        assertThat(game.isBetweenTeams(lions, lions)).isFalse();
        assertThat(game.isBetweenTeams(cheetahs, cheetahs)).isFalse();
    }
}