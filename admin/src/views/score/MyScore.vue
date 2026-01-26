<template>
  <div class="my-score">
    <el-card class="info-card" v-if="checkInInfo">
      <template #header>
        <span>我的宿舍信息</span>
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

    <el-card class="score-card" v-if="checkInInfo">
      <template #header>
        <span>宿舍评分记录</span>
      </template>

      <el-table :data="scoreList" v-loading="loading" style="width: 100%">
        <el-table-column prop="checkDate" label="检查日期" width="120" />
        <el-table-column prop="hygieneScore" label="卫生评分" width="100">
          <template #default="{ row }">
            <span :style="{ color: getScoreColor(row.hygieneScore) }">{{ row.hygieneScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="safetyScore" label="安全评分" width="100">
          <template #default="{ row }">
            <span :style="{ color: getScoreColor(row.safetyScore) }">{{ row.safetyScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="disciplineScore" label="纪律评分" width="100">
          <template #default="{ row }">
            <span :style="{ color: getScoreColor(row.disciplineScore) }">{{ row.disciplineScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总分" width="100">
          <template #default="{ row }">
            <span :style="{ color: getScoreColor(row.totalScore), fontWeight: 'bold' }">
              {{ row.totalScore }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="80">
          <template #default="{ row }">
            <el-tag :type="getGradeTagType(row.grade)" size="small">{{ row.grade }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="评语" min-width="200" show-overflow-tooltip />
      </el-table>

      <el-empty v-if="!loading && scoreList.length === 0" description="暂无评分记录" />
    </el-card>

    <el-card v-if="!checkInInfo && !loading" class="empty-card">
      <el-empty description="您还未入住宿舍，无法查看评分记录">
        <el-button type="primary" @click="$router.push('/checkin/my')">查看入住信息</el-button>
      </el-empty>
    </el-card>

    <!-- 排行榜 -->
    <el-card class="ranking-card" v-if="checkInInfo">
      <template #header>
        <span>宿舍评分排行榜（本楼）</span>
      </template>
      <el-table :data="rankingList" style="width: 100%" size="small">
        <el-table-column label="排名" width="80">
          <template #default="{ $index }">
            <el-tag v-if="$index === 0" type="warning" effect="dark">1</el-tag>
            <el-tag v-else-if="$index === 1" type="info" effect="dark">2</el-tag>
            <el-tag v-else-if="$index === 2" type="danger" effect="dark">3</el-tag>
            <span v-else>{{ $index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="房间号" width="100">
          <template #default="{ row }">
            {{ getRoomCode(row.roomId) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="最近评分" width="100">
          <template #default="{ row }">
            <span :style="{ color: getScoreColor(row.totalScore), fontWeight: 'bold' }">
              {{ row.totalScore }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="80">
          <template #default="{ row }">
            <el-tag :type="getGradeTagType(row.grade)" size="small">{{ row.grade }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkDate" label="检查日期" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { RoomScoreApi } from '@/api/RoomScoreApi'
import { CheckInApi } from '@/api/CheckInApi'
import { BuildingApi } from '@/api/BuildingApi'
import { RoomApi } from '@/api/RoomApi'

const userStore = useUserStore()

const loading = ref(false)
const checkInInfo = ref(null)
const scoreList = ref([])
const rankingList = ref([])
const buildingList = ref([])
const roomList = ref([])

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
  loading.value = true
  try {
    const res = await CheckInApi.my(userStore.userInfo.userId)
    checkInInfo.value = res.data
    
    if (checkInInfo.value?.roomId) {
      // 加载该房间的评分记录
      await loadRoomScores(checkInInfo.value.roomId)
      // 加载本楼排行榜
      await loadRanking(checkInInfo.value.buildingId)
    }
  } catch (error) {
    console.error('加载入住信息失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载房间评分记录
const loadRoomScores = async (roomId) => {
  try {
    const res = await RoomScoreApi.room(roomId)
    scoreList.value = res.data || []
  } catch (error) {
    console.error('加载评分记录失败:', error)
  }
}

// 加载排行榜
const loadRanking = async (buildingId) => {
  try {
    const res = await RoomScoreApi.ranking(buildingId, 10)
    rankingList.value = res.data || []
  } catch (error) {
    console.error('加载排行榜失败:', error)
  }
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

// 分数颜色
const getScoreColor = (score) => {
  if (score >= 90) return '#67C23A'
  if (score >= 80) return '#409EFF'
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}

// 等级标签类型
const getGradeTagType = (grade) => {
  const map = { 'A': 'success', 'B': 'primary', 'C': 'warning', 'D': 'danger' }
  return map[grade] || 'info'
}

onMounted(async () => {
  await Promise.all([loadBuildingList(), loadRoomList()])
  await loadCheckInInfo()
})
</script>

<style lang="scss" scoped>
.my-score {
  padding: 20px;

  .info-card {
    margin-bottom: 20px;
  }

  .score-card {
    margin-bottom: 20px;
  }

  .ranking-card {
    margin-bottom: 20px;
  }

  .empty-card {
    text-align: center;
  }
}
</style>
