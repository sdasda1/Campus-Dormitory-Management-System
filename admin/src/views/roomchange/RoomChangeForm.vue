<template>
  <el-dialog
    :model-value="visible"
    title="申请换宿"
    width="550px"
    @close="handleClose"
  >
    <el-alert
      v-if="!checkInInfo"
      title="您当前未入住宿舍，无法申请换宿"
      type="warning"
      :closable="false"
      show-icon
      style="margin-bottom: 20px;"
    />

    <template v-if="checkInInfo">
      <el-descriptions title="当前入住信息" :column="2" border style="margin-bottom: 20px;">
        <el-descriptions-item label="宿舍楼">{{ currentBuildingName }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ currentRoomCode }}</el-descriptions-item>
        <el-descriptions-item label="床位号">{{ checkInInfo.bedNumber }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ checkInInfo.checkInDate }}</el-descriptions-item>
      </el-descriptions>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="目标宿舍楼" prop="newBuildingId">
          <el-select 
            v-model="form.newBuildingId" 
            placeholder="请选择目标宿舍楼" 
            style="width: 100%" 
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
        <el-form-item label="目标房间" prop="newRoomId">
          <el-select v-model="form.newRoomId" placeholder="请选择目标房间" style="width: 100%">
            <el-option
              v-for="item in availableRooms"
              :key="item.roomId"
              :label="`${item.roomCode} (剩余${item.bedCount - (item.currentCount || 0)}床位)`"
              :value="item.roomId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="换宿原因" prop="reason">
          <el-input
            v-model="form.reason"
            type="textarea"
            :rows="4"
            placeholder="请详细说明换宿原因"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
    </template>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" :disabled="!checkInInfo" @click="handleSubmit">
        提交申请
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { RoomChangeApi } from '@/api/RoomChangeApi'
import { RoomApi } from '@/api/RoomApi'
import { BuildingApi } from '@/api/BuildingApi'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  checkInInfo: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'success'])
const userStore = useUserStore()

const formRef = ref(null)
const submitting = ref(false)
const buildingList = ref([])
const availableRooms = ref([])
const roomList = ref([])

// 表单数据
const form = ref({
  newBuildingId: null,
  newRoomId: null,
  reason: ''
})

// 表单验证规则
const rules = {
  newBuildingId: [
    { required: true, message: '请选择目标宿舍楼', trigger: 'change' }
  ],
  newRoomId: [
    { required: true, message: '请选择目标房间', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入换宿原因', trigger: 'blur' }
  ]
}

// 当前入住的宿舍楼和房间名称
const currentBuildingName = computed(() => {
  if (!props.checkInInfo) return '-'
  const building = buildingList.value.find(b => b.buildingId === props.checkInInfo.buildingId)
  return building ? building.buildingName : '-'
})

const currentRoomCode = computed(() => {
  if (!props.checkInInfo) return '-'
  const room = roomList.value.find(r => r.roomId === props.checkInInfo.roomId)
  return room ? room.roomCode : '-'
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

// 宿舍楼变更时加载可入住房间
const handleBuildingChange = async (buildingId) => {
  form.value.newRoomId = null
  availableRooms.value = []

  if (buildingId) {
    try {
      const res = await RoomApi.available(buildingId)
      // 过滤掉当前房间
      availableRooms.value = (res.data || []).filter(
        room => room.roomId !== props.checkInInfo?.roomId
      )
    } catch (error) {
      console.error('加载可入住房间失败:', error)
    }
  }
}

// 监听弹窗打开
watch(() => props.visible, async (val) => {
  if (val) {
    await loadBuildingList()
    await loadRoomList()
    form.value = {
      newBuildingId: null,
      newRoomId: null,
      reason: ''
    }
    availableRooms.value = []
  }
})

// 关闭弹窗
const handleClose = () => {
  formRef.value?.resetFields()
  emit('update:visible', false)
}

// 提交表单
const handleSubmit = async () => {
  if (!props.checkInInfo) {
    ElMessage.warning('您当前未入住宿舍，无法申请换宿')
    return
  }

  try {
    await formRef.value?.validate()
    submitting.value = true

    const submitData = {
      userId: userStore.userInfo?.userId,
      oldRoomId: props.checkInInfo.roomId,
      newRoomId: form.value.newRoomId,
      reason: form.value.reason
    }

    await RoomChangeApi.apply(submitData)
    ElMessage.success('换宿申请提交成功')
    emit('success')
    handleClose()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>
