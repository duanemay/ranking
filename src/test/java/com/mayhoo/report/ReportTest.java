package com.mayhoo.report;

import com.mayhoo.data.DbDataLoader;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class ReportTest
{
    private static League league;

    @BeforeClass
    public static void setup() throws IOException
    {
        DbDataLoader dataLoader = new DbDataLoader();
        league = dataLoader.loadLeague();
    }

    @Test
    public void shouldCreateReport() throws IOException
    {
        Team minnesota = league.getTeam(16);
        minnesota.setAverageMarginPercent(0.844);
        minnesota.setRoundRobinEquivalent(0.817);

        ReportFormatter reportFormatter = new ReportFormatter(league);
        String report = reportFormatter.format();
        String[] lines = report.split("\n");

        assertNotNull(report);
        System.out.println(report);

        assertTrue(lines[0].contains("FINAL 1998 NFL STANDINGS"));
        assertTrue(lines[1].contains("251 GAMES"));
        assertTrue(lines[1].contains("30 TEAMS"));
        assertTrue(report.contains("Denver"));
        assertTrue(report.contains("Detroit"));

        String expectedMinnesotaLine = "    2 Minnesota         NC Cent   63.37  0.844  0.817 624 347 16  2 0";
        String minnesotaLine = lines[7];
        assertTrue(minnesotaLine.contains("Minnesota"));
        assertEquals(expectedMinnesotaLine, minnesotaLine);
    }
}