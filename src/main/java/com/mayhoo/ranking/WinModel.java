package com.mayhoo.ranking;

/** Turns two ratings into the chance that one team beats the other. */
public interface WinModel {
    /** Where a win model comes from. */
    enum Kind {
        /** The method's own formula, such as Bradley-Terry's or Elo's. */
        NATIVE,
        /** A normal curve on the predicted margin, the way Massey does it. */
        MARGIN,
        /** A logistic curve fitted to the league's own games, for methods that have no formula. */
        FITTED
    }

    Kind kind();

    /**
     * The chance that {@code team} beats {@code opponent}, from 0 to 1; a tie counts as half a win.
     *
     * @param homeSide +1 when {@code team} is at home, -1 when {@code opponent} is, 0 at a neutral site
     */
    double probability(Rating team, Rating opponent, int homeSide);

    /** P = 1 / (1 + e^-(scale * (team - opponent) + homeSide * homeEdge)). */
    static WinModel logistic(Kind kind, double scale, double homeEdge) {
        return new Logistic(kind, scale, homeEdge);
    }

    /** P = Φ((team - opponent + homeSide * homeEdge) / spread), with values and the edge on a points scale. */
    static WinModel normal(double spread, double homeEdge) {
        return new Normal(spread, homeEdge);
    }

    record Logistic(Kind kind, double scale, double homeEdge) implements WinModel {
        @Override
        public double probability(Rating team, Rating opponent, int homeSide) {
            return 1 / (1 + Math.exp(-(scale * (team.value() - opponent.value()) + homeSide * homeEdge)));
        }
    }

    record Normal(double spread, double homeEdge) implements WinModel {
        @Override
        public Kind kind() {
            return Kind.MARGIN;
        }

        @Override
        public double probability(Rating team, Rating opponent, int homeSide) {
            return Stats.normalCdf((team.value() - opponent.value() + homeSide * homeEdge) / spread);
        }
    }
}
