package com.mayhoo.ranking;

import com.mayhoo.data.DbDataLoader;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import com.mayhoo.report.ReportFormatter;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class DuaneFullTest
{
    private static League league;

    @BeforeClass
    public static void setup() throws IOException
    {
        DbDataLoader dataLoader = new DbDataLoader();
        league = dataLoader.loadLeague();
    }

    @Test
    public void shouldCalculateTopFive() throws IOException
    {
        RankingAlgorithm ranker = new DuaneRank(league);
        ranker.calc();

        ReportFormatter reportFormatter = new ReportFormatter(league);
        reportFormatter.setRankingAlgorithm(ranker);
        String report = reportFormatter.format();
        System.out.println(report);

        List<Team> teams = league.getTeams();
        teams.sort(Team.byLogit);
        assertEquals("Denver", teams.get(0).getName());
        assertEquals("Minnesota", teams.get(1).getName());
        assertEquals("Atlanta", teams.get(2).getName());
        assertEquals("New York Jets", teams.get(3).getName());
        assertEquals("San Francisco", teams.get(4).getName());
    }
}