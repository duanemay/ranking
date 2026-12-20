package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

class BradleyTerryRankTest {
    final TestLeague l = new TestLeague();

    Ranking rank() {
        return BradleyTerryRank.builder().build().rank(l.league());
    }

    static double strength(Ranking ranking, Team team) {
        return ranking.of(team).details().get(BradleyTerryRank.STRENGTH);
    }

    @Test
    void withoutGamesEveryoneIsAverage() {
        Team a = l.team("A");
        Team b = l.team("B");

        Ranking ranking = rank();

        assertThat(strength(ranking, a)).isCloseTo(1, offset(1e-9));
        assertThat(ranking.probability(a, b)).isCloseTo(0.5, offset(1e-9));
        assertThat(ranking.of(a).value()).isCloseTo(0, offset(1e-9));
        assertThat(ranking.method()).isEqualTo("Bradley-Terry");
        assertThat(ranking.winModel().kind()).isEqualTo(WinModel.Kind.NATIVE);
    }

    @Test
    void withoutThePriorTheOddsMatchTheRecord() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 2).beats(b, a, 1);

        Ranking ranking = BradleyTerryRank.builder().priorGames(0).build().rank(l.league());

        assertThat(ranking.probability(a, b)).isCloseTo(2d / 3, offset(1e-6));
        assertThat(ranking.probability(b, a)).isCloseTo(1d / 3, offset(1e-6));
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

        Ranking ranking = rank();

        assertThat(strength(ranking, beatStrong)).isGreaterThan(strength(ranking, beatWeak));
    }

    @Test
    void oneWinIsAboveAverageButNotAtTheTop() {
        Team lucky = l.team("1-0");
        Team steady = l.team("8-0");
        Team other = l.team("Other");
        l.beats(lucky, other, 1).beats(steady, other, 8);

        Ranking ranking = rank();

        assertThat(ranking.probabilityVsAverage(lucky)).isGreaterThan(0.5);
        assertThat(ranking.of(steady).rank()).isEqualTo(1);
    }

    @Test
    void aTieIsHalfAWin() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.ties(a, b, 4);

        assertThat(rank().probability(a, b)).isCloseTo(0.5, offset(1e-9));
    }

    @Test
    void anUnbeatenTeamStillHasAFiniteStrength() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 10);

        Ranking ranking = rank();

        assertThat(strength(ranking, a)).isFinite().isGreaterThan(1);
        assertThat(ranking.probability(a, b)).isLessThan(1);
    }

    @Test
    void aBadPriorIsRefused() {
        BradleyTerryRank negative = BradleyTerryRank.builder().priorGames(-1).build();
        BradleyTerryRank notANumber = BradleyTerryRank.builder().priorGames(Double.NaN).build();

        assertThatThrownBy(() -> negative.rank(l.league())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> notANumber.rank(l.league())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void estimatesTheHomeEdge() {
        Team a = l.team("A");
        Team b = l.team("B");
        for (int i = 0; i < 6; i++) {
            l.game(Game.win(a, b).atHome(a)).game(Game.win(b, a).atHome(b));
        }
        l.game(Game.win(b, a).atHome(a)).game(Game.win(a, b).atHome(b));

        Ranking ranking = rank();

        double home = ranking.details().get(Ranking.HOME_ADVANTAGE);
        assertThat(home).isGreaterThan(0.5);
        assertThat(ranking.probability(Game.win(a, b).atHome(a))).isGreaterThan(ranking.probability(Game.win(a, b)));
        assertThat(ranking.probability(a, b)).isCloseTo(0.5, offset(1e-6));
    }

    @Test
    void aFixedHomeEdgeIsUsedAsGiven() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.game(Game.win(a, b).atHome(a));

        Ranking ranking = BradleyTerryRank.builder().homeAdvantage(0.3).build().rank(l.league());

        assertThat(ranking.details().get(Ranking.HOME_ADVANTAGE)).isCloseTo(0.3, offset(1e-12));
    }

    @Test
    void marginGradesCountABlowoutMore() {
        Team close = l.team("Close");
        Team blowout = l.team("Blowout");
        Team x = l.team("X");
        Team y = l.team("Y");
        l.game(Game.of(close, 21, x, 20)).game(Game.of(blowout, 50, y, 0));
        BradleyTerryRank graded = BradleyTerryRank.builder().marginGrades(true).build();

        Ranking ranking = graded.rank(l.league());

        assertThat(ranking.of(blowout).value()).isGreaterThan(ranking.of(close).value());
        assertThat(graded.grade(Game.of(close, 1, x, 0))).isCloseTo(0.765, offset(0.001));
        assertThat(graded.grade(Game.of(close, 0, x, 1))).isCloseTo(0.235, offset(0.001));
        assertThat(graded.grade(Game.win(close, x))).isEqualTo(1);
        assertThat(graded.name()).contains("margin");
    }

    @Test
    void stopsAfterTheGivenNumberOfPasses() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 3);

        Ranking ranking = BradleyTerryRank.builder().maxIterations(0).build().rank(l.league());

        assertThat(strength(ranking, a)).isEqualTo(1);
    }
}
