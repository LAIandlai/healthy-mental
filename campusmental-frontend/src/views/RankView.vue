<template>
  <div class="page-card">
    <div class="toolbar">
      <h2>排行榜</h2>
      <div>
        <el-input-number v-model="topN" :min="1" :max="50" />
        <el-button type="primary" style="margin-left: 10px" @click="loadData">查询</el-button>
      </div>
    </div>

    <el-tabs v-model="activeTab" @tab-change="loadData">
      <!-- 帖子排行 -->
      <el-tab-pane label="帖子排行" name="posts">
        <el-table :data="postRankList" border>
          <el-table-column label="排名" width="80">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column label="标题" min-width="260">
            <template #default="{ row }">
              <el-button link type="primary" @click="$router.push(`/post/${row.postId}`)">
                {{ row.title }}
              </el-button>
            </template>
          </el-table-column>
          <el-table-column prop="authorName" label="作者" width="150" />
          <el-table-column prop="likeCount" label="点赞数" width="100" sortable />
          <el-table-column prop="commentCount" label="评论数" width="100" />
          <el-table-column prop="createTime" label="发帖时间" width="180" />
        </el-table>
      </el-tab-pane>

      <!-- 用户排行（本周） -->
      <el-tab-pane label="用户排行（本周）" name="users">
        <el-table :data="userRankList" border>
          <el-table-column label="排名" width="80">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column prop="nickname" label="昵称" min-width="200" />
          <el-table-column prop="likeCount" label="本周获赞" width="140" sortable />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getPostRankApi, getWeekRankApi } from '@/api/rank'
import type { PostRankVO, RankVO } from '@/types/rank'

const topN = ref(10)
const activeTab = ref('posts')
const postRankList = ref<PostRankVO[]>([])
const userRankList = ref<RankVO[]>([])

const loadData = async () => {
  if (activeTab.value === 'posts') {
    postRankList.value = await getPostRankApi(topN.value)
  } else {
    userRankList.value = await getWeekRankApi(topN.value)
  }
}

onMounted(() => {
  loadData()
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
