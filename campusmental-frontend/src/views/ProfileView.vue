<template>
  <div class="page-card">
    <h2>个人中心</h2>
    <el-descriptions :column="1" border>
      <el-descriptions-item label="用户ID">{{ userStore.userId ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="用户ID">{{ userStore.loginId || '-' }}</el-descriptions-item>
      <el-descriptions-item label="角色">{{ userStore.role || '-' }}</el-descriptions-item>
    </el-descriptions>

    <div class="profile-actions">
      <el-input v-model="wsMessage" placeholder="WebSocket 测试消息" style="max-width: 320px" />
      <el-button type="primary" @click="sendWsTest">发送 WS 测试消息</el-button>
      <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
    </div>

    <el-divider />
    <!-- 学生：显示「我的预约」 -->
    <template v-if="userStore.role !== 'counselor' && userStore.role !== 'admin'">
      <h3>我的预约</h3>
      <el-button type="primary" plain style="margin-bottom: 12px" @click="loadMyAppointments">
        刷新
      </el-button>
      <el-table v-loading="listLoading" :data="myAppointments" border>
        <el-table-column prop="id" label="预约ID" width="100" />
        <el-table-column prop="counselorName" label="咨询师" width="140" />
        <el-table-column label="时段" min-width="220">
          <template #default="{ row }">
            {{ row.slotDate || '-' }} {{ row.startTime || '--:--' }} - {{ row.endTime || '--:--' }}
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="预约单号" min-width="200" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">{{ statusText(row.status) }}</template>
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
    </template>
    <!-- 咨询师：显示跳转到预约管理 -->
    <div v-else>
      <h3>预约管理</h3>
      <el-button type="primary" plain @click="$router.push('/counselor-appointments')">
        前往预约管理页面
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { logout } from '@/utils/auth'
import { getMyAppointmentsApi, updateAppointmentStatusApi } from '@/api/appointment'
import { websocketTestApi } from '@/api/websocket'
import type { AppointmentItem } from '@/types/appointment'

const router = useRouter()
const userStore = useUserStore()
const wsMessage = ref('你好，这是一条测试消息')
const listLoading = ref(false)
const myAppointments = ref<AppointmentItem[]>([])

const handleLogout = () => {
  logout()
  router.push('/login')
}

const statusText = (status: number) => {
  if (status === 1) return '已完成'
  if (status === 2) return '已取消'
  return '待咨询'
}

const loadMyAppointments = async () => {
  listLoading.value = true
  try {
    myAppointments.value = await getMyAppointmentsApi()
  } finally {
    listLoading.value = false
  }
}

const submitStatusUpdate = async (appointmentId: number, status: number) => {
  await updateAppointmentStatusApi(appointmentId, status)
  if (status === 1) {
    ElMessage.success('已标记完成')
  } else {
    ElMessage.success('已取消预约')
  }
  await loadMyAppointments()
}

const sendWsTest = async () => {
  if (!userStore.userId) {
    ElMessage.warning('缺少 userId，无法发送测试消息')
    return
  }
  await websocketTestApi(userStore.userId, wsMessage.value || '测试消息')
  ElMessage.success('测试消息已发送')
}

onMounted(() => {
  loadMyAppointments()
})
</script>

<style scoped>
.profile-actions {
  margin-top: 16px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.tip {
  color: #7f8a9d;
  margin-bottom: 12px;
}
</style>
