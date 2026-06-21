<template>
  <div class="page-card">
    <div class="toolbar">
      <h2>我的咨询时段管理</h2>
      <el-button type="primary" @click="openCreateDialog">新增时段</el-button>
    </div>

    <el-table v-loading="loading" :data="slots" border>
      <el-table-column prop="slotDate" label="日期" width="130" />
      <el-table-column label="时间范围" width="200">
        <template #default="{ row }">{{ row.startTime }} - {{ row.endTime }}</template>
      </el-table-column>
      <el-table-column prop="maxCount" label="最大人数" width="100" />
      <el-table-column label="预约情况" width="140">
        <template #default="{ row }">
          <el-tag :type="row.reservedCount >= row.maxCount ? 'danger' : 'success'">
            {{ row.reservedCount }} / {{ row.maxCount }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEditDialog(row)">编辑</el-button>
          <el-button
            link
            type="danger"
            :disabled="row.reservedCount > 0"
            @click="handleDelete(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && slots.length === 0" description="暂无可用时段，请点击新增" />

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑时段' : '新增时段'"
      width="460px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="日期" prop="slotDate">
          <el-date-picker
            v-model="form.slotDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker
            v-model="form.startTime"
            placeholder="选择开始时间"
            format="HH:mm"
            value-format="HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker
            v-model="form.endTime"
            placeholder="选择结束时间"
            format="HH:mm"
            value-format="HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="最大预约人数" prop="maxCount">
          <el-input-number v-model="form.maxCount" :min="1" :max="50" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ isEditing ? '保存修改' : '创建时段' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  getMyCounselorSlotsApi,
  createCounselorSlotApi,
  updateCounselorSlotApi,
  deleteCounselorSlotApi
} from '@/api/counselor'
import type { CounselorSlot, CounselorSlotDTO } from '@/types/appointment'

const loading = ref(false)
const submitLoading = ref(false)
const slots = ref<CounselorSlot[]>([])
const dialogVisible = ref(false)
const isEditing = ref(false)
const editingSlotId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const initialForm = (): CounselorSlotDTO & { slotDate: string; startTime: string; endTime: string; maxCount: number } => ({
  slotDate: '',
  startTime: '',
  endTime: '',
  maxCount: 1
})

const form = reactive(initialForm())

const rules: FormRules = {
  slotDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  maxCount: [{ required: true, message: '请设置最大预约人数', trigger: 'blur' }]
}

const disabledDate = (date: Date) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date < today
}

const loadSlots = async () => {
  loading.value = true
  try {
    slots.value = await getMyCounselorSlotsApi()
  } finally {
    loading.value = false
  }
}

const openCreateDialog = () => {
  isEditing.value = false
  editingSlotId.value = null
  Object.assign(form, initialForm())
  dialogVisible.value = true
}

const openEditDialog = (slot: CounselorSlot) => {
  isEditing.value = true
  editingSlotId.value = slot.id
  form.slotDate = slot.slotDate
  form.startTime = slot.startTime
  form.endTime = slot.endTime
  form.maxCount = slot.maxCount
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  if (form.startTime >= form.endTime) {
    ElMessage.error('开始时间必须早于结束时间')
    return
  }

  submitLoading.value = true
  try {
    const payload: CounselorSlotDTO = {
      slotDate: form.slotDate,
      startTime: form.startTime,
      endTime: form.endTime,
      maxCount: form.maxCount
    }

    if (isEditing.value && editingSlotId.value) {
      payload.id = editingSlotId.value
      await updateCounselorSlotApi(payload)
      ElMessage.success('时段已更新')
    } else {
      await createCounselorSlotApi(payload)
      ElMessage.success('时段已创建')
    }

    dialogVisible.value = false
    await loadSlots()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (slot: CounselorSlot) => {
  try {
    await ElMessageBox.confirm(
      `确定删除 ${slot.slotDate} ${slot.startTime}-${slot.endTime} 的时段吗？`,
      '删除确认',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return
  }

  await deleteCounselorSlotApi(slot.id)
  ElMessage.success('时段已删除')
  await loadSlots()
}

onMounted(() => {
  loadSlots()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
</style>
