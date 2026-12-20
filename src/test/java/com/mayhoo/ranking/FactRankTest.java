package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

class FactRankTest {
    final TestLeague l = new TestLeague();

    @Test
    void rothmanCountsABlowoutMoreThanACloseWin() {
        Team close = l.team("Close");
        Team blowout = l.team("Blowout");
        Team x = l.team("X");
        Team y = l.team("Y");
        l.game(Game.of(close, 21, x, 20)).game(Game.of(blowout, 50, y, 0));

        Ranking ranking = RothmanFactRank.builder().build().rank(l.league());

        assertThat(ranking.of(blowout).rank()).isEqualTo(1);
        assertThat(ranking.of(close).rank()).isEqualTo(2);
        assertThat(ranking.method()).isEqualTo("Rothman's FACT");
    }

    @Test
    void rothmanIsOnAPointsScale() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.game(Game.of(a, 30, b, 10));

        Ranking ranking = RothmanFactRank.builder().priorGames(0).build().rank(l.league());

        double gap = ranking.of(a).value() - ranking.of(b).value();
        double grade = 0.5 + 0.5 / (1 + Math.exp(-BradleyTerryRank.FACT_SCALE * 20));
        assertThat(gap).isCloseTo(Math.log(grade / (1 - grade)) / BradleyTerryRank.FACT_SCALE, offset(1e-6));
        assertThat(ranking.probability(a, b)).isCloseTo(grade, offset(1e-6));
    }

    @Test
    void rothmanWithoutScoresIsBradleyTerry() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.beats(a, b, 2).beats(b, c, 1).beats(c, a, 1);
        League league = l.league();

        Ranking fact = RothmanFactRank.builder().build().rank(league);
        Ranking bradleyTerry = BradleyTerryRank.builder().build().rank(league);

        assertThat(fact.probability(a, b)).isCloseTo(bradleyTerry.probability(a, b), offset(1e-9));
    }

    @Test
    void rothmanRunsOnTheNfl() {
        Ranking ranking = RothmanFactRank.builder().build().rank(MatrixMethodsTest.nfl());

        assertThat(ranking.ratings().subList(0, 5)).extracting(r -> r.team().name())
                .contains("Denver", "Minnesota");
    }
}
