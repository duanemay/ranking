# Ranking

Rank teams from a season of game results. Ten methods, from Colley's wins-only matrix to game-by-game Glicko-2, share one small API: build a `League`, pick a method, get a `Ranking` with ratings, ranks and win chances.

```java
Team lions = Team.of("Detroit Lions");
Team chiefs = Team.of("Kansas City Chiefs");
Team packers = Team.of("Green Bay Packers");

League league = League.builder()
        .title("NFL 2023")
        .game(Game.of(lions, 21, chiefs, 20).atHome(chiefs).on(LocalDate.of(2023, 9, 7)))
        .game(Game.of(lions, 34, packers, 20).atHome(packers).on(LocalDate.of(2023, 9, 28)))
        .game(Game.win(packers, chiefs))         // only the winner is known
        .build();

Ranking ranking = BradleyTerryRank.builder().build().rank(league);

for (Rating rating : ranking.ratings()) {        // best first
    System.out.printf("%d %s %.3f%n", rating.rank(), rating.team().name(), rating.value());
}
double chance = ranking.probability(lions, chiefs);   // neutral site
```

It prints the teams in order, best first, and `chance` is 0.816:

```
1 Detroit Lions 0.679
2 Green Bay Packers 0.117
3 Kansas City Chiefs -0.813
```

Bradley-Terry's ratings are on a log-odds scale, so only the gaps matter: the Lions' 1.49 lead over the Chiefs is the 82% chance.

## Getting it

The library is published to GitHub Packages as `com.mayhoo:ranking:2.0.0`. It needs Java 21.

```xml
<dependency>
    <groupId>com.mayhoo</groupId>
    <artifactId>ranking</artifactId>
    <version>2.0.0</version>
</dependency>
```

Add `https://maven.pkg.github.com/duanemay/ranking` as a repository, with a GitHub token that can read packages.

## Comparing the methods

| Method | What it looks at | Without a score | How it ranks | What you get |
| --- | --- | --- | --- | --- |
| `ColleyRank` | Wins, losses, ties and who you played | Works the same | Solves one set of equations: a win share adjusted for schedule, averaging 0.5 | Rating, fitted win chance |
| `BradleyTerryRank` | Wins, losses, ties; home field | Works the same | Finds the strengths that best explain every result, with a pull toward average | Strength, win chance |
| `RothmanFactRank` | Wins graded by margin; home field | Plain Bradley-Terry | Bradley-Terry with each win graded by its margin | Rating in points, win chance |
| `MasseyRank` | Score margins; home field | Counts a win as a 1-point margin | Rating gaps that best match the margins | Rating in points, predicted margin, win chance |
| `KeenerRank` | Points against each opponent | Counts wins (ties half) | Strong when you do well against strong teams | Rating share, fitted win chance |
| `MarkovRank` | Who lost to whom | Votes by wins | Losers vote for the teams that beat them, like PageRank | Rating share, fitted win chance |
| `OffenseDefenseRank` | Points scored and allowed | Refuses, with a clear error | Offense and defense ratings worked out from each other | Offense, defense, overall, fitted win chance |
| `GlickoRank` | Wins, losses, ties | Works the same | The whole season as one Glicko rating period | Rating ±, win chance |
| `EloRank` | Results in date order; margin optional | Works the same | Each game moves both ratings by how surprising it was | Rating, history, win chance |
| `Glicko2Rank` | Results by week or other period | Works the same | Glickman's update each period; the ± grows while a team sits out | Rating ±, volatility, history, win chance |

A league can mix games with and without scores; each method uses the score where there is one. Home field only counts where the table says so.

## Choosing a method

**You only know who won.** Start with `BradleyTerryRank`. It gives the best win chances on win/loss data, handles ties, and its pull toward average keeps a 1-0 team from jumping to the top. `ColleyRank` is the simpler, well-known alternative: one linear solve, no settings, used by the BCS. `MarkovRank` with `Vote.WINS` and `KeenerRank` also work without scores.

**You have scores.** `MasseyRank` usually predicts best, and its ratings are in points: the gap between two teams is the margin it expects. `RothmanFactRank` uses the margin but caps what a blowout is worth, so running up the score helps little. `OffenseDefenseRank` tells you whether a team wins with offense or defense.

**You want to know how sure the ranking is.** `GlickoRank` and `Glicko2Rank` give each team a ±. A team with few games has a large one.

