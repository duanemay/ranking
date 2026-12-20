package com.mayhoo.ranking;

import com.mayhoo.data.NflDataLoader;
import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

class MatrixMethodsTest {
    final TestLeague l = new TestLeague();

    @Test
    void colleyMatchesThePapersTwoTeamExample() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 1);

        Ranking ranking = ColleyRank.builder().build().rank(l.league());

        // Colley's paper: after one game the winner is 5/8 and the loser 3/8.
        assertThat(ranking.of(a).value()).isCloseTo(5d / 8, offset(1e-12));
        assertThat(ranking.of(b).value()).isCloseTo(3d / 8, offset(1e-12));
        assertThat(ranking.method()).isEqualTo("Colley");
        assertThat(ranking.winModel().kind()).isEqualTo(WinModel.Kind.FITTED);
        assertThat(ranking.probability(a, b)).isGreaterThan(0.5);
    }

    @Test
    void colleyCountsATieAsAGame() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.ties(a, b, 1).beats(c, b, 1);

        Ranking ranking = ColleyRank.builder().build().rank(l.league());

        double sum = ranking.ratings().stream().mapToDouble(Rating::value).sum();
        assertThat(sum / 3).isCloseTo(0.5, offset(1e-12));
        assertThat(ranking.of(c).rank()).isEqualTo(1);
        assertThat(ranking.of(b).rank()).isEqualTo(3);
    }

    @Test
    void masseyRatingGapsMatchTheMargins() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.game(Game.of(a, 10, b, 3)).game(Game.of(b, 8, c, 5)).game(Game.of(a, 20, c, 10));

        Ranking ranking = MasseyRank.builder().build().rank(l.league());

        assertThat(ranking.of(a).value() - ranking.of(b).value()).isCloseTo(7, offset(1e-6));
        assertThat(ranking.of(b).value() - ranking.of(c).value()).isCloseTo(3, offset(1e-6));
        assertThat(ranking.ratings().stream().mapToDouble(Rating::value).sum()).isCloseTo(0, offset(1e-9));
        assertThat(ranking.winModel().kind()).isEqualTo(WinModel.Kind.MARGIN);
        assertThat(ranking.method()).isEqualTo("Massey");
    }

    @Test
    void masseyEstimatesTheHomeEdge() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.game(Game.of(a, 24, b, 17).atHome(a)).game(Game.of(b, 20, a, 21).atHome(b))
                .game(Game.of(a, 30, b, 20).atHome(a)).game(Game.of(b, 14, a, 13).atHome(b));

        Ranking ranking = MasseyRank.builder().build().rank(l.league());

        assertThat(ranking.details().get(Ranking.HOME_ADVANTAGE)).isCloseTo(4.25, offset(1e-6));
        assertThat(ranking.of(a).value() - ranking.of(b).value()).isCloseTo(4.25, offset(1e-6));
    }

    @Test
    void masseyCapsMarginsAndWorksWithoutScores() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.game(Game.of(a, 70, b, 0));

        Ranking capped = MasseyRank.builder().marginCap(21).homeAdvantage(0d).build().rank(l.league());
        Ranking noScores = MasseyRank.builder().build().rank(new TestLeague().beats(a, b, 1).league());

        assertThat(capped.of(a).value() - capped.of(b).value()).isCloseTo(21, offset(1e-6));
        assertThat(noScores.of(a).value() - noScores.of(b).value()).isCloseTo(1, offset(1e-6));
    }

    @Test
    void everyMatrixMethodPutsTheBestTeamsNearTheTop() {
        League nfl = nfl();
        for (RankingAlgorithm method : List.of(KeenerRank.builder().build(), MarkovRank.builder().build(),
                MarkovRank.builder().vote(MarkovRank.Vote.WINS).build(), OffenseDefenseRank.builder().build(),
                MasseyRank.builder().build(), ColleyRank.builder().build())) {
            Ranking ranking = method.rank(nfl);

            assertThat(ranking.ratings().subList(0, 6)).as(method.name())
                    .extracting(r -> r.team().name()).contains("Denver");
            assertThat(ranking.ratings()).hasSize(30);
        }
    }

    @Test
    void keenerWorksWithoutScores() {
        Team a = l.team("A");
        Team b = l.team("B");
        Team c = l.team("C");
        l.beats(a, b, 2).beats(b, c, 2).beats(a, c, 2).ties(a, b, 1);

        Ranking ranking = KeenerRank.builder().build().rank(l.league());

        assertThat(ranking.ratings()).extracting(Rating::team).containsExactly(a, b, c);
        assertThat(ranking.ratings().stream().mapToDouble(Rating::value).sum()).isCloseTo(1, offset(1e-9));
        assertThat(KeenerRank.skew(0.5)).isEqualTo(0.5);
        assertThat(KeenerRank.skew(1)).isEqualTo(1);
    }

    @Test
    void markovRefusesABadDamping() {
        assertThatThrownBy(() -> MarkovRank.builder().damping(1).build().rank(l.league()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void offenseDefenseNeedsScores() {
        Team a = l.team("A");
        Team b = l.team("B");
        l.beats(a, b, 1);

        assertThatThrownBy(() -> OffenseDefenseRank.builder().build().rank(l.league()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("needs a score");
    }

    @Test
    void offenseDefenseSplitsOffenseAndDefense() {
        Team scorer = l.team("Scorer");
        Team stopper = l.team("Stopper");
        Team middle = l.team("Middle");
        l.game(Game.of(scorer, 40, middle, 30)).game(Game.of(stopper, 10, middle, 3))
                .game(Game.of(scorer, 35, stopper, 14).atHome(scorer));

        Ranking ranking = OffenseDefenseRank.builder().homeAdvantage(3).build().rank(l.league());

        double scorerOffense = ranking.of(scorer).details().get(OffenseDefenseRank.OFFENSE);
        double stopperOffense = ranking.of(stopper).details().get(OffenseDefenseRank.OFFENSE);
        double stopperDefense = ranking.of(stopper).details().get(OffenseDefenseRank.DEFENSE);
        double middleDefense = ranking.of(middle).details().get(OffenseDefenseRank.DEFENSE);
        assertThat(scorerOffense).isGreaterThan(stopperOffense);
        assertThat(stopperDefense).isLessThan(middleDefense);
        assertThat(ranking.method()).isEqualTo("Offense-Defense");
    }

    @Test
    void emptyLeaguesRankNobody() {
        League empty = new TestLeague().league();
        for (RankingAlgorithm method : List.of(ColleyRank.builder().build(), MasseyRank.builder().build(),
                KeenerRank.builder().build(), MarkovRank.builder().build(), OffenseDefenseRank.builder().build(),
                BradleyTerryRank.builder().build(), RothmanFactRank.builder().build(),
                GlickoRank.builder().build(), EloRank.builder().build(), Glicko2Rank.builder().build())) {
            assertThat(method.rank(empty).ratings()).as(method.name()).isEmpty();
        }
    }

    static League nfl() {
        try {
            return new NflDataLoader().loadLeague();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
