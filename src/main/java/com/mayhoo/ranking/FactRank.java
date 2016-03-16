package com.mayhoo.ranking; /**
 * Translated by Duane May from code by DAVID ROTHMAN, 11/9/90
 * MAXIMUM LIKELIHOOD ESTIMATES OF LOGITS
 *
 * @link http://homepages.cae.wisc.edu/~dwilson/rsfc/rate/rothman.html
 */

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FactRank implements RankingAlgorithm
{
    private static double FAC = 1.813799364234218d / 15d;
    private int numberIterations = 99;
    private League league;

    @Override
    public String getName()
    {
        return "REWRITE OF FOUNDATION FOR THE ANALYSIS OF COMPETITIONS AND TOURNAMENTS";
    }

    public FactRank(League league)
    {
        this.league = league;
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

            double sumOfNewRatings = 0;
            double minNewRating = Double.MAX_VALUE;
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
                    double r = .5d;
                    boolean won = true;
                    Team opponent = game.getTeam2();
                    int delta = game.getScore1() - game.getScore2();
                    if ( delta < 0 ) {
                        won = false;
                    } else  if (delta == 0)
                    {
                        r = .25d;
                    }

                    if (team == opponent)
                    {
                        opponent = game.getTeam1();
                        won = !won;
                        delta = -delta;
                    }

                    double grade = r + 0.5d / (1d + Math.exp(FAC * delta));
                    if (!won)
                    {
                        grade = 1 - grade;
                    }

                    grade = 1;
                    double opponentRating = ratings.get(opponent);
                    correction += (grade * opponentRating);
                }

                double newRating = (1d + correction) / (2 + teamNumberGames);
                sumOfNewRatings += newRating;
                minNewRating = (newRating < minNewRating ? newRating : minNewRating);
                newRatings.put(team, newRating);
            }

            // normalize
            if (minNewRating < 0)
            {
                sumOfNewRatings += Math.abs(minNewRating) * numTeams;
            }
            for (Team team : teams)
            {
                double newRating = newRatings.get(team);
                if (minNewRating < 0)
                {
                    newRating += Math.abs(minNewRating);
                }
                double scaledRating = (newRating / sumOfNewRatings) * 10000;
                newRatings.put(team, scaledRating);
            }

            ratings = newRatings;
        }

        // set final values into team object
        for (Team team : teams)
        {
            double logit = ratings.get(team);
            //System.out.println(team.getName() + " - " + logit);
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