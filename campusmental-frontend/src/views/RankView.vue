<template>
  <div class="page-card">
    <div class="toolbar">
      <h2>本周排行榜</h2>
      <div>
        <el-input-number v-model="topN" :min="1" :max="50" />
        <el-button type="primary" style="margin-left: 10px" @click="loadRank">查询</el-button>
      </div>
    </div>
    <el-table :data="rankList" border>
      <el-table-column label="排名" width="90">
        <template #default="{ $index }">
          {{ $index + 1 }}
        </template>
      </el-table-column>
      <el-table-column prop="userId" label="用户ID" width="120" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="likeCount" label="获赞数" width="120" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getWeekRankApi } from '@/api/rank'
import type { RankVO } from '@/types/rank'

const topN = ref(10)
const rankList = ref<RankVO[]>([])

const loadRank = async () => {
  rankList.value = await getWeekRankApi(topN.value)
}

onMounted(() => {
  loadRank()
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
