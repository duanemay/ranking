package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.Team;

import java.util.List;
import java.util.Map;

/** Small statistics helpers shared by the methods. */
final class Stats {
    private Stats() {
    }

    /**
     * The two scores with the home edge taken out: the home team loses half the edge and the visitor gains it.
     * Neither score goes below 0.
     */
    static double[] adjustedScores(Game game, double homeAdvantage) {
        int side = game.homeSideFor(game.team1());
        double s1 = Math.max(0, game.score1() - side * homeAdvantage / 2);
        double s2 = Math.max(0, game.score2() + side * homeAdvantage / 2);
        return new double[]{s1, s2};
    }

    /** The standard normal CDF, by the Abramowitz and Stegun 7.1.26 approximation (error under 1.5e-7). */
    static double normalCdf(double z) {
        double x = Math.abs(z) / Math.sqrt(2);
        double t = 1 / (1 + 0.3275911 * x);
        double erf = 1 - (((((1.061405429 * t - 1.453152027) * t) + 1.421413741) * t - 0.284496736) * t + 0.254829592) * t * Math.exp(-x * x);
        return z >= 0 ? (1 + erf) / 2 : (1 - erf) / 2;
    }

    /**
     * Fits P(team1 wins) = 1 / (1 + e^-(k * (v1 - v2) + h * homeSide)) to the games by penalized maximum likelihood,
     * so methods without a formula of their own can give win chances. Ties count as half a win. A small penalty keeps
     * k finite when the ratings order every game perfectly.
     */
    static WinModel fitLogistic(List<Game> games, Map<Team, Double> values) {
        double mean = values.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double spread = Math.sqrt(values.values().stream().mapToDouble(v -> (v - mean) * (v - mean)).average().orElse(0));
        if (spread == 0 || games.isEmpty()) {
            return WinModel.logistic(WinModel.Kind.FITTED, 0, 0);
        }
        double k = 1;
        double h = 0;
        boolean anyHome = games.stream().anyMatch(g -> g.homeTeam() != null);
        for (int iteration = 0; iteration < 100; iteration++) {
            double gk = -k;
            double gh = -h;
            double hkk = -1;
            double hhh = -1;
            double hkh = 0;
            for (Game game : games) {
                Double v1 = values.get(game.team1());
                Double v2 = values.get(game.team2());
                if (v1 == null || v2 == null) {
                    continue;
                }
                double x = (v1 - v2) / spread;
                int side = game.homeSideFor(game.team1());
                double p = 1 / (1 + Math.exp(-(k * x + h * side)));
                double y = game.resultFor(game.team1());
                double w = p * (1 - p);
                gk += (y - p) * x;
                gh += (y - p) * side;
                hkk -= w * x * x;
                hhh -= w * side * side;
                hkh -= w * x * side;
            }
            double dk;
            double dh;
            if (anyHome) {
                double det = hkk * hhh - hkh * hkh;
                dk = (hhh * gk - hkh * gh) / det;
                dh = (hkk * gh - hkh * gk) / det;
            } else {
                dk = gk / hkk;
                dh = 0;
            }
            k -= dk;
            h -= dh;
            if (Math.abs(dk) + Math.abs(dh) < 1e-10) {
                break;
            }
        }
        return WinModel.logistic(WinModel.Kind.FITTED, k / spread, h);
    }
}
