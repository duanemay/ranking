package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

class SimpleRankTest {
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
    void twoTeamsNoGames() throws IOException {
        setup2Teams();

        RankingAlgorithm ranker = new DuaneRank(league);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(5000, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(5000, offset(ERROR));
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
    void testInitialRankings() throws IOException {
        setup2Teams();
        setupGame1();

        RankingAlgorithm ranker = new DuaneRank(league);
        ranker.setNumberIterations(0);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(.666, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(.333, offset(ERROR));

        ranker.setNumberIterations(1);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(7472.750, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(2527.249, offset(ERROR));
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
    void twoTeamsOneGame() throws IOException {
        setup2Teams();
        setupGame1();

        RankingAlgorithm ranker = new DuaneRank(league);
        ranker.calc();

        assertThat(winners.getLogit()).isCloseTo(7439.376, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(2560.623, offset(ERROR));
    }

    @Test
    void threeTeamsOneWinEach() throws IOException {
        setup2Teams();
        setupGame1();
        setup3rdTeam();
        setup2MoreGames();

        RankingAlgorithm ranker = new DuaneRank(league);
        ranker.setNumberIterations(1);
        ranker.calc();
        assertThat(winners.getLogit()).isCloseTo(3287.201, offset(ERROR));
        assertThat(losers.getLogit()).isCloseTo(3287.201, offset(ERROR));
        assertThat(tied.getLogit()).isCloseTo(3425.597, offset(ERROR));
    }

    private void setup3rdTeam() {
        tied = Team.builder()
                .name("Tied com.mayhoo.model.Team")
                .build();
        league.addTeam(tied);
    }

    private void setup2MoreGames() {
        Game game2 = Game.builder()
                .team1(losers)
                .team2(tied)
                .score1(1)
                .score2(0)
                .build();
        league.addGame(game2);

        Game game3 = Game.builder()
                .team1(tied)
                .team2(winners)
                .score1(1)
                .score2(0)
                .build();
        league.addGame(game3);
    }
}