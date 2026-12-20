package com.mayhoo.ranking;

import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import lombok.Builder;

import java.util.HashMap;
import java.util.Map;

/**
 * David Rothman's FACT (Foundation for the Analysis of Competitions and Tournaments), a published college football
 * ranking the BCS used from 1999 to 2001.
 * <p>
 * FACT is Bradley-Terry where each win is graded by its margin on a logistic curve, 1.81 logits per 15 points: a close
 * win counts about 0.75 of a win and a blowout nearly a whole one. This version adds a pull toward average and a home
 * edge. Ratings are on Rothman's points scale (ln(strength) × 15 / 1.81), with 0 as average. A game without a score
 * counts a win as a whole win, which makes FACT plain Bradley-Terry there.
 *
 * @link <a href="https://en.wikipedia.org/wiki/David_Rothman_(statistician)">David Rothman (statistician)</a>
 */
@Builder
public final class RothmanFactRank implements RankingAlgorithm {
    @Builder.Default
    private final double priorGames = 2;
    @Builder.Default
    private final int maxIterations = 10_000;
    /** The home edge in points; null (the default) estimates it when any game has a home team. */
    private final Double homeAdvantage;

    @Override
    public String name() {
        return "Rothman's FACT";
    }

    @Override
    public Ranking rank(League league) {
        double scale = BradleyTerryRank.FACT_SCALE;
        BradleyTerryRank.Fit fit = BradleyTerryRank.builder()
                .priorGames(priorGames)
                .maxIterations(maxIterations)
                .homeAdvantage(homeAdvantage == null ? null : homeAdvantage * scale)
                .marginGrades(true)
                .build()
                .fit(league);
        Map<Team, Double> values = new HashMap<>();
        Map<Team, Map<String, Double>> details = new HashMap<>();
        fit.strengths().forEach((team, strength) -> {
            values.put(team, Math.log(strength) / scale);
            details.put(team, Map.of(BradleyTerryRank.STRENGTH, strength));
        });
        return Ranking.of(name(), values, Map.of(), details, WinModel.logistic(WinModel.Kind.NATIVE, scale, fit.homeLogit()),
                Map.of(Ranking.HOME_ADVANTAGE, fit.homeLogit() / scale, Ranking.AVERAGE, 0d));
    }
}
