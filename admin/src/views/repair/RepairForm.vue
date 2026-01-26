<template>
  <el-dialog
    :model-value="visible"
    title="提交报修"
    width="550px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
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
        <el-select v-model="form.roomId" placeholder="请选择房间" style="width: 100%">
          <el-option
            v-for="item in roomList"
            :key="item.roomId"
            :label="item.roomCode"
            :value="item.roomId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="报修类型" prop="repairType">
        <el-select v-model="form.repairType" placeholder="请选择报修类型" style="width: 100%">
          <el-option label="水电" :value="1" />
          <el-option label="门窗" :value="2" />
          <el-option label="家具" :value="3" />
          <el-option label="网络" :value="4" />
          <el-option label="其他" :value="5" />
        </el-select>
      </el-form-item>
      <el-form-item label="报修标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入报修标题" maxlength="100" />
      </el-form-item>
      <el-form-item label="问题描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="请详细描述问题"
          maxlength="1000"
        />
      </el-form-item>
      <el-form-item label="紧急程度" prop="urgency">
        <el-radio-group v-model="form.urgency">
          <el-radio :label="1">一般</el-radio>
          <el-radio :label="2">紧急</el-radio>
          <el-radio :label="3">非常紧急</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { RepairApi } from '@/api/RepairApi'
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
const userStore = useUserStore()

const formRef = ref(null)
const submitting = ref(false)
const roomList = ref([])

// 表单数据
const form = ref({
  userId: null,
  buildingId: null,
  roomId: null,
  repairType: null,
  title: '',
  description: '',
  urgency: 1
})

// 表单验证规则
const rules = {
  buildingId: [
    { required: true, message: '请选择宿舍楼', trigger: 'change' }
  ],
  roomId: [
    { required: true, message: '请选择房间', trigger: 'change' }
  ],
  repairType: [
    { required: true, message: '请选择报修类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入报修标题', trigger: 'blur' }
  ],
  urgency: [
    { required: true, message: '请选择紧急程度', trigger: 'change' }
  ]
}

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

// 监听弹窗打开，重置表单
watch(() => props.visible, (val) => {
  if (val) {
    form.value = {
      userId: userStore.userInfo?.userId,
      buildingId: null,
      roomId: null,
      repairType: null,
      title: '',
      description: '',
      urgency: 1
    }
    roomList.value = []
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

    await RepairApi.add(form.value)
    ElMessage.success('报修提交成功')
    emit('success')
    handleClose()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>
