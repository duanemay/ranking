package com.mayhoo.ranking;

import com.mayhoo.data.CollegeFootballLoader;
import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

class SequentialMethodsTest {
    final TestLeague l = new TestLeague();
    static final LocalDate DAY = LocalDate.of(2026, 9, 5);

    @Test
    void eloMovesByKTimesTheSurprise() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 1);

        Ranking ranking = EloRank.builder().k(32).build().rank(l.league());

        assertThat(ranking.of(a).value()).isCloseTo(1516, offset(1e-9));
        assertThat(ranking.of(b).value()).isCloseTo(1484, offset(1e-9));
        assertThat(ranking.method()).isEqualTo("Elo");
    }

    @Test
    void eloTakesGamesInDateOrder() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.game(Game.win(a, b).on(DAY.plusDays(7))).game(Game.win(b, c).on(DAY)).game(Game.win(c, a));

        List<SequentialRankingAlgorithm.Step> history = EloRank.builder().build().history(l.league());

        assertThat(history).extracting(SequentialRankingAlgorithm.Step::games).containsExactly(1, 2, 3);
        assertThat(history.getFirst().ranking().of(b).rank()).isEqualTo(1);
    }

    @Test
    void eloHomeEdgeAndMargin() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.game(Game.of(a, 40, b, 0).atHome(a));
        EloRank plain = EloRank.builder().homeAdvantage(65).build();
        EloRank margin = EloRank.builder().homeAdvantage(65).marginOfVictory(true).build();

        Ranking homeWin = plain.rank(l.league());
        Ranking bigWin = margin.rank(l.league());

        assertThat(homeWin.of(a).value()).isLessThan(1510);
        assertThat(bigWin.of(a).value()).isGreaterThan(homeWin.of(a).value());
        assertThat(homeWin.probability(Game.win(a, b).atHome(a))).isGreaterThan(homeWin.probability(a, b));
    }

    @Test
    void glicko2GroupsGamesIntoWeeks() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.game(Game.win(a, b).on(DAY)).game(Game.win(a, c).on(DAY.plusDays(2)))
                .game(Game.win(b, c).on(DAY.plusDays(8))).game(Game.tie(a, c));

        List<SequentialRankingAlgorithm.Step> history = Glicko2Rank.builder().build().history(l.league());

        assertThat(history).extracting(SequentialRankingAlgorithm.Step::games).containsExactly(2, 3, 4);
        Ranking last = history.getLast().ranking();
        assertThat(last.of(a).rank()).isEqualTo(1);
        assertThat(last.of(a).deviation().orElseThrow()).isLessThan(350);
        assertThat(last.of(a).details()).containsKey(Glicko2Rank.VOLATILITY);
        assertThat(last.probability(a, c)).isGreaterThan(0.5);
        assertThat(last.method()).isEqualTo("Glicko-2");
    }

    @Test
    void glicko2HomeEdgeAndBadPeriod() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.game(Game.win(a, b).atHome(a));

        Ranking ranking = Glicko2Rank.builder().homeAdvantage(50).build().rank(l.league());

        assertThat(ranking.probability(Game.win(a, b).atHome(a))).isGreaterThan(ranking.probability(a, b));
        assertThatThrownBy(() -> Glicko2Rank.builder().periodDays(0).build().rank(l.league()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void collegeFootballUsesDatesAndHomeField() throws IOException {
        League season = new CollegeFootballLoader().loadLeague();

        Ranking massey = MasseyRank.builder().build().rank(season);
        Ranking elo = EloRank.builder().homeAdvantage(65).build().rank(season);
        Ranking glicko2 = Glicko2Rank.builder().homeAdvantage(65).build().rank(season);

        assertThat(massey.details().get(Ranking.HOME_ADVANTAGE)).isBetween(1d, 6d);
        assertThat(Evaluation.of(elo, season.games()).accuracy()).isGreaterThan(0.6);
        assertThat(Evaluation.of(glicko2, season.games()).accuracy()).isGreaterThan(0.6);
    }
}
