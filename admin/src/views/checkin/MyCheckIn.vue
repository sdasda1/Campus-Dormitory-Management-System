<template>
  <div class="my-checkin">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>我的入住信息</span>
        </div>
      </template>

      <!-- 有入住信息 -->
      <div v-if="checkInInfo" class="checkin-info">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="宿舍楼">
            <span class="info-value">{{ buildingName }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="房间号">
            <span class="info-value">{{ roomCode }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="床位号">
            <span class="info-value">{{ checkInInfo.bedNumber }} 号床</span>
          </el-descriptions-item>
          <el-descriptions-item label="入住状态">
            <el-tag :type="getStatusTagType(checkInInfo.status)" size="large">
              {{ getStatusText(checkInInfo.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="入住日期">
            {{ checkInInfo.checkInDate || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="预计退宿日期">
            {{ checkInInfo.expectedCheckoutDate || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="学年">
            {{ checkInInfo.academicYear || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="学期">
            第{{ checkInInfo.semester }}学期
          </el-descriptions-item>
        </el-descriptions>

        <!-- 房间信息卡片 -->
        <el-card v-if="roomInfo" class="room-card" shadow="hover">
          <template #header>
            <span>房间详情</span>
          </template>
          <el-descriptions :column="3" size="small">
            <el-descriptions-item label="房间类型">
              {{ getRoomTypeText(roomInfo.roomType) }}
            </el-descriptions-item>
            <el-descriptions-item label="床位数">
              {{ roomInfo.bedCount }} 人间
            </el-descriptions-item>
            <el-descriptions-item label="当前入住">
              {{ roomInfo.currentCount || 0 }} 人
            </el-descriptions-item>
            <el-descriptions-item label="独立卫浴">
              {{ roomInfo.hasBathroom === 1 ? '有' : '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="空调">
              {{ roomInfo.hasAirConditioner === 1 ? '有' : '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="住宿费/年">
              ¥{{ roomInfo.price || 0 }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </div>

      <!-- 无入住信息 -->
      <el-empty v-else description="暂无入住信息">
        <template #image>
          <el-icon :size="60" color="#909399">
            <House />
          </el-icon>
        </template>
        <p class="empty-tip">您目前没有入住记录，如有疑问请联系宿管员</p>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { House } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { CheckInApi } from '@/api/CheckInApi'
import { BuildingApi } from '@/api/BuildingApi'
import { RoomApi } from '@/api/RoomApi'

const userStore = useUserStore()

const loading = ref(false)
const checkInInfo = ref(null)
const buildingName = ref('-')
const roomCode = ref('-')
const roomInfo = ref(null)

// 加载入住信息
const loadCheckInInfo = async () => {
  if (!userStore.userInfo?.userId) {
    return
  }

  loading.value = true
  try {
    const res = await CheckInApi.my(userStore.userInfo.userId)
    if (res.data) {
      checkInInfo.value = res.data
      // 加载宿舍楼和房间信息
      await loadBuildingInfo(res.data.buildingId)
      await loadRoomInfo(res.data.roomId)
    } else {
      checkInInfo.value = null
    }
  } catch (error) {
    console.error('加载入住信息失败:', error)
    checkInInfo.value = null
  } finally {
    loading.value = false
  }
}

// 加载宿舍楼信息
const loadBuildingInfo = async (buildingId) => {
  if (!buildingId) return
  try {
    const res = await BuildingApi.detail(buildingId)
    if (res.data) {
      buildingName.value = res.data.buildingName
    }
  } catch (error) {
    console.error('加载宿舍楼信息失败:', error)
  }
}

// 加载房间信息
const loadRoomInfo = async (roomId) => {
  if (!roomId) return
  try {
    const res = await RoomApi.detail(roomId)
    if (res.data) {
      roomInfo.value = res.data
      roomCode.value = res.data.roomCode
    }
  } catch (error) {
    console.error('加载房间信息失败:', error)
  }
}

// 状态显示
const getStatusText = (status) => {
  const map = { 1: '在住', 2: '已退宿', 3: '换宿中' }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = { 1: 'success', 2: 'info', 3: 'warning' }
  return map[status] || 'info'
}

// 房间类型显示
const getRoomTypeText = (type) => {
  const map = { 1: '普通宿舍', 2: '研究生宿舍', 3: '留学生宿舍' }
  return map[type] || '未知'
}

onMounted(() => {
  loadCheckInInfo()
})
</script>

<style lang="scss" scoped>
.my-checkin {
  padding: 20px;

  .card-header {
    font-size: 18px;
    font-weight: 500;
  }

  .checkin-info {
    .info-value {
      font-size: 16px;
      font-weight: 500;
      color: #409EFF;
    }

    .room-card {
      margin-top: 20px;
    }
  }

  .empty-tip {
    color: #909399;
    font-size: 14px;
    margin-top: 10px;
  }
}
</style>
