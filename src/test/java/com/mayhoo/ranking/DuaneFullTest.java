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

class DuaneFullTest {
    private League league;

    @BeforeEach
    public void setup() throws IOException {
        NflDataLoader dataLoader = new NflDataLoader();
        league = dataLoader.loadLeague();
    }

    @Test
    void shouldCalculateTopFive() throws IOException {
        RankingAlgorithm ranker = new DuaneRank(league);
        ranker.calc();

        ReportFormatter reportFormatter = new ReportFormatter(league);
        reportFormatter.setRankingAlgorithm(ranker);
        String report = reportFormatter.format();
        System.out.println(report);

        List<Team> teams = league.getTeams();
        teams.sort(Team.byLogit);
        assertThat(teams)
                .extracting("name")
                .containsSubsequence("Denver", "New York Jets", "Atlanta", "Minnesota", "San Francisco");
    }
}