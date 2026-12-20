package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import com.mayhoo.report.ReportFormatter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

class RankingTest {
    final Team a = Team.of("A");
    final Team b = Team.of("B");
    final Team c = Team.of("C");

    @Test
    void equalValuesShareARank() {
        Ranking ranking = Ranking.of("Test", Map.of(a, 2d, b, 1d, c, 1d), Map.of(), Map.of(),
                WinModel.logistic(WinModel.Kind.FITTED, 1, 0), Map.of());

        assertThat(ranking.ratings()).extracting(Rating::rank).containsExactly(1, 2, 2);
        assertThat(ranking.byTeam()).containsKeys(a, b, c);
        assertThat(ranking.find(Team.of("D"))).isEmpty();
        assertThatThrownBy(() -> ranking.of(Team.of("D"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void winModels() {
        Rating strong = new Rating(a, 1, 3);
        Rating weak = new Rating(b, 2, 0);

        assertThat(WinModel.normal(3, 0).probability(strong, weak, 0)).isCloseTo(0.8413, offset(1e-4));
        assertThat(WinModel.normal(3, 3).probability(weak, strong, 1)).isCloseTo(0.5, offset(1e-6));
        assertThat(WinModel.logistic(WinModel.Kind.NATIVE, 1, 0).probability(strong, strong, 0)).isEqualTo(0.5);
        assertThat(Stats.normalCdf(-1.96)).isCloseTo(0.025, offset(1e-4));
    }

    @Test
    void evaluationScoresPredictions() {
        League league = League.builder().game(Game.win(a, b)).game(Game.win(a, b)).game(Game.win(b, a))
                .game(Game.tie(a, b)).game(Game.win(a, c)).build();
        Ranking ranking = Ranking.of("Test", Map.of(a, 1d, b, 0d), Map.of(), Map.of(),
                WinModel.logistic(WinModel.Kind.FITTED, Math.log(3), 0), Map.of());

        Evaluation evaluation = Evaluation.of(ranking, league.games());

        assertThat(evaluation.games()).isEqualTo(4);
        assertThat(evaluation.accuracy()).isCloseTo(2.5 / 4, offset(1e-12));
        assertThat(evaluation.brierScore()).isCloseTo((2 * 0.0625 + 0.5625 + 0.0625) / 4, offset(1e-9));
        assertThat(evaluation.logLoss()).isPositive();
        assertThat(Evaluation.of(ranking, List.of()).games()).isZero();
    }

    @Test
    void crossValidationScoresUnseenGames() {
        League nfl = MatrixMethodsTest.nfl();

        Evaluation evaluation = Evaluation.crossValidated(ColleyRank.builder().build(), nfl, 5);

        assertThat(evaluation.games()).isEqualTo(251);
        assertThat(evaluation.accuracy()).isBetween(0.55, Evaluation.of(ColleyRank.builder().build().rank(nfl), nfl.games()).accuracy());
        assertThat(Evaluation.crossValidated(ColleyRank.builder().build(), new TestLeague().league(), 3).games()).isZero();
        assertThatThrownBy(() -> Evaluation.crossValidated(ColleyRank.builder().build(), nfl, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void probabilityVsAverageUsesTheMethodsAverage() {
        TestLeague l = new TestLeague();
        Team x = l.team("X");
        Team y = l.team("Y");
        l.beats(x, y, 3);

        Ranking ranking = BradleyTerryRank.builder().build().rank(l.league());

        double strength = ranking.of(x).details().get(BradleyTerryRank.STRENGTH);
        assertThat(ranking.probabilityVsAverage(x)).isCloseTo(strength / (strength + 1), offset(1e-12));
    }

    @Test
    void fittedChancesFollowTheRatings() {
        League nfl = MatrixMethodsTest.nfl();
        Ranking colley = ColleyRank.builder().build().rank(nfl);

        Evaluation evaluation = Evaluation.of(colley, nfl.games());

        assertThat(evaluation.accuracy()).isGreaterThan(0.6);
        assertThat(evaluation.logLoss()).isLessThan(Math.log(2));
    }

    @Test
    void reportsPrintTheTable() {
        League nfl = MatrixMethodsTest.nfl();
        Ranking colley = ColleyRank.builder().build().rank(nfl);

        String report = ReportFormatter.builder().build().format(nfl, colley);
        String custom = ReportFormatter.builder().headerLine("H").lineFormat("%12$d %2$s%n").build().format(nfl, colley);

        assertThat(report).contains("NFL STANDINGS", "Colley", "BASED ON  251 GAMES BETWEEN  30 TEAMS", "Minnesota");
        assertThat(custom).contains("\nH\n", "1 ");
    }
}
