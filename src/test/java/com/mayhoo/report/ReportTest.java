package com.mayhoo.report;

import com.mayhoo.data.NflDataLoader;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class ReportTest {
    private League league;

    @BeforeEach
    public void setup() throws IOException {
        NflDataLoader dataLoader = new NflDataLoader();
        league = dataLoader.loadLeague();
    }

    @Test
    void shouldCreateReport() {
        Team newEngland = league.getTeams().get(16);
        newEngland.setAverageMarginPercent(0.844);
        newEngland.setRoundRobinEquivalent(0.817);

        ReportFormatter reportFormatter = new ReportFormatter(league);
        String report = reportFormatter.format();
        String[] lines = report.split("\n");

        assertThat(report).isNotNull();
        System.out.println(report);

        assertThat(lines[0])
                .contains("NFL STANDINGS");
        assertThat(lines[1])
                .contains("251 GAMES")
                .contains("30 TEAMS");
        assertThat(report)
                .contains("Denver", "Detroit");

        String expectedNewEnglandLine = "   17 New England                       0.00  0.844  0.817 347 354  9  8 0";
        String newEnglandLine = lines[22];
        assertThat(newEnglandLine)
                .contains("New England")
                .isEqualTo(expectedNewEnglandLine);
    }
}