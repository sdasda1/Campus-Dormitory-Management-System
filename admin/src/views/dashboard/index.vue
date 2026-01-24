<template>
  <div class="dashboard">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统首页</span>
        </div>
      </template>
      <div class="content">
        <h2>欢迎使用校园宿舍管理系统</h2>
        <p>当前用户角色: {{ roleName }}</p>
        <p>用户ID: {{ userInfo?.userId }}</p>
        <p>用户名: {{ userInfo?.username }}</p>
        <p>真实姓名: {{ userInfo?.realName }}</p>
        <p v-if="userInfo?.studentNo">学号: {{ userInfo?.studentNo }}</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo || {})

const roleName = computed(() => {
  const roles = {
    1: '学生',
    2: '宿管员',
    3: '管理员'
  }
  return roles[userInfo.value.role] || '未知'
})
</script>

<style lang="scss" scoped>
.dashboard {
  padding: 20px;

  .content {
    text-align: center;
    padding: 20px;

    h2 {
      margin-bottom: 20px;
      color: #303133;
    }

    p {
      margin-bottom: 10px;
      color: #606266;
    }
  }
}
</style>
