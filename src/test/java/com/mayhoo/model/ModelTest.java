package com.mayhoo.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ModelTest {
    final Team a = Team.of("A");
    final Team b = new Team("b", "B", "East");
    final Team c = new Team("c", "C");

    @Test
    void teamsHaveOptionalGroups() {
        assertThat(a.id()).isEqualTo("A");
        assertThat(a.group()).isNull();
        assertThat(c.group()).isNull();
        assertThat(b.group()).isEqualTo("East");
        assertThat(b).hasToString("B");
        assertThatThrownBy(() -> new Team(null, "x")).isInstanceOf(NullPointerException.class);
    }

    @Test
    void gamesKnowTheirResult() {
        Game game = Game.of(a, 21, b, 14).atHome(b).on(LocalDate.of(2026, 9, 1));

        assertThat(game.scored()).isTrue();
        assertThat(game.winner()).contains(a);
        assertThat(game.resultFor(a)).isEqualTo(1);
        assertThat(game.resultFor(b)).isEqualTo(0);
        assertThat(game.scoreFor(b)).isEqualTo(14);
        assertThat(game.scoreAgainst(b)).isEqualTo(21);
        assertThat(game.scoreAgainst(a)).isEqualTo(14);
        assertThat(game.opponentOf(a)).isEqualTo(b);
        assertThat(game.opponentOf(b)).isEqualTo(a);
        assertThat(game.homeSideFor(b)).isEqualTo(1);
        assertThat(game.homeSideFor(a)).isEqualTo(-1);
        assertThat(game.date()).isEqualTo(LocalDate.of(2026, 9, 1));
    }

    @Test
    void gamesWithoutScores() {
        Game win = Game.win(a, b);
        Game tie = Game.tie(a, b);

        assertThat(win.scored()).isFalse();
        assertThat(win.winner()).contains(a);
        assertThat(tie.isTie()).isTrue();
        assertThat(tie.winner()).isEmpty();
        assertThat(tie.resultFor(b)).isEqualTo(0.5);
        assertThat(tie.homeSideFor(a)).isZero();
    }

    @Test
    void badGamesAreRefused() {
        assertThatThrownBy(() -> Game.win(a, a)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Game.win(a, b).atHome(c)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Game.of(a, -1, b, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Game.win(a, b).opponentOf(c)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Game.win(a, b).scoreFor(c)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void leaguesCountRecords() {
        League league = League.builder()
                .title("T")
                .team(c)
                .game(Game.of(a, 21, b, 14).on(LocalDate.of(2026, 9, 1)))
                .games(java.util.List.of(Game.tie(a, b), Game.win(b, a).on(LocalDate.of(2026, 9, 8))))
                .build();

        assertThat(league.teams()).containsExactly(c, a, b);
        assertThat(league.record(a)).isEqualTo(new TeamRecord(1, 1, 1, 21, 14));
        assertThat(league.record(a).games()).isEqualTo(3);
        assertThat(league.record(a).winPercent()).isEqualTo(0.5);
        assertThat(league.record(c).winPercent()).isZero();
        assertThat(league.games(a, b)).hasSize(3);
        assertThat(league.withoutTeamsWithNoGames().teams()).containsExactly(a, b);
        assertThat(league.through(LocalDate.of(2026, 9, 2)).games()).hasSize(2);
    }

    @Test
    void aGameWithAnUnknownTeamIsRefused() {
        assertThatThrownBy(() -> new League("x", java.util.List.of(a), java.util.List.of(Game.win(a, b))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
