<template>
  <div class="score-list">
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
              v-for="item in filteredRoomList"
              :key="item.roomId"
              :label="item.roomCode"
              :value="item.roomId"
            />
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
        <div class="card-header">
          <span>评分记录</span>
          <el-button type="primary" @click="handleAdd">新增评分</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="scoreId" label="ID" width="80" />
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
        <el-table-column prop="checkDate" label="检查日期" width="120" />
        <el-table-column prop="hygieneScore" label="卫生分" width="80" />
        <el-table-column prop="safetyScore" label="安全分" width="80" />
        <el-table-column prop="disciplineScore" label="纪律分" width="80" />
        <el-table-column prop="totalScore" label="总分" width="80">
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
        <el-table-column prop="comment" label="评语" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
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

    <!-- 评分表单弹窗 -->
    <ScoreForm
      v-model:visible="formVisible"
      :building-list="buildingList"
      :edit-data="editData"
      @success="loadData"
    />

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="评分详情" width="550px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="宿舍楼">{{ getBuildingName(currentDetail.buildingId) }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ getRoomCode(currentDetail.roomId) }}</el-descriptions-item>
        <el-descriptions-item label="检查日期">{{ currentDetail.checkDate }}</el-descriptions-item>
        <el-descriptions-item label="检查人ID">{{ currentDetail.checkerId }}</el-descriptions-item>
        <el-descriptions-item label="卫生评分">{{ currentDetail.hygieneScore }}</el-descriptions-item>
        <el-descriptions-item label="安全评分">{{ currentDetail.safetyScore }}</el-descriptions-item>
        <el-descriptions-item label="纪律评分">{{ currentDetail.disciplineScore }}</el-descriptions-item>
        <el-descriptions-item label="总分">
          <span :style="{ color: getScoreColor(currentDetail.totalScore), fontWeight: 'bold' }">
            {{ currentDetail.totalScore }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="等级" :span="2">
          <el-tag :type="getGradeTagType(currentDetail.grade)">{{ currentDetail.grade }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="评语" :span="2">{{ currentDetail.comment || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { RoomScoreApi } from '@/api/RoomScoreApi'
import { BuildingApi } from '@/api/BuildingApi'
import { RoomApi } from '@/api/RoomApi'
import Pagination from '@/components/Pagination/index.vue'
import ScoreForm from './ScoreForm.vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = ref({
  buildingId: null,
  roomId: null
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
const formVisible = ref(false)
const detailVisible = ref(false)
const currentDetail = ref({})
const editData = ref(null)

// 筛选后的房间列表
const filteredRoomList = computed(() => {
  if (searchForm.value.buildingId) {
    return roomList.value.filter(r => r.buildingId === searchForm.value.buildingId)
  }
  return roomList.value
})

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
    const res = await RoomScoreApi.page(params)
    tableData.value = res.data || []
    total.value = Number(res.recordsTotal) || 0
  } catch (error) {
    console.error('加载评分记录失败:', error)
  } finally {
    loading.value = false
  }
}

// 宿舍楼变更
const handleBuildingChange = () => {
  searchForm.value.roomId = null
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
    roomId: null
  }
  handleSearch()
}

// 新增
const handleAdd = () => {
  editData.value = null
  formVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  editData.value = { ...row }
  formVisible.value = true
}

// 查看详情
const handleDetail = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

// 删除评分记录
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该评分记录吗？', '提示', {
      type: 'warning'
    })
    await RoomScoreApi.delete(row.scoreId)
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

onMounted(() => {
  loadBuildingList()
  loadRoomList()
  loadData()
})
</script>

<style lang="scss" scoped>
.score-list {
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
