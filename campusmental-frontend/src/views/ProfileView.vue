<template>
  <div class="page-card">
    <h2>个人中心</h2>
    <el-descriptions :column="1" border>
      <el-descriptions-item label="用户ID">{{ userStore.userId ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="登录名">{{ userStore.loginId || '-' }}</el-descriptions-item>
      <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
    </el-descriptions>

    <div class="profile-actions">
      <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
    </div>

    <el-divider />

    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- 学生：我的预约 -->
      <el-tab-pane
        v-if="userStore.role !== 'counselor' && userStore.role !== 'admin'"
        label="我的预约"
        name="appointments"
      >
        <el-button type="primary" plain style="margin-bottom: 12px" @click="loadMyAppointments">刷新</el-button>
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
              <el-button link type="primary" :disabled="row.status !== 0" @click="submitStatusUpdate(row.id, 1)">
                标记完成
              </el-button>
              <el-button link type="danger" :disabled="row.status !== 0" @click="submitStatusUpdate(row.id, 2)">
                取消
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 咨询师：预约管理 -->
      <el-tab-pane
        v-if="userStore.role === 'counselor' || userStore.role === 'admin'"
        label="预约管理"
        name="manage"
      >
        <el-button type="primary" plain @click="$router.push('/counselor-appointments')">
          前往预约管理页面
        </el-button>
      </el-tab-pane>

      <!-- 我的帖子 -->
      <el-tab-pane label="我的帖子" name="myPosts">
        <el-table v-loading="postLoading" :data="myPosts" border>
          <el-table-column label="标题" min-width="200">
            <template #default="{ row }">
              <el-button link type="primary" @click="$router.push(`/post/${row.id}`)">
                {{ row.title }}
              </el-button>
            </template>
          </el-table-column>
          <el-table-column prop="likeCount" label="点赞" width="80" />
          <el-table-column prop="commentCount" label="评论" width="80" />
          <el-table-column prop="createTime" label="创建时间" width="180" />
        </el-table>
        <el-pagination
          v-if="postTotal > postSize"
          background
          layout="prev, pager, next"
          :current-page="postPage"
          :page-size="postSize"
          :total="postTotal"
          @current-change="loadMyPosts"
        />
      </el-tab-pane>

      <!-- 我的关注 -->
      <el-tab-pane label="我的关注" name="following">
        <el-table :data="followingList" border>
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="followTime" label="关注时间" width="180" />
        </el-table>
      </el-tab-pane>

      <!-- 我的粉丝 -->
      <el-tab-pane label="我的粉丝" name="followers">
        <el-table :data="followerList" border>
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="followTime" label="关注时间" width="180" />
        </el-table>
      </el-tab-pane>

      <!-- 我的收藏 -->
      <el-tab-pane label="我的收藏" name="favorites">
        <el-table :data="favoriteList" border>
          <el-table-column label="帖子标题" min-width="240">
            <template #default="{ row }">
              <el-button link type="primary" @click="$router.push(`/post/${row.postId}`)">
                {{ row.title }}
              </el-button>
            </template>
          </el-table-column>
          <el-table-column prop="authorName" label="作者" width="150" />
          <el-table-column prop="likeCount" label="点赞" width="80" />
          <el-table-column prop="favoriteTime" label="收藏时间" width="180" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { logout } from '@/utils/auth'
import { getMyAppointmentsApi, updateAppointmentStatusApi } from '@/api/appointment'
import { getMyPostsApi } from '@/api/post'
import { getMyFollowingApi, getMyFollowersApi } from '@/api/follow'
import { getMyFavoritesApi } from '@/api/favorite'
import type { AppointmentItem } from '@/types/appointment'
import type { PostVO } from '@/types/post'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref(isCounselor() ? 'manage' : 'appointments')

const roleLabel = computed(() => {
  const map: Record<string, string> = { student: '学生', counselor: '咨询师', admin: '管理员' }
  return map[userStore.role] || userStore.role || '-'
})

function isCounselor() {
  return userStore.role === 'counselor' || userStore.role === 'admin'
}

// ---- 预约 ----
const listLoading = ref(false)
const myAppointments = ref<AppointmentItem[]>([])

// ---- 我的帖子 ----
const postLoading = ref(false)
const myPosts = ref<PostVO[]>([])
const postPage = ref(1)
const postSize = ref(10)
const postTotal = ref(0)

// ---- 关注/粉丝 ----
const followingList = ref<any[]>([])
const followerList = ref<any[]>([])

// ---- 收藏 ----
const favoriteList = ref<any[]>([])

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

const loadMyPosts = async (page = 1) => {
  postLoading.value = true
  try {
    const data = await getMyPostsApi(page, postSize.value)
    myPosts.value = data.records || []
    postPage.value = data.current || page
    postTotal.value = data.total || 0
  } finally {
    postLoading.value = false
  }
}

const loadFollowing = async () => {
  followingList.value = await getMyFollowingApi()
}

const loadFollowers = async () => {
  followerList.value = await getMyFollowersApi()
}

const loadFavorites = async () => {
  favoriteList.value = await getMyFavoritesApi()
}

const handleTabChange = (name: string) => {
  switch (name) {
    case 'appointments':
      loadMyAppointments()
      break
    case 'myPosts':
      loadMyPosts()
      break
    case 'following':
      loadFollowing()
      break
    case 'followers':
      loadFollowers()
      break
    case 'favorites':
      loadFavorites()
      break
  }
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
</style>
