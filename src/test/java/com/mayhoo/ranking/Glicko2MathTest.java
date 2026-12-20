package com.mayhoo.ranking;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

class Glicko2MathTest {
    @Test
    void matchesGlickmansWorkedExample() {
        // Glickman's paper: 1500/200/0.06 beats 1400/30, loses to 1550/100 and 1700/300, tau 0.5.
        Glicko2Math.State player = Glicko2Math.State.fromRating(1500, 200, 0.06);
        List<Glicko2Math.Result> results = List.of(
                result(1400, 30, 1),
                result(1550, 100, 0),
                result(1700, 300, 0));

        Glicko2Math.State after = Glicko2Math.update(player, results, 0.5);

        assertThat(after.rating()).isCloseTo(1464.06, offset(0.01));
        assertThat(after.deviation()).isCloseTo(151.52, offset(0.01));
        assertThat(after.sigma()).isCloseTo(0.05999, offset(0.00001));
    }

    @Test
    void anIdleTeamOnlyGetsLessCertain() {
        Glicko2Math.State player = Glicko2Math.State.fromRating(1600, 100, 0.06);

        Glicko2Math.State after = Glicko2Math.update(player, List.of(), 0.5);

        assertThat(after.rating()).isCloseTo(1600, offset(1e-9));
        assertThat(after.deviation()).isGreaterThan(100);
    }

    private static Glicko2Math.Result result(double rating, double deviation, double score) {
        Glicko2Math.State opponent = Glicko2Math.State.fromRating(rating, deviation, 0.06);
        return new Glicko2Math.Result(opponent.mu(), opponent.phi(), score);
    }
}
