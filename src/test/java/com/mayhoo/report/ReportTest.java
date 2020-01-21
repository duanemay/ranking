package com.mayhoo.report;

import com.mayhoo.data.NflDataLoader;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

public class ReportTest {
    private League league;

    @BeforeEach
    public void setup() throws IOException {
        NflDataLoader dataLoader = new NflDataLoader();
        league = dataLoader.loadLeague();
    }

    @Test
    public void shouldCreateReport() {
        Team minnesota = league.getTeams().get(16);
        minnesota.setAverageMarginPercent(0.844);
        minnesota.setRoundRobinEquivalent(0.817);

        ReportFormatter reportFormatter = new ReportFormatter(league);
        String report = reportFormatter.format();
        String[] lines = report.split("\n");

        assertThat(report).isNotNull();
        System.out.println(report);

        assertThat(lines[0].contains("FINAL 1998 NFL STANDINGS")).isTrue();
        assertThat(lines[1].contains("251 GAMES")).isTrue();
        assertThat(lines[1].contains("30 TEAMS")).isTrue();
        assertThat(report.contains("Denver")).isTrue();
        assertThat(report.contains("Detroit")).isTrue();

        String expectedMinnesotaLine = "    2 Minnesota         NC Cent   63.37  0.844  0.817 624 347 16  2 0";
        String minnesotaLine = lines[7];
        assertThat(minnesotaLine.contains("Minnesota")).isTrue();
        assertThat(minnesotaLine).isEqualTo(expectedMinnesotaLine);
    }
}