package com.mayhoo.ranking;

import com.mayhoo.data.NflDataLoader;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import com.mayhoo.report.ReportFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FactRankTest {
    private League league;

    @BeforeEach
    public void setup() throws IOException {
        NflDataLoader dataLoader = new NflDataLoader();
        league = dataLoader.loadLeague();
    }

    @Test
    void shouldCalculateTopFive() throws IOException {
        List<Team> teams = league.getTeams();
        for (Team team : teams) {
            team.setLogit(0);
        }

        RankingAlgorithm ranker = new FactRank(league);
        ranker.calc();

        ReportFormatter reportFormatter = new ReportFormatter(league);
        reportFormatter.setRankingAlgorithm(ranker);

        String report = reportFormatter.format();
        System.out.println(report);

        teams.sort(Team.byLogit);
        assertThat(teams)
                .extracting("name")
                .containsSubsequence("Denver", "New York Jets", "Atlanta", "Minnesota", "San Francisco");
    }
}