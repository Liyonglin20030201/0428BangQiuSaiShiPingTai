<template>
  <div class="injuries-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="球队">
          <el-select v-model="filterForm.teamId" placeholder="请选择球队" clearable>
            <el-option v-for="team in teams" :key="team.id" :label="team.teamName" :value="team.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.currentStatus" placeholder="请选择状态" clearable>
            <el-option label="缺阵" :value="0" />
            <el-option label="出战成疑" :value="1" />
            <el-option label="日常观察" :value="2" />
            <el-option label="已康复" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select v-model="filterForm.severity" placeholder="请选择严重程度" clearable>
            <el-option label="轻微" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="严重" :value="3" />
            <el-option label="赛季报销" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-tabs v-model="activeTab" class="injuries-tabs">
      <el-tab-pane label="伤病记录" name="injuries">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>伤病记录管理</span>
              <el-button type="primary" @click="showAddInjuryDialog">
                <el-icon><Plus /></el-icon> 新增伤病
              </el-button>
            </div>
          </template>
          
          <el-table :data="injuryList" style="width: 100%">
            <el-table-column prop="playerName" label="球员" width="120" />
            <el-table-column prop="teamName" label="球队" width="120" />
            <el-table-column prop="injuryType" label="伤病类型" width="120" />
            <el-table-column prop="bodyPart" label="受伤部位" width="100" />
            <el-table-column prop="severity" label="严重程度" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getSeverityTagType(row.severity)" effect="dark">
                  {{ getSeverityText(row.severity) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentStatus" label="当前状态" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.currentStatus)">
                  {{ getStatusText(row.currentStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="injuryDate" label="受伤日期" width="120" />
            <el-table-column prop="expectedRecoveryDate" label="预计恢复" width="120" />
            <el-table-column prop="gamesMissed" label="缺席场次" width="100" align="center" />
            <el-table-column label="出战状态" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="row.availabilityStatus === 2 ? 'success' : row.availabilityStatus === 1 ? 'warning' : 'danger'" effect="plain">
                  {{ getAvailabilityText(row.availabilityStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="viewInjuryDetail(row)">详情</el-button>
                <el-button type="warning" link size="small" @click="showAddRehabPlanDialog(row)" :disabled="row.currentStatus === 3">康复计划</el-button>
                <el-button type="success" link size="small" @click="markAsRecovered(row)" :disabled="row.currentStatus === 3">标记康复</el-button>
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
            @size-change="loadInjuryList"
            @current-change="loadInjuryList"
          />
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="康复计划" name="rehab">
        <el-card>
          <template #header>
            <span>康复训练计划</span>
          </template>
          <el-table :data="rehabPlanList" style="width: 100%">
            <el-table-column prop="playerName" label="球员" width="120" />
            <el-table-column prop="planName" label="计划名称" min-width="200" />
            <el-table-column prop="startDate" label="开始日期" width="120" />
            <el-table-column prop="endDate" label="预计结束" width="120" />
            <el-table-column prop="currentPhase" label="当前阶段" width="120" align="center">
              <template #default="{ row }">
                <el-steps :active="row.currentPhase - 1" align-center finish-status="success" simple>
                  <el-step title="急性期" />
                  <el-step title="恢复期" />
                  <el-step title="功能期" />
                  <el-step title="回归期" />
                </el-steps>
              </template>
            </el-table-column>
            <el-table-column prop="progressPercentage" label="进度" width="150">
              <template #default="{ row }">
                <el-progress :percentage="row.progressPercentage" :stroke-width="10" />
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getRehabStatusTagType(row.status)">
                  {{ getRehabStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="viewRehabPlanDetail(row)">详情</el-button>
                <el-button type="success" link size="small" @click="addRehabSession(row)" :disabled="row.status !== 0">添加训练</el-button>
                <el-button type="warning" link size="small" @click="nextPhase(row)" :disabled="row.status !== 0 || row.currentPhase >= 4">下一阶段</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="训练记录" name="sessions">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>康复训练记录</span>
            </div>
          </template>
          <el-table :data="sessionList" style="width: 100%">
            <el-table-column prop="playerName" label="球员" width="120" />
            <el-table-column prop="planName" label="所属计划" min-width="150" />
            <el-table-column prop="sessionDate" label="训练日期" width="120" />
            <el-table-column prop="sessionType" label="训练类型" width="120" />
            <el-table-column prop="durationMinutes" label="时长(分钟)" width="100" align="center" />
            <el-table-column prop="painLevel" label="疼痛程度" width="120" align="center">
              <template #default="{ row }">
                <el-rate v-model="row.painLevel" disabled show-score text-color="#ff9900" />
              </template>
            </el-table-column>
            <el-table-column prop="performanceRating" label="表现评分" width="120" align="center">
              <template #default="{ row }">
                <el-rate v-model="row.performanceRating" disabled />
              </template>
            </el-table-column>
            <el-table-column prop="therapistName" label="康复师" width="100" />
            <el-table-column prop="isCompleted" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.isCompleted ? 'success' : 'warning'">
                  {{ row.isCompleted ? '已完成' : '未完成' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="viewSessionDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="伤病史" name="history">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>伤病史查询</span>
              <el-select v-model="selectedPlayerId" placeholder="选择球员" clearable @change="loadHistory" style="width: 200px">
                <el-option v-for="player in players" :key="player.id" :label="player.playerName" :value="player.id" />
              </el-select>
            </div>
          </template>
          <el-table :data="historyList" style="width: 100%">
            <el-table-column prop="playerName" label="球员" width="120" />
            <el-table-column prop="injuryType" label="伤病类型" width="120" />
            <el-table-column prop="bodyPart" label="受伤部位" width="100" />
            <el-table-column prop="severity" label="严重程度" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getSeverityTagType(row.severity)" effect="dark">
                  {{ getSeverityText(row.severity) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="injuryDate" label="受伤日期" width="120" />
            <el-table-column prop="recoveryDate" label="恢复日期" width="120" />
            <el-table-column prop="daysOut" label="缺阵天数" width="100" align="center" />
            <el-table-column prop="gamesMissed" label="缺席场次" width="100" align="center" />
            <el-table-column prop="isRecurrence" label="复发" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.isRecurrence" type="danger" size="small">是</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="treatmentSummary" label="治疗总结" min-width="200" show-overflow-tooltip />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="injuryDialogVisible" :title="isEdit ? '编辑伤病' : '新增伤病'" width="600px">
      <el-form :model="injuryForm" label-width="120px">
        <el-form-item label="球员" required>
          <el-select v-model="injuryForm.playerId" placeholder="请选择球员" style="width: 100%">
            <el-option v-for="player in players" :key="player.id" :label="player.playerName" :value="player.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="伤病类型" required>
          <el-select v-model="injuryForm.injuryType" placeholder="请选择伤病类型" style="width: 100%">
            <el-option label="肌肉拉伤" value="肌肉拉伤" />
            <el-option label="韧带撕裂" value="韧带撕裂" />
            <el-option label="骨折" value="骨折" />
            <el-option label="关节扭伤" value="关节扭伤" />
            <el-option label="脑震荡" value="脑震荡" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="受伤部位" required>
          <el-select v-model="injuryForm.bodyPart" placeholder="请选择受伤部位" style="width: 100%">
            <el-option label="头部" value="头部" />
            <el-option label="颈部" value="颈部" />
            <el-option label="肩部" value="肩部" />
            <el-option label="肘部" value="肘部" />
            <el-option label="手腕" value="手腕" />
            <el-option label="腰部" value="腰部" />
            <el-option label="膝盖" value="膝盖" />
            <el-option label="脚踝" value="脚踝" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度" required>
          <el-radio-group v-model="injuryForm.severity">
            <el-radio :value="1">轻微</el-radio>
            <el-radio :value="2">中等</el-radio>
            <el-radio :value="3">严重</el-radio>
            <el-radio :value="4">赛季报销</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="受伤日期">
          <el-date-picker v-model="injuryForm.injuryDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预计恢复日期">
          <el-date-picker v-model="injuryForm.expectedRecoveryDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="受伤原因">
          <el-input v-model="injuryForm.injuryCause" type="textarea" :rows="3" placeholder="请描述受伤原因" />
        </el-form-item>
        <el-form-item label="初步诊断">
          <el-input v-model="injuryForm.initialDiagnosis" type="textarea" :rows="3" placeholder="请输入初步诊断" />
        </el-form-item>
        <el-form-item label="主治医生">
          <el-input v-model="injuryForm.doctorName" placeholder="请输入医生姓名" />
        </el-form-item>
        <el-form-item label="就诊医院">
          <el-input v-model="injuryForm.hospital" placeholder="请输入医院名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="injuryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveInjury">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rehabPlanDialogVisible" title="创建康复计划" width="600px">
      <el-form :model="rehabPlanForm" label-width="120px">
        <el-form-item label="球员">
          <el-input :value="currentInjury?.playerName" disabled />
        </el-form-item>
        <el-form-item label="计划名称" required>
          <el-input v-model="rehabPlanForm.planName" placeholder="请输入计划名称" />
        </el-form-item>
        <el-form-item label="计划描述">
          <el-input v-model="rehabPlanForm.planDescription" type="textarea" :rows="3" placeholder="请描述康复计划" />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="rehabPlanForm.startDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预计结束日期">
          <el-date-picker v-model="rehabPlanForm.endDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="指定康复师">
          <el-input v-model="rehabPlanForm.assignedTherapist" placeholder="请输入康复师姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rehabPlanDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRehabPlan">创建计划</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="sessionDialogVisible" title="添加训练记录" width="600px">
      <el-form :model="sessionForm" label-width="120px">
        <el-form-item label="训练日期" required>
          <el-date-picker v-model="sessionForm.sessionDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="训练类型">
          <el-select v-model="sessionForm.sessionType" placeholder="请选择训练类型" style="width: 100%">
            <el-option label="力量训练" value="力量训练" />
            <el-option label="灵活性训练" value="灵活性训练" />
            <el-option label="平衡训练" value="平衡训练" />
            <el-option label="有氧训练" value="有氧训练" />
            <el-option label="功能性训练" value="功能性训练" />
          </el-select>
        </el-form-item>
        <el-form-item label="训练时长(分钟)">
          <el-input-number v-model="sessionForm.durationMinutes" :min="1" :max="240" />
        </el-form-item>
        <el-form-item label="训练内容">
          <el-input v-model="sessionForm.exercises" type="textarea" :rows="3" placeholder="请描述训练内容" />
        </el-form-item>
        <el-form-item label="疼痛程度(1-10)">
          <el-slider v-model="sessionForm.painLevel" :min="1" :max="10" show-input />
        </el-form-item>
        <el-form-item label="表现评分">
          <el-rate v-model="sessionForm.performanceRating" show-score />
        </el-form-item>
        <el-form-item label="康复师">
          <el-input v-model="sessionForm.therapistName" placeholder="请输入康复师姓名" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="sessionForm.notes" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sessionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveSession">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="详情查看" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="球员">{{ currentDetail?.playerName }}</el-descriptions-item>
        <el-descriptions-item label="球队">{{ currentDetail?.teamName }}</el-descriptions-item>
        <el-descriptions-item label="伤病类型">{{ currentDetail?.injuryType }}</el-descriptions-item>
        <el-descriptions-item label="受伤部位">{{ currentDetail?.bodyPart }}</el-descriptions-item>
        <el-descriptions-item label="严重程度">{{ getSeverityText(currentDetail?.severity) }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">{{ getStatusText(currentDetail?.currentStatus) }}</el-descriptions-item>
        <el-descriptions-item label="受伤日期">{{ currentDetail?.injuryDate }}</el-descriptions-item>
        <el-descriptions-item label="预计恢复">{{ currentDetail?.expectedRecoveryDate }}</el-descriptions-item>
        <el-descriptions-item label="缺席场次">{{ currentDetail?.gamesMissed }}</el-descriptions-item>
        <el-descriptions-item label="缺阵天数">{{ currentDetail?.daysOut }}</el-descriptions-item>
        <el-descriptions-item label="主治医生" :span="2">{{ currentDetail?.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="就诊医院" :span="2">{{ currentDetail?.hospital }}</el-descriptions-item>
        <el-descriptions-item label="受伤原因" :span="2">{{ currentDetail?.injuryCause }}</el-descriptions-item>
        <el-descriptions-item label="初步诊断" :span="2">{{ currentDetail?.initialDiagnosis }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const activeTab = ref('injuries')
const injuryDialogVisible = ref(false)
const rehabPlanDialogVisible = ref(false)
const sessionDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const isEdit = ref(false)

const filterForm = reactive({
  teamId: null,
  currentStatus: null,
  severity: null
})

const teams = ref([])
const players = ref([])
const injuryList = ref([])
const rehabPlanList = ref([])
const sessionList = ref([])
const historyList = ref([])
const selectedPlayerId = ref(null)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const injuryForm = reactive({
  id: null,
  playerId: null,
  injuryType: '',
  bodyPart: '',
  severity: 1,
  injuryDate: null,
  expectedRecoveryDate: null,
  injuryCause: '',
  initialDiagnosis: '',
  doctorName: '',
  hospital: ''
})

const rehabPlanForm = reactive({
  planName: '',
  planDescription: '',
  startDate: null,
  endDate: null,
  assignedTherapist: ''
})

const sessionForm = reactive({
  sessionDate: null,
  sessionType: '',
  durationMinutes: 60,
  exercises: '',
  painLevel: 1,
  performanceRating: 3,
  therapistName: '',
  notes: ''
})

const currentInjury = ref(null)
const currentRehabPlan = ref(null)
const currentDetail = ref(null)

const mockInjuryList = [
  { id: 1, playerName: '张三', teamName: '北京猛虎队', injuryType: '肌肉拉伤', bodyPart: '肩部', severity: 2, currentStatus: 1, injuryDate: '2024-04-20', expectedRecoveryDate: '2024-05-10', gamesMissed: 5, availabilityStatus: 1, doctorName: '李医生', hospital: '北京体育医院', injuryCause: '投球时过度用力', initialDiagnosis: '冈上肌拉伤' },
  { id: 2, playerName: '李四', teamName: '上海金鹰队', injuryType: '韧带撕裂', bodyPart: '膝盖', severity: 3, currentStatus: 0, injuryDate: '2024-04-15', expectedRecoveryDate: '2024-07-15', gamesMissed: 20, availabilityStatus: 0, doctorName: '王医生', hospital: '上海华山医院', injuryCause: '跑垒时扭伤', initialDiagnosis: '前交叉韧带部分撕裂' },
  { id: 3, playerName: '王五', teamName: '广东猎豹队', injuryType: '骨折', bodyPart: '手腕', severity: 4, currentStatus: 0, injuryDate: '2024-04-10', expectedRecoveryDate: '2024-08-10', gamesMissed: 40, availabilityStatus: 0, doctorName: '张医生', hospital: '广州中山医院', injuryCause: '滑垒时手部着地', initialDiagnosis: '桡骨远端骨折' }
]

const mockRehabPlanList = [
  { id: 1, playerName: '张三', planName: '肩部康复计划', startDate: '2024-04-22', endDate: '2024-05-05', currentPhase: 2, progressPercentage: 45, status: 0, assignedTherapist: '陈康复师' },
  { id: 2, playerName: '李四', planName: '膝盖术后康复计划', startDate: '2024-04-18', endDate: '2024-07-10', currentPhase: 1, progressPercentage: 15, status: 0, assignedTherapist: '刘康复师' }
]

const mockSessionList = [
  { id: 1, playerName: '张三', planName: '肩部康复计划', sessionDate: '2024-04-25', sessionType: '灵活性训练', durationMinutes: 45, painLevel: 3, performanceRating: 4, therapistName: '陈康复师', isCompleted: 1, notes: '患者表现良好' },
  { id: 2, playerName: '张三', planName: '肩部康复计划', sessionDate: '2024-04-24', sessionType: '力量训练', durationMinutes: 60, painLevel: 4, performanceRating: 3, therapistName: '陈康复师', isCompleted: 1, notes: '疼痛有所增加，减少训练强度' },
  { id: 3, playerName: '李四', planName: '膝盖术后康复计划', sessionDate: '2024-04-25', sessionType: '平衡训练', durationMinutes: 30, painLevel: 2, performanceRating: 5, therapistName: '刘康复师', isCompleted: 0, notes: '' }
]

const mockHistoryList = [
  { id: 1, playerName: '张三', injuryType: '肌肉拉伤', bodyPart: '肩部', severity: 2, injuryDate: '2023-06-15', recoveryDate: '2023-07-20', daysOut: 35, gamesMissed: 12, isRecurrence: 0, treatmentSummary: '保守治疗，物理康复' },
  { id: 2, playerName: '张三', injuryType: '肌肉拉伤', bodyPart: '肩部', severity: 1, injuryDate: '2022-09-10', recoveryDate: '2022-10-05', daysOut: 25, gamesMissed: 8, isRecurrence: 1, relatedInjuryId: 1, treatmentSummary: '休息加轻度训练' }
]

function getSeverityTagType(severity) {
  const types = { 1: 'success', 2: 'warning', 3: 'danger', 4: 'info' }
  return types[severity] || 'info'
}

function getSeverityText(severity) {
  const texts = { 1: '轻微', 2: '中等', 3: '严重', 4: '赛季报销' }
  return texts[severity] || '未知'
}

function getStatusTagType(status) {
  const types = { 0: 'danger', 1: 'warning', 2: 'info', 3: 'success' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '缺阵', 1: '出战成疑', 2: '日常观察', 3: '已康复' }
  return texts[status] || '未知'
}

function getAvailabilityText(status) {
  const texts = { 0: '无法出战', 1: '出战成疑', 2: '可以出战' }
  return texts[status] || '未知'
}

function getRehabStatusTagType(status) {
  const types = { 0: 'primary', 1: 'success', 2: 'warning', 3: 'danger' }
  return types[status] || 'info'
}

function getRehabStatusText(status) {
  const texts = { 0: '进行中', 1: '已完成', 2: '已暂停', 3: '已取消' }
  return texts[status] || '未知'
}

function handleSearch() {
  ElMessage.success('查询条件已应用')
}

function handleReset() {
  filterForm.teamId = null
  filterForm.currentStatus = null
  filterForm.severity = null
}

function loadInjuryList() {
  injuryList.value = mockInjuryList
  pagination.total = mockInjuryList.length
}

function showAddInjuryDialog() {
  isEdit.value = false
  injuryForm.id = null
  injuryForm.playerId = null
  injuryForm.injuryType = ''
  injuryForm.bodyPart = ''
  injuryForm.severity = 1
  injuryForm.injuryDate = null
  injuryForm.expectedRecoveryDate = null
  injuryForm.injuryCause = ''
  injuryForm.initialDiagnosis = ''
  injuryForm.doctorName = ''
  injuryForm.hospital = ''
  injuryDialogVisible.value = true
}

function viewInjuryDetail(row) {
  currentDetail.value = row
  detailDialogVisible.value = true
}

function showAddRehabPlanDialog(row) {
  currentInjury.value = row
  rehabPlanForm.planName = ''
  rehabPlanForm.planDescription = ''
  rehabPlanForm.startDate = null
  rehabPlanForm.endDate = null
  rehabPlanForm.assignedTherapist = ''
  rehabPlanDialogVisible.value = true
}

function markAsRecovered(row) {
  ElMessageBox.confirm('确定要标记该球员已康复吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.currentStatus = 3
    row.availabilityStatus = 2
    ElMessage.success('已标记为康复')
  }).catch(() => {})
}

function viewRehabPlanDetail(row) {
  currentRehabPlan.value = row
  ElMessage.info('查看康复计划详情')
}

function addRehabSession(row) {
  currentRehabPlan.value = row
  sessionForm.sessionDate = null
  sessionForm.sessionType = ''
  sessionForm.durationMinutes = 60
  sessionForm.exercises = ''
  sessionForm.painLevel = 1
  sessionForm.performanceRating = 3
  sessionForm.therapistName = ''
  sessionForm.notes = ''
  sessionDialogVisible.value = true
}

function nextPhase(row) {
  if (row.currentPhase < 4) {
    row.currentPhase++
    row.progressPercentage = (row.currentPhase / 4) * 100
    ElMessage.success('已进入下一阶段')
  }
}

function viewSessionDetail(row) {
  ElMessage.info('查看训练记录详情')
}

function loadHistory() {
  if (selectedPlayerId.value) {
    historyList.value = mockHistoryList.filter(h => h.playerName === players.value.find(p => p.id === selectedPlayerId.value)?.playerName)
  } else {
    historyList.value = mockHistoryList
  }
}

function handleSaveInjury() {
  if (!injuryForm.playerId || !injuryForm.injuryType || !injuryForm.bodyPart) {
    ElMessage.warning('请填写必填项')
    return
  }
  ElMessage.success('伤病记录保存成功')
  injuryDialogVisible.value = false
  loadInjuryList()
}

function handleSaveRehabPlan() {
  if (!rehabPlanForm.planName) {
    ElMessage.warning('请输入计划名称')
    return
  }
  ElMessage.success('康复计划创建成功')
  rehabPlanDialogVisible.value = false
}

function handleSaveSession() {
  if (!sessionForm.sessionDate) {
    ElMessage.warning('请选择训练日期')
    return
  }
  ElMessage.success('训练记录保存成功')
  sessionDialogVisible.value = false
}

onMounted(() => {
  teams.value = [
    { id: 1, teamName: '北京猛虎队' },
    { id: 2, teamName: '上海金鹰队' },
    { id: 3, teamName: '广东猎豹队' }
  ]
  players.value = [
    { id: 1, playerName: '张三' },
    { id: 2, playerName: '李四' },
    { id: 3, playerName: '王五' }
  ]
  injuryList.value = mockInjuryList
  rehabPlanList.value = mockRehabPlanList
  sessionList.value = mockSessionList
  historyList.value = mockHistoryList
  pagination.total = mockInjuryList.length
})
</script>

<style lang="scss" scoped>
.injuries-container {
  .filter-card {
    margin-bottom: 20px;
  }

  .filter-form {
    display: flex;
    flex-wrap: wrap;
  }

  .injuries-tabs {
    .el-tabs__header {
      margin-bottom: 20px;
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
