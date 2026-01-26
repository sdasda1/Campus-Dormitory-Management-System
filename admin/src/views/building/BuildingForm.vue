<template>
  <el-dialog
    :model-value="visible"
    :title="formData ? '编辑宿舍楼' : '新增宿舍楼'"
    width="500px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="宿舍楼名称" prop="buildingName">
        <el-input v-model="form.buildingName" placeholder="请输入宿舍楼名称" />
      </el-form-item>
      <el-form-item label="宿舍楼编码" prop="buildingCode">
        <el-input v-model="form.buildingCode" placeholder="请输入宿舍楼编码" />
      </el-form-item>
      <el-form-item label="总楼层数" prop="totalFloors">
        <el-input-number v-model="form.totalFloors" :min="1" :max="50" />
      </el-form-item>
      <el-form-item label="总房间数" prop="totalRooms">
        <el-input-number v-model="form.totalRooms" :min="0" :max="1000" />
      </el-form-item>
      <el-form-item label="性别类型" prop="genderType">
        <el-select v-model="form.genderType" placeholder="请选择性别类型" style="width: 100%">
          <el-option label="男生宿舍" :value="1" />
          <el-option label="女生宿舍" :value="2" />
          <el-option label="混合" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="宿舍楼地址" prop="address">
        <el-input v-model="form.address" placeholder="请输入宿舍楼地址" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :label="1">正常使用</el-radio>
          <el-radio :label="0">停用</el-radio>
        </el-radio-group>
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
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { BuildingApi } from '@/api/BuildingApi'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  formData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'success'])

const formRef = ref(null)
const submitting = ref(false)

// 表单数据
const form = ref({
  buildingName: '',
  buildingCode: '',
  totalFloors: 1,
  totalRooms: 0,
  genderType: 1,
  address: '',
  status: 1,
  description: ''
})

// 表单验证规则
const rules = {
  buildingName: [
    { required: true, message: '请输入宿舍楼名称', trigger: 'blur' }
  ],
  buildingCode: [
    { required: true, message: '请输入宿舍楼编码', trigger: 'blur' }
  ],
  totalFloors: [
    { required: true, message: '请输入总楼层数', trigger: 'blur' }
  ],
  genderType: [
    { required: true, message: '请选择性别类型', trigger: 'change' }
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
      buildingName: '',
      buildingCode: '',
      totalFloors: 1,
      totalRooms: 0,
      genderType: 1,
      address: '',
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
      await BuildingApi.update(form.value)
    } else {
      // 新增
      await BuildingApi.add(form.value)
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
