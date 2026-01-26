<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <!-- 左侧：基本信息展示 -->
      <el-col :span="8">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          <div class="user-info">
            <div class="avatar-wrapper">
              <el-avatar :size="100" :src="userInfo?.avatar || defaultAvatar">
                {{ userInfo?.realName?.charAt(0) || userInfo?.username?.charAt(0) || 'U' }}
              </el-avatar>
            </div>
            <div class="info-item">
              <span class="label">用户ID：</span>
              <span class="value">{{ userInfo?.userId }}</span>
            </div>
            <div class="info-item">
              <span class="label">用户名：</span>
              <span class="value">{{ userInfo?.username }}</span>
            </div>
            <div class="info-item">
              <span class="label">真实姓名：</span>
              <span class="value">{{ userInfo?.realName || '-' }}</span>
            </div>
            <div class="info-item" v-if="userInfo?.role === 1">
              <span class="label">学号：</span>
              <span class="value">{{ userInfo?.studentNo || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">手机号：</span>
              <span class="value">{{ userInfo?.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱：</span>
              <span class="value">{{ userInfo?.email || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">性别：</span>
              <span class="value">{{ getGenderText(userInfo?.gender) }}</span>
            </div>
            <div class="info-item">
              <span class="label">角色：</span>
              <el-tag :type="getRoleTagType(userInfo?.role)">{{ getRoleText(userInfo?.role) }}</el-tag>
            </div>
            <div class="info-item">
              <span class="label">状态：</span>
              <el-tag :type="userInfo?.status === 1 ? 'success' : 'danger'">
                {{ userInfo?.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：修改信息 -->
      <el-col :span="16">
        <el-card class="edit-card">
          <template #header>
            <div class="card-header">
              <span>修改个人信息</span>
            </div>
          </template>
          <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="infoForm.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="infoForm.phone" placeholder="请输入手机号" maxlength="11" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="infoForm.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateInfo" :loading="infoLoading">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="password-card">
          <template #header>
            <div class="card-header">
              <span>修改密码</span>
            </div>
          </template>
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdatePassword" :loading="pwdLoading">修改密码</el-button>
              <el-button @click="resetPwdForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { UserApi } from '@/api/UserApi'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 基本信息表单
const infoFormRef = ref(null)
const infoLoading = ref(false)
const infoForm = reactive({
  userId: null,
  username: '',
  realName: '',
  phone: '',
  email: '',
  gender: null
})

const infoRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度2-20个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 密码表单
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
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
    { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 初始化表单数据
const initForm = () => {
  if (userInfo.value) {
    infoForm.userId = userInfo.value.userId
    infoForm.username = userInfo.value.username || ''
    infoForm.realName = userInfo.value.realName || ''
    infoForm.phone = userInfo.value.phone || ''
    infoForm.email = userInfo.value.email || ''
    infoForm.gender = userInfo.value.gender || null
  }
}

// 保存基本信息
const handleUpdateInfo = async () => {
  const valid = await infoFormRef.value.validate().catch(() => false)
  if (!valid) return

  infoLoading.value = true
  try {
    await UserApi.updateProfile(infoForm)
    ElMessage.success('信息修改成功')
    // 更新本地存储的用户信息
    const updatedUserInfo = { ...userInfo.value, ...infoForm }
    userStore.setUserInfo({ userInfo: updatedUserInfo })
  } catch (error) {
    console.error('修改信息失败:', error)
  } finally {
    infoLoading.value = false
  }
}

// 修改密码
const handleUpdatePassword = async () => {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return

  pwdLoading.value = true
  try {
    await UserApi.changePassword({
      userId: userInfo.value.userId,
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    resetPwdForm()
    // 可选：修改密码后退出登录
    // userStore.logout()
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    pwdLoading.value = false
  }
}

// 重置密码表单
const resetPwdForm = () => {
  pwdFormRef.value?.resetFields()
}

// 辅助函数
const getGenderText = (gender) => {
  const map = { 1: '男', 2: '女' }
  return map[gender] || '未设置'
}

const getRoleText = (role) => {
  const map = { 1: '学生', 2: '宿管员', 3: '管理员' }
  return map[role] || '未知'
}

const getRoleTagType = (role) => {
  const map = { 1: '', 2: 'warning', 3: 'danger' }
  return map[role] || 'info'
}

onMounted(() => {
  initForm()
})
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 20px;

  .info-card {
    .user-info {
      .avatar-wrapper {
        text-align: center;
        margin-bottom: 20px;
      }

      .info-item {
        display: flex;
        padding: 12px 0;
        border-bottom: 1px solid #ebeef5;

        &:last-child {
          border-bottom: none;
        }

        .label {
          width: 80px;
          color: #909399;
          flex-shrink: 0;
        }

        .value {
          color: #303133;
          flex: 1;
        }
      }
    }
  }

  .edit-card,
  .password-card {
    margin-bottom: 20px;
  }

  .card-header {
    font-weight: bold;
  }
}
</style>
