<template>
  <div class="building-list">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="正常使用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别类型">
          <el-select v-model="searchForm.genderType" placeholder="请选择类型" clearable style="width: 120px">
            <el-option label="男生宿舍" :value="1" />
            <el-option label="女生宿舍" :value="2" />
            <el-option label="混合" :value="3" />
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
          <span>宿舍楼列表</span>
          <el-button v-if="userStore.userInfo?.role === 3" type="primary" @click="handleAdd">
            新增宿舍楼
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="buildingId" label="ID" width="80" />
        <el-table-column prop="buildingName" label="宿舍楼名称" width="120" />
        <el-table-column prop="buildingCode" label="编码" width="100" />
        <el-table-column prop="totalFloors" label="楼层数" width="80" />
        <el-table-column prop="totalRooms" label="房间数" width="80" />
        <el-table-column label="性别类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getGenderTagType(row.genderType)">
              {{ getGenderText(row.genderType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '停用' }}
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
    <BuildingForm
      v-model:visible="formVisible"
      :form-data="currentRow"
      @success="loadData"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { BuildingApi } from '@/api/BuildingApi'
import Pagination from '@/components/Pagination/index.vue'
import BuildingForm from './BuildingForm.vue'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

// 搜索表单
const searchForm = ref({
  status: null,
  genderType: null
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 弹窗控制
const formVisible = ref(false)
const currentRow = ref(null)

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      ...searchForm.value
    }
    // 宿管员只能查看自己管辖的宿舍楼
    if (userInfo.value?.role === 2) {
      params.managerId = userInfo.value.userId
    }
    const res = await BuildingApi.page(params)
    tableData.value = res.data || []
    total.value = Number(res.recordsTotal) || 0
  } catch (error) {
    console.error('加载宿舍楼列表失败:', error)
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
    status: null,
    genderType: null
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
    await ElMessageBox.confirm('确定要删除该宿舍楼吗？', '提示', {
      type: 'warning'
    })
    await BuildingApi.delete(row.buildingId)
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

// 性别类型显示
const getGenderText = (type) => {
  const map = { 1: '男生宿舍', 2: '女生宿舍', 3: '混合' }
  return map[type] || '未知'
}

const getGenderTagType = (type) => {
  const map = { 1: '', 2: 'danger', 3: 'warning' }
  return map[type] || 'info'
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.building-list {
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
