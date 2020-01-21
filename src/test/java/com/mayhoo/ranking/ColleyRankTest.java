package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

public class ColleyRankTest {
    public static final double ERROR = 0.001;
    private League league;
    Team winners;
    Team losers;
    Team tied;

    @BeforeEach
    public void setup() {
        league = new League();
    }

    @Test
    public void twoTeamsNoGames() throws IOException {
        setup2Teams();

        ColleyRank ranker = new ColleyRank(league);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(.5, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(.5, offset(ERROR));
    }

    private void setup2Teams() {
        winners = Team.builder()
                .name("Winners")
                .build();
        league.addTeam(winners);

        losers = Team.builder()
                .name("Losers")
                .build();
        league.addTeam(losers);
    }

    @Test
    public void testInitialRankings() throws IOException {
        setup2Teams();
        setupGame1();

        ColleyRank ranker = new ColleyRank(league);
        ranker.setNumberIterations(0);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(.666, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(.333, offset(ERROR));

        ranker.setNumberIterations(1);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(.611, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(.388, offset(ERROR));

        ranker.setNumberIterations(2);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(.629, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(.370, offset(ERROR));
    }

    private void setupGame1() {
        Game game = Game.builder()
                .team1(winners)
                .team2(losers)
                .score1(10)
                .score2(0)
                .build();
        league.addGame(game);
    }

    @Test
    public void twoTeamsOneGame() throws IOException {
        setup2Teams();
        setupGame1();

        ColleyRank ranker = new ColleyRank(league);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(.625, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(.375, offset(ERROR));
    }

    @Test
    public void threeTeamsOneWinEach() throws IOException {
        setup2Teams();
        setupGame1();
        setup3rdTeam();
        setup2MoreGames();

        ColleyRank ranker = new ColleyRank(league);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(.5, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(.5, offset(ERROR));
        assertThat(tied.getLogit()).isCloseTo(.5, offset(ERROR));
    }

    private void setup3rdTeam() {
        tied = Team.builder()
                .name("Tied com.mayhoo.model.Team")
                .build();
        league.addTeam(tied);
    }

    private void setup2MoreGames() {
        Game game1 = Game.builder()
                .team1(losers)
                .team2(tied)
                .score1(3)
                .score2(0)
                .build();

        league.addGame(game1);

        Game game2 = Game.builder()
                .team1(tied)
                .team2(winners)
                .score1(1)
                .score2(0)
                .build();
        league.addGame(game2);
    }
}