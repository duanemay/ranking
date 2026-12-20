package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import lombok.Builder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Glicko ratings with the whole season as one rating period, for results with no order.
 * <p>
 * Every team starts at {@value #START_RATING} ± {@value #START_DEVIATION}, which means "unknown". The ± shrinks as a
 * team plays more games, so a small ± is a ranking you can trust. Because the games have no order, the period is
 * solved again with the opponents' new ratings until nothing moves. Only wins, losses and ties count. For games in
 * date order, use {@link Glicko2Rank}.
 *
 * @link <a href="http://www.glicko.net/glicko/glicko.pdf">The Glicko system, Mark Glickman</a>
 */
@Builder
public final class GlickoRank implements RankingAlgorithm {
    public static final double START_RATING = 1500;
    public static final double START_DEVIATION = 350;
    static final double Q = Math.log(10) / 400;
    private static final double CONVERGED = 1e-7;

    @Builder.Default
    private final int maxIterations = 1_000;
    /** The home edge in rating points; 0 by default. */
    @Builder.Default
    private final double homeAdvantage = 0;

    @Override
    public String name() {
        return "Glicko";
    }

    @Override
    public Ranking rank(League league) {
        List<Team> teams = league.teams();
        Map<Team, List<Result>> results = new HashMap<>();
        teams.forEach(t -> results.put(t, new ArrayList<>()));
        for (Game game : league.games()) {
            results.get(game.team1()).add(new Result(game.team2(), game.resultFor(game.team1()), game.homeSideFor(game.team1())));
            results.get(game.team2()).add(new Result(game.team1(), game.resultFor(game.team2()), game.homeSideFor(game.team2())));
        }
        Map<Team, Double> rating = new HashMap<>();
        Map<Team, Double> deviation = new HashMap<>();
        teams.forEach(t -> {
            rating.put(t, START_RATING);
            deviation.put(t, START_DEVIATION);
        });
        for (int iteration = 0; iteration < maxIterations; iteration++) {
            Map<Team, Double> nextRating = new HashMap<>();
            double biggestChange = 0;
            for (Team team : teams) {
                double r = rating.get(team);
                double inverseD2 = 0;
                double sum = 0;
                for (Result result : results.get(team)) {
                    // Opponents stay at their start-of-period ±, so this period's games don't count twice.
                    double g = g(START_DEVIATION);
                    double e = expected(r + result.homeSide() * homeAdvantage, rating.get(result.opponent()), g);
                    inverseD2 += g * g * e * (1 - e);
                    sum += g * (result.score() - e);
                }
                inverseD2 *= Q * Q;
                double precision = 1 / (START_DEVIATION * START_DEVIATION) + inverseD2;
                double solved = START_RATING + Q / precision * sum;
                // Half steps keep strong and weak teams from pushing each other back and forth.
                double updated = (r + solved) / 2;
                nextRating.put(team, updated);
                deviation.put(team, Math.sqrt(1 / precision));
                biggestChange = Math.max(biggestChange, Math.abs(updated - r));
            }
            rating.putAll(nextRating);
            if (biggestChange < CONVERGED) {
                break;
            }
        }
        return Ranking.of(name(), rating, deviation, Map.of(), new GlickoWinModel(homeAdvantage),
                Map.of(Ranking.HOME_ADVANTAGE, homeAdvantage, Ranking.AVERAGE, START_RATING));
    }

    static double g(double deviation) {
        return 1 / Math.sqrt(1 + 3 * Q * Q * deviation * deviation / (Math.PI * Math.PI));
    }

    static double expected(double rating, double opponentRating, double g) {
        return 1 / (1 + Math.pow(10, -g * (rating - opponentRating) / 400));
    }

    private record Result(Team opponent, double score, int homeSide) {
    }

    /** Glickman's chance of a win, using both teams' ±: g(√(RD1² + RD2²)). */
    record GlickoWinModel(double homeAdvantage) implements WinModel {
        @Override
        public Kind kind() {
            return Kind.NATIVE;
        }

        @Override
        public double probability(Rating team, Rating opponent, int homeSide) {
            double d1 = team.deviation().orElse(0);
            double d2 = opponent.deviation().orElse(0);
            return expected(team.value() + homeSide * homeAdvantage, opponent.value(), g(Math.sqrt(d1 * d1 + d2 * d2)));
        }
    }
}
