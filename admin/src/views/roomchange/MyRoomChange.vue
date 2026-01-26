<template>
  <div class="my-roomchange">
    <!-- 入住信息卡片 -->
    <el-card class="info-card" v-if="checkInInfo">
      <template #header>
        <div class="card-header">
          <span>我的入住信息</span>
          <el-button type="primary" @click="handleApply">申请换宿</el-button>
        </div>
      </template>
      <el-descriptions :column="4" border>
        <el-descriptions-item label="宿舍楼">{{ getBuildingName(checkInInfo.buildingId) }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ getRoomCode(checkInInfo.roomId) }}</el-descriptions-item>
        <el-descriptions-item label="床位号">{{ checkInInfo.bedNumber }}</el-descriptions-item>
        <el-descriptions-item label="入住状态">
          <el-tag type="success">在住</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card v-if="!checkInInfo && !loading" class="empty-card">
      <el-empty description="您还未入住宿舍，无法查看换宿申请">
        <el-button type="primary" @click="$router.push('/checkin/my')">查看入住信息</el-button>
      </el-empty>
    </el-card>

    <!-- 换宿申请列表 -->
    <el-card class="list-card" v-if="checkInInfo">
      <template #header>
        <span>我的换宿申请</span>
      </template>

      <el-table :data="applicationList" v-loading="loading" style="width: 100%">
        <el-table-column prop="changeId" label="申请ID" width="80" />
        <el-table-column label="原房间" width="150">
          <template #default="{ row }">
            {{ getBuildingName(getRoom(row.oldRoomId)?.buildingId) }} - {{ getRoomCode(row.oldRoomId) }}
          </template>
        </el-table-column>
        <el-table-column label="目标房间" width="150">
          <template #default="{ row }">
            {{ getBuildingName(getRoom(row.newRoomId)?.buildingId) }} - {{ getRoomCode(row.newRoomId) }}
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="换宿原因" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" width="160">
          <template #default="{ row }">
            {{ row.createTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && applicationList.length === 0" description="暂无换宿申请记录" />
    </el-card>

    <!-- 换宿申请弹窗 -->
    <RoomChangeForm
      v-model:visible="formVisible"
      :check-in-info="checkInInfo"
      @success="loadApplications"
    />

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="换宿申请详情" width="550px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请ID">{{ currentDetail.changeId }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="原房间">
          {{ getBuildingName(getRoom(currentDetail.oldRoomId)?.buildingId) }} - {{ getRoomCode(currentDetail.oldRoomId) }}
        </el-descriptions-item>
        <el-descriptions-item label="目标房间">
          {{ getBuildingName(getRoom(currentDetail.newRoomId)?.buildingId) }} - {{ getRoomCode(currentDetail.newRoomId) }}
        </el-descriptions-item>
        <el-descriptions-item label="换宿原因" :span="2">{{ currentDetail.reason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentDetail.status)">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ currentDetail.reviewTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核意见" :span="2">{{ currentDetail.reviewRemark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { RoomChangeApi } from '@/api/RoomChangeApi'
import { CheckInApi } from '@/api/CheckInApi'
import { BuildingApi } from '@/api/BuildingApi'
import { RoomApi } from '@/api/RoomApi'
import RoomChangeForm from './RoomChangeForm.vue'

const userStore = useUserStore()

const loading = ref(false)
const checkInInfo = ref(null)
const applicationList = ref([])
const buildingList = ref([])
const roomList = ref([])

// 弹窗控制
const formVisible = ref(false)
const detailVisible = ref(false)
const currentDetail = ref({})

// 加载基础数据
const loadBuildingList = async () => {
  try {
    const res = await BuildingApi.list()
    buildingList.value = res.data || []
  } catch (error) {
    console.error('加载宿舍楼列表失败:', error)
  }
}

const loadRoomList = async () => {
  try {
    const res = await RoomApi.list()
    roomList.value = res.data || []
  } catch (error) {
    console.error('加载房间列表失败:', error)
  }
}

// 加载我的入住信息
const loadCheckInInfo = async () => {
  if (!userStore.userInfo?.userId) return
  try {
    const res = await CheckInApi.my(userStore.userInfo.userId)
    checkInInfo.value = res.data
  } catch (error) {
    console.error('加载入住信息失败:', error)
  }
}

// 加载我的换宿申请
const loadApplications = async () => {
  if (!userStore.userInfo?.userId) return
  loading.value = true
  try {
    const res = await RoomChangeApi.my(userStore.userInfo.userId)
    applicationList.value = res.data || []
  } catch (error) {
    console.error('加载换宿申请失败:', error)
  } finally {
    loading.value = false
  }
}

// 申请换宿
const handleApply = () => {
  formVisible.value = true
}

// 查看详情
const handleDetail = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

// 获取名称映射
const getBuildingName = (buildingId) => {
  const building = buildingList.value.find(b => b.buildingId === buildingId)
  return building ? building.buildingName : '-'
}

const getRoomCode = (roomId) => {
  const room = roomList.value.find(r => r.roomId === roomId)
  return room ? room.roomCode : '-'
}

const getRoom = (roomId) => {
  return roomList.value.find(r => r.roomId === roomId)
}

// 状态
const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已完成' }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

onMounted(async () => {
  await Promise.all([loadBuildingList(), loadRoomList()])
  await loadCheckInInfo()
  await loadApplications()
})
</script>

<style lang="scss" scoped>
.my-roomchange {
  padding: 20px;

  .info-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .list-card {
    margin-bottom: 20px;
  }

  .empty-card {
    text-align: center;
  }
}
</style>
