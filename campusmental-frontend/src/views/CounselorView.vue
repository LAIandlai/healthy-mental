<template>
  <div class="page-card">
    <h2>预约咨询师</h2>
    <el-alert type="success" show-icon :closable="false" style="margin-bottom: 16px">
      当前页面已接入后端真实咨询师与时段数据。
    </el-alert>

    <el-row :gutter="16">
      <el-col v-for="item in counselors" :key="item.id" :span="12">
        <el-card
          class="c-card"
          :class="{ active: item.id === selectedCounselorId }"
          shadow="hover"
          @click="selectCounselor(item.id)"
        >
          <div class="c-head">
            <el-avatar :src="item.avatar" :size="56" />
            <div>
              <h3>{{ item.name }}</h3>
              <p>{{ item.title }}</p>
            </div>
          </div>
          <p>{{ item.description }}</p>
        </el-card>
      </el-col>
    </el-row>

    <el-divider />
    <h3>可预约时段</h3>
    <el-table v-loading="slotLoading" :data="currentSlots" border>
      <el-table-column prop="slotDate" label="日期" width="120" />
      <el-table-column label="时间段" width="160">
        <template #default="{ row }">{{ row.startTime }} - {{ row.endTime }}</template>
      </el-table-column>
      <el-table-column label="剩余名额">
        <template #default="{ row }">
          <el-tag :type="isSlotAvailable(row) ? 'success' : 'danger'">
            {{ row.maxCount - row.reservedCount }}/{{ row.maxCount }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button
            type="primary"
            size="small"
            :loading="reserveLoadingMap[row.id]"
            :disabled="!isSlotAvailable(row)"
            @click="reserve(row.id)"
          >
            预约
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <p class="tip">提示：可约状态以后端校验结果为准。</p>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { reserveAppointmentApi } from '@/api/appointment'
import { getCounselorListApi, getCounselorSlotListApi } from '@/api/counselor'
import { useUserStore } from '@/stores/user'
import type { Counselor, CounselorSlot } from '@/types/appointment'

const userStore = useUserStore()
const counselors = ref<Counselor[]>([])
const currentSlots = ref<CounselorSlot[]>([])
const selectedCounselorId = ref(0)
const slotLoading = ref(false)
const reserveLoadingMap = ref<Record<number, boolean>>({})

const selectCounselor = (id: number) => {
  selectedCounselorId.value = id
  loadSlots(id)
}

const isSlotAvailable = (slot: CounselorSlot) => slot.reservedCount < slot.maxCount

const loadCounselors = async () => {
  counselors.value = await getCounselorListApi()
  if (counselors.value.length > 0) {
    selectedCounselorId.value = counselors.value[0].id
    await loadSlots(selectedCounselorId.value)
  }
}

const loadSlots = async (counselorId: number) => {
  slotLoading.value = true
  try {
    currentSlots.value = await getCounselorSlotListApi(counselorId)
  } finally {
    slotLoading.value = false
  }
}

const reserve = async (slotId: number) => {
  if (!userStore.userId) {
    ElMessage.error('未识别到当前用户，请重新登录')
    return
  }
  reserveLoadingMap.value[slotId] = true
  try {
    await reserveAppointmentApi(userStore.userId, slotId)
    ElMessage.success('预约成功')
    await loadSlots(selectedCounselorId.value)
  } finally {
    reserveLoadingMap.value[slotId] = false
  }
}

onMounted(() => {
  loadCounselors()
})
</script>

<style scoped>
.c-card {
  margin-bottom: 16px;
  cursor: pointer;
}

.c-card.active {
  outline: 2px solid #4d77ff;
}

.c-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.c-head h3 {
  margin: 0 0 4px;
}

.c-head p {
  margin: 0;
  color: #7f8a9d;
}

.tip {
  margin-top: 12px;
  color: #7f8a9d;
}
</style>
