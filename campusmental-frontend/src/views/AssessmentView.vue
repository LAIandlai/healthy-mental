<template>
  <div class="page-card">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="测评作答" name="submit">
        <el-form label-width="100">
          <el-form-item label="测评类型">
            <el-radio-group v-model="form.type">
              <el-radio label="SAS">SAS</el-radio>
              <el-radio label="SDS">SDS</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-for="(item, index) in questions" :key="index" :label="`第${index + 1}题`">
            <el-radio-group v-model="form.answers[index]">
              <el-radio :label="1">1分</el-radio>
              <el-radio :label="2">2分</el-radio>
              <el-radio :label="3">3分</el-radio>
              <el-radio :label="4">4分</el-radio>
            </el-radio-group>
            <span class="q-text">{{ item }}</span>
          </el-form-item>
        </el-form>
        <el-button type="primary" :loading="submitLoading" @click="submitAssessment">提交测评</el-button>

        <el-card v-if="result" class="result-card">
          <h3>测评结果</h3>
          <p>类型：{{ result.type }}</p>
          <p>总分：{{ result.totalScore }}</p>
          <p>结果：{{ result.result }}</p>
          <p>时间：{{ result.createTime }}</p>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="历史记录" name="history">
        <el-button @click="loadHistory">刷新</el-button>
        <el-table :data="history" style="margin-top: 16px" border>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="type" label="类型" width="100" />
          <el-table-column prop="totalScore" label="总分" width="100" />
          <el-table-column prop="result" label="结果" />
          <el-table-column prop="createTime" label="时间" width="190" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getAssessmentHistoryApi, submitAssessmentApi } from '@/api/assessment'
import type { AssessmentResultVO, AssessmentType } from '@/types/assessment'

const activeTab = ref('submit')
const submitLoading = ref(false)
const result = ref<AssessmentResultVO | null>(null)
const history = ref<AssessmentResultVO[]>([])

const form = reactive<{ type: AssessmentType; answers: number[] }>({
  type: 'SAS',
  answers: Array.from({ length: 20 }, () => 1)
})

const questions = Array.from({ length: 20 }, (_, i) => `请根据最近一周状态评估第 ${i + 1} 题`)

const submitAssessment = async () => {
  if (form.answers.length !== 20 || form.answers.some((item) => item < 1 || item > 4)) {
    ElMessage.warning('请完成 20 题作答，每题分值 1-4')
    return
  }
  submitLoading.value = true
  try {
    result.value = await submitAssessmentApi({
      type: form.type,
      answers: form.answers
    })
    ElMessage.success('提交成功')
    await loadHistory()
  } finally {
    submitLoading.value = false
  }
}

const loadHistory = async () => {
  history.value = await getAssessmentHistoryApi()
}

watch(activeTab, (tab) => {
  if (tab === 'history') {
    loadHistory()
  }
})

onMounted(() => {
  loadHistory()
})
</script>

<style scoped>
.q-text {
  margin-left: 12px;
  color: #768196;
}

.result-card {
  margin-top: 16px;
}
</style>
