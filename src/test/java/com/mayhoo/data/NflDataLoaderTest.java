package com.mayhoo.data;

import com.mayhoo.model.League;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class NflDataLoaderTest {
    NflDataLoader loader = new NflDataLoader();

    @Test
    void loadLeague() throws IOException {
        League league = loader.loadLeague();

        assertThat(league.getTeams()).hasSize(30);
        assertThat(league.getTeam(1))
                .hasFieldOrPropertyWithValue("name", "Atlanta");

        assertThat(league.getGames())
                .hasSize(251)
                .first()
                .hasFieldOrPropertyWithValue("team1.name", "Atlanta")
                .hasFieldOrPropertyWithValue("team2.name", "Carolina")
                .hasFieldOrPropertyWithValue("score1", 19)
                .hasFieldOrPropertyWithValue("score2", 14);
    }
}