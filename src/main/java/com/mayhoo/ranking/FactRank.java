package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Translated by Duane May from code by DAVID ROTHMAN, 11/9/90
 * MAXIMUM LIKELIHOOD ESTIMATES OF LOGITS
 *
 * @link <a href="http://homepages.cae.wisc.edu/~dwilson/rsfc/rate/rothman.html">rothman</a>
 */

@Slf4j
public class FactRank implements RankingAlgorithm {
    private static final double FAC = 1.813799364234218d / 15d;
    private final League league;
    private int numberIterations = 99;

    public FactRank(League league) {
        this.league = league;
    }

    @Override
    public String getName() {
        return "REWRITE OF FOUNDATION FOR THE ANALYSIS OF COMPETITIONS AND TOURNAMENTS";
    }

    @Override
    public void setNumberIterations(int numberIterations) {
        this.numberIterations = numberIterations;
    }

    @Override
    @SuppressWarnings("java:S3776") // Known Cognitive Complexity
    public void calc() throws IOException {
        List<Game> games = league.getGames();
        List<Team> teams = league.getTeams();

        int numTeams = teams.size();

        // fill games By team
        Map<Team, List<Game>> gamesByTeam = new HashMap<>();
        for (Game game : games) {
            Team team1 = game.getTeam1();
            List<Game> gameList = getGameList(gamesByTeam, team1);
            gameList.add(game);

            Team team2 = game.getTeam2();
            gameList = getGameList(gamesByTeam, team2);
            gameList.add(game);
        }

        // Set Initial ratings values
        Map<Team, Double> ratings = new HashMap<>();
        for (Team team : teams) {
            double wins = team.getWins();
            double teamNumberGames = wins + team.getLoses();

            double rating = (1d + wins) / (2 + teamNumberGames);
            ratings.put(team, rating);
        }

        // iterate on corrections
        for (int iteration = 0; iteration < numberIterations; iteration++) {

            Map<Team, Double> newRatings = new HashMap<>();

            double sumOfNewRatings = 0;
            double minNewRating = Double.MAX_VALUE;
            for (Team team : teams) {
                double wins = team.getWins();
                double loses = team.getLoses();
                double teamWinsMinusLoses = wins - loses;
                double teamNumberGames = wins + loses;

                double correction = teamWinsMinusLoses / 2;
                List<Game> gameList = getGameList(gamesByTeam, team);
                for (Game game : gameList) {
                    double r = .5d;
                    boolean won = true;
                    Team opponent = game.getTeam2();
                    int delta = game.getScore1() - game.getScore2();
                    if (delta < 0) {
                        won = false;
                    } else if (delta == 0) {
                        r = .25d;
                    }

                    if (team == opponent) {
                        opponent = game.getTeam1();
                        won = !won;
                        delta = -delta;
                    }

                    double grade = r + 0.5d / (1d + Math.exp(FAC * delta));
                    if (!won) {
                        grade = 1 - grade;
                    }

                    double opponentRating = ratings.get(opponent);
                    correction += (grade * opponentRating);
                }

                double newRating = (1d + correction) / (2 + teamNumberGames);
                sumOfNewRatings += newRating;
                minNewRating = Math.min(newRating, minNewRating);
                newRatings.put(team, newRating);
            }

            // normalize
            if (minNewRating < 0) {
                sumOfNewRatings += Math.abs(minNewRating) * numTeams;
            }
            for (Team team : teams) {
                double newRating = newRatings.get(team);
                if (minNewRating < 0) {
                    newRating += Math.abs(minNewRating);
                }
                @SuppressWarnings("java:S3518") // sumOfNewRatings shouldn't be 0
                double scaledRating = (newRating / sumOfNewRatings) * 10000;
                newRatings.put(team, scaledRating);
            }

            ratings = newRatings;
        }

        // set final values into team object
        for (Team team : teams) {
            double logit = ratings.get(team);
            log.trace(team.getName() + " - " + logit);
            team.setLogit(logit);
        }
    }

    private List<Game> getGameList(Map<Team, List<Game>> gamesByTeam, Team team) {
        return gamesByTeam.computeIfAbsent(team, k -> new ArrayList<>());
    }
}