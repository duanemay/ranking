package com.mayhoo.ranking;

import com.mayhoo.model.Team;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

class BradleyTerryRankTest {
    final NewRankingsTestLeague l = new NewRankingsTestLeague();

    BradleyTerryRank rank() {
        BradleyTerryRank rank = new BradleyTerryRank(l.league);
        rank.calc();
        return rank;
    }

    @Test
    void withoutGamesEveryoneIsAverage() {
        Team a = l.team("A");
        Team b = l.team("B");

        BradleyTerryRank rank = rank();

        assertThat(rank.getStrength(a)).isCloseTo(1, offset(1e-9));
        assertThat(rank.probability(a, b)).isCloseTo(0.5, offset(1e-9));
        assertThat(a.getLogit()).isCloseTo(0, offset(1e-9));
        assertThat(rank.getName()).contains("BRADLEY-TERRY");
    }

    @Test
    void withoutThePriorTheOddsMatchTheRecord() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 2).beats(b, a, 1);
        BradleyTerryRank rank = new BradleyTerryRank(l.league);
        rank.setPriorGames(0);

        rank.calc();

        assertThat(rank.probability(a, b)).isCloseTo(2d / 3, offset(1e-6));
        assertThat(rank.probability(b, a)).isCloseTo(1d / 3, offset(1e-6));
    }

    @Test
    void theOddsAgainstTheSameTeamAddUp() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.beats(a, b, 3).beats(b, c, 2).beats(c, a, 1).ties(a, c, 1);

        BradleyTerryRank rank = rank();

        assertThat(rank.probability(a, b) + rank.probability(b, a)).isCloseTo(1, offset(1e-12));
        assertThat(rank.probability(a, c)).isGreaterThan(0.5);
    }

    @Test
    void theStrengthOfWhoYouBeatCounts() {
        Team strong = l.team("Strong");
        Team weak = l.team("Weak");
        Team beatStrong = l.team("Beat strong");
        Team beatWeak = l.team("Beat weak");
        Team filler = l.team("Filler");
        l.beats(strong, filler, 5).beats(filler, weak, 5);
        l.beats(beatStrong, strong, 1).beats(beatWeak, weak, 1);

        BradleyTerryRank rank = rank();

        assertThat(rank.getStrength(beatStrong)).isGreaterThan(rank.getStrength(beatWeak));
    }

    @Test
    void oneWinIsAboveAverageButNotAtTheTop() {
        Team lucky = l.team("1-0");
        Team steady = l.team("8-0");
        Team other = l.team("Other");
        l.beats(lucky, other, 1).beats(steady, other, 8);

        BradleyTerryRank rank = rank();

        assertThat(rank.probabilityVsAverage(lucky)).isGreaterThan(0.5);
        assertThat(rank.getStrength(steady)).isGreaterThan(rank.getStrength(lucky));
    }

    @Test
    void aTieIsHalfAWin() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.ties(a, b, 4);

        BradleyTerryRank rank = rank();

        assertThat(rank.probability(a, b)).isCloseTo(0.5, offset(1e-9));
    }

    @Test
    void anUnbeatenTeamStillHasAFiniteStrength() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 10);

        BradleyTerryRank rank = rank();

        assertThat(rank.getStrength(a)).isFinite().isGreaterThan(1);
        assertThat(rank.getStrength(b)).isPositive().isLessThan(1);
        assertThat(rank.probability(a, b)).isLessThan(1);
    }

    @Test
    void aBadPriorIsRefused() {
        BradleyTerryRank rank = new BradleyTerryRank(l.league);

        assertThatThrownBy(() -> rank.setPriorGames(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> rank.setPriorGames(Double.NaN)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> rank.setPriorGames(Double.POSITIVE_INFINITY)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void twoWinlessTeamsWithoutThePriorAreEven() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.beats(c, a, 2).beats(c, b, 2);
        BradleyTerryRank rank = new BradleyTerryRank(l.league);
        rank.setPriorGames(0);

        rank.calc();

        assertThat(rank.probability(a, b)).isEqualTo(0.5);
    }

    @Test
    void stopsAfterTheGivenNumberOfPasses() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 3);
        BradleyTerryRank rank = new BradleyTerryRank(l.league);
        rank.setNumberIterations(0);

        rank.calc();

        assertThat(rank.getStrength(a)).isEqualTo(1);
    }
}
