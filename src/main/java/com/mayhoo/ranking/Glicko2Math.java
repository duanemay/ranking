package com.mayhoo.ranking;

import java.util.List;

/**
 * One rating period of Glicko-2, on the Glicko-2 scale (mu = (rating - 1500) / 173.7178, phi = deviation / 173.7178).
 *
 * @link <a href="http://www.glicko.net/glicko/glicko2.pdf">Example of the Glicko-2 system, Mark Glickman</a>
 */
final class Glicko2Math {
    static final double SCALE = 173.7178;
    private static final double CONVERGED = 1e-6;

    private Glicko2Math() {
    }

    /** A team's rating, deviation and volatility on the Glicko-2 scale. */
    record State(double mu, double phi, double sigma) {
        static State fromRating(double rating, double deviation, double volatility) {
            return new State((rating - 1500) / SCALE, deviation / SCALE, volatility);
        }

        double rating() {
            return mu * SCALE + 1500;
        }

        double deviation() {
            return phi * SCALE;
        }
    }

    /**
     * One game in the period, seen by the team being rated.
     *
     * @param opponentMu  the opponent's mu at the start of the period, plus any home edge in the opponent's favor
     *                    minus any home edge in the team's favor
     * @param opponentPhi the opponent's phi at the start of the period
     * @param score       1 for a win, 0.5 for a tie, 0 for a loss
     */
    record Result(double opponentMu, double opponentPhi, double score) {
    }

    static double g(double phi) {
        return 1 / Math.sqrt(1 + 3 * phi * phi / (Math.PI * Math.PI));
    }

    static double expected(double mu, double opponentMu, double opponentPhi) {
        return 1 / (1 + Math.exp(-g(opponentPhi) * (mu - opponentMu)));
    }

    /** A team that didn't play this period: only the deviation grows. */
    static State idle(State state) {
        return new State(state.mu(), Math.sqrt(state.phi() * state.phi() + state.sigma() * state.sigma()), state.sigma());
    }

    /** The team's state after one period with these games; {@code tau} limits how fast volatility moves. */
    static State update(State state, List<Result> results, double tau) {
        if (results.isEmpty()) {
            return idle(state);
        }
        double mu = state.mu();
        double phi = state.phi();
        double sigma = state.sigma();

        double inverseV = 0;
        double sum = 0;
        for (Result r : results) {
            double g = g(r.opponentPhi());
            double e = expected(mu, r.opponentMu(), r.opponentPhi());
            inverseV += g * g * e * (1 - e);
            sum += g * (r.score() - e);
        }
        double v = 1 / inverseV;
        double delta = v * sum;

        // New volatility: the Illinois algorithm from step 5 of Glickman's paper.
        double a = Math.log(sigma * sigma);
        double phi2 = phi * phi;
        double delta2 = delta * delta;
        java.util.function.DoubleUnaryOperator f = x -> {
            double ex = Math.exp(x);
            double d = phi2 + v + ex;
            return ex * (delta2 - phi2 - v - ex) / (2 * d * d) - (x - a) / (tau * tau);
        };
        double bigA = a;
        double bigB;
        if (delta2 > phi2 + v) {
            bigB = Math.log(delta2 - phi2 - v);
        } else {
            int k = 1;
            while (f.applyAsDouble(a - k * tau) < 0) {
                k++;
            }
            bigB = a - k * tau;
        }
        double fA = f.applyAsDouble(bigA);
        double fB = f.applyAsDouble(bigB);
        while (Math.abs(bigB - bigA) > CONVERGED) {
            double c = bigA + (bigA - bigB) * fA / (fB - fA);
            double fC = f.applyAsDouble(c);
            if (fC * fB <= 0) {
                bigA = bigB;
                fA = fB;
            } else {
                fA = fA / 2;
            }
            bigB = c;
            fB = fC;
        }
        double newSigma = Math.exp(bigA / 2);

        double phiStar = Math.sqrt(phi2 + newSigma * newSigma);
        double newPhi = 1 / Math.sqrt(1 / (phiStar * phiStar) + 1 / v);
        double newMu = mu + newPhi * newPhi * sum;
        return new State(newMu, newPhi, newSigma);
    }
}
