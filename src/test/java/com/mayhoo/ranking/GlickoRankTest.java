package com.mayhoo.ranking;

import com.mayhoo.model.Team;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

class GlickoRankTest {
    final NewRankingsTestLeague l = new NewRankingsTestLeague();

    GlickoRank rank() {
        GlickoRank rank = new GlickoRank(l.league);
        rank.calc();
        return rank;
    }

    @Test
    void aTeamWithoutGamesIsUnknown() {
        Team a = l.team("A");

        GlickoRank rank = rank();

        assertThat(rank.getRating(a)).isEqualTo(GlickoRank.START_RATING);
        assertThat(rank.getDeviation(a)).isEqualTo(GlickoRank.START_DEVIATION);
        assertThat(a.getLogit()).isEqualTo(GlickoRank.START_RATING);
        assertThat(rank.getName()).contains("GLICKO");
    }

    @Test
    void theWinnerGainsWhatTheLoserLoses() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 1);

        GlickoRank rank = rank();

        assertThat(rank.getRating(a)).isGreaterThan(1500);
        assertThat(rank.getRating(a) + rank.getRating(b)).isCloseTo(3000, offset(1e-3));
        assertThat(rank.getDeviation(a)).isLessThan(GlickoRank.START_DEVIATION);
    }

    @Test
    void moreGamesMeanASmallerDeviation() {
        Team few = l.team("Few");
        Team many = l.team("Many");
        Team other = l.team("Other");
        l.beats(few, other, 1).beats(many, other, 5).beats(other, many, 5);

        GlickoRank rank = rank();

        assertThat(rank.getDeviation(many)).isLessThan(rank.getDeviation(few));
    }

    @Test
    void tiesLeaveTeamsEqual() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.ties(a, b, 3);

        GlickoRank rank = rank();

        assertThat(rank.getRating(a)).isCloseTo(1500, offset(1e-6));
        assertThat(rank.getRating(b)).isCloseTo(1500, offset(1e-6));
    }

    @Test
    void ratingsFollowTheChainOfWins() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.beats(a, b, 2).beats(b, c, 2).beats(a, c, 1);

        GlickoRank rank = rank();

        assertThat(rank.getRating(a)).isGreaterThan(rank.getRating(b));
        assertThat(rank.getRating(b)).isGreaterThan(rank.getRating(c));
    }

    @Test
    void theOrderOfGamesDoesNotMatter() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 2).beats(b, a, 1);
        GlickoRank first = rank();
        double ratingA = first.getRating(a);

        NewRankingsTestLeague reversed = new NewRankingsTestLeague();
        Team a2 = reversed.team("A");
        Team b2 = reversed.team("B");
        reversed.beats(b2, a2, 1).beats(a2, b2, 2);
        GlickoRank second = new GlickoRank(reversed.league);
        second.calc();

        assertThat(second.getRating(a2)).isCloseTo(ratingA, offset(1e-6));
    }

    @Test
    void stopsAfterTheGivenNumberOfPasses() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 3);
        GlickoRank rank = new GlickoRank(l.league);
        rank.setNumberIterations(0);

        rank.calc();

        assertThat(rank.getRating(a)).isEqualTo(1500);
    }
}
