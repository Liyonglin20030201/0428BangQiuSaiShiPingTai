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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
}
