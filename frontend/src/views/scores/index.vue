<template>
  <div class="scores-container">
    <el-card class="search-form">
      <el-form :inline="true">
        <el-form-item label="所属赛事">
          <el-select v-model="searchForm.competitionId" placeholder="请选择赛事" clearable style="width: 200px">
            <el-option v-for="comp in competitions" :key="comp.id" :label="comp.competitionName" :value="comp.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="比赛日期">
          <el-date-picker v-model="searchForm.gameDate" type="date" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="比赛状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-container">
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="对阵双方" width="280">
          <template #default="{ row }">
            <div class="match-up">
              <span class="team-name">{{ row.homeTeam }}</span>
              <span class="score">{{ row.homeScore || 0 }}</span>
              <span class="vs">:</span>
              <span class="score">{{ row.awayScore || 0 }}</span>
              <span class="team-name">{{ row.awayTeam }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="gameDate" label="比赛日期" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="100" />
        <el-table-column prop="gameStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.gameStatus === 1 ? 'primary' : 'success'">
              {{ row.gameStatus === 1 ? '进行中' : '已结束' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.gameStatus === 1" type="primary" link @click="handleInput(row)">录入比分</el-button>
            <el-button v-if="row.gameStatus === 2" type="success" link @click="handleView(row)">查看详情</el-button>
            <el-button v-if="row.gameStatus === 1" type="warning" link @click="handleEndGame(row)">结束比赛</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="inputDialogVisible" title="比分录入" width="700px">
      <div class="score-input-header">
        <div class="team-info">
          <span class="team-name">{{ currentGame?.homeTeam }}</span>
          <span class="label">(主队)</span>
        </div>
        <div class="score-display">
          <span class="score">{{ scoreForm.homeScore }}</span>
          <span class="vs">:</span>
          <span class="score">{{ scoreForm.awayScore }}</span>
        </div>
        <div class="team-info">
          <span class="team-name">{{ currentGame?.awayTeam }}</span>
          <span class="label">(客队)</span>
        </div>
      </div>
      
      <el-divider content-position="left">局分详情</el-divider>
      
      <el-table :data="inningScores" border style="width: 100%">
        <el-table-column prop="inningNumber" label="局数" width="80" align="center" />
        <el-table-column label="主队得分" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.homeScore" :min="0" :max="99" size="small" controls-position="right" />
          </template>
        </el-table-column>
        <el-table-column label="客队得分" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.awayScore" :min="0" :max="99" size="small" controls-position="right" />
          </template>
        </el-table-column>
      </el-table>
      
      <el-divider content-position="left">比赛统计</el-divider>
      
      <el-form :model="scoreForm" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="主队安打数">
              <el-input-number v-model="scoreForm.homeHits" :min="0" :max="99" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客队安打数">
              <el-input-number v-model="scoreForm.awayHits" :min="0" :max="99" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主队失误数">
              <el-input-number v-model="scoreForm.homeErrors" :min="0" :max="99" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客队失误数">
              <el-input-number v-model="scoreForm.awayErrors" :min="0" :max="99" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="胜利投手">
              <el-input v-model="scoreForm.winningPitcher" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="失败投手">
              <el-input v-model="scoreForm.losingPitcher" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="救援投手">
              <el-input v-model="scoreForm.savePitcher" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主裁">
              <el-input v-model="scoreForm.umpireName" placeholder="请输入" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="scoreForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="inputDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveScore">保存比分</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailDialogVisible" title="比赛详情" width="700px">
      <div class="score-input-header">
        <div class="team-info">
          <span class="team-name">{{ currentGame?.homeTeam }}</span>
          <span class="label">(主队)</span>
        </div>
        <div class="score-display">
          <span class="score">{{ currentGame?.homeScore }}</span>
          <span class="vs">:</span>
          <span class="score">{{ currentGame?.awayScore }}</span>
        </div>
        <div class="team-info">
          <span class="team-name">{{ currentGame?.awayTeam }}</span>
          <span class="label">(客队)</span>
        </div>
      </div>
      
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="比赛日期">{{ currentGame?.gameDate }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentGame?.startTime }}</el-descriptions-item>
        <el-descriptions-item label="主队安打数">{{ currentGame?.homeHits || 0 }}</el-descriptions-item>
        <el-descriptions-item label="客队安打数">{{ currentGame?.awayHits || 0 }}</el-descriptions-item>
        <el-descriptions-item label="主队失误数">{{ currentGame?.homeErrors || 0 }}</el-descriptions-item>
        <el-descriptions-item label="客队失误数">{{ currentGame?.awayErrors || 0 }}</el-descriptions-item>
        <el-descriptions-item label="胜利投手">{{ currentGame?.winningPitcher || '-' }}</el-descriptions-item>
        <el-descriptions-item label="失败投手">{{ currentGame?.losingPitcher || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const inputDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentGame = ref(null)
const inningScores = ref([])

const competitions = ref([
  { id: 1, competitionName: '2024常规赛第一阶段' },
  { id: 2, competitionName: '2024季后赛' }
])

const tableData = ref([
  { id: 1, homeTeam: '北京猛虎队', awayTeam: '上海金鹰队', homeScore: 5, awayScore: 3, gameDate: '2024-04-28', startTime: '14:00', gameStatus: 1, homeHits: 8, awayHits: 5, homeErrors: 1, awayErrors: 2, winningPitcher: '张三', losingPitcher: '李四' },
  { id: 2, homeTeam: '广东猎豹队', awayTeam: '江苏钜马队', homeScore: 4, awayScore: 6, gameDate: '2024-04-28', startTime: '16:00', gameStatus: 2, homeHits: 7, awayHits: 10, homeErrors: 0, awayErrors: 1, winningPitcher: '王五', losingPitcher: '赵六' }
])

const searchForm = reactive({
  competitionId: null,
  gameDate: null,
  status: null
})

const scoreForm = reactive({
  scheduleId: null,
  homeScore: 0,
  awayScore: 0,
  homeHits: 0,
  awayHits: 0,
  homeErrors: 0,
  awayErrors: 0,
  winningPitcher: '',
  losingPitcher: '',
  savePitcher: '',
  umpireName: '',
  remark: ''
})

const totalHomeScore = computed(() => {
  return inningScores.value.reduce((sum, item) => sum + (item.homeScore || 0), 0)
})

const totalAwayScore = computed(() => {
  return inningScores.value.reduce((sum, item) => sum + (item.awayScore || 0), 0)
})

function handleSearch() {
  ElMessage.info('查询功能演示')
}

function handleReset() {
  searchForm.competitionId = null
  searchForm.gameDate = null
  searchForm.status = null
}

function handleInput(row) {
  currentGame.value = row
  inningScores.value = Array.from({ length: 9 }, (_, i) => ({
    inningNumber: i + 1,
    homeScore: 0,
    awayScore: 0
  }))
  Object.assign(scoreForm, {
    scheduleId: row.id,
    homeScore: row.homeScore || 0,
    awayScore: row.awayScore || 0,
    homeHits: row.homeHits || 0,
    awayHits: row.awayHits || 0,
    homeErrors: row.homeErrors || 0,
    awayErrors: row.awayErrors || 0,
    winningPitcher: row.winningPitcher || '',
    losingPitcher: row.losingPitcher || '',
    savePitcher: '',
    umpireName: '',
    remark: ''
  })
  inputDialogVisible.value = true
}

function handleView(row) {
  currentGame.value = row
  detailDialogVisible.value = true
}

async function handleEndGame(row) {
  await ElMessageBox.confirm('确定要结束这场比赛吗？', '提示', { type: 'warning' })
  const target = tableData.value.find(item => item.id === row.id)
  if (target) {
    target.gameStatus = 2
  }
  ElMessage.success('比赛已结束')
}

function handleSaveScore() {
  scoreForm.homeScore = totalHomeScore.value
  scoreForm.awayScore = totalAwayScore.value
  ElMessage.success('比分保存成功')
  inputDialogVisible.value = false
}

onMounted(() => {})
</script>

<style lang="scss" scoped>
.match-up {
  display: flex;
  align-items: center;
  justify-content: center;
  
  .team-name {
    font-weight: 500;
    font-size: 14px;
  }
  
  .score {
    font-size: 20px;
    font-weight: 600;
    color: #409EFF;
    margin: 0 8px;
  }
  
  .vs {
    font-weight: 600;
    color: #909399;
  }
}

.score-input-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  
  .team-info {
    display: flex;
    flex-direction: column;
    align-items: center;
    
    .team-name {
      font-size: 18px;
      font-weight: 600;
    }
    
    .label {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
  
  .score-display {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .score {
      font-size: 36px;
      font-weight: 600;
      color: #409EFF;
    }
    
    .vs {
      font-size: 24px;
      font-weight: 600;
      color: #909399;
    }
  }
}
</style>
