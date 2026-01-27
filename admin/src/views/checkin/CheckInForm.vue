<template>
  <el-dialog
    :model-value="visible"
    title="入住登记"
    width="550px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="学生ID" prop="userId">
        <el-input-number v-model="form.userId" :min="1" placeholder="请输入学生ID" style="width: 100%" />
      </el-form-item>
      <el-form-item label="宿舍楼" prop="buildingId">
        <el-select v-model="form.buildingId" placeholder="请选择宿舍楼" style="width: 100%" @change="handleBuildingChange">
          <el-option
            v-for="item in buildingList"
            :key="item.buildingId"
            :label="item.buildingName"
            :value="item.buildingId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="房间" prop="roomId">
        <el-select v-model="form.roomId" placeholder="请选择房间" style="width: 100%" @change="handleRoomChange">
          <el-option
            v-for="item in availableRooms"
            :key="item.roomId"
            :label="`${item.roomCode} (剩余${item.bedCount - (item.currentCount || 0)}床位)`"
            :value="item.roomId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="床位号" prop="bedNumber">
        <el-select v-model="form.bedNumber" placeholder="请选择床位" style="width: 100%" :disabled="availableBeds.length === 0">
          <el-option
            v-for="bed in availableBeds"
            :key="bed"
            :label="`${bed}号床`"
            :value="bed"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="入住日期" prop="checkInDate">
        <el-date-picker
          v-model="form.checkInDate"
          type="date"
          placeholder="选择入住日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="预计退宿日期">
        <el-date-picker
          v-model="form.expectedCheckoutDate"
          type="date"
          placeholder="选择预计退宿日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="学年" prop="academicYear">
        <el-input v-model="form.academicYear" placeholder="如：2025-2026" />
      </el-form-item>
      <el-form-item label="学期" prop="semester">
        <el-radio-group v-model="form.semester">
          <el-radio :label="1">第一学期</el-radio>
          <el-radio :label="2">第二学期</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { CheckInApi } from '@/api/CheckInApi'
import { RoomApi } from '@/api/RoomApi'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  buildingList: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:visible', 'success'])

const formRef = ref(null)
const submitting = ref(false)
const availableRooms = ref([])
const availableBeds = ref([])
const currentRoom = ref(null)

// 表单数据
const form = ref({
  userId: null,
  buildingId: null,
  roomId: null,
  bedNumber: null,
  checkInDate: '',
  expectedCheckoutDate: '',
  academicYear: '',
  semester: 1,
  remark: ''
})

// 表单验证规则
const rules = {
  userId: [
    { required: true, message: '请输入学生ID', trigger: 'blur' }
  ],
  buildingId: [
    { required: true, message: '请选择宿舍楼', trigger: 'change' }
  ],
  roomId: [
    { required: true, message: '请选择房间', trigger: 'change' }
  ],
  bedNumber: [
    { required: true, message: '请输入床位号', trigger: 'blur' }
  ],
  checkInDate: [
    { required: true, message: '请选择入住日期', trigger: 'change' }
  ],
  academicYear: [
    { required: true, message: '请输入学年', trigger: 'blur' }
  ],
  semester: [
    { required: true, message: '请选择学期', trigger: 'change' }
  ]
}

// 宿舍楼变更时加载可入住房间
const handleBuildingChange = async (buildingId) => {
  form.value.roomId = null
  form.value.bedNumber = null
  availableRooms.value = []
  availableBeds.value = []
  currentRoom.value = null
  
  if (buildingId) {
    try {
      const res = await RoomApi.available(buildingId)
      availableRooms.value = res.data || []
    } catch (error) {
      console.error('加载可入住房间失败:', error)
    }
  }
}

// 房间变更时加载可用床位
const handleRoomChange = async (roomId) => {
  form.value.bedNumber = null
  availableBeds.value = []
  currentRoom.value = null
  
  if (roomId) {
    try {
      // 获取房间信息
      const room = availableRooms.value.find(r => r.roomId === roomId)
      currentRoom.value = room
      
      // 获取已占用床位
      const res = await CheckInApi.occupiedBeds(roomId)
      const occupiedBeds = res.data || []
      
      // 计算可用床位（总床位数 - 已占用床位）
      const totalBeds = room ? room.bedCount : 0
      availableBeds.value = []
      for (let i = 1; i <= totalBeds; i++) {
        if (!occupiedBeds.includes(i)) {
          availableBeds.value.push(i)
        }
      }
    } catch (error) {
      console.error('加载可用床位失败:', error)
    }
  }
}

// 监听弹窗打开，重置表单
watch(() => props.visible, (val) => {
  if (val) {
    form.value = {
      userId: null,
      buildingId: null,
      roomId: null,
      bedNumber: null,
      checkInDate: '',
      expectedCheckoutDate: '',
      academicYear: '',
      semester: 1,
      remark: ''
    }
    availableRooms.value = []
    availableBeds.value = []
    currentRoom.value = null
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

    await CheckInApi.add(form.value)
    ElMessage.success('入住登记成功')
    emit('success')
    handleClose()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>
