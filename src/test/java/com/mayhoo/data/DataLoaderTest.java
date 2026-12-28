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

    @Test
    void loadsNflSeasonsWithDatesHomeTeamsAndNeutralSites() throws IOException {
        League league = new NflverseLoader().loadSeason(2024);
        assertThat(league.teams()).hasSize(32);
        assertThat(league.games()).hasSize(285);
        Game first = league.games().getFirst();
        assertThat(first.team1().name()).isEqualTo("BAL");
        assertThat(first.score1()).isEqualTo(20);
        assertThat(first.team2().name()).isEqualTo("KC");
        assertThat(first.score2()).isEqualTo(27);
        assertThat(first.homeTeam()).isEqualTo(first.team2());
        assertThat(first.date()).isEqualTo(LocalDate.of(2024, 9, 5));
        assertThat(league.games()).filteredOn(g -> g.homeTeam() == null).hasSize(7);

        assertThat(new NflverseLoader().loadSeason(2024, false).games()).hasSize(272);
        assertThat(new NflverseLoader().loadSeason(2016).games()).anyMatch(Game::isTie);
        assertThat(new NflverseLoader().loadSeason(2023).games()).hasSize(285);
    }

    @Test
    void ranksThe2015FbsSeasonLikeTheReadmeSays() throws IOException {
        java.util.Set<String> fbs = new java.util.HashSet<>(java.nio.file.Files.readAllLines(
                java.nio.file.Path.of(ClassLoader.getSystemResource("fbs2015.txt").getPath())));
        assertThat(fbs).hasSize(128);
        League all = new CollegeFootballLoader().loadLeague();
        League league = League.builder().title("2015 FBS")
                .games(all.games().stream()
                        .filter(g -> fbs.contains(g.team1().name()) && fbs.contains(g.team2().name()))
                        .toList())
                .build();
        assertThat(league.games()).hasSize(708);
        assertThat(league.teams()).hasSize(128);
        assertThat(com.mayhoo.ranking.BradleyTerryRank.builder().build().rank(league).ratings().subList(0, 5))
                .extracting(r -> r.team().name())
                .containsExactly("Clemson", "Iowa", "Alabama", "Oklahoma", "Michigan St");
    }
}
