package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

class GlickoRankTest {
    final TestLeague l = new TestLeague();

    Ranking rank() {
        return GlickoRank.builder().build().rank(l.league());
    }

    @Test
    void aTeamWithoutGamesIsUnknown() {
        Team a = l.team("A");

        Ranking ranking = rank();

        assertThat(ranking.of(a).value()).isEqualTo(GlickoRank.START_RATING);
        assertThat(ranking.of(a).deviation()).hasValue(GlickoRank.START_DEVIATION);
        assertThat(ranking.method()).isEqualTo("Glicko");
    }

    @Test
    void theWinnerGainsWhatTheLoserLoses() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 1);

        Ranking ranking = rank();

        assertThat(ranking.of(a).value()).isGreaterThan(1500);
        assertThat(ranking.of(a).value() + ranking.of(b).value()).isCloseTo(3000, offset(1e-3));
        assertThat(ranking.of(a).deviation().orElseThrow()).isLessThan(GlickoRank.START_DEVIATION);
        assertThat(ranking.probability(a, b)).isGreaterThan(0.5);
    }

    @Test
    void moreGamesMeanASmallerDeviation() {
        Team few = l.team("Few");
        Team many = l.team("Many");
        Team other = l.team("Other");
        l.beats(few, other, 1).beats(many, other, 5).beats(other, many, 5);

        Ranking ranking = rank();

        assertThat(ranking.of(many).deviation().orElseThrow()).isLessThan(ranking.of(few).deviation().orElseThrow());
    }

    @Test
    void tiesLeaveTeamsEqual() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.ties(a, b, 3);

        Ranking ranking = rank();

        assertThat(ranking.of(a).value()).isCloseTo(1500, offset(1e-6));
        assertThat(ranking.of(a).rank()).isEqualTo(ranking.of(b).rank());
    }

    @Test
    void ratingsFollowTheChainOfWins() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.beats(a, b, 2).beats(b, c, 2).beats(a, c, 1);

        Ranking ranking = rank();

        assertThat(ranking.ratings()).extracting(Rating::team).containsExactly(a, b, c);
    }

    @Test
    void aWinAtHomeCountsForLess() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        Team d = l.team("D");
        l.game(Game.win(a, b).atHome(a)).game(Game.win(c, d).atHome(d));

        Ranking ranking = GlickoRank.builder().homeAdvantage(60).build().rank(l.league());

        assertThat(ranking.of(c).value()).isGreaterThan(ranking.of(a).value());
        assertThat(ranking.probability(Game.win(a, c).atHome(a))).isGreaterThan(ranking.probability(a, c));
    }
}
