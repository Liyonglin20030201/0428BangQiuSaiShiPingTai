<template>
  <div class="schedules-container">
    <el-card class="search-form">
      <el-form :inline="true">
        <el-form-item label="所属赛事">
          <el-select v-model="searchForm.competitionId" placeholder="请选择赛事" clearable style="width: 200px">
            <el-option v-for="comp in competitions" :key="comp.id" :label="comp.competitionName" :value="comp.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="比赛日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="比赛状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
            <el-option label="延期" :value="3" />
            <el-option label="取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>编排赛程
          </el-button>
          <el-button type="warning" @click="handleGenerate">
            <el-icon><Calendar /></el-icon>生成日历
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-container">
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="competitionName" label="赛事" width="180" />
        <el-table-column prop="roundNumber" label="轮次" width="80" />
        <el-table-column label="对阵双方" width="250">
          <template #default="{ row }">
            <div class="match-up">
              <span class="team-name">{{ row.homeTeam }}</span>
              <span class="vs">VS</span>
              <span class="team-name">{{ row.awayTeam }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="venueName" label="比赛场地" width="120" />
        <el-table-column prop="gameDate" label="比赛日期" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="100" />
        <el-table-column prop="gameStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.gameStatus)">{{ getStatusText(row.gameStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.gameStatus === 0" type="warning" link @click="handleDelay(row)">延期</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑赛程' : '编排赛程'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属赛事" prop="competitionId">
          <el-select v-model="form.competitionId" placeholder="请选择赛事" style="width: 100%">
            <el-option v-for="comp in competitions" :key="comp.id" :label="comp.competitionName" :value="comp.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="轮次" prop="roundNumber">
          <el-input-number v-model="form.roundNumber" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="主队" prop="homeTeamId">
          <el-select v-model="form.homeTeamId" placeholder="请选择主队" style="width: 100%">
            <el-option v-for="team in teams" :key="team.id" :label="team.teamName" :value="team.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="客队" prop="awayTeamId">
          <el-select v-model="form.awayTeamId" placeholder="请选择客队" style="width: 100%">
            <el-option v-for="team in teams" :key="team.id" :label="team.teamName" :value="team.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="比赛场地" prop="venueId">
          <el-select v-model="form.venueId" placeholder="请选择场地" style="width: 100%">
            <el-option v-for="venue in venues" :key="venue.id" :label="venue.venueName" :value="venue.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="比赛日期" prop="gameDate">
          <el-date-picker v-model="form.gameDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-select v-model="form.startTime" placeholder="选择时间" start="08:00" step="00:30" end="22:00" style="width: 100%" />
        </el-form-item>
        <el-form-item label="比赛状态" prop="gameStatus">
          <el-select v-model="form.gameStatus" placeholder="请选择状态" style="width: 100%">
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCheckConflict" :loading="checking">检测冲突</el-button>
        <el-button type="success" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const checking = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)

const competitions = ref([
  { id: 1, competitionName: '2024常规赛第一阶段' },
  { id: 2, competitionName: '2024季后赛' }
])

const teams = ref([
  { id: 1, teamName: '北京猛虎队' },
  { id: 2, teamName: '上海金鹰队' },
  { id: 3, teamName: '广东猎豹队' },
  { id: 4, teamName: '江苏钜马队' }
])

const venues = ref([
  { id: 1, venueName: '棒球场A' },
  { id: 2, venueName: '棒球场B' },
  { id: 3, venueName: '棒球场C' }
])

const tableData = ref([
  { id: 1, competitionName: '2024常规赛第一阶段', roundNumber: 1, homeTeam: '北京猛虎队', awayTeam: '上海金鹰队', venueName: '棒球场A', gameDate: '2024-04-28', startTime: '14:00', gameStatus: 1 },
  { id: 2, competitionName: '2024常规赛第一阶段', roundNumber: 1, homeTeam: '广东猎豹队', awayTeam: '江苏钜马队', venueName: '棒球场B', gameDate: '2024-04-28', startTime: '16:00', gameStatus: 0 },
  { id: 3, competitionName: '2024常规赛第一阶段', roundNumber: 2, homeTeam: '上海金鹰队', awayTeam: '北京猛虎队', venueName: '棒球场A', gameDate: '2024-05-05', startTime: '14:00', gameStatus: 0 }
])

const searchForm = reactive({
  competitionId: null,
  dateRange: null,
  status: null
})

const form = reactive({
  id: null,
  competitionId: null,
  roundNumber: 1,
  homeTeamId: null,
  awayTeamId: null,
  venueId: null,
  gameDate: null,
  startTime: null,
  gameStatus: 0
})

const rules = {
  competitionId: [{ required: true, message: '请选择赛事', trigger: 'change' }],
  homeTeamId: [{ required: true, message: '请选择主队', trigger: 'change' }],
  awayTeamId: [{ required: true, message: '请选择客队', trigger: 'change' }],
  gameDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择时间', trigger: 'change' }]
}

function getStatusType(status) {
  const typeMap = { 0: '', 1: 'primary', 2: 'success', 3: 'warning', 4: 'danger' }
  return typeMap[status] || ''
}

function getStatusText(status) {
  const textMap = { 0: '未开始', 1: '进行中', 2: '已结束', 3: '延期', 4: '取消' }
  return textMap[status] || '未知'
}

function handleSearch() {
  ElMessage.info('查询功能演示')
}

function handleReset() {
  searchForm.competitionId = null
  searchForm.dateRange = null
  searchForm.status = null
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, competitionId: null, roundNumber: 1, homeTeamId: null, awayTeamId: null, venueId: null, gameDate: null, startTime: null, gameStatus: 0 })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleDelay(row) {
  ElMessage.info('延期功能演示')
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该赛程吗？', '提示', { type: 'warning' })
  ElMessage.success('删除成功')
}

async function handleCheckConflict() {
  checking.value = true
  setTimeout(() => {
    checking.value = false
    ElMessage.success('未检测到冲突')
  }, 1000)
}

function handleGenerate() {
  ElMessage.info('生成日历功能演示')
}

function handleSubmit() {
  ElMessage.success(isEdit.value ? '编辑成功' : '编排成功')
  dialogVisible.value = false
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
  }
  
  .vs {
    margin: 0 10px;
    color: #909399;
    font-weight: 600;
  }
}
</style>
