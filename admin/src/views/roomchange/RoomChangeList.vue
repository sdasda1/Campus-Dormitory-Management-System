<template>
  <div class="roomchange-list">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已完成" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header>
        <span>换宿申请列表</span>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="changeId" label="ID" width="80" />
        <el-table-column prop="userId" label="申请人ID" width="100" />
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
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleReview(row, 1)"
            >
              通过
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              link
              @click="handleReview(row, 2)"
            >
              拒绝
            </el-button>
            <el-button
              v-if="userStore.userInfo?.role === 3"
              type="danger"
              link
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <Pagination
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="换宿申请详情" width="550px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请ID">{{ currentDetail.changeId }}</el-descriptions-item>
        <el-descriptions-item label="申请人ID">{{ currentDetail.userId }}</el-descriptions-item>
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
        <el-descriptions-item label="申请时间">{{ currentDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="审核人ID">{{ currentDetail.reviewerId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ currentDetail.reviewTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核意见" :span="2">{{ currentDetail.reviewRemark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog v-model="reviewVisible" :title="reviewForm.status === 1 ? '通过申请' : '拒绝申请'" width="450px">
      <el-form :model="reviewForm" label-width="100px">
        <el-form-item label="审核意见">
          <el-input
            v-model="reviewForm.reviewRemark"
            type="textarea"
            :rows="3"
            :placeholder="reviewForm.status === 1 ? '请输入审核通过意见（选填）' : '请输入拒绝原因'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button :type="reviewForm.status === 1 ? 'success' : 'danger'" @click="submitReview">
          {{ reviewForm.status === 1 ? '确认通过' : '确认拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { RoomChangeApi } from '@/api/RoomChangeApi'
import { BuildingApi } from '@/api/BuildingApi'
import { RoomApi } from '@/api/RoomApi'
import Pagination from '@/components/Pagination/index.vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = ref({
  status: null
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 下拉数据
const buildingList = ref([])
const roomList = ref([])

// 弹窗控制
const detailVisible = ref(false)
const reviewVisible = ref(false)
const currentDetail = ref({})
const reviewForm = ref({ changeId: null, status: 1, reviewRemark: '' })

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

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      ...searchForm.value
    }
    const res = await RoomChangeApi.page(params)
    tableData.value = res.data || []
    total.value = Number(res.recordsTotal) || 0
  } catch (error) {
    console.error('加载换宿申请失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.value = { status: null }
  handleSearch()
}

// 查看详情
const handleDetail = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

// 删除换宿申请
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该换宿申请吗？', '提示', {
      type: 'warning'
    })
    await RoomChangeApi.delete(row.changeId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

// 审核
const handleReview = (row, status) => {
  reviewForm.value = { changeId: row.changeId, status, reviewRemark: '' }
  reviewVisible.value = true
}

const submitReview = async () => {
  try {
    await RoomChangeApi.review(
      reviewForm.value.changeId,
      reviewForm.value.status,
      userStore.userInfo.userId,
      reviewForm.value.reviewRemark
    )
    ElMessage.success(reviewForm.value.status === 1 ? '已通过' : '已拒绝')
    reviewVisible.value = false
    loadData()
  } catch (error) {
    console.error('审核失败:', error)
  }
}

// 分页
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadData()
}

const handlePageChange = (val) => {
  currentPage.value = val
  loadData()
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

onMounted(() => {
  loadBuildingList()
  loadRoomList()
  loadData()
})
</script>

<style lang="scss" scoped>
.roomchange-list {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    position: relative;
    padding-bottom: 70px;
  }
}
</style>
