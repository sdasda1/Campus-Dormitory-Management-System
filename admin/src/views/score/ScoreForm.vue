<template>
  <el-dialog
    :model-value="visible"
    :title="editData ? '编辑评分' : '新增评分'"
    width="550px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="宿舍楼" prop="buildingId">
        <el-select 
          v-model="form.buildingId" 
          placeholder="请选择宿舍楼" 
          style="width: 100%" 
          :disabled="!!editData"
          @change="handleBuildingChange"
        >
          <el-option
            v-for="item in buildingList"
            :key="item.buildingId"
            :label="item.buildingName"
            :value="item.buildingId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="房间" prop="roomId">
        <el-select 
          v-model="form.roomId" 
          placeholder="请选择房间" 
          style="width: 100%"
          :disabled="!!editData"
        >
          <el-option
            v-for="item in roomList"
            :key="item.roomId"
            :label="item.roomCode"
            :value="item.roomId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="检查日期" prop="checkDate">
        <el-date-picker
          v-model="form.checkDate"
          type="date"
          placeholder="选择检查日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 100%"
          :disabled="!!editData"
        />
      </el-form-item>
      <el-form-item label="卫生评分" prop="hygieneScore">
        <el-slider v-model="form.hygieneScore" :max="100" :step="1" show-input />
      </el-form-item>
      <el-form-item label="安全评分" prop="safetyScore">
        <el-slider v-model="form.safetyScore" :max="100" :step="1" show-input />
      </el-form-item>
      <el-form-item label="纪律评分" prop="disciplineScore">
        <el-slider v-model="form.disciplineScore" :max="100" :step="1" show-input />
      </el-form-item>
      <el-form-item label="总分/等级">
        <div class="score-preview">
          <span class="total-score" :style="{ color: getScoreColor(totalScore) }">
            {{ totalScore }} 分
          </span>
          <el-tag :type="getGradeTagType(grade)" class="grade-tag">{{ grade }}级</el-tag>
        </div>
      </el-form-item>
      <el-form-item label="评语">
        <el-input
          v-model="form.comment"
          type="textarea"
          :rows="3"
          placeholder="请输入评语/问题说明"
          maxlength="500"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { RoomScoreApi } from '@/api/RoomScoreApi'
import { RoomApi } from '@/api/RoomApi'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  buildingList: {
    type: Array,
    default: () => []
  },
  editData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'success'])
const userStore = useUserStore()

const formRef = ref(null)
const submitting = ref(false)
const roomList = ref([])

// 表单数据
const form = ref({
  scoreId: null,
  buildingId: null,
  roomId: null,
  checkDate: '',
  hygieneScore: 80,
  safetyScore: 80,
  disciplineScore: 80,
  checkerId: null,
  comment: ''
})

// 表单验证规则
const rules = {
  buildingId: [
    { required: true, message: '请选择宿舍楼', trigger: 'change' }
  ],
  roomId: [
    { required: true, message: '请选择房间', trigger: 'change' }
  ],
  checkDate: [
    { required: true, message: '请选择检查日期', trigger: 'change' }
  ],
  hygieneScore: [
    { required: true, message: '请输入卫生评分', trigger: 'blur' }
  ],
  safetyScore: [
    { required: true, message: '请输入安全评分', trigger: 'blur' }
  ],
  disciplineScore: [
    { required: true, message: '请输入纪律评分', trigger: 'blur' }
  ]
}

// 计算总分
const totalScore = computed(() => {
  return Math.round((form.value.hygieneScore + form.value.safetyScore + form.value.disciplineScore) / 3)
})

// 计算等级
const grade = computed(() => {
  const score = totalScore.value
  if (score >= 90) return 'A'
  if (score >= 80) return 'B'
  if (score >= 60) return 'C'
  return 'D'
})

// 宿舍楼变更时加载房间
const handleBuildingChange = async (buildingId) => {
  form.value.roomId = null
  roomList.value = []

  if (buildingId) {
    try {
      const res = await RoomApi.list(buildingId)
      roomList.value = res.data || []
    } catch (error) {
      console.error('加载房间列表失败:', error)
    }
  }
}

// 监听弹窗打开
watch(() => props.visible, async (val) => {
  if (val) {
    if (props.editData) {
      // 编辑模式
      form.value = { ...props.editData }
      // 加载对应的房间列表
      if (props.editData.buildingId) {
        try {
          const res = await RoomApi.list(props.editData.buildingId)
          roomList.value = res.data || []
        } catch (error) {
          console.error('加载房间列表失败:', error)
        }
      }
    } else {
      // 新增模式
      const today = new Date().toISOString().split('T')[0]
      form.value = {
        scoreId: null,
        buildingId: null,
        roomId: null,
        checkDate: today,
        hygieneScore: 80,
        safetyScore: 80,
        disciplineScore: 80,
        checkerId: userStore.userInfo?.userId,
        comment: ''
      }
      roomList.value = []
    }
  }
})

// 关闭弹窗
const handleClose = () => {
  formRef.value?.resetFields()
  emit('update:visible', false)
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitting.value = true

    const submitData = {
      ...form.value,
      totalScore: totalScore.value,
      grade: grade.value
    }

    if (props.editData) {
      await RoomScoreApi.update(submitData)
      ElMessage.success('更新成功')
    } else {
      await RoomScoreApi.add(submitData)
      ElMessage.success('评分成功')
    }
    emit('success')
    handleClose()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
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
</script>

<style lang="scss" scoped>
.score-preview {
  display: flex;
  align-items: center;
  gap: 16px;

  .total-score {
    font-size: 24px;
    font-weight: bold;
  }

  .grade-tag {
    font-size: 14px;
  }
}
</style>
