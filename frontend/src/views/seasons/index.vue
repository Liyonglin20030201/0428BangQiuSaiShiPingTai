<template>
  <div class="seasons-container">
    <el-card class="search-form">
      <el-form :inline="true">
        <el-form-item label="赛季年份">
          <el-input v-model="searchForm.year" placeholder="请输入年份" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增赛季
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-container">
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="seasonName" label="赛季名称" width="200" />
        <el-table-column prop="seasonYear" label="赛季年份" width="100" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑赛季' : '新增赛季'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="赛季名称" prop="seasonName">
          <el-input v-model="form.seasonName" placeholder="请输入赛季名称" />
        </el-form-item>
        <el-form-item label="赛季年份" prop="seasonYear">
          <el-input-number v-model="form.seasonYear" :min="2000" :max="2100" />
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
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const tableData = ref([
  { id: 1, seasonName: '2024赛季', seasonYear: 2024, startDate: '2024-04-01', endDate: '2024-10-31', status: 1, description: '2024年度棒球联赛' },
  { id: 2, seasonName: '2023赛季', seasonYear: 2023, startDate: '2023-04-01', endDate: '2023-10-31', status: 2, description: '2023年度棒球联赛' }
])

const searchForm = reactive({
  year: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 2
})

const form = reactive({
  id: null,
  seasonName: '',
  seasonYear: 2024,
  startDate: null,
  endDate: null,
  status: 0,
  description: ''
})

const rules = {
  seasonName: [{ required: true, message: '请输入赛季名称', trigger: 'blur' }],
  seasonYear: [{ required: true, message: '请选择赛季年份', trigger: 'blur' }]
}

function getStatusType(status) {
  const typeMap = { 0: '', 1: 'primary', 2: 'success' }
  return typeMap[status] || ''
}

function getStatusText(status) {
  const textMap = { 0: '未开始', 1: '进行中', 2: '已结束' }
  return textMap[status] || '未知'
}

async function fetchData() {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
}

function handleSearch() {
  fetchData()
}

function handleReset() {
  searchForm.year = ''
  searchForm.status = null
  fetchData()
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, seasonName: '', seasonYear: 2024, startDate: null, endDate: null, status: 0, description: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该赛季吗？', '提示', { type: 'warning' })
  ElMessage.success('删除成功')
  fetchData()
}

function handleSubmit() {
  ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
  dialogVisible.value = false
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
</style>
