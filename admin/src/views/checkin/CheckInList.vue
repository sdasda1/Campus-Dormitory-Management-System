<template>
  <div class="checkin-list">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="宿舍楼">
          <el-select v-model="searchForm.buildingId" placeholder="请选择宿舍楼" clearable style="width: 150px" @change="handleBuildingChange">
            <el-option
              v-for="item in buildingList"
              :key="item.buildingId"
              :label="item.buildingName"
              :value="item.buildingId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房间">
          <el-select v-model="searchForm.roomId" placeholder="请选择房间" clearable style="width: 120px">
            <el-option
              v-for="item in roomList"
              :key="item.roomId"
              :label="item.roomCode"
              :value="item.roomId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 100px">
            <el-option label="在住" :value="1" />
            <el-option label="已退宿" :value="2" />
            <el-option label="换宿中" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮和表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>入住记录</span>
          <el-button v-if="userStore.userInfo?.role >= 2" type="primary" @click="handleAdd">
            入住登记
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="checkInId" label="ID" width="80" />
        <el-table-column prop="userId" label="学生ID" width="100" />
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
        <el-table-column prop="bedNumber" label="床位号" width="80" />
        <el-table-column label="入住日期" width="120">
          <template #default="{ row }">
            {{ row.checkInDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="学年/学期" width="150">
          <template #default="{ row }">
            {{ row.academicYear || '-' }} / 第{{ row.semester }}学期
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" v-if="userStore.userInfo?.role >= 2">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              type="danger"
              link
              @click="handleCheckout(row)"
            >
              退宿
            </el-button>
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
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

    <!-- 入住登记弹窗 -->
    <CheckInForm
      v-model:visible="formVisible"
      :building-list="buildingList"
      @success="loadData"
    />

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="入住详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="入住记录ID">{{ currentDetail.checkInId }}</el-descriptions-item>
        <el-descriptions-item label="学生ID">{{ currentDetail.userId }}</el-descriptions-item>
        <el-descriptions-item label="宿舍楼">{{ getBuildingName(currentDetail.buildingId) }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ getRoomCode(currentDetail.roomId) }}</el-descriptions-item>
        <el-descriptions-item label="床位号">{{ currentDetail.bedNumber }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ currentDetail.checkInDate }}</el-descriptions-item>
        <el-descriptions-item label="预计退宿日期">{{ currentDetail.expectedCheckoutDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际退宿日期">{{ currentDetail.actualCheckoutDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学年">{{ currentDetail.academicYear }}</el-descriptions-item>
        <el-descriptions-item label="学期">第{{ currentDetail.semester }}学期</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag :type="getStatusTagType(currentDetail.status)">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentDetail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { CheckInApi } from '@/api/CheckInApi'
import { BuildingApi } from '@/api/BuildingApi'
import { RoomApi } from '@/api/RoomApi'
import Pagination from '@/components/Pagination/index.vue'
import CheckInForm from './CheckInForm.vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = ref({
  buildingId: null,
  roomId: null,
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
const allRoomList = ref([])

// 弹窗控制
const formVisible = ref(false)
const detailVisible = ref(false)
const currentDetail = ref({})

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
    allRoomList.value = res.data || []
    roomList.value = allRoomList.value
  } catch (error) {
    console.error('加载房间列表失败:', error)
  }
}

// 宿舍楼变更时筛选房间
const handleBuildingChange = (buildingId) => {
  searchForm.value.roomId = null
  if (buildingId) {
    roomList.value = allRoomList.value.filter(r => r.buildingId === buildingId)
  } else {
    roomList.value = allRoomList.value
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
    const res = await CheckInApi.page(params)
    tableData.value = res.data || []
    total.value = Number(res.recordsTotal) || 0
  } catch (error) {
    console.error('加载入住记录失败:', error)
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
  searchForm.value = {
    buildingId: null,
    roomId: null,
    status: null
  }
  roomList.value = allRoomList.value
  handleSearch()
}

// 入住登记
const handleAdd = () => {
  formVisible.value = true
}

// 退宿
const handleCheckout = async (row) => {
  try {
    await ElMessageBox.confirm('确定要为该学生办理退宿吗？', '提示', {
      type: 'warning'
    })
    await CheckInApi.checkout(row.checkInId)
    ElMessage.success('退宿成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退宿失败:', error)
    }
  }
}

// 删除入住记录
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该入住记录吗？', '提示', {
      type: 'warning'
    })
    await CheckInApi.delete(row.checkInId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

// 查看详情
const handleDetail = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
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

// 获取宿舍楼名称
const getBuildingName = (buildingId) => {
  const building = buildingList.value.find(b => b.buildingId === buildingId)
  return building ? building.buildingName : '-'
}

// 获取房间号
const getRoomCode = (roomId) => {
  const room = allRoomList.value.find(r => r.roomId === roomId)
  return room ? room.roomCode : '-'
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

onMounted(() => {
  loadBuildingList()
  loadRoomList()
  loadData()
})
</script>

<style lang="scss" scoped>
.checkin-list {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    position: relative;
    padding-bottom: 70px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>
