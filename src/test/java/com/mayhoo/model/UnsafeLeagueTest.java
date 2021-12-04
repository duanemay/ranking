package com.mayhoo.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UnsafeLeagueTest {
    Team bears;
    Team lions;
    Team cheetahs;
    Game game;
    UnsafeLeague league;

    @BeforeEach
    void setupTeams() {
        league = new UnsafeLeague();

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
    void getTeamMap() {
        assertThat(league.getTeams()).isEmpty();

        league.addTeam(lions);
        assertThat(league.getTeamMap()).hasSize(1);

        league.addTeam(bears);
        assertThat(league.getTeamMap()).hasSize(2);

        league.addTeam(lions);
        assertThat(league.getTeamMap())
                .hasSize(2)
                .containsEntry(lions.getId(), lions)
                .containsEntry(bears.getId(), bears);
    }
}