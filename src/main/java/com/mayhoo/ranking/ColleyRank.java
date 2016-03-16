package com.mayhoo.ranking; /**
 * Translated by Duane May from code by DAVID ROTHMAN, 11/9/90
 * MAXIMUM LIKELIHOOD ESTIMATES OF LOGITS
 *
 * @link http://www.colleyrankings.com/
 */

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ColleyRank implements RankingAlgorithm
{
    private int numberIterations = 99;
    private League league;

    public ColleyRank(League league)
    {
        this.league = league;
    }

    @Override
    public String getName()
    {
        return "     DUANE'S VERSION OF THE COLLEY RANKING ALGORITHM";
    }

    @Override
    public void setNumberIterations(int numberIterations)
    {
        this.numberIterations = numberIterations;
    }

    @Override
    public void calc() throws IOException
    {
        List<Game> games = league.getGames();
        List<Team> teams = league.getTeams();

        int numGames = games.size();
        int numTeams = teams.size();

        // fill games By team
        Map<Team, List<Game>> gamesByTeam = new HashMap<>();
        for (Game game : games)
        {
            Team team1 = game.getTeam1();
            List<Game> gameList = getGameList(gamesByTeam, team1);
            gameList.add(game);

            Team team2 = game.getTeam2();
            gameList = getGameList(gamesByTeam, team2);
            gameList.add(game);
        }

        // Set Initial ratings values
        Map<Team, Double> ratings = new HashMap<>();
        for (Team team : teams)
        {
            double wins = team.getWins();
            double teamNumberGames = team.getWins() + team.getLoses();

            double rating = (1d + wins) / (2 + teamNumberGames);
            ratings.put(team, rating);
        }

        // iterate on corrections
        for (int iteration = 0; iteration < numberIterations; iteration++)
        {

            Map<Team, Double> newRatings = new HashMap<>();

            for (Team team : teams)
            {
                double wins = team.getWins();
                double loses = team.getLoses();
                double teamWinsMinusLoses = wins - loses;
                double teamNumberGames = wins + loses;

                double correction = teamWinsMinusLoses / 2;
                List<Game> gameList = getGameList(gamesByTeam, team);
                for (Game game : gameList)
                {
                    Team opponent = game.getTeam1();
                    if (team == opponent)
                    {
                        opponent = game.getTeam2();
                    }

                    double opponentRating = ratings.get(opponent);
                    correction += opponentRating;
                }

                double newRating = (1d + correction) / (2 + teamNumberGames);
                newRatings.put(team, newRating);
            }

            ratings = newRatings;
        }

        // set final values into team object
        for (Team team : teams)
        {
            double logit = ratings.get(team);
            team.setLogit(logit);
        }
    }

    private List<Game> getGameList(Map<Team, List<Game>> gamesByTeam, Team team)
    {
        List<Game> gameList = gamesByTeam.get(team);
        if (gameList == null)
        {
            gameList = new ArrayList<>();
            gamesByTeam.put(team, gameList);
        }
        return gameList;
    }
}