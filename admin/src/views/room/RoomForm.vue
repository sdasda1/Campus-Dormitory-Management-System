<template>
  <el-dialog
    :model-value="visible"
    :title="formData ? '编辑房间' : '新增房间'"
    width="550px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="所属宿舍楼" prop="buildingId">
        <el-select v-model="form.buildingId" placeholder="请选择宿舍楼" style="width: 100%">
          <el-option
            v-for="item in buildingList"
            :key="item.buildingId"
            :label="item.buildingName"
            :value="item.buildingId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="房间编号" prop="roomCode">
        <el-input v-model="form.roomCode" placeholder="请输入房间编号，如：101" />
      </el-form-item>
      <el-form-item label="所在楼层" prop="floor">
        <el-input-number v-model="form.floor" :min="1" :max="50" style="width: 100%" />
      </el-form-item>
      <el-form-item label="床位数" prop="bedCount">
        <el-input-number v-model="form.bedCount" :min="1" :max="10" style="width: 100%" />
      </el-form-item>
      <el-form-item label="房间类型" prop="roomType">
        <el-select v-model="form.roomType" placeholder="请选择房间类型" style="width: 100%">
          <el-option label="普通宿舍" :value="1" />
          <el-option label="研究生宿舍" :value="2" />
          <el-option label="留学生宿舍" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="设施配置">
        <el-checkbox v-model="hasBathroom" label="独立卫生间" />
        <el-checkbox v-model="hasAirConditioner" label="空调" />
      </el-form-item>
      <el-form-item label="住宿费用/年" prop="price">
        <el-input-number v-model="form.price" :min="0" :max="50000" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
          <el-option label="可入住" :value="1" />
          <el-option label="已满" :value="2" />
          <el-option label="维修中" :value="3" />
          <el-option label="停用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="备注说明" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入备注说明" />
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
import { RoomApi } from '@/api/RoomApi'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  formData: {
    type: Object,
    default: null
  },
  buildingList: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:visible', 'success'])

const formRef = ref(null)
const submitting = ref(false)

// 表单数据
const form = ref({
  buildingId: null,
  roomCode: '',
  floor: 1,
  bedCount: 4,
  roomType: 1,
  hasBathroom: 0,
  hasAirConditioner: 0,
  price: 0,
  status: 1,
  description: ''
})

// 设施配置的复选框处理
const hasBathroom = computed({
  get: () => form.value.hasBathroom === 1,
  set: (val) => { form.value.hasBathroom = val ? 1 : 0 }
})

const hasAirConditioner = computed({
  get: () => form.value.hasAirConditioner === 1,
  set: (val) => { form.value.hasAirConditioner = val ? 1 : 0 }
})

// 表单验证规则
const rules = {
  buildingId: [
    { required: true, message: '请选择所属宿舍楼', trigger: 'change' }
  ],
  roomCode: [
    { required: true, message: '请输入房间编号', trigger: 'blur' }
  ],
  floor: [
    { required: true, message: '请输入所在楼层', trigger: 'blur' }
  ],
  bedCount: [
    { required: true, message: '请输入床位数', trigger: 'blur' }
  ],
  roomType: [
    { required: true, message: '请选择房间类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 监听formData变化，初始化表单
watch(() => props.formData, (val) => {
  if (val) {
    form.value = { ...val }
  } else {
    form.value = {
      buildingId: null,
      roomCode: '',
      floor: 1,
      bedCount: 4,
      roomType: 1,
      hasBathroom: 0,
      hasAirConditioner: 0,
      price: 0,
      status: 1,
      description: ''
    }
  }
}, { immediate: true })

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

    if (props.formData) {
      // 编辑
      await RoomApi.update(form.value)
    } else {
      // 新增
      await RoomApi.add(form.value)
    }

    ElMessage.success(props.formData ? '编辑成功' : '新增成功')
    emit('success')
    handleClose()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>
