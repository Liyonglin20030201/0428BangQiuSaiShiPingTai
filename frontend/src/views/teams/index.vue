<template>
  <div class="teams-container">
    <el-card class="search-form">
      <el-form :inline="true">
        <el-form-item label="球队名称">
          <el-input v-model="searchForm.name" placeholder="请输入球队名称" clearable />
        </el-form-item>
        <el-form-item label="所在城市">
          <el-input v-model="searchForm.city" placeholder="请输入城市" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增球队
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-container">
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="teamName" label="球队名称" width="150" />
        <el-table-column prop="city" label="所在城市" width="120" />
        <el-table-column prop="coachName" label="主教练" width="100" />
        <el-table-column prop="description" label="球队简介" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handlePlayers(row)">球员名单</el-button>
            <el-button type="warning" link @click="handleAssignCoach(row)">指派教练</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑球队' : '新增球队'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="球队名称" prop="teamName">
          <el-input v-model="form.teamName" placeholder="请输入球队名称" />
        </el-form-item>
        <el-form-item label="所在城市" prop="city">
          <el-input v-model="form.city" placeholder="请输入所在城市" />
        </el-form-item>
        <el-form-item label="球队简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入球队简介" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="正常" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="playersDialogVisible" title="球员名单" width="800px">
      <el-table :data="currentPlayers" style="width: 100%">
        <el-table-column prop="playerNumber" label="号码" width="80" />
        <el-table-column prop="playerName" label="姓名" width="120" />
        <el-table-column prop="position" label="位置" width="120" />
        <el-table-column prop="battingAvg" label="打击率" width="100" />
        <el-table-column prop="era" label="自责分率" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'">
              {{ row.status === 1 ? '正常' : '伤停' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="playersDialogVisible = false">关闭</el-button>
        <el-button type="primary">添加球员</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="assignCoachDialogVisible" title="指派教练" width="500px">
      <el-form label-width="100px">
        <el-form-item label="当前教练">
          <el-tag>{{ currentTeam?.coachName || '暂无' }}</el-tag>
        </el-form-item>
        <el-form-item label="选择教练">
          <el-select v-model="selectedCoachId" placeholder="请选择教练" style="width: 100%">
            <el-option v-for="coach in coaches" :key="coach.id" :label="coach.realName" :value="coach.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignCoachDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignCoachSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const playersDialogVisible = ref(false)
const assignCoachDialogVisible = ref(false)
const isEdit = ref(false)
const currentTeam = ref(null)
const selectedCoachId = ref(null)
const currentPlayers = ref([])

const coaches = ref([
  { id: 1, realName: '张三' },
  { id: 2, realName: '李四' },
  { id: 3, realName: '王五' }
])

const tableData = ref([
  { id: 1, teamName: '北京猛虎队', city: '北京市', coachName: '张三', description: '北京猛虎棒球队是中国棒球联赛的老牌劲旅', status: 1 },
  { id: 2, teamName: '上海金鹰队', city: '上海市', coachName: '李四', description: '上海金鹰棒球队成立于2002年', status: 1 },
  { id: 3, teamName: '广东猎豹队', city: '广州市', coachName: '王五', description: '广东猎豹棒球队多次获得联赛冠军', status: 1 }
])

const searchForm = reactive({
  name: '',
  city: ''
})

const form = reactive({
  id: null,
  teamName: '',
  city: '',
  description: '',
  status: 1
})

const rules = {
  teamName: [{ required: true, message: '请输入球队名称', trigger: 'blur' }]
}

function handleSearch() {
  ElMessage.info('查询功能演示')
}

function handleReset() {
  searchForm.name = ''
  searchForm.city = ''
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, teamName: '', city: '', description: '', status: 1 })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

function handlePlayers(row) {
  currentPlayers.value = [
    { playerNumber: 1, playerName: '球员A', position: '投手', battingAvg: 0.325, era: 2.85, status: 1 },
    { playerNumber: 2, playerName: '球员B', position: '捕手', battingAvg: 0.285, era: null, status: 1 },
    { playerNumber: 3, playerName: '球员C', position: '一垒手', battingAvg: 0.310, era: null, status: 0 }
  ]
  playersDialogVisible.value = true
}

function handleAssignCoach(row) {
  currentTeam.value = row
  selectedCoachId.value = null
  assignCoachDialogVisible.value = true
}

function handleAssignCoachSubmit() {
  if (!selectedCoachId.value) {
    ElMessage.warning('请选择教练')
    return
  }
  ElMessage.success('教练指派成功')
  assignCoachDialogVisible.value = false
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该球队吗？', '提示', { type: 'warning' })
  ElMessage.success('删除成功')
}

function handleSubmit() {
  ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
  dialogVisible.value = false
}

onMounted(() => {})
</script>

<style lang="scss" scoped>
</style>
