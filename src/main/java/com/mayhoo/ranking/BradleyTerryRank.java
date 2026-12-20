package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import lombok.Builder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Bradley-Terry model: each team has a strength, and the chance that A beats B is strength(A) / (strength(A) +
 * strength(B)).
 * <p>
 * The strengths are the ones that best explain every game at once, found by Hunter's MM steps, so beating a strong
 * team counts for more than beating a weak one. A tie counts as half a win for each side. Every team also plays
 * {@code priorGames} games against an average team (strength 1), winning half; that pull keeps a team with one win
 * from jumping to the top and gives unbeaten and winless teams a finite strength.
 * <p>
 * At home a team's strength is multiplied by a home factor, estimated from the games unless set. With
 * {@code marginGrades}, a game with a score counts a win by its margin, from 0.75 for a close win to 1 for a blowout,
 * as in Rothman's FACT. The rating is ln(strength): 0 is average, and a gap of 1 is odds of e to 1.
 *
 * @link <a href="https://en.wikipedia.org/wiki/Bradley%E2%80%93Terry_model">Bradley-Terry model</a>
 * @link <a href="https://doi.org/10.1214/aos/1079120141">Hunter, "MM algorithms for generalized Bradley-Terry models"</a>
 */
@Builder
public final class BradleyTerryRank implements RankingAlgorithm {
    /** {@link Rating#details()} key: the team's strength, where 1 is average. */
    public static final String STRENGTH = "strength";
    /** Logits per point in Rothman's margin grade: 1.8138 (π / √3) per 15 points. */
    static final double FACT_SCALE = 1.813799364234218 / 15;
    private static final double CONVERGED = 1e-10;

    /** Games each team plays against an average team, half of them won; 0 turns the pull off. 2 by default. */
    @Builder.Default
    private final double priorGames = 2;
    /** Most MM passes. */
    @Builder.Default
    private final int maxIterations = 10_000;
    /** The home edge as a logit (ln of the home factor); null (the default) estimates it when any game has a home team. */
    private final Double homeAdvantage;
    /** Grade wins by their margin, as Rothman's FACT does; off by default. Games without a score count a win as 1. */
    @Builder.Default
    private final boolean marginGrades = false;

    @Override
    public String name() {
        return marginGrades ? "Bradley-Terry with margin grades" : "Bradley-Terry";
    }

    @Override
    public Ranking rank(League league) {
        Fit fit = fit(league);
        Map<Team, Double> values = new HashMap<>();
        Map<Team, Map<String, Double>> details = new HashMap<>();
        fit.strengths.forEach((team, strength) -> {
            values.put(team, Math.log(strength));
            details.put(team, Map.of(STRENGTH, strength));
        });
        return Ranking.of(name(), values, Map.of(), details, WinModel.logistic(WinModel.Kind.NATIVE, 1, fit.homeLogit),
                Map.of(Ranking.HOME_ADVANTAGE, fit.homeLogit, Ranking.AVERAGE, 0d));
    }

    record Fit(Map<Team, Double> strengths, double homeLogit) {
    }

    Fit fit(League league) {
        if (!Double.isFinite(priorGames) || priorGames < 0) {
            throw new IllegalArgumentException("Prior games must be 0 or more, not " + priorGames);
        }
        List<Team> teams = league.teams();
        List<Game> games = league.games();
        Map<Team, Double> wins = new HashMap<>();
        teams.forEach(t -> wins.put(t, priorGames / 2));
        double homeWins = 1; // one pretend home win and one home loss keep the home factor finite
        double[] grades = new double[games.size()];
        for (int g = 0; g < games.size(); g++) {
            Game game = games.get(g);
            double grade1 = grade(game);
            grades[g] = grade1;
            wins.merge(game.team1(), grade1, Double::sum);
            wins.merge(game.team2(), 1 - grade1, Double::sum);
            int side = game.homeSideFor(game.team1());
            if (side != 0) {
                homeWins += side > 0 ? grade1 : 1 - grade1;
            }
        }
        boolean estimateHome = homeAdvantage == null && games.stream().anyMatch(g -> g.homeTeam() != null);
        double theta = homeAdvantage == null ? 1 : Math.exp(homeAdvantage);

        Map<Team, Double> strength = new HashMap<>();
        teams.forEach(t -> strength.put(t, 1d));
        for (int iteration = 0; iteration < maxIterations; iteration++) {
            Map<Team, Double> denominators = new HashMap<>();
            teams.forEach(t -> denominators.put(t, priorGames / (strength.get(t) + 1)));
            double homeDenominator = 2 / (theta + 1);
            for (Game game : games) {
                double s1 = strength.get(game.team1());
                double s2 = strength.get(game.team2());
                int side = game.homeSideFor(game.team1());
                double f1 = side > 0 ? theta : 1;
                double f2 = side < 0 ? theta : 1;
                double total = f1 * s1 + f2 * s2;
                denominators.merge(game.team1(), f1 / total, Double::sum);
                denominators.merge(game.team2(), f2 / total, Double::sum);
                if (side != 0) {
                    homeDenominator += (side > 0 ? s1 : s2) / total;
                }
            }
            double biggestChange = 0;
            for (Team team : teams) {
                double denominator = denominators.get(team);
                double old = strength.get(team);
                double updated = denominator == 0 || wins.get(team) == 0 ? (priorGames == 0 ? 1e-300 : 1) : wins.get(team) / denominator;
                strength.put(team, updated);
                biggestChange = Math.max(biggestChange, Math.abs(Math.log(updated) - Math.log(old)));
            }
            if (priorGames == 0) {
                normalize(strength);
            }
            if (estimateHome) {
                double updated = homeWins / homeDenominator;
                biggestChange = Math.max(biggestChange, Math.abs(Math.log(updated) - Math.log(theta)));
                theta = updated;
            }
            if (biggestChange < CONVERGED) {
                break;
            }
        }
        return new Fit(strength, Math.log(theta));
    }

    /** team1's share of the game: 1, 0.5 or 0, or Rothman's margin grade when on and the game has a score. */
    double grade(Game game) {
        if (!marginGrades || !game.scored() || game.isTie()) {
            return game.resultFor(game.team1());
        }
        int margin = Math.abs(game.score1() - game.score2());
        double winner = 0.5 + 0.5 / (1 + Math.exp(-FACT_SCALE * margin));
        return game.score1() > game.score2() ? winner : 1 - winner;
    }

    private static void normalize(Map<Team, Double> strength) {
        double logMean = strength.values().stream().mapToDouble(Math::log).average().orElse(0);
        strength.replaceAll((t, s) -> s / Math.exp(logMean));
    }
}
