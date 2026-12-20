package com.mayhoo.data;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class DataLoaderTest {
    @Test
    void loadsTheNfl() throws IOException {
        League league = new NflDataLoader().loadLeague();

        assertThat(league.teams()).hasSize(30);
        assertThat(league.teams().getFirst().name()).isEqualTo("Atlanta");
        assertThat(league.games()).hasSize(251);
        Game first = league.games().getFirst();
        assertThat(first.team1().name()).isEqualTo("Atlanta");
        assertThat(first.team2().name()).isEqualTo("Carolina");
        assertThat(first.score1()).isEqualTo(19);
        assertThat(first.score2()).isEqualTo(14);
    }

    @Test
    void loadsCollegeFootballWithDatesAndSites() throws IOException {
        League league = new CollegeFootballLoader().loadLeague();

        assertThat(league.games()).hasSizeGreaterThan(4000);
        Game first = league.games().getFirst();
        assertThat(first.team1().name()).isEqualTo("Montana St-Northern");
        assertThat(first.score1()).isEqualTo(7);
        assertThat(first.team2().name()).isEqualTo("Dickinson St");
        assertThat(first.score2()).isEqualTo(17);
        assertThat(first.homeTeam()).isEqualTo(first.team2());
        assertThat(first.date()).isEqualTo(LocalDate.of(2015, 8, 22));
        assertThat(league.games()).anyMatch(g -> g.homeTeam() == null);
    }
}