**The order of games matters,** for a long season where teams get better or worse: `EloRank` or `Glicko2Rank`. Both take games in date order and keep a `history` of the ranking after each date or week.

**Home field matters.** Give games a home team with `atHome`. `MasseyRank`, `BradleyTerryRank` and `RothmanFactRank` estimate the home edge from your games; the others take it as a setting.

**You're not sure.** Score a few methods on your own games with `Evaluation.crossValidated` and pick the one that predicts best.

## A whole season, three ways

The top ten of the 2024 NFL regular season, 272 games, ranked by three methods:

| Rank | Massey (points) | Bradley-Terry (wins) | Colley (wins) |
| --- | --- | --- | --- |
| 1 | Detroit 15-2 | Detroit 15-2 | Detroit 15-2 |
| 2 | Baltimore 12-5 | Kansas City 15-2 | Kansas City 15-2 |
| 3 | Green Bay 11-6 | Minnesota 14-3 | Minnesota 14-3 |
| 4 | Buffalo 13-4 | Philadelphia 14-3 | Philadelphia 14-3 |
| 5 | Philadelphia 14-3 | Buffalo 13-4 | Baltimore 12-5 |
| 6 | Tampa Bay 10-7 | Baltimore 12-5 | Buffalo 13-4 |
| 7 | Denver 10-7 | Green Bay 11-6 | Green Bay 11-6 |
| 8 | Minnesota 14-3 | Washington 12-5 | Washington 12-5 |
| 9 | LA Chargers 11-6 | LA Chargers 11-6 | LA Chargers 11-6 |
| 10 | Kansas City 15-2 | LA Rams 10-7 | Tampa Bay 10-7 |

Massey ranks by scoring margin, so Kansas City, which won 15 games mostly by small margins, drops to 10th, and Baltimore's large margins lift it to 2nd. Bradley-Terry and Colley ignore the score and look at who won and against whom, and Bradley-Terry also estimates the home edge, so their orders are close to the standings, adjusted for schedule. Massey's ratings are in points: Detroit at 13.8 and Baltimore at 9.9 means Massey expects Detroit by about 4 on a neutral field.

## A college season next to the AP poll

The 2015 FBS season through Nov 28, 708 games between FBS teams, ranked by four methods next to the AP poll released the next day:

| Rank | AP poll, Nov 29 | Bradley-Terry | Colley | Rothman's FACT | Elo |
| --- | --- | --- | --- | --- | --- |
| 1 | Clemson | Clemson | Alabama | Alabama | Clemson |
| 2 | Alabama | Iowa | Clemson | Oklahoma | Iowa |
| 3 | Oklahoma | Alabama | Iowa | Clemson | Oklahoma |
| 4 | Iowa | Oklahoma | Oklahoma | Ohio State | Ohio State |
| 5 | Michigan State | Michigan State | Michigan State | Iowa | Michigan State |
| 6 | Ohio State | Ohio State | Ohio State | Michigan State | Alabama |
| 7 | Stanford | Notre Dame | Stanford | Notre Dame | Houston |
| 8 | North Carolina | Stanford | Northwestern | Stanford | North Carolina |
| 9 | Notre Dame | Northwestern | Notre Dame | Baylor | Stanford |
| 10 | Florida State | TCU | TCU | TCU | Notre Dame |

