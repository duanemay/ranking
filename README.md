# Ranking

Ranking algorithms for teams from game results, used mainly for college football.

- `ColleyRank`: the Colley matrix method (paper in `docs/Colley.pdf`).
- `DuaneRank`, `FactRank`, `OldFactRank`: Duane's own methods.
- `ReportFormatter`: prints the ranked table.
- `bin/downloadCollegeFootballScores.sh` fetches scores; `bin/rankCollegeFootballTeams.sh` ranks them.
- `src/main/basic/`: the original BASIC programs.

A library and app used by [coffeerankings](https://github.com/duanemay/coffeerankings) and [ratings-analyzer](https://github.com/duanemay/ratings-analyzer). Build with `bin/buildAll.sh` (Maven).
