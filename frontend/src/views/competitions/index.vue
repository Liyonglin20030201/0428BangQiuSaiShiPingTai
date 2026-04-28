<template>
  <div class="competitions-container">
    <el-card class="search-form">
      <el-form :inline="true">
        <el-form-item label="所属赛季">
          <el-select v-model="searchForm.seasonId" placeholder="请选择赛季" clearable style="width: 200px">
            <el-option
              v-for="season in seasons"
              :key="season.id"
              :label="season.seasonName"
              :value="season.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="赛事类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable>
            <el-option label="常规赛" value="常规赛" />
            <el-option label="季后赛" value="季后赛" />
            <el-option label="全明星赛" value="全明星赛" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增赛事
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-container">
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="competitionName" label="赛事名称" width="200" />
        <el-table-column prop="seasonName" label="所属赛季" width="120" />
        <el-table-column prop="competitionType" label="赛事类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.competitionType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleRules(row)">比赛规则</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑赛事' : '新增赛事'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属赛季" prop="seasonId">
          <el-select v-model="form.seasonId" placeholder="请选择赛季" style="width: 100%">
            <el-option v-for="season in seasons" :key="season.id" :label="season.seasonName" :value="season.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="赛事名称" prop="competitionName">
          <el-input v-model="form.competitionName" placeholder="请输入赛事名称" />
        </el-form-item>
        <el-form-item label="赛事类型" prop="competitionType">
          <el-select v-model="form.competitionType" placeholder="请选择类型" style="width: 100%">
            <el-option label="常规赛" value="常规赛" />
            <el-option label="季后赛" value="季后赛" />
            <el-option label="全明星赛" value="全明星赛" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" placeholder="选择开始日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" placeholder="选择结束日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="rulesDialogVisible" title="比赛规则" width="600px">
      <el-input
        v-model="rulesForm.rules"
        type="textarea"
        :rows="10"
        placeholder="请输入比赛规则"
      />
      <template #footer>
        <el-button @click="rulesDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRules">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const rulesDialogVisible = ref(false)
const isEdit = ref(false)

const seasons = ref([
  { id: 1, seasonName: '2024赛季' },
  { id: 2, seasonName: '2023赛季' }
])

const tableData = ref([
  { id: 1, competitionName: '2024常规赛第一阶段', seasonName: '2024赛季', competitionType: '常规赛', startDate: '2024-04-01', endDate: '2024-07-31', status: 1 },
  { id: 2, competitionName: '2024季后赛', seasonName: '2024赛季', competitionType: '季后赛', startDate: '2024-08-01', endDate: '2024-10-31', status: 0 }
])

const searchForm = reactive({
  seasonId: null,
  type: ''
})

const form = reactive({
  id: null,
  seasonId: null,
  competitionName: '',
  competitionType: '',
  startDate: null,
  endDate: null,
  status: 0
})

const rulesForm = reactive({
  rules: ''
})

const rules = {
  seasonId: [{ required: true, message: '请选择赛季', trigger: 'change' }],
  competitionName: [{ required: true, message: '请输入赛事名称', trigger: 'blur' }]
}

function getStatusType(status) {
  const typeMap = { 0: '', 1: 'primary', 2: 'success' }
  return typeMap[status] || ''
}

function getStatusText(status) {
  const textMap = { 0: '未开始', 1: '进行中', 2: '已结束' }
  return textMap[status] || '未知'
}

function handleSearch() {
  ElMessage.info('查询功能演示')
}

function handleReset() {
  searchForm.seasonId = null
  searchForm.type = ''
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, seasonId: null, competitionName: '', competitionType: '', startDate: null, endDate: null, status: 0 })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleRules(row) {
  rulesForm.rules = '1. 比赛采用9局制...\n2. 投手投球数限制...\n3. 暂停规则...'
  rulesDialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该赛事吗？', '提示', { type: 'warning' })
  ElMessage.success('删除成功')
}

function handleSubmit() {
  ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
  dialogVisible.value = false
}

function handleSaveRules() {
  ElMessage.success('规则保存成功')
  rulesDialogVisible.value = false
}

onMounted(() => {})
</script>

<style lang="scss" scoped>
</style>
