<template>
  <div class="repair-list">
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
        <el-form-item label="报修类型">
          <el-select v-model="searchForm.repairType" placeholder="请选择类型" clearable style="width: 120px">
            <el-option label="水电" :value="1" />
            <el-option label="门窗" :value="2" />
            <el-option label="家具" :value="3" />
            <el-option label="网络" :value="4" />
            <el-option label="其他" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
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
          <span>报修记录</span>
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
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleProcess(row)"
            >
              处理
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleComplete(row)"
            >
              完成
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
        <el-descriptions-item label="申请人ID">{{ currentDetail.userId }}</el-descriptions-item>
        <el-descriptions-item label="宿舍楼">{{ getBuildingName(currentDetail.buildingId) }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ getRoomCode(currentDetail.roomId) }}</el-descriptions-item>
        <el-descriptions-item label="报修标题" :span="2">{{ currentDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="报修类型">{{ getRepairTypeText(currentDetail.repairType) }}</el-descriptions-item>
        <el-descriptions-item label="紧急程度">{{ getUrgencyText(currentDetail.urgency) }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">{{ currentDetail.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentDetail.status)">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理人ID">{{ currentDetail.handlerId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ currentDetail.handleTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentDetail.completeTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ currentDetail.handleResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="满意度评分">
          <el-rate v-if="currentDetail.rating" :model-value="currentDetail.rating" disabled />
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="评价内容">{{ currentDetail.ratingComment || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 完成报修弹窗 -->
    <el-dialog v-model="completeVisible" title="完成报修" width="500px">
      <el-form :model="completeForm" label-width="100px">
        <el-form-item label="处理结果">
          <el-input
            v-model="completeForm.handleResult"
            type="textarea"
            :rows="4"
            placeholder="请输入处理结果说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitComplete">确认完成</el-button>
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
import Pagination from '@/components/Pagination/index.vue'
import RepairForm from './RepairForm.vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = ref({
  buildingId: null,
  repairType: null,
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
const formVisible = ref(false)
const detailVisible = ref(false)
const completeVisible = ref(false)
const currentDetail = ref({})
const completeForm = ref({ repairId: null, handleResult: '' })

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
    const res = await RepairApi.page(params)
    tableData.value = res.data || []
    total.value = Number(res.recordsTotal) || 0
  } catch (error) {
    console.error('加载报修记录失败:', error)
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
    repairType: null,
    status: null
  }
  handleSearch()
}

// 新增
const handleAdd = () => {
  formVisible.value = true
}

// 查看详情
const handleDetail = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

// 处理报修
const handleProcess = async (row) => {
  try {
    await ElMessageBox.confirm('确定要开始处理该报修申请吗？', '提示', { type: 'warning' })
    await RepairApi.handle(row.repairId, userStore.userInfo.userId)
    ElMessage.success('操作成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('处理失败:', error)
    }
  }
}

// 完成报修
const handleComplete = (row) => {
  completeForm.value = { repairId: row.repairId, handleResult: '' }
  completeVisible.value = true
}

const submitComplete = async () => {
  try {
    await RepairApi.complete(completeForm.value.repairId, completeForm.value.handleResult)
    ElMessage.success('报修已完成')
    completeVisible.value = false
    loadData()
  } catch (error) {
    console.error('完成报修失败:', error)
  }
}

// 删除报修记录
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该报修记录吗？', '提示', {
      type: 'warning'
    })
    await RepairApi.delete(row.repairId)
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
.repair-list {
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
