package com.baseball.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baseball.common.Result;
import com.baseball.entity.GameTrend;
import com.baseball.entity.HeatmapData;
import com.baseball.entity.PlayerStats;
import com.baseball.entity.TeamStats;
import com.baseball.service.GameTrendService;
import com.baseball.service.HeatmapDataService;
import com.baseball.service.PlayerStatsService;
import com.baseball.service.TeamStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private PlayerStatsService playerStatsService;
    
    @Autowired
    private TeamStatsService teamStatsService;
    
    @Autowired
    private GameTrendService gameTrendService;
    
    @Autowired
    private HeatmapDataService heatmapDataService;

    @GetMapping("/player-stats/page")
    public Result<Page<PlayerStats>> getPlayerStatsPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(required = false) String position) {
        Page<PlayerStats> page = playerStatsService.getPage(
                new Page<>(current, size), teamId, seasonId, position
        );
        return Result.success(page);
    }

    @GetMapping("/player-stats/rank/batting")
    public Result<List<PlayerStats>> getBattingRank(
            @RequestParam(required = false) Long seasonId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<PlayerStats> stats = playerStatsService.getBattingRank(seasonId, limit);
        return Result.success(stats);
    }

    @GetMapping("/player-stats/rank/pitching")
    public Result<List<PlayerStats>> getPitchingRank(
            @RequestParam(required = false) Long seasonId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<PlayerStats> stats = playerStatsService.getPitchingRank(seasonId, limit);
        return Result.success(stats);
    }

    @GetMapping("/player-stats/{playerId}/season/{seasonId}")
    public Result<PlayerStats> getPlayerStatsBySeason(
            @PathVariable Long playerId,
            @PathVariable Long seasonId) {
        PlayerStats stats = playerStatsService.getPlayerStatsBySeason(playerId, seasonId);
        return Result.success(stats);
    }

    @GetMapping("/player-stats/{playerId}/career")
    public Result<List<PlayerStats>> getPlayerCareerStats(@PathVariable Long playerId) {
        List<PlayerStats> stats = playerStatsService.getPlayerCareerStats(playerId);
        return Result.success(stats);
    }

    @GetMapping("/team-stats/page")
    public Result<Page<TeamStats>> getTeamStatsPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long seasonId) {
        Page<TeamStats> page = teamStatsService.getPage(
                new Page<>(current, size), seasonId
        );
        return Result.success(page);
    }

    @GetMapping("/team-stats/standings")
    public Result<List<TeamStats>> getStandings(@RequestParam(required = false) Long seasonId) {
        List<TeamStats> standings = teamStatsService.getStandings(seasonId);
        return Result.success(standings);
    }

    @GetMapping("/team-stats/{teamId}/season/{seasonId}")
    public Result<TeamStats> getTeamStatsBySeason(
            @PathVariable Long teamId,
            @PathVariable Long seasonId) {
        TeamStats stats = teamStatsService.getTeamStatsBySeason(teamId, seasonId);
        return Result.success(stats);
    }

    @GetMapping("/team-stats/{teamId}/win-rate-trend")
    public Result<List<TeamStats>> getWinRateTrend(
            @PathVariable Long teamId,
            @RequestParam(required = false) Long seasonId) {
        List<TeamStats> trend = teamStatsService.getWinRateTrend(teamId, seasonId);
        return Result.success(trend);
    }

    @GetMapping("/game-trend/page")
    public Result<Page<GameTrend>> getGameTrendPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<GameTrend> page = gameTrendService.getPage(
                new Page<>(current, size), teamId, seasonId, startDate, endDate
        );
        return Result.success(page);
    }

    @GetMapping("/game-trend/recent/{teamId}")
    public Result<List<GameTrend>> getTeamRecentGames(
            @PathVariable Long teamId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<GameTrend> games = gameTrendService.getTeamRecentGames(teamId, seasonId, limit);
        return Result.success(games);
    }

    @GetMapping("/game-trend/analysis/{teamId}")
    public Result<Map<String, Object>> getTeamGameAnalysis(
            @PathVariable Long teamId,
            @RequestParam(required = false) Long seasonId) {
        Map<String, Object> analysis = gameTrendService.getTeamGameAnalysis(teamId, seasonId);
        return Result.success(analysis);
    }

    @GetMapping("/game-trend/score-comparison")
    public Result<List<Map<String, Object>>> getScoreComparison(
            @RequestParam Long homeTeamId,
            @RequestParam Long awayTeamId,
            @RequestParam(required = false) Long seasonId) {
        List<Map<String, Object>> comparison = gameTrendService.getScoreComparison(homeTeamId, awayTeamId, seasonId);
        return Result.success(comparison);
    }

    @GetMapping("/heatmap/page")
    public Result<Page<HeatmapData>> getHeatmapPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) Long playerId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(required = false) Integer heatmapType) {
        Page<HeatmapData> page = heatmapDataService.getPage(
                new Page<>(current, size), teamId, playerId, seasonId, heatmapType
        );
        return Result.success(page);
    }

    @GetMapping("/heatmap/team/{teamId}")
    public Result<List<HeatmapData>> getTeamHeatmap(
            @PathVariable Long teamId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(required = false) Integer heatmapType) {
        List<HeatmapData> heatmap = heatmapDataService.getHeatmapByTeam(teamId, seasonId, heatmapType);
        return Result.success(heatmap);
    }

    @GetMapping("/heatmap/player/{playerId}")
    public Result<List<HeatmapData>> getPlayerHeatmap(
            @PathVariable Long playerId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(required = false) Integer heatmapType) {
        List<HeatmapData> heatmap = heatmapDataService.getHeatmapByPlayer(playerId, seasonId, heatmapType);
        return Result.success(heatmap);
    }

    @GetMapping("/heatmap/aggregated")
    public Result<List<Map<String, Object>>> getAggregatedHeatmap(
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) Long playerId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(required = false) Integer heatmapType) {
        List<Map<String, Object>> aggregated = heatmapDataService.getAggregatedHeatmap(teamId, playerId, seasonId, heatmapType);
        return Result.success(aggregated);
    }

    @GetMapping("/charts/team-win-rate-trend")
    public Result<Map<String, Object>> getTeamWinRateTrendChart(
            @RequestParam Long teamId,
            @RequestParam(required = false) Long seasonId) {
        List<TeamStats> trendList = teamStatsService.getWinRateTrend(teamId, seasonId);
        
        List<String> xAxisData = new ArrayList<>();
        List<BigDecimal> winRateData = new ArrayList<>();
        List<Integer> winsData = new ArrayList<>();
        List<Integer> lossesData = new ArrayList<>();
        
        for (TeamStats stats : trendList) {
            xAxisData.add(stats.getCreateTime() != null ? stats.getCreateTime().toString() : "");
            winRateData.add(stats.getWinRate());
            winsData.add(stats.getWins());
            lossesData.add(stats.getLosses());
        }
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxisData", xAxisData);
        result.put("winRateData", winRateData);
        result.put("winsData", winsData);
        result.put("lossesData", lossesData);
        
        return Result.success(result);
    }

    @GetMapping("/charts/batting-rank")
    public Result<Map<String, Object>> getBattingRankChart(
            @RequestParam(required = false) Long seasonId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<PlayerStats> statsList = playerStatsService.getBattingRank(seasonId, limit);
        
        List<String> xAxisData = new ArrayList<>();
        List<BigDecimal> battingAvgData = new ArrayList<>();
        List<Integer> hitsData = new ArrayList<>();
        List<Integer> homeRunsData = new ArrayList<>();
        List<Integer> rbiData = new ArrayList<>();
        
        for (PlayerStats stats : statsList) {
            xAxisData.add(stats.getPlayerId() != null ? "球员" + stats.getPlayerId() : "未知");
            battingAvgData.add(stats.getBattingAvg());
            hitsData.add(stats.getHits());
            homeRunsData.add(stats.getHomeRuns());
            rbiData.add(stats.getRunsBattedIn());
        }
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxisData", xAxisData);
        result.put("battingAvgData", battingAvgData);
        result.put("hitsData", hitsData);
        result.put("homeRunsData", homeRunsData);
        result.put("rbiData", rbiData);
        
        return Result.success(result);
    }

    @GetMapping("/charts/pitching-rank")
    public Result<Map<String, Object>> getPitchingRankChart(
            @RequestParam(required = false) Long seasonId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<PlayerStats> statsList = playerStatsService.getPitchingRank(seasonId, limit);
        
        List<String> xAxisData = new ArrayList<>();
        List<BigDecimal> eraData = new ArrayList<>();
        List<BigDecimal> whipData = new ArrayList<>();
        List<Integer> strikeoutsData = new ArrayList<>();
        List<Integer> winsData = new ArrayList<>();
        List<Integer> savesData = new ArrayList<>();
        
        for (PlayerStats stats : statsList) {
            xAxisData.add(stats.getPlayerId() != null ? "球员" + stats.getPlayerId() : "未知");
            eraData.add(stats.getEra());
            whipData.add(stats.getWhip());
            strikeoutsData.add(stats.getStrikeoutsPitched());
            winsData.add(stats.getWins());
            savesData.add(stats.getSaves());
        }
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxisData", xAxisData);
        result.put("eraData", eraData);
        result.put("whipData", whipData);
        result.put("strikeoutsData", strikeoutsData);
        result.put("winsData", winsData);
        result.put("savesData", savesData);
        
        return Result.success(result);
    }

    @GetMapping("/charts/game-score-trend")
    public Result<Map<String, Object>> getGameScoreTrendChart(
            @RequestParam Long teamId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<GameTrend> gameList = gameTrendService.getTeamRecentGames(teamId, seasonId, limit);
        
        List<String> xAxisData = new ArrayList<>();
        List<Integer> homeScoreData = new ArrayList<>();
        List<Integer> awayScoreData = new ArrayList<>();
        List<Integer> runDiffData = new ArrayList<>();
        List<Map<String, Object>> resultData = new ArrayList<>();
        
        for (GameTrend game : gameList) {
            xAxisData.add(game.getGameDate() != null ? game.getGameDate().toString() : "");
            
            if (game.getHomeTeamId() != null && game.getHomeTeamId().equals(teamId)) {
                homeScoreData.add(game.getHomeScore());
                awayScoreData.add(game.getAwayScore());
                runDiffData.add(game.getHomeScore() - game.getAwayScore());
            } else {
                homeScoreData.add(game.getAwayScore());
                awayScoreData.add(game.getHomeScore());
                runDiffData.add(game.getAwayScore() - game.getHomeScore());
            }
            
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("gameDate", game.getGameDate());
            item.put("homeTeamId", game.getHomeTeamId());
            item.put("awayTeamId", game.getAwayTeamId());
            item.put("homeScore", game.getHomeScore());
            item.put("awayScore", game.getAwayScore());
            item.put("isWin", game.getWinningTeamId() != null && game.getWinningTeamId().equals(teamId));
            resultData.add(item);
        }
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxisData", xAxisData);
        result.put("homeScoreData", homeScoreData);
        result.put("awayScoreData", awayScoreData);
        result.put("runDiffData", runDiffData);
        result.put("resultData", resultData);
        
        return Result.success(result);
    }

    @GetMapping("/charts/standings-bar")
    public Result<Map<String, Object>> getStandingsBarChart(
            @RequestParam(required = false) Long seasonId) {
        List<TeamStats> standings = teamStatsService.getStandings(seasonId);
        
        List<String> xAxisData = new ArrayList<>();
        List<Integer> winsData = new ArrayList<>();
        List<Integer> lossesData = new ArrayList<>();
        List<BigDecimal> winRateData = new ArrayList<>();
        List<Integer> runDiffData = new ArrayList<>();
        
        for (TeamStats stats : standings) {
            xAxisData.add(stats.getTeamId() != null ? "球队" + stats.getTeamId() : "未知");
            winsData.add(stats.getWins());
            lossesData.add(stats.getLosses());
            winRateData.add(stats.getWinRate());
            runDiffData.add(stats.getRunDifference());
        }
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("xAxisData", xAxisData);
        result.put("winsData", winsData);
        result.put("lossesData", lossesData);
        result.put("winRateData", winRateData);
        result.put("runDiffData", runDiffData);
        
        return Result.success(result);
    }

    @GetMapping("/charts/player-stats-comparison")
    public Result<Map<String, Object>> getPlayerStatsComparisonChart(
            @RequestParam List<Long> playerIds,
            @RequestParam(required = false) Long seasonId) {
        List<Map<String, Object>> playerDataList = new ArrayList<>();
        List<String> playerNames = new ArrayList<>();
        
        for (Long playerId : playerIds) {
            PlayerStats stats = playerStatsService.getPlayerStatsBySeason(playerId, seasonId);
            if (stats != null) {
                Map<String, Object> playerStats = new LinkedHashMap<>();
                playerStats.put("playerId", playerId);
                playerStats.put("battingAvg", stats.getBattingAvg());
                playerStats.put("onBasePct", stats.getOnBasePct());
                playerStats.put("sluggingPct", stats.getSluggingPct());
                playerStats.put("ops", stats.getOps());
                playerStats.put("homeRuns", stats.getHomeRuns());
                playerStats.put("runsBattedIn", stats.getRunsBattedIn());
                playerStats.put("stolenBases", stats.getStolenBases());
                playerDataList.add(playerStats);
                playerNames.add("球员" + playerId);
            }
        }
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("playerNames", playerNames);
        result.put("playerDataList", playerDataList);
        
        return Result.success(result);
    }

    @PostMapping("/heatmap/generate/game/{scheduleId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> generateHeatmapFromGame(@PathVariable Long scheduleId) {
        heatmapDataService.generateHeatmapFromGame(scheduleId);
        return Result.success();
    }

    @PostMapping("/heatmap/generate/season/{seasonId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> generateHeatmapFromSeason(
            @PathVariable Long seasonId,
            @RequestParam(required = false) Integer heatmapType) {
        heatmapDataService.generateHeatmapFromSeason(seasonId, heatmapType);
        return Result.success();
    }

    @PostMapping("/heatmap/generate/player/{playerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> generateHeatmapFromPlayer(
            @PathVariable Long playerId,
            @RequestParam(required = false) Long seasonId,
            @RequestParam(required = false) Integer heatmapType) {
        heatmapDataService.generateHeatmapFromPlayer(playerId, seasonId, heatmapType);
        return Result.success();
    }

    @PostMapping("/heatmap/generate/batter/{playerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> generateBatterHeatmap(
            @PathVariable Long playerId,
            @RequestParam(required = false) Long seasonId) {
        heatmapDataService.generateBatterHeatmap(playerId, seasonId);
        return Result.success();
    }

    @PostMapping("/heatmap/generate/pitcher/{playerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> generatePitcherHeatmap(
            @PathVariable Long playerId,
            @RequestParam(required = false) Long seasonId) {
        heatmapDataService.generatePitcherHeatmap(playerId, seasonId);
        return Result.success();
    }

    @PostMapping("/heatmap/generate/defense/{teamId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> generateDefenseHeatmap(
            @PathVariable Long teamId,
            @RequestParam(required = false) Long seasonId) {
        heatmapDataService.generateDefenseHeatmap(teamId, seasonId);
        return Result.success();
    }

    @PostMapping("/heatmap/generate/baserunning/{playerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public Result<Void> generateBaseRunningHeatmap(
            @PathVariable Long playerId,
            @RequestParam(required = false) Long seasonId) {
        heatmapDataService.generateBaseRunningHeatmap(playerId, seasonId);
        return Result.success();
    }

    @PostMapping("/heatmap/regenerate/all/{seasonId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> regenerateAllHeatmaps(@PathVariable Long seasonId) {
        heatmapDataService.regenerateAllHeatmaps(seasonId);
        return Result.success();
    }

    @GetMapping("/heatmap/status/{seasonId}")
    public Result<Map<String, Object>> getHeatmapGenerationStatus(@PathVariable Long seasonId) {
        Map<String, Object> status = heatmapDataService.getHeatmapGenerationStatus(seasonId);
        return Result.success(status);
    }
}