The methods see only scores and results, and the voters see much more, yet the same six teams lead every column. Michigan State is 5th in the AP poll and 5th or 6th by every method here. The games are in `src/test/resources/cfootball`, and `src/test/resources/fbs2015.txt` lists the 128 FBS teams. The poll is from [Wikipedia's 2015 FBS rankings](https://en.wikipedia.org/wiki/2015_NCAA_Division_I_FBS_football_rankings).

## How well they predict

Ten-fold cross-validation: each method ranks the season without a tenth of the games, then predicts that tenth. Log loss is lower when the win chances are better; 0.693 is a coin flip.

| Method | NFL 2016, 2023, 2024 accuracy | NFL 2016, 2023, 2024 log loss | College 2015 accuracy | College 2015 log loss |
| --- | --- | --- | --- | --- |
| Massey | 0.643 | 0.636 | 0.795 | 0.422 |
| Offense-Defense | 0.638 | 0.651 | 0.781 | 0.496 |
| Rothman's FACT | 0.651 | 0.625 | 0.766 | 0.480 |
| Markov | 0.656 | 0.633 | 0.751 | 0.513 |
| Bradley-Terry | 0.650 | 0.646 | 0.755 | 0.491 |
| Glicko-2 | 0.650 | 0.657 | 0.742 | 0.509 |
| Glicko | 0.643 | 0.635 | 0.733 | 0.549 |
| Colley | 0.657 | 0.665 | 0.757 | 0.551 |
| Elo | 0.636 | 0.648 | 0.728 | 0.620 |
| Keener | 0.620 | 0.665 | 0.626 | 0.645 |

The NFL figures combine three seasons, each ranked on its own with its playoffs included, using dates and home teams from [nflverse](https://github.com/nflverse/nfldata). All methods ran with their defaults, so home field was estimated only by Massey, Bradley-Terry and Rothman's FACT. The data is in `src/test/resources`.

## The API

### Teams and games

```java
Team msu = Team.of("Michigan State University");      // the name is the id
Team um = new Team("UM", "Michigan");                 // id and name
Team uiuc = new Team("UIUC", "Illinois", "Big Ten");  // with a group, such as a conference

Game.of(msu, 21, um, 14)                              // a scored game
Game.win(uiuc, um)                                    // only the winner is known
Game.tie(msu, uiuc)                                   // a tie with no score
Game.of(msu, 21, um, 14).atHome(um)                   // UM at home; no atHome means a neutral or unknown site
Game.of(msu, 21, um, 14).on(LocalDate.of(2026, 9, 5))
```

`League.builder()` adds the teams it sees in games; add teams with no games with `team(...)`. A league is immutable. `league.record(team)` gives wins, losses, ties and points; `league.through(date)` keeps the games up to a date; `league.withoutTeamsWithNoGames()` drops teams that never played.

### Rankings

Every method is built with a builder, and `builder().build()` gives its defaults:

```java
RankingAlgorithm massey = MasseyRank.builder().marginCap(28).build();
Ranking ranking = massey.rank(league);

ranking.ratings();                    // best first; equal values share a rank (1, 2, 2, 4)
ranking.of(team).value();             // the rating; what it means depends on the method
ranking.of(team).deviation();         // the ±, for Glicko and Glicko-2
ranking.of(team).details();           // e.g. OffenseDefenseRank.OFFENSE
ranking.details().get(Ranking.HOME_ADVANTAGE);
```

A method never changes the league, so you can run several on the same league and compare them.

### Win chances

```java
ranking.probability(msu, um);                        // MSU beats UM at a neutral site
ranking.probability(Game.win(msu, um).atHome(msu));  // the game's first team wins, with its home team
ranking.probabilityVsAverage(msu);                   // MSU beats an average team
ranking.winModel().kind();                           // NATIVE, MARGIN or FITTED
```

Bradley-Terry, Rothman's FACT, Glicko, Elo and Glicko-2 use their own formula (`NATIVE`). Massey turns its predicted margin into a chance with a normal curve, using the spread of its own misses (`MARGIN`), as Massey's site describes. Colley, Keener, Markov and Offense-Defense have no formula of their own, so a logistic curve is fitted to the league's games (`FITTED`).

### Scoring a method

```java
Evaluation.of(ranking, games);                            // on games you choose
Evaluation.crossValidated(method, league, 10);            // on games the method didn't see
```

Each gives the share of games the favorite won, the log loss and the Brier score.

### Game by game

`EloRank` and `Glicko2Rank` are `SequentialRankingAlgorithm`s. `history(league)` gives the ranking after each date (Elo) or rating period (Glicko-2). A win chance from the ranking before a game is a fair prediction of it. Games with no date are taken last, one at a time.

### Reports

```java
System.out.print(ReportFormatter.builder().build().format(league, ranking));
```

`headerLine` and `lineFormat` change the table; the line format's arguments are listed on `ReportFormatter`.

## Method details

### Colley

Wesley Colley's method rates a team by its wins and losses, adjusted for the strength of its schedule, and nothing else. It solves C r = b, where C has 2 plus the games played on the diagonal and minus the number of meetings off it, and b = 1 + (wins − losses) / 2. A tie counts as a game and adds nothing to b. Ratings average exactly 0.5. Good when only results should count, as in the BCS; weaker at prediction than Bradley-Terry. No settings. From Colley, "Colley's Bias Free College Football Ranking Method" (the paper is in `docs/Colley.pdf`).

### Bradley-Terry

Each team has a strength, and the chance that A beats B is strength(A) / (strength(A) + strength(B)). The strengths that best explain every result are found by Hunter's MM steps. Each team also plays `priorGames` pretend games against an average team, winning half, which keeps a team with one game from the top and gives unbeaten teams a finite strength. The rating is ln(strength), so 0 is average. Good for win/loss data and when you want real probabilities. Settings: `priorGames` (2), `homeAdvantage` (estimated, as a logit), `marginGrades` (off), `maxIterations`. From Bradley and Terry (1952) and Hunter, "MM algorithms for generalized Bradley-Terry models" (2004).

### Rothman's FACT

David Rothman's Foundation for the Analysis of Competitions and Tournaments, a college football ranking the BCS used from 1999 to 2001. It is Bradley-Terry with each win graded by its margin on a logistic curve, 1.81 logits per 15 points: a close win counts about 0.75 of a win and a blowout nearly a whole one. Ratings are on Rothman's points scale, with 0 as average. Good when margins matter but blowouts shouldn't count for too much. Settings: `priorGames` (2), `homeAdvantage` (estimated, in points), `maxIterations`.

### Massey

Kenneth Massey's least-squares method: each game says rating(A) − rating(B) + home edge ≈ margin, and the ratings fit every game as closely as possible. Ratings average 0 and are in points. A game without a score counts as a 1-point margin. Usually the best predictor when you have scores, but a blowout counts in full unless you cap it. Settings: `marginCap` (none), `homeAdvantage` (estimated).

### Keener

James Keener's method rates a team by its share of the points against each opponent, weighted by those opponents' ratings: the ratings are the Perron vector of the matrix of shares. Shares are skewed so a blowout doesn't count for too much, and divided by games played. Ratings sum to 1. Settings: `homeAdvantage` (0 points), `maxIterations`. From Keener, "The Perron-Frobenius theorem and the ranking of football teams" (SIAM Review, 1993).

### Markov

Each team votes for the opponents that beat it, by the points they scored against it (`Vote.POINTS`) or by their wins (`Vote.WINS`). A random voter follows the votes, and with chance 1 − `damping` jumps anywhere, as in Google's PageRank. Ratings are where the voter spends its time, and sum to 1. Settings: `vote` (points), `damping` (0.85), `homeAdvantage` (0 points), `maxIterations`. From Langville and Meyer, "Who's #1?" (2012).

### Offense-Defense

A good offense scores a lot against good defenses, and a good defense allows little against good offenses. Offense and defense ratings are worked out from each other until they settle; the overall rating is offense / defense. `Rating.details()` holds `OFFENSE` (higher is better) and `DEFENSE` (lower is better). Every game needs a score. Settings: `homeAdvantage` (0 points), `maxIterations`. From Langville and Meyer, "Who's #1?".

### Glicko

Mark Glickman's Glicko with the whole season as one rating period, for results with no order. Every team starts at 1500 ± 350, and the ± shrinks as it plays. The period is solved again with the opponents' new ratings until nothing moves. Settings: `homeAdvantage` (0 rating points), `maxIterations`.

### Elo

Arpad Elo's ratings, taking games in date order. Each game moves both ratings by k × (result − expected), where expected = 1 / (1 + 10^(−gap / 400)). With `marginOfVictory`, a bigger margin moves ratings more, using FiveThirtyEight's multiplier. Settings: `k` (20), `homeAdvantage` (0 rating points), `marginOfVictory` (off), `startRating` (1500).

### Glicko-2

Mark Glickman's Glicko-2, taking games in rating periods of `periodDays` days. Within a period every team is updated at once against its opponents' ratings at the start of the period. A team that sits out keeps its rating while its ± grows. Each team also has a volatility, how erratic its results are. Settings: `tau` (0.5), `periodDays` (7), `homeAdvantage` (0 rating points), `startRating` (1500), `startDeviation` (350), `startVolatility` (0.06). From Glickman, "Example of the Glicko-2 system".

## Building

`mvn verify` builds and tests the library; the build fails under 80% line coverage. A push to `main` publishes a new version to GitHub Packages when the version in `pom.xml` is new. `src/main/basic/` holds the original BASIC programs.

## License

Apache License 2.0; see [LICENSE](LICENSE).
