<template>
  <div class="my-repair">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <span>我的报修</span>
          <el-button type="primary" @click="handleAdd">提交报修</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="repairId" label="ID" width="80" />
        <el-table-column label="宿舍楼" width="100">
          <template #default="{ row }">
            {{ getBuildingName(row.buildingId) }}
          </template>
        </el-table-column>
        <el-table-column label="房间号" width="80">
          <template #default="{ row }">
            {{ getRoomCode(row.roomId) }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="报修标题" min-width="150" show-overflow-tooltip />
        <el-table-column label="报修类型" width="90">
          <template #default="{ row }">
            <el-tag size="small">{{ getRepairTypeText(row.repairType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="紧急程度" width="100">
          <template #default="{ row }">
            <el-tag :type="getUrgencyTagType(row.urgency)" size="small">
              {{ getUrgencyText(row.urgency) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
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
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              link
              @click="handleCancel(row)"
            >
              取消
            </el-button>
            <el-button
              v-if="row.status === 2 && !row.rating"
              type="warning"
              link
              @click="handleRate(row)"
            >
              评价
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 报修表单弹窗 -->
    <RepairForm
      v-model:visible="formVisible"
      :building-list="buildingList"
      @success="loadData"
    />

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="报修详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="报修ID">{{ currentDetail.repairId }}</el-descriptions-item>
        <el-descriptions-item label="报修标题">{{ currentDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="宿舍楼">{{ getBuildingName(currentDetail.buildingId) }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ getRoomCode(currentDetail.roomId) }}</el-descriptions-item>
        <el-descriptions-item label="报修类型">{{ getRepairTypeText(currentDetail.repairType) }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">{{ getUrgencyText(currentDetail.urgency) }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ currentDetail.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentDetail.status)">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ currentDetail.handleTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentDetail.completeTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ currentDetail.handleResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="满意度评分">
          <el-rate v-if="currentDetail.rating" :model-value="currentDetail.rating" disabled />
          <span v-else>暂未评价</span>
        </el-descriptions-item>
        <el-descriptions-item label="评价内容">{{ currentDetail.ratingComment || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="rateVisible" title="评价报修服务" width="450px">
      <el-form :model="rateForm" label-width="100px">
        <el-form-item label="满意度评分">
          <el-rate v-model="rateForm.rating" show-text :texts="['非常差', '差', '一般', '满意', '非常满意']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="rateForm.ratingComment"
            type="textarea"
            :rows="3"
            placeholder="请输入评价内容（选填）"
            maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rateVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRate">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { RepairApi } from '@/api/RepairApi'
import { BuildingApi } from '@/api/BuildingApi'
import { RoomApi } from '@/api/RoomApi'
import RepairForm from './RepairForm.vue'

const userStore = useUserStore()

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 下拉数据
const buildingList = ref([])
const roomList = ref([])

// 弹窗控制
const formVisible = ref(false)
const detailVisible = ref(false)
const rateVisible = ref(false)
const currentDetail = ref({})
const rateForm = ref({ repairId: null, rating: 5, ratingComment: '' })

// 加载宿舍楼列表
const loadBuildingList = async () => {
  try {
    const res = await BuildingApi.list()
    buildingList.value = res.data || []
  } catch (error) {
    console.error('加载宿舍楼列表失败:', error)
  }
}

// 加载房间列表
const loadRoomList = async () => {
  try {
    const res = await RoomApi.list()
    roomList.value = res.data || []
  } catch (error) {
    console.error('加载房间列表失败:', error)
  }
}

// 加载我的报修
const loadData = async () => {
  if (!userStore.userInfo?.userId) return
  loading.value = true
  try {
    const res = await RepairApi.my(userStore.userInfo.userId)
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载报修记录失败:', error)
  } finally {
    loading.value = false
  }
}

// 提交报修
const handleAdd = () => {
  formVisible.value = true
}

// 查看详情
const handleDetail = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

// 取消报修
const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该报修申请吗？', '提示', { type: 'warning' })
    await RepairApi.cancel(row.repairId)
    ElMessage.success('取消成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
    }
  }
}

// 评价
const handleRate = (row) => {
  rateForm.value = { repairId: row.repairId, rating: 5, ratingComment: '' }
  rateVisible.value = true
}

const submitRate = async () => {
  if (rateForm.value.rating < 1) {
    ElMessage.warning('请选择评分')
    return
  }
  try {
    await RepairApi.rate(rateForm.value.repairId, rateForm.value.rating, rateForm.value.ratingComment)
    ElMessage.success('评价成功')
    rateVisible.value = false
    loadData()
  } catch (error) {
    console.error('评价失败:', error)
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

// 报修类型
const getRepairTypeText = (type) => {
  const map = { 1: '水电', 2: '门窗', 3: '家具', 4: '网络', 5: '其他' }
  return map[type] || '未知'
}

// 紧急程度
const getUrgencyText = (urgency) => {
  const map = { 1: '一般', 2: '紧急', 3: '非常紧急' }
  return map[urgency] || '未知'
}

const getUrgencyTagType = (urgency) => {
  const map = { 1: 'info', 2: 'warning', 3: 'danger' }
  return map[urgency] || 'info'
}

// 状态
const getStatusText = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已取消' }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

onMounted(() => {
  loadBuildingList()
  loadRoomList()
  loadData()
})
</script>

<style lang="scss" scoped>
.my-repair {
  padding: 20px;

  .main-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>
