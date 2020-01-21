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

public class DuaneFullTest {
    private League league;

    @BeforeEach
    public void setup() throws IOException {
        NflDataLoader dataLoader = new NflDataLoader();
        league = dataLoader.loadLeague();
    }

    @Test
    public void shouldCalculateTopFive() throws IOException {
        RankingAlgorithm ranker = new DuaneRank(league);
        ranker.calc();

        ReportFormatter reportFormatter = new ReportFormatter(league);
        reportFormatter.setRankingAlgorithm(ranker);
        String report = reportFormatter.format();
        System.out.println(report);

        List<Team> teams = league.getTeams();
        teams.sort(Team.byLogit);
        assertThat(teams.get(0).getName()).isEqualTo("Atlanta");
        assertThat(teams.get(1).getName()).isEqualTo("Denver");
        assertThat(teams.get(2).getName()).isEqualTo("Miami");
        assertThat(teams.get(3).getName()).isEqualTo("New York Jets");
        assertThat(teams.get(4).getName()).isEqualTo("San Francisco");
    }
}