package com.mayhoo.model;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LeagueTest
{
    Team bears;
    Team lions;
    Team cheetahs;
    Game game;
    League league;

    @Before
    public void setupTeams() throws IOException
    {
        league = new League();

        bears = new Team();
        bears.setName("Bears");
        lions = new Team();
        lions.setName("Lions");
        cheetahs = new Team();
        cheetahs.setName("Cheetahs");

        game = new Game();
        game.setTeam1(bears);
        game.setTeam2(lions);
        game.setScore1(10);
        game.setScore2(20);
    }

    @Test
    public void getTeams() throws IOException
    {
        assertEquals(0, league.getTeams().size());

        league.addTeam(lions);
        assertEquals(1, league.getTeams().size());

        league.addTeam(bears);
        assertEquals(2, league.getTeams().size());

        league.addTeam(lions);
        assertEquals(2, league.getTeams().size());

        assertEquals(lions, league.getTeams().get(0));
        assertEquals(bears, league.getTeams().get(1));
    }

    @Test
    public void addGame() throws IOException
    {
        league.addGame(game);
        assertEquals(1, league.getGames().size());
        assertEquals(10, bears.getPointsFor());
        assertEquals(20, bears.getPointsAgainst());
        assertEquals(20, lions.getPointsFor());
        assertEquals(10, lions.getPointsAgainst());

        league.addGame(game);
        assertEquals(2, league.getGames().size());
        assertEquals(20, bears.getPointsFor());
        assertEquals(40, bears.getPointsAgainst());
        assertEquals(40, lions.getPointsFor());
        assertEquals(20, lions.getPointsAgainst());

        assertEquals(0, bears.getWins());
        assertEquals(2, bears.getLoses());
        assertEquals(2, lions.getWins());
        assertEquals(0, lions.getLoses());
    }

    @Test
    public void getGames() throws IOException
    {
        league.addGame(game);
        assertEquals(1, league.getGames(lions).size());

        league.addGame(game);
        assertEquals(2, league.getGames(bears).size());

        league.addGame(game);
        assertEquals(0, league.getGames(cheetahs).size());
    }
}