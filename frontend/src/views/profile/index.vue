<template>
  <el-card>
    <template #header>
      <span>个人中心</span>
    </template>
    
    <el-descriptions :column="2" border>
      <el-descriptions-item label="用户名">{{ userInfo?.username }}</el-descriptions-item>
      <el-descriptions-item label="姓名">{{ userInfo?.realName }}</el-descriptions-item>
      <el-descriptions-item label="手机号">{{ userInfo?.phone || '未设置' }}</el-descriptions-item>
      <el-descriptions-item label="邮箱">{{ userInfo?.email || '未设置' }}</el-descriptions-item>
      <el-descriptions-item label="角色">
        <el-tag>{{ userInfo?.roleName }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="账号状态">
        <el-tag :type="userInfo?.status === 1 ? 'success' : 'danger'">
          {{ userInfo?.status === 1 ? '正常' : '禁用' }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="注册时间" :span="2">
        {{ userInfo?.createTime }}
      </el-descriptions-item>
    </el-descriptions>
    
    <el-divider />
    
    <h4 style="margin-bottom: 20px">修改密码</h4>
    <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px">
      <el-form-item label="原密码" prop="oldPassword">
        <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
      </el-form-item>
      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleUpdatePwd">修改密码</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const pwdFormRef = ref(null)

const userInfo = computed(() => userStore.userInfo)

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次密码输入不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function handleUpdatePwd() {
  ElMessage.info('演示版本，修改密码功能暂未开放')
}
</script>

<style lang="scss" scoped>
</style>
