package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Glicko ratings for head-to-head results with no scores: only win, loss or tie (a tie scores half).
 * <p>
 * Every team starts at {@value #START_RATING} with a deviation of {@value #START_DEVIATION}, which means
 * "unknown". The deviation (the ±) shrinks as a team plays more games, so a small ± is a ranking you can
 * trust and a large one is still a guess.
 * <p>
 * Glicko normally takes games in the order they were played. A tally sheet only has totals, so every game is
 * treated as part of one rating period, and the period is solved again with the opponents' new ratings until
 * nothing moves. The order of the games doesn't matter.
 * <p>
 * {@link Team#getLogit()} is set to the rating.
 *
 * @link <a href="http://www.glicko.net/glicko/glicko.pdf">The Glicko system, Mark Glickman</a>
 */
// Teams are map keys by identity: Team.equals and hashCode change when its record or logit changes.
public class GlickoRank implements RankingAlgorithm {
    public static final double START_RATING = 1500;
    public static final double START_DEVIATION = 350;
    private static final double Q = Math.log(10) / 400;
    private static final double CONVERGED = 1e-7;

    private final League league;
    private int numberIterations = 1_000;
    private Map<Team, Double> ratings = new IdentityHashMap<>();
    private Map<Team, Double> deviations = new IdentityHashMap<>();

    public GlickoRank(League league) {
        this.league = league;
    }

    @Override
    public String getName() {
        return "     GLICKO RATING (ALL GAMES AS ONE PERIOD)";
    }

    /** Most passes before giving up on convergence. */
    @Override
    public void setNumberIterations(int numberIterations) {
        this.numberIterations = numberIterations;
    }

    @Override
    public void calc() {
        List<Team> teams = league.getTeams();
        Map<Team, List<Result>> results = new IdentityHashMap<>();
        teams.forEach(t -> results.put(t, new ArrayList<>()));
        for (Game game : league.getGames()) {
            double score1 = game.isTie() ? 0.5 : game.getScore1() > game.getScore2() ? 1 : 0;
            results.get(game.getTeam1()).add(new Result(game.getTeam2(), score1));
            results.get(game.getTeam2()).add(new Result(game.getTeam1(), 1 - score1));
        }

        Map<Team, Double> rating = new IdentityHashMap<>();
        Map<Team, Double> deviation = new IdentityHashMap<>();
        teams.forEach(t -> {
            rating.put(t, START_RATING);
            deviation.put(t, START_DEVIATION);
        });

        for (int iteration = 0; iteration < numberIterations; iteration++) {
            Map<Team, Double> nextRating = new IdentityHashMap<>();
            Map<Team, Double> nextDeviation = new IdentityHashMap<>();
            double biggestChange = 0;
            for (Team team : teams) {
                double r = rating.get(team);
                double inverseD2 = 0;
                double sum = 0;
                for (Result result : results.get(team)) {
                    // Every opponent is still at its start-of-period deviation: the games of this period
                    // don't count twice by shrinking the opponents' ± first.
                    double g = g(START_DEVIATION);
                    double e = expected(r, rating.get(result.opponent()), g);
                    inverseD2 += g * g * e * (1 - e);
                    sum += g * (result.score() - e);
                }
                inverseD2 *= Q * Q;
                double precision = 1 / (START_DEVIATION * START_DEVIATION) + inverseD2;
                double solved = START_RATING + Q / precision * sum;
                // Half steps keep strong and weak teams from pushing each other back and forth.
                double updated = (r + solved) / 2;
                nextRating.put(team, updated);
                nextDeviation.put(team, Math.sqrt(1 / precision));
                biggestChange = Math.max(biggestChange, Math.abs(updated - r));
            }
            rating.putAll(nextRating);
            deviation.putAll(nextDeviation);
            if (biggestChange < CONVERGED) {
                break;
            }
        }

        ratings = rating;
        deviations = deviation;
        for (Team team : teams) {
            team.setLogit(ratings.get(team));
        }
    }

    private static double g(double deviation) {
        return 1 / Math.sqrt(1 + 3 * Q * Q * deviation * deviation / (Math.PI * Math.PI));
    }

    private static double expected(double rating, double opponentRating, double g) {
        return 1 / (1 + Math.pow(10, -g * (rating - opponentRating) / 400));
    }

    public double getRating(Team team) {
        return ratings.getOrDefault(team, START_RATING);
    }

    /** The ±: about two thirds of the time the true rating is within one deviation. */
    public double getDeviation(Team team) {
        return deviations.getOrDefault(team, START_DEVIATION);
    }

    private record Result(Team opponent, double score) {
    }
}
