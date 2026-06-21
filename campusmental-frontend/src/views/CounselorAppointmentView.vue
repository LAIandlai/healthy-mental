<template>
  <div class="page-card">
    <div class="toolbar">
      <h2>预约管理</h2>
      <el-button type="primary" plain @click="loadAppointments">
        刷新
      </el-button>
    </div>

    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待咨询" name="pending" />
      <el-tab-pane label="已完成" name="completed" />
      <el-tab-pane label="已取消" name="cancelled" />
    </el-tabs>

    <el-table v-loading="loading" :data="filteredAppointments" border>
      <el-table-column prop="id" label="预约ID" width="90" />
      <el-table-column prop="studentName" label="学生姓名" width="120" />
      <el-table-column prop="userLoginId" label="用户ID" width="140" />
      <el-table-column prop="counselorName" label="咨询师" width="120" />
      <el-table-column label="时段" min-width="220">
        <template #default="{ row }">
          {{ row.slotDate || '-' }} {{ row.startTime || '--:--' }} - {{ row.endTime || '--:--' }}
        </template>
      </el-table-column>
      <el-table-column prop="orderNo" label="预约单号" min-width="200" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">
            {{ statusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="170">
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            :disabled="row.status !== 0"
            @click="submitStatusUpdate(row.id, 1)"
          >
            标记完成
          </el-button>
          <el-button
            link
            type="danger"
            :disabled="row.status !== 0"
            @click="submitStatusUpdate(row.id, 2)"
          >
            取消
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && filteredAppointments.length === 0" description="暂无预约记录" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllAppointmentsApi, updateAppointmentStatusApi } from '@/api/appointment'
import type { AllAppointmentItem } from '@/types/appointment'

const loading = ref(false)
const appointments = ref<AllAppointmentItem[]>([])
const activeTab = ref('all')

const filteredAppointments = computed(() => {
  switch (activeTab.value) {
    case 'pending':
      return appointments.value.filter(a => a.status === 0)
    case 'completed':
      return appointments.value.filter(a => a.status === 1)
    case 'cancelled':
      return appointments.value.filter(a => a.status === 2)
    default:
      return appointments.value
  }
})

const statusText = (status: number) => {
  if (status === 1) return '已完成'
  if (status === 2) return '已取消'
  return '待咨询'
}

const statusTagType = (status: number) => {
  if (status === 1) return 'success'
  if (status === 2) return 'info'
  return 'warning'
}

const loadAppointments = async () => {
  loading.value = true
  try {
    appointments.value = await getAllAppointmentsApi()
  } finally {
    loading.value = false
  }
}

const submitStatusUpdate = async (appointmentId: number, status: number) => {
  await updateAppointmentStatusApi(appointmentId, status)
  if (status === 1) {
    ElMessage.success('已标记完成')
  } else {
    ElMessage.success('已取消预约')
  }
  await loadAppointments()
}

const onTabChange = () => {
  // tab 切换时不做额外请求，仅过滤
}

onMounted(() => {
  loadAppointments()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
</style>
