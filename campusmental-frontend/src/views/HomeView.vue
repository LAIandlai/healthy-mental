<template>
  <div class="page-card">
    <div class="toolbar">
      <h2>倾诉广场</h2>
      <el-button type="primary" @click="dialogVisible = true">发帖</el-button>
    </div>

    <el-empty v-if="!loading && list.length === 0" description="暂无帖子" />

    <el-space direction="vertical" fill :size="16" style="width: 100%">
      <el-card v-for="post in list" :key="post.id" class="post-card" shadow="hover" @click="goDetail(post.id)">
        <h3>{{ post.title }}</h3>
        <p class="content">{{ post.content }}</p>
        <div class="meta">
          <span>作者：{{ post.isAnonymous ? '匿名用户' : post.authorName }}</span>
          <span>点赞 {{ post.likeCount }}</span>
          <span>评论 {{ post.commentCount }}</span>
          <span>{{ post.createTime }}</span>
        </div>
      </el-card>
    </el-space>

    <div class="pager">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :current-page="page.current"
        :page-size="page.size"
        :total="page.total"
        @current-change="handlePageChange"
      />
    </div>
  </div>

  <el-dialog v-model="dialogVisible" title="发布倾诉帖" width="600">
    <el-form :model="postForm" label-width="80px">
      <el-form-item label="标题">
        <el-input v-model="postForm.title" maxlength="100" />
      </el-form-item>
      <el-form-item label="内容">
        <el-input v-model="postForm.content" type="textarea" :rows="5" maxlength="1000" show-word-limit />
      </el-form-item>
      <el-form-item label="匿名">
        <el-switch v-model="postForm.isAnonymous" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitLoading" @click="submitPost">发布</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createPostApi, getPostListApi } from '@/api/post'
import type { PostVO } from '@/types/post'

const router = useRouter()
const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const list = ref<PostVO[]>([])
const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const postForm = reactive({
  title: '',
  content: '',
  isAnonymous: false
})

const loadPosts = async (current = 1) => {
  loading.value = true
  try {
    const data = await getPostListApi(current, page.size)
    list.value = data.records || []
    page.total = data.total || 0
    page.current = data.current || current
  } finally {
    loading.value = false
  }
}

const submitPost = async () => {
  if (!postForm.title.trim() || !postForm.content.trim()) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  submitLoading.value = true
  try {
    await createPostApi({
      title: postForm.title.trim(),
      content: postForm.content.trim(),
      isAnonymous: postForm.isAnonymous
    })
    ElMessage.success('发布成功')
    dialogVisible.value = false
    postForm.title = ''
    postForm.content = ''
    postForm.isAnonymous = false
    await loadPosts(1)
  } finally {
    submitLoading.value = false
  }
}

const goDetail = (id: number) => {
  router.push(`/post/${id}`)
}

const handlePageChange = (val: number) => {
  loadPosts(val)
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.post-card {
  cursor: pointer;
}

.content {
  margin: 8px 0;
  color: #566074;
  white-space: pre-wrap;
}

.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  color: #8a95a8;
  font-size: 13px;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
