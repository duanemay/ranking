package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class ColleyRankTest
{
    public static final double ERROR = 0.001;
    private static League league;
    Team winners;
    Team losers;
    Team tied;

    @Before
    public void setup() throws IOException
    {
        league = new League();
    }

    @Test
    public void twoTeamsNoGames() throws IOException
    {
        setup2Teams();

        ColleyRank ranker = new ColleyRank(league);
        ranker.calc();
        assertEquals(.5, winners.getLogit(), ERROR);
        assertEquals(.5, losers.getLogit(), ERROR);
    }

    private void setup2Teams()
    {
        winners = new Team();
        winners.setName("Winners");
        league.addTeam(winners);

        losers = new Team();
        losers.setName("Losers");
        league.addTeam(losers);
    }

    @Test
    public void testInitialRankings() throws IOException
    {
        setup2Teams();
        setupGame1();

        ColleyRank ranker = new ColleyRank(league);
        ranker.setNumberIterations(0);
        ranker.calc();
        assertEquals(.666, winners.getLogit(), ERROR);
        assertEquals(.333, losers.getLogit(), ERROR);

        ranker.setNumberIterations(1);
        ranker.calc();
        assertEquals(.611, winners.getLogit(), ERROR);
        assertEquals(.388, losers.getLogit(), ERROR);

        ranker.setNumberIterations(2);
        ranker.calc();
        assertEquals(.629, winners.getLogit(), ERROR);
        assertEquals(.370, losers.getLogit(), ERROR);
    }

    private void setupGame1()
    {
        Game game = new Game();
        game.setTeam1(winners);
        game.setTeam2(losers);
        game.setScore1(10);
        game.setScore2(0);
        league.addGame(game);
    }

    @Test
    public void twoTeamsOneGame() throws IOException
    {
        setup2Teams();
        setupGame1();

        ColleyRank ranker = new ColleyRank(league);
        ranker.calc();
        assertEquals(.625, winners.getLogit(), ERROR);
        assertEquals(.375, losers.getLogit(), ERROR);
    }

    @Test
    public void threeTeamsOneWinEach() throws IOException
    {
        setup2Teams();
        setupGame1();
        setup3rdTeam();
        setup2MoreGames();

        ColleyRank ranker = new ColleyRank(league);
        ranker.calc();
        assertEquals(.5, winners.getLogit(), ERROR);
        assertEquals(.5, losers.getLogit(), ERROR);
        assertEquals(.5, tied.getLogit(), ERROR);
    }

    private void setup3rdTeam()
    {
        tied = new Team();
        tied.setName("Tied com.mayhoo.model.Team");
        league.addTeam(tied);
    }

    private void setup2MoreGames()
    {
        Game game1 = new Game();
        game1.setTeam1(losers);
        game1.setTeam2(tied);
        game1.setScore1(3);
        game1.setScore2(0);
        league.addGame(game1);

        Game game2 = new Game();
        game2.setTeam1(tied);
        game2.setTeam2(winners);
        game2.setScore1(1);
        game2.setScore2(0);
        league.addGame(game2);
    }
}