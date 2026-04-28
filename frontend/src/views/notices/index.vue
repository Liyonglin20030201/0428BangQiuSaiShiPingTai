<template>
  <div class="notices-container">
    <el-card class="search-form">
      <el-form :inline="true">
        <el-form-item label="通知类型">
          <el-select v-model="searchForm.noticeType" placeholder="请选择类型" clearable>
            <el-option label="普通通知" :value="0" />
            <el-option label="重要通知" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标角色">
          <el-select v-model="searchForm.targetRole" placeholder="请选择角色" clearable>
            <el-option label="全部" value="" />
            <el-option label="教练" value="COACH" />
            <el-option label="裁判" value="REFEREE" />
            <el-option label="球员" value="PLAYER" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" v-if="canPublish" @click="handleAdd">
            <el-icon><Plus /></el-icon>发布通知
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-container">
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="通知标题" min-width="200">
          <template #default="{ row }">
            <div class="notice-title">
              <el-tag v-if="row.isTop" type="danger" size="small" effect="plain">置顶</el-tag>
              <el-tag v-if="row.noticeType === 1" type="warning" size="small">重要</el-tag>
              <span>{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="noticeType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.noticeType === 1 ? 'warning' : ''" size="small">
              {{ row.noticeType === 1 ? '重要通知' : '普通通知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetRole" label="目标角色" width="120">
          <template #default="{ row }">
            <span>{{ row.targetRole ? getRoleName(row.targetRole) : '全部' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right" v-if="canPublish">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="success" link v-if="row.status === 0" @click="handlePublish(row)">发布</el-button>
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right" v-else>
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑通知' : '发布通知'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="通知标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知类型" prop="noticeType">
          <el-radio-group v-model="form.noticeType">
            <el-radio :value="0">普通通知</el-radio>
            <el-radio :value="1">重要通知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="目标角色" prop="targetRole">
          <el-select v-model="form.targetRole" placeholder="请选择目标角色（为空表示全部）" clearable style="width: 100%">
            <el-option label="教练" value="COACH" />
            <el-option label="裁判" value="REFEREE" />
            <el-option label="球员" value="PLAYER" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否置顶" prop="isTop">
          <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" active-text="是" inactive-text="否" />
        </el-form-item>
        <el-form-item label="通知内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入通知内容" />
        </el-form-item>
        <el-form-item label="发布状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">保存为草稿</el-radio>
            <el-radio :value="1">立即发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="viewDialogVisible" title="通知详情" width="700px">
      <div class="notice-detail">
        <h3 class="notice-detail-title">{{ currentNotice?.title }}</h3>
        <div class="notice-detail-meta">
          <el-tag :type="currentNotice?.noticeType === 1 ? 'warning' : ''" size="small">
            {{ currentNotice?.noticeType === 1 ? '重要通知' : '普通通知' }}
          </el-tag>
          <span class="meta-item">发布时间：{{ currentNotice?.publishTime || currentNotice?.createTime }}</span>
          <span class="meta-item" v-if="currentNotice?.targetRole">
            目标角色：{{ getRoleName(currentNotice?.targetRole) }}
          </span>
        </div>
        <el-divider />
        <div class="notice-detail-content" v-html="currentNotice?.content">
        </div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const isEdit = ref(false)
const currentNotice = ref(null)

const canPublish = computed(() => userStore.isAdmin)

const tableData = ref([
  { id: 1, title: '2024赛季常规赛即将开始', noticeType: 1, targetRole: '', isTop: 1, status: 1, publishTime: '2024-04-25 10:00:00', createTime: '2024-04-25 09:30:00', content: '2024赛季常规赛将于4月28日正式开始，请各球队做好准备...' },
  { id: 2, title: '关于比赛场地调整的通知', noticeType: 0, targetRole: 'COACH', isTop: 0, status: 1, publishTime: '2024-04-24 15:30:00', createTime: '2024-04-24 15:00:00', content: '由于棒球场A进行场地维护，原定4月30日的比赛场地调整为棒球场B...' },
  { id: 3, title: '裁判培训通知', noticeType: 0, targetRole: 'REFEREE', isTop: 0, status: 0, publishTime: null, createTime: '2024-04-26 10:00:00', content: '为提升裁判执法水平，定于5月1日举办裁判培训...' }
])

const searchForm = reactive({
  noticeType: null,
  targetRole: ''
})

const form = reactive({
  id: null,
  title: '',
  noticeType: 0,
  targetRole: '',
  isTop: 0,
  content: '',
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入通知标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入通知内容', trigger: 'blur' }]
}

const roleMap = {
  'ADMIN': '管理员',
  'COACH': '教练',
  'REFEREE': '裁判',
  'PLAYER': '球员'
}

function getRoleName(code) {
  return roleMap[code] || code
}

function handleSearch() {
  ElMessage.info('查询功能演示')
}

function handleReset() {
  searchForm.noticeType = null
  searchForm.targetRole = ''
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, title: '', noticeType: 0, targetRole: '', isTop: 0, content: '', status: 1 })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleView(row) {
  currentNotice.value = row
  viewDialogVisible.value = true
}

async function handlePublish(row) {
  await ElMessageBox.confirm('确定要发布该通知吗？', '提示', { type: 'warning' })
  const target = tableData.value.find(item => item.id === row.id)
  if (target) {
    target.status = 1
    target.publishTime = new Date().toLocaleString()
  }
  ElMessage.success('发布成功')
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该通知吗？', '提示', { type: 'warning' })
  ElMessage.success('删除成功')
}

function handleSubmit() {
  ElMessage.success(isEdit.value ? '编辑成功' : '发布成功')
  dialogVisible.value = false
}

onMounted(() => {})
</script>

<style lang="scss" scoped>
.notice-title {
  display: flex;
  align-items: center;
  gap: 8px;
  
  span {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.notice-detail {
  .notice-detail-title {
    font-size: 20px;
    font-weight: 600;
    text-align: center;
    margin-bottom: 16px;
  }
  
  .notice-detail-meta {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-wrap: wrap;
    gap: 16px;
    font-size: 14px;
    color: #909399;
    
    .meta-item {
      margin-left: 8px;
    }
  }
  
  .notice-detail-content {
    font-size: 15px;
    line-height: 1.8;
    color: #303133;
    white-space: pre-wrap;
  }
}
</style>
