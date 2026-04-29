<template>
  <div class="stats-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="赛季">
          <el-select v-model="filterForm.seasonId" placeholder="请选择赛季" clearable>
            <el-option v-for="season in seasons" :key="season.id" :label="season.seasonName" :value="season.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="球队">
          <el-select v-model="filterForm.teamId" placeholder="请选择球队" clearable>
            <el-option v-for="team in teams" :key="team.id" :label="team.teamName" :value="team.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="位置">
          <el-select v-model="filterForm.position" placeholder="请选择位置" clearable>
            <el-option label="投手" value="投手" />
            <el-option label="捕手" value="捕手" />
            <el-option label="一垒手" value="一垒手" />
            <el-option label="二垒手" value="二垒手" />
            <el-option label="三垒手" value="三垒手" />
            <el-option label="游击手" value="游击手" />
            <el-option label="左外野手" value="左外野手" />
            <el-option label="中外野手" value="中外野手" />
            <el-option label="右外野手" value="右外野手" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-tabs v-model="activeTab" class="stats-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="球队排名" name="standings">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>球队胜率排行榜</span>
              <el-button type="primary" size="small" @click="generateTeamReport">生成球队报告</el-button>
            </div>
          </template>
          <el-table :data="standings" style="width: 100%">
            <el-table-column type="index" label="排名" width="80" align="center">
              <template #default="{ $index }">
                <span v-if="$index < 3" class="rank-top">{{ $index + 1 }}</span>
                <span v-else>{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="teamName" label="球队" width="150" />
            <el-table-column prop="gamesPlayed" label="场次" width="80" align="center" />
            <el-table-column prop="wins" label="胜" width="60" align="center" />
            <el-table-column prop="losses" label="负" width="60" align="center" />
            <el-table-column prop="winRate" label="胜率" width="100" align="center">
              <template #default="{ row }">
                <el-progress :percentage="(row.winRate * 100).toFixed(1)" :stroke-width="10" :color="getWinRateColor(row.winRate)" />
              </template>
            </el-table-column>
            <el-table-column prop="runsScored" label="得分" width="80" align="center" />
            <el-table-column prop="runsAllowed" label="失分" width="80" align="center" />
            <el-table-column prop="runDifference" label="净胜分" width="100" align="center">
              <template #default="{ row }">
                <span :class="row.runDifference >= 0 ? 'text-green' : 'text-red'">
                  {{ row.runDifference >= 0 ? '+' : '' }}{{ row.runDifference }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="positionInStandings" label="排名变化" width="100" align="center">
              <template #default="{ row }">
                <span v-if="row.currentStreak > 0" class="text-green">
                  <el-icon><ArrowUp /></el-icon>{{ row.currentStreak }}连胜
                </span>
                <span v-else-if="row.currentStreak < 0" class="text-red">
                  <el-icon><ArrowDown /></el-icon>{{ Math.abs(row.currentStreak) }}连败
                </span>
                <span v-else>无变化</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="球员排行榜" name="players">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>打击率排行榜</span>
              </template>
              <el-table :data="battingRank" style="width: 100%">
                <el-table-column type="index" label="排名" width="60" align="center" />
                <el-table-column prop="playerName" label="球员" width="120" />
                <el-table-column prop="teamName" label="球队" width="100" />
                <el-table-column prop="battingAvg" label="打击率" width="100" align="center">
                  <template #default="{ row }">
                    <span class="highlight-text">{{ row.battingAvg?.toFixed(3) }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="hits" label="安打" width="80" align="center" />
                <el-table-column prop="homeRuns" label="本垒打" width="80" align="center" />
                <el-table-column prop="runsBattedIn" label="打点" width="80" align="center" />
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>投手自责分率排行榜</span>
              </template>
              <el-table :data="pitchingRank" style="width: 100%">
                <el-table-column type="index" label="排名" width="60" align="center" />
                <el-table-column prop="playerName" label="球员" width="120" />
                <el-table-column prop="teamName" label="球队" width="100" />
                <el-table-column prop="era" label="ERA" width="100" align="center">
                  <template #default="{ row }">
                    <span class="highlight-text">{{ row.era?.toFixed(2) }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="inningsPitched" label="局数" width="80" align="center" />
                <el-table-column prop="strikeoutsPitched" label="三振" width="80" align="center" />
                <el-table-column prop="whip" label="WHIP" width="100" align="center">
                  <template #default="{ row }">
                    {{ row.whip?.toFixed(3) }}
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane label="比赛走势" name="trend">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>近期比赛走势分析</span>
              <el-select v-model="selectedTeamId" placeholder="选择球队" style="width: 150px; margin-left: 20px" @change="loadTeamTrend">
                <el-option v-for="team in teams" :key="team.id" :label="team.teamName" :value="team.id" />
              </el-select>
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :span="16">
              <div class="chart-container">
                <h4>近10场比赛得失分走势</h4>
                <div class="chart-placeholder">
                  <el-empty description="图表组件加载中" />
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <el-card class="analysis-card">
                <template #header>
                  <span>球队分析</span>
                </template>
                <div class="analysis-item">
                  <span class="analysis-label">总战绩</span>
                  <span class="analysis-value">{{ teamAnalysis?.wins || 0 }}胜 {{ teamAnalysis?.losses || 0 }}负</span>
                </div>
                <div class="analysis-item">
                  <span class="analysis-label">主场战绩</span>
                  <span class="analysis-value">{{ teamAnalysis?.homeWins || 0 }}胜 {{ teamAnalysis?.homeLosses || 0 }}负</span>
                </div>
                <div class="analysis-item">
                  <span class="analysis-label">客场战绩</span>
                  <span class="analysis-value">{{ teamAnalysis?.awayWins || 0 }}胜 {{ teamAnalysis?.awayLosses || 0 }}负</span>
                </div>
                <div class="analysis-item">
                  <span class="analysis-label">场均得分</span>
                  <span class="analysis-value highlight-text">{{ teamAnalysis?.avgRunsScored || 0 }}</span>
                </div>
                <div class="analysis-item">
                  <span class="analysis-label">场均失分</span>
                  <span class="analysis-value">{{ teamAnalysis?.avgRunsAllowed || 0 }}</span>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <el-table :data="recentGames" style="width: 100%; margin-top: 20px">
            <el-table-column prop="gameDate" label="日期" width="120" />
            <el-table-column label="对阵" width="200">
              <template #default="{ row }">
                <span>{{ row.isHomeWin ? '🏠' : '✈️' }} {{ row.homeTeam }} vs {{ row.awayTeam }}</span>
              </template>
            </el-table-column>
            <el-table-column label="比分" width="150" align="center">
              <template #default="{ row }">
                <span :class="row.homeScore > row.awayScore ? 'text-green' : 'text-red'">{{ row.homeScore }}</span>
                <span> : </span>
                <span :class="row.awayScore > row.homeScore ? 'text-green' : 'text-red'">{{ row.awayScore }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="runDifference" label="分差" width="80" align="center">
              <template #default="{ row }">
                <span :class="row.runDifference >= 0 ? 'text-green' : 'text-red'">
                  {{ row.runDifference >= 0 ? '+' : '' }}{{ row.runDifference }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="结果" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.isHomeWin ? 'success' : 'danger'">
                  {{ row.isHomeWin ? '胜' : '负' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="热力图" name="heatmap">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>赛场热力图</span>
              <div class="heatmap-controls">
                <el-radio-group v-model="heatmapType" size="small" @change="loadHeatmapData">
                  <el-radio :value="0">击球位置</el-radio>
                  <el-radio :value="1">投球位置</el-radio>
                  <el-radio :value="2">防守位置</el-radio>
                </el-radio-group>
                <el-select v-model="heatmapTeamId" placeholder="选择球队" size="small" style="width: 150px" @change="loadHeatmapData">
                  <el-option v-for="team in teams" :key="team.id" :label="team.teamName" :value="team.id" />
                </el-select>
              </div>
            </div>
          </template>
          <div class="heatmap-container">
            <div class="baseball-field">
              <div class="field-background"></div>
              <div class="heatmap-overlay">
                <div 
                  v-for="(point, index) in heatmapData" 
                  :key="index"
                  class="heatmap-point"
                  :style="getHeatmapPointStyle(point)"
                ></div>
              </div>
            </div>
            <div class="heatmap-legend">
              <div class="legend-item">
                <div class="legend-color low"></div>
                <span>低密度</span>
              </div>
              <div class="legend-item">
                <div class="legend-color medium"></div>
                <span>中等密度</span>
              </div>
              <div class="legend-item">
                <div class="legend-color high"></div>
                <span>高密度</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="数据报告" name="reports">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>数据报告管理</span>
              <el-button type="primary" @click="showGenerateReportDialog">
                <el-icon><Plus /></el-icon> 生成新报告
              </el-button>
            </div>
          </template>
          <el-table :data="reports" style="width: 100%">
            <el-table-column prop="reportName" label="报告名称" min-width="200" />
            <el-table-column prop="reportType" label="报告类型" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="getReportTagType(row.reportType)">{{ getReportTypeName(row.reportType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="generateTime" label="生成时间" width="180" />
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="{ row }">
                <el-button type="primary" link size="small" :disabled="row.status !== 1" @click="viewReport(row)">查看</el-button>
                <el-button type="warning" link size="small" @click="regenerateReport(row)">重新生成</el-button>
                <el-button type="primary" link size="small" :disabled="row.status !== 1" @click="downloadReport(row)">下载</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="pagination.current"
            :page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            style="margin-top: 20px; justify-content: flex-end"
            @size-change="loadReports"
            @current-change="loadReports"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="generateReportDialogVisible" title="生成数据报告" width="500px">
      <el-form :model="reportForm" label-width="100px">
        <el-form-item label="报告名称">
          <el-input v-model="reportForm.reportName" placeholder="请输入报告名称" />
        </el-form-item>
        <el-form-item label="报告类型">
          <el-select v-model="reportForm.reportType" placeholder="请选择报告类型" style="width: 100%">
            <el-option :label="球队报告" :value="0" />
            <el-option :label="球员报告" :value="1" />
            <el-option :label="赛季报告" :value="2" />
            <el-option :label="比赛报告" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标球队" v-if="reportForm.reportType === 0">
          <el-select v-model="reportForm.targetTeamId" placeholder="请选择球队" style="width: 100%">
            <el-option v-for="team in teams" :key="team.id" :label="team.teamName" :value="team.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="赛季">
          <el-select v-model="reportForm.seasonId" placeholder="请选择赛季" style="width: 100%">
            <el-option v-for="season in seasons" :key="season.id" :label="season.seasonName" :value="season.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateReportDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGenerateReport">生成报告</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reportDetailVisible" title="报告详情" width="800px">
      <div class="report-detail">
        <h3>{{ currentReport?.reportName }}</h3>
        <div class="report-meta">
          <span>生成时间：{{ currentReport?.generateTime }}</span>
          <span>报告类型：{{ getReportTypeName(currentReport?.reportType) }}</span>
        </div>
        <el-divider />
        <div class="report-content">
          <el-empty description="报告内容预览区域" v-if="!currentReport?.reportData" />
          <div v-else class="report-data">
            <pre>{{ currentReport.reportData }}</pre>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowUp, ArrowDown, Plus } from '@element-plus/icons-vue'

const activeTab = ref('standings')
const generateReportDialogVisible = ref(false)
const reportDetailVisible = ref(false)

const filterForm = reactive({
  seasonId: null,
  teamId: null,
  position: null
})

const seasons = ref([])
const teams = ref([])
const standings = ref([])
const battingRank = ref([])
const pitchingRank = ref([])
const recentGames = ref([])
const teamAnalysis = ref(null)
const selectedTeamId = ref(null)
const heatmapType = ref(0)
const heatmapTeamId = ref(null)
const heatmapData = ref([])
const reports = ref([])
const currentReport = ref(null)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const reportForm = reactive({
  reportName: '',
  reportType: 0,
  targetTeamId: null,
  seasonId: null
})

const mockStandings = [
  { teamName: '北京猛虎队', gamesPlayed: 50, wins: 35, losses: 15, winRate: 0.700, runsScored: 280, runsAllowed: 180, runDifference: 100, currentStreak: 3, positionInStandings: 1 },
  { teamName: '上海金鹰队', gamesPlayed: 50, wins: 32, losses: 18, winRate: 0.640, runsScored: 260, runsAllowed: 200, runDifference: 60, currentStreak: 2, positionInStandings: 2 },
  { teamName: '广东猎豹队', gamesPlayed: 50, wins: 28, losses: 22, winRate: 0.560, runsScored: 240, runsAllowed: 220, runDifference: 20, currentStreak: -1, positionInStandings: 3 },
  { teamName: '天津雄狮队', gamesPlayed: 50, wins: 25, losses: 25, winRate: 0.500, runsScored: 220, runsAllowed: 220, runDifference: 0, currentStreak: 0, positionInStandings: 4 },
  { teamName: '江苏钜马队', gamesPlayed: 50, wins: 22, losses: 28, winRate: 0.440, runsScored: 200, runsAllowed: 240, runDifference: -40, currentStreak: 1, positionInStandings: 5 },
  { teamName: '四川蛟龙队', gamesPlayed: 50, wins: 18, losses: 32, winRate: 0.360, runsScored: 180, runsAllowed: 260, runDifference: -80, currentStreak: -3, positionInStandings: 6 }
]

const mockBattingRank = [
  { playerName: '张三', teamName: '北京猛虎队', battingAvg: 0.342, hits: 78, homeRuns: 12, runsBattedIn: 45 },
  { playerName: '李四', teamName: '上海金鹰队', battingAvg: 0.328, hits: 72, homeRuns: 15, runsBattedIn: 50 },
  { playerName: '王五', teamName: '广东猎豹队', battingAvg: 0.315, hits: 68, homeRuns: 10, runsBattedIn: 40 },
  { playerName: '赵六', teamName: '天津雄狮队', battingAvg: 0.308, hits: 65, homeRuns: 8, runsBattedIn: 38 },
  { playerName: '钱七', teamName: '江苏钜马队', battingAvg: 0.298, hits: 62, homeRuns: 11, runsBattedIn: 42 }
]

const mockPitchingRank = [
  { playerName: '陈一', teamName: '北京猛虎队', era: 2.45, inningsPitched: 85, strikeoutsPitched: 95, whip: 1.05 },
  { playerName: '刘二', teamName: '上海金鹰队', era: 2.87, inningsPitched: 82, strikeoutsPitched: 88, whip: 1.15 },
  { playerName: '周三', teamName: '广东猎豹队', era: 3.12, inningsPitched: 78, strikeoutsPitched: 82, whip: 1.22 },
  { playerName: '吴四', teamName: '天津雄狮队', era: 3.45, inningsPitched: 75, strikeoutsPitched: 78, whip: 1.28 },
  { playerName: '郑五', teamName: '江苏钜马队', era: 3.78, inningsPitched: 72, strikeoutsPitched: 72, whip: 1.35 }
]

const mockRecentGames = [
  { gameDate: '2024-04-28', homeTeam: '北京猛虎队', awayTeam: '上海金鹰队', homeScore: 5, awayScore: 3, runDifference: 2, isHomeWin: true },
  { gameDate: '2024-04-26', homeTeam: '北京猛虎队', awayTeam: '广东猎豹队', homeScore: 4, awayScore: 2, runDifference: 2, isHomeWin: true },
  { gameDate: '2024-04-24', homeTeam: '天津雄狮队', awayTeam: '北京猛虎队', homeScore: 3, awayScore: 6, runDifference: 3, isHomeWin: false },
  { gameDate: '2024-04-22', homeTeam: '江苏钜马队', awayTeam: '北京猛虎队', homeScore: 5, awayScore: 2, runDifference: -3, isHomeWin: false },
  { gameDate: '2024-04-20', homeTeam: '北京猛虎队', awayTeam: '四川蛟龙队', homeScore: 7, awayScore: 1, runDifference: 6, isHomeWin: true }
]

const mockReports = [
  { id: 1, reportName: '2024赛季北京猛虎队分析报告', reportType: 0, generateTime: '2024-04-28 10:30:00', status: 1 },
  { id: 2, reportName: '球员张三赛季数据报告', reportType: 1, generateTime: '2024-04-27 15:45:00', status: 1 },
  { id: 3, reportName: '2024赛季中期总结报告', reportType: 2, generateTime: '2024-04-25 09:00:00', status: 1 },
  { id: 4, reportName: '北京猛虎队 vs 上海金鹰队比赛分析', reportType: 3, generateTime: '2024-04-28 16:00:00', status: 0 }
]

function getWinRateColor(winRate) {
  if (winRate >= 0.6) return '#67C23A'
  if (winRate >= 0.4) return '#E6A23C'
  return '#F56C6C'
}

function getReportTagType(type) {
  const types = { 0: 'primary', 1: 'success', 2: 'warning', 3: 'info' }
  return types[type] || 'info'
}

function getReportTypeName(type) {
  const names = { 0: '球队报告', 1: '球员报告', 2: '赛季报告', 3: '比赛报告' }
  return names[type] || '未知'
}

function getStatusTagType(status) {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '生成中', 1: '已完成', 2: '失败' }
  return texts[status] || '未知'
}

function getHeatmapPointStyle(point) {
  const intensity = point.count / 10
  const size = 20 + intensity * 30
  const opacity = 0.3 + intensity * 0.7
  return {
    left: `${point.xCoordinate * 100}%`,
    top: `${point.yCoordinate * 100}%`,
    width: `${size}px`,
    height: `${size}px`,
    opacity: opacity,
    backgroundColor: intensity > 0.7 ? '#F56C6C' : intensity > 0.4 ? '#E6A23C' : '#67C23A'
  }
}

function handleSearch() {
  ElMessage.success('查询条件已应用')
}

function handleReset() {
  filterForm.seasonId = null
  filterForm.teamId = null
  filterForm.position = null
}

function handleTabChange(tabName) {
  if (tabName === 'standings') {
    standings.value = mockStandings
  } else if (tabName === 'players') {
    battingRank.value = mockBattingRank
    pitchingRank.value = mockPitchingRank
  } else if (tabName === 'trend') {
    recentGames.value = mockRecentGames
    teamAnalysis.value = {
      wins: 35,
      losses: 15,
      homeWins: 20,
      homeLosses: 5,
      awayWins: 15,
      awayLosses: 10,
      avgRunsScored: 5.6,
      avgRunsAllowed: 3.6
    }
  } else if (tabName === 'heatmap') {
    loadHeatmapData()
  } else if (tabName === 'reports') {
    loadReports()
  }
}

function loadTeamTrend() {
  ElMessage.info('已加载球队数据')
}

function loadHeatmapData() {
  heatmapData.value = [
    { xCoordinate: 0.3, yCoordinate: 0.3, count: 5 },
    { xCoordinate: 0.5, yCoordinate: 0.25, count: 8 },
    { xCoordinate: 0.7, yCoordinate: 0.35, count: 6 },
    { xCoordinate: 0.4, yCoordinate: 0.5, count: 10 },
    { xCoordinate: 0.6, yCoordinate: 0.55, count: 7 },
    { xCoordinate: 0.5, yCoordinate: 0.4, count: 12 }
  ]
}

function loadReports() {
  reports.value = mockReports
  pagination.total = mockReports.length
}

function showGenerateReportDialog() {
  reportForm.reportName = ''
  reportForm.reportType = 0
  reportForm.targetTeamId = null
  reportForm.seasonId = null
  generateReportDialogVisible.value = true
}

function handleGenerateReport() {
  if (!reportForm.reportName) {
    ElMessage.warning('请输入报告名称')
    return
  }
  ElMessage.success('报告生成任务已提交')
  generateReportDialogVisible.value = false
}

function viewReport(row) {
  currentReport.value = row
  reportDetailVisible.value = true
}

function regenerateReport(row) {
  ElMessage.success('重新生成报告任务已提交')
}

function downloadReport(row) {
  ElMessage.success('报告下载已开始')
}

function generateTeamReport() {
  showGenerateReportDialog()
  reportForm.reportType = 0
}

onMounted(() => {
  standings.value = mockStandings
  teams.value = [
    { id: 1, teamName: '北京猛虎队' },
    { id: 2, teamName: '上海金鹰队' },
    { id: 3, teamName: '广东猎豹队' },
    { id: 4, teamName: '天津雄狮队' },
    { id: 5, teamName: '江苏钜马队' },
    { id: 6, teamName: '四川蛟龙队' }
  ]
  seasons.value = [
    { id: 1, seasonName: '2024赛季' },
    { id: 2, seasonName: '2023赛季' }
  ]
})
</script>

<style lang="scss" scoped>
.stats-container {
  .filter-card {
    margin-bottom: 20px;
  }

  .filter-form {
    display: flex;
    flex-wrap: wrap;
  }

  .stats-tabs {
    .el-tabs__header {
      margin-bottom: 20px;
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .rank-top {
    font-weight: bold;
    color: #409EFF;
  }

  .highlight-text {
    font-weight: 600;
    color: #409EFF;
  }

  .text-green {
    color: #67C23A;
  }

  .text-red {
    color: #F56C6C;
  }

  .chart-container {
    h4 {
      margin-bottom: 15px;
      color: #303133;
    }

    .chart-placeholder {
      height: 300px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f5f7fa;
      border-radius: 4px;
    }
  }

  .analysis-card {
    .analysis-item {
      display: flex;
      justify-content: space-between;
      padding: 10px 0;
      border-bottom: 1px solid #ebeef5;

      &:last-child {
        border-bottom: none;
      }

      .analysis-label {
        color: #909399;
      }

      .analysis-value {
        font-weight: 600;

        &.highlight-text {
          color: #409EFF;
        }
      }
    }
  }

  .heatmap-container {
    display: flex;
    flex-direction: column;
    align-items: center;

    .baseball-field {
      width: 500px;
      height: 400px;
      position: relative;
      margin: 20px 0;

      .field-background {
        width: 100%;
        height: 100%;
        background: linear-gradient(135deg, #2e7d32 0%, #388e3c 50%, #43a047 100%);
        border-radius: 50% 50% 0 0;
        position: absolute;
      }

      .heatmap-overlay {
        position: absolute;
        width: 100%;
        height: 100%;

        .heatmap-point {
          position: absolute;
          border-radius: 50%;
          transform: translate(-50%, -50%);
          transition: all 0.3s ease;
        }
      }
    }

    .heatmap-legend {
      display: flex;
      gap: 30px;
      margin-top: 20px;

      .legend-item {
        display: flex;
        align-items: center;
        gap: 8px;

        .legend-color {
          width: 20px;
          height: 20px;
          border-radius: 4px;

          &.low {
            background: #67C23A;
          }

          &.medium {
            background: #E6A23C;
          }

          &.high {
            background: #F56C6C;
          }
        }
      }
    }
  }

  .report-detail {
    h3 {
      margin-bottom: 15px;
      color: #303133;
    }

    .report-meta {
      display: flex;
      gap: 30px;
      color: #909399;
      font-size: 14px;
    }

    .report-data {
      max-height: 400px;
      overflow-y: auto;
      background: #f5f7fa;
      padding: 15px;
      border-radius: 4px;

      pre {
        margin: 0;
        white-space: pre-wrap;
        color: #303133;
      }
    }
  }
}
</style>
