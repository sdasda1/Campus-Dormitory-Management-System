<template>
  <div class="room-list">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="宿舍楼">
          <el-select v-model="searchForm.buildingId" placeholder="请选择宿舍楼" clearable style="width: 150px">
            <el-option
              v-for="item in buildingList"
              :key="item.buildingId"
              :label="item.buildingName"
              :value="item.buildingId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层">
          <el-input-number v-model="searchForm.floor" :min="1" :max="50" placeholder="楼层" controls-position="right" style="width: 100px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="可入住" :value="1" />
            <el-option label="已满" :value="2" />
            <el-option label="维修中" :value="3" />
            <el-option label="停用" :value="0" />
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
          <span>房间列表</span>
          <el-button v-if="userStore.userInfo?.role === 3" type="primary" @click="handleAdd">
            新增房间
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="roomId" label="ID" width="80" />
        <el-table-column prop="roomCode" label="房间号" width="100" />
        <el-table-column label="宿舍楼" width="120">
          <template #default="{ row }">
            {{ getBuildingName(row.buildingId) }}
          </template>
        </el-table-column>
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column label="床位" width="100">
          <template #default="{ row }">
            {{ row.currentCount || 0 }} / {{ row.bedCount }}
          </template>
        </el-table-column>
        <el-table-column label="房间类型" width="110">
          <template #default="{ row }">
            {{ getRoomTypeText(row.roomType) }}
          </template>
        </el-table-column>
        <el-table-column label="设施" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.hasBathroom === 1" size="small" type="success" style="margin-right: 4px">卫浴</el-tag>
            <el-tag v-if="row.hasAirConditioner === 1" size="small" type="info">空调</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="费用/年" width="100">
          <template #default="{ row }">
            ¥{{ row.price || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" v-if="userStore.userInfo?.role === 3">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <RoomForm
      v-model:visible="formVisible"
      :form-data="currentRow"
      :building-list="buildingList"
      @success="loadData"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { RoomApi } from '@/api/RoomApi'
import { BuildingApi } from '@/api/BuildingApi'
import Pagination from '@/components/Pagination/index.vue'
import RoomForm from './RoomForm.vue'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

// 搜索表单
const searchForm = ref({
  buildingId: null,
  floor: null,
  status: null
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 宿舍楼列表
const buildingList = ref([])

// 弹窗控制
const formVisible = ref(false)
const currentRow = ref(null)

// 加载宿舍楼列表
const loadBuildingList = async () => {
  try {
    // 宿管员只能获取自己管辖的宿舍楼
    const params = {}
    if (userInfo.value?.role === 2) {
      params.managerId = userInfo.value.userId
    }
    const res = await BuildingApi.list(params.managerId)
    buildingList.value = res.data || []
    // 宿管员默认选中第一个管辖的宿舍楼
    if (userInfo.value?.role === 2 && buildingList.value.length > 0) {
      searchForm.value.buildingId = buildingList.value[0].buildingId
    }
  } catch (error) {
    console.error('加载宿舍楼列表失败:', error)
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
    // 宿管员必须指定宿舍楼
    if (userInfo.value?.role === 2 && !params.buildingId) {
      tableData.value = []
      total.value = 0
      return
    }
    const res = await RoomApi.page(params)
    tableData.value = res.data || []
    total.value = Number(res.recordsTotal) || 0
  } catch (error) {
    console.error('加载房间列表失败:', error)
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
    floor: null,
    status: null
  }
  handleSearch()
}

// 新增
const handleAdd = () => {
  currentRow.value = null
  formVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  currentRow.value = { ...row }
  formVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该房间吗？', '提示', {
      type: 'warning'
    })
    await RoomApi.delete(row.roomId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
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

// 获取宿舍楼名称
const getBuildingName = (buildingId) => {
  const building = buildingList.value.find(b => b.buildingId === buildingId)
  return building ? building.buildingName : '-'
}

// 房间类型显示
const getRoomTypeText = (type) => {
  const map = { 1: '普通宿舍', 2: '研究生宿舍', 3: '留学生宿舍' }
  return map[type] || '未知'
}

// 状态显示
const getStatusText = (status) => {
  const map = { 1: '可入住', 2: '已满', 3: '维修中', 0: '停用' }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = { 1: 'success', 2: 'warning', 3: 'info', 0: 'danger' }
  return map[status] || 'info'
}

onMounted(async () => {
  await loadBuildingList()
  loadData()
})
</script>

<style lang="scss" scoped>
.room-list {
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
