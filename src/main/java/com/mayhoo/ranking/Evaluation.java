package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;

import java.util.ArrayList;
import java.util.List;

/**
 * How well a ranking's win chances match a set of games. Games with a team the ranking doesn't know are skipped.
 *
 * @param games      how many games were scored
 * @param accuracy   the share of games the favorite won; a tie, or a game with no favorite, counts half
 * @param logLoss    the average of -ln(the chance given to what happened); lower is better, 0.693 is a coin flip
 * @param brierScore the average squared gap between the chance and what happened; lower is better, 0.25 is a coin flip
 */
public record Evaluation(int games, double accuracy, double logLoss, double brierScore) {
    private static final double SMALLEST = 1e-12;

    public static Evaluation of(Ranking ranking, List<Game> games) {
        int count = 0;
        double correct = 0;
        double logLoss = 0;
        double brier = 0;
        for (Game game : games) {
            if (ranking.find(game.team1()).isEmpty() || ranking.find(game.team2()).isEmpty()) {
                continue;
            }
            double p = Math.clamp(ranking.probability(game), SMALLEST, 1 - SMALLEST);
            double y = game.resultFor(game.team1());
            count++;
            if (p == 0.5 || y == 0.5) {
                correct += 0.5;
            } else if ((p > 0.5) == (y == 1)) {
                correct += 1;
            }
            logLoss -= y * Math.log(p) + (1 - y) * Math.log(1 - p);
            brier += (p - y) * (p - y);
        }
        if (count == 0) {
            return new Evaluation(0, Double.NaN, Double.NaN, Double.NaN);
        }
        return new Evaluation(count, correct / count, logLoss / count, brier / count);
    }

    /**
     * Scores a method on games it hasn't seen: splits the games into {@code folds} groups (every folds-th game), ranks
     * the league without each group in turn and scores the ranking on that group. Fairer than scoring a ranking on
     * the games it was built from, which rewards methods that memorize the season.
     */
    public static Evaluation crossValidated(RankingAlgorithm method, League league, int folds) {
        if (folds < 2) {
            throw new IllegalArgumentException("Cross-validation needs at least 2 folds, not " + folds);
        }
        List<Game> games = league.games();
        int count = 0;
        double correct = 0;
        double logLoss = 0;
        double brier = 0;
        for (int fold = 0; fold < folds; fold++) {
            List<Game> training = new ArrayList<>();
            List<Game> testing = new ArrayList<>();
            for (int g = 0; g < games.size(); g++) {
                (g % folds == fold ? testing : training).add(games.get(g));
            }
            Ranking ranking = method.rank(new League(league.title(), league.teams(), training));
            Evaluation part = of(ranking, testing);
            if (part.games() > 0) {
                count += part.games();
                correct += part.accuracy() * part.games();
                logLoss += part.logLoss() * part.games();
                brier += part.brierScore() * part.games();
            }
        }
        if (count == 0) {
            return new Evaluation(0, Double.NaN, Double.NaN, Double.NaN);
        }
        return new Evaluation(count, correct / count, logLoss / count, brier / count);
    }
}
