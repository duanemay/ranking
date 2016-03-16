package com.mayhoo.model;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

public class GameTest
{
    Team bears;
    Team lions;
    Team cheetahs;
    Game game;

    @Before
    public void setup() throws IOException
    {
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
    public void isTeamInvolved() throws IOException
    {
        assertTrue(game.isTeamInvolved(lions));
        assertTrue(game.isTeamInvolved(bears));
        assertFalse(game.isTeamInvolved(cheetahs));
    }

    @Test
    public void isBetweenTeams() throws IOException
    {
        assertTrue(game.isBetweenTeams(bears, lions));
        assertTrue(game.isBetweenTeams(lions, bears));

        assertFalse(game.isBetweenTeams(cheetahs, lions));
        assertFalse(game.isBetweenTeams(lions, lions));
        assertFalse(game.isBetweenTeams(cheetahs, cheetahs));
    }
}