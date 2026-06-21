<template>
  <div class="page-card">
    <el-button link @click="router.back()">返回</el-button>
    <h2>{{ detail?.title || '帖子详情' }}</h2>
    <div class="meta">
      <span>作者：{{ detail?.author?.nickname || '匿名用户' }}</span>
      <span>{{ detail?.createTime }}</span>
      <span v-if="detail?.authorFollowingCount !== undefined">
        关注 {{ detail.authorFollowingCount }} | 粉丝 {{ detail.authorFollowerCount }}
      </span>
    </div>
    <p class="content">{{ detail?.content }}</p>

    <div class="action-bar">
      <el-button
        :type="liked ? 'danger' : 'primary'"
        plain
        :loading="likeLoading"
        @click="toggleLike"
      >
        {{ liked ? '取消点赞' : '点赞' }} ({{ detail?.likeCount ?? 0 }})
      </el-button>

      <el-button
        :type="detail?.isFavorited ? 'warning' : 'default'"
        plain
        :loading="favLoading"
        @click="toggleFavorite"
      >
        {{ detail?.isFavorited ? '已收藏' : '收藏' }}
      </el-button>

      <el-button
        v-if="!isAnonymous"
        :type="detail?.isFollowed ? 'info' : 'primary'"
        plain
        :loading="followLoading"
        @click="toggleFollow"
      >
        {{ detail?.isFollowed ? '已关注' : '关注作者' }}
      </el-button>
    </div>

    <el-divider />

    <h3>评论 ({{ detail?.commentCount ?? 0 }})</h3>
    <el-form @submit.prevent>
      <el-form-item>
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          maxlength="300"
          placeholder="写下你的想法..."
          show-word-limit
        />
      </el-form-item>
      <el-button type="primary" :loading="commentSubmitting" @click="submitComment">发表评论</el-button>
    </el-form>

    <el-empty v-if="comments.length === 0" description="暂无评论" />
    <el-timeline>
      <el-timeline-item v-for="item in comments" :key="item.id" :timestamp="item.createTime">
        <p><strong>{{ item.isAnonymous ? '匿名用户' : item.userName }}</strong></p>
        <p>{{ item.content }}</p>
      </el-timeline-item>
    </el-timeline>

    <div class="pager">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :current-page="commentPage.current"
        :page-size="commentPage.size"
        :total="commentPage.total"
        @current-change="handleCommentPageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPostDetailApi } from '@/api/post'
import { createCommentApi, getCommentListApi } from '@/api/comment'
import { getLikeStatusApi, toggleLikeApi } from '@/api/like'
import { toggleFollowApi, getFollowStatusApi } from '@/api/follow'
import { toggleFavoriteApi, getFavoriteStatusApi } from '@/api/favorite'
import { useUserStore } from '@/stores/user'
import type { CommentVO, PostDetailVO } from '@/types/post'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const postId = Number(route.params.id)
const detail = ref<PostDetailVO | null>(null)
const liked = ref(false)
const likeLoading = ref(false)
const favLoading = ref(false)
const followLoading = ref(false)
const comments = ref<CommentVO[]>([])
const commentContent = ref('')
const commentSubmitting = ref(false)
const commentPage = reactive({
  current: 1,
  size: 10,
  total: 0
})

const isAnonymous = computed(() => detail.value?.isAnonymous ?? false)

const loadDetail = async () => {
  detail.value = await getPostDetailApi(postId)
}

const loadLikeStatus = async () => {
  liked.value = await getLikeStatusApi(postId)
}

const toggleLike = async () => {
  likeLoading.value = true
  try {
    await toggleLikeApi(postId)
    await loadLikeStatus()
    await loadDetail()
    ElMessage.success(liked.value ? '已点赞' : '已取消点赞')
  } finally {
    likeLoading.value = false
  }
}

const toggleFavorite = async () => {
  favLoading.value = true
  try {
    const res = await toggleFavoriteApi(postId)
    if (detail.value) {
      detail.value.isFavorited = res.favorited
    }
    ElMessage.success(res.favorited ? '已收藏' : '已取消收藏')
  } finally {
    favLoading.value = false
  }
}

const toggleFollow = async () => {
  followLoading.value = true
  try {
    const authorUserId = detail.value?.author?.userId
    if (!authorUserId) return
    const res = await toggleFollowApi(authorUserId)
    if (detail.value) {
      detail.value.isFollowed = res.followed
      detail.value.authorFollowerCount = res.followerCount
    }
    ElMessage.success(res.followed ? '已关注' : '已取消关注')
  } finally {
    followLoading.value = false
  }
}

const loadComments = async (current = 1) => {
  const data = await getCommentListApi(postId, current, commentPage.size)
  comments.value = data.records || []
  commentPage.current = data.current || current
  commentPage.total = data.total || 0
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentSubmitting.value = true
  try {
    await createCommentApi(postId, commentContent.value.trim())
    commentContent.value = ''
    ElMessage.success('评论成功')
    await loadComments(1)
    await loadDetail()
  } finally {
    commentSubmitting.value = false
  }
}

const handleCommentPageChange = (val: number) => {
  loadComments(val)
}

onMounted(async () => {
  await Promise.all([loadDetail(), loadLikeStatus(), loadComments()])
})
</script>

<style scoped>
.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  color: #8a95a8;
  margin-bottom: 12px;
}

.content {
  white-space: pre-wrap;
  line-height: 1.75;
  margin-bottom: 16px;
}

.action-bar {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.pager {
  display: flex;
  justify-content: flex-end;
}
</style>
