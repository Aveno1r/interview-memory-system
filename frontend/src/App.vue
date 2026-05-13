<template>
  <main class="app-shell">
    <section class="topbar">
      <div>
        <p class="eyebrow">Interview Memory System</p>
        <h1>八股记忆系统</h1>
      </div>
      <el-button :icon="Refresh" circle :loading="loading" @click="loadAll" />
    </section>

    <section class="workspace">
      <div class="panel create-panel">
        <div class="panel-title">
          <el-icon><Collection /></el-icon>
          <h2>新建卡片</h2>
        </div>

        <el-form :model="form" label-position="top" @submit.prevent>
          <el-form-item label="标题">
            <el-input v-model="form.title" placeholder="例如：Redis 持久化" />
          </el-form-item>
          <el-form-item label="问题">
            <el-input v-model="form.question" type="textarea" :rows="3" placeholder="写下面试问题" />
          </el-form-item>
          <el-form-item label="答案">
            <el-input v-model="form.answer" type="textarea" :rows="5" placeholder="写下标准答案或自己的理解" />
          </el-form-item>
          <div class="form-row">
            <el-form-item label="标签">
              <el-input v-model="form.tag" placeholder="Java / Redis / MySQL" />
            </el-form-item>
            <el-form-item label="难度">
              <el-select v-model="form.difficulty">
                <el-option label="基础" value="easy" />
                <el-option label="中等" value="medium" />
                <el-option label="困难" value="hard" />
              </el-select>
            </el-form-item>
          </div>
          <el-button type="primary" :icon="Plus" :loading="saving" @click="handleCreate">创建卡片</el-button>
        </el-form>
      </div>

      <div class="panel review-panel">
        <div class="panel-title">
          <el-icon><Calendar /></el-icon>
          <h2>今日复习</h2>
          <el-tag type="warning" effect="plain">{{ reviews.length }}</el-tag>
        </div>

        <el-empty v-if="!reviews.length" description="今天没有待复习卡片" />
        <article v-for="card in reviews" :key="card.cardId" class="review-card">
          <div class="card-meta">
            <el-tag>{{ card.tag }}</el-tag>
            <el-tag :type="difficultyType(card.difficulty)" effect="plain">{{ difficultyLabel(card.difficulty) }}</el-tag>
            <span>第 {{ card.reviewCount + 1 }} 次</span>
          </div>
          <h3>{{ card.title }}</h3>
          <p class="question">{{ card.question }}</p>
          <el-collapse>
            <el-collapse-item title="查看答案">
              <p class="answer">{{ card.answer }}</p>
            </el-collapse-item>
          </el-collapse>
          <div class="action-row">
            <el-button :icon="Close" @click="handleReview(card.cardId, false)">不会</el-button>
            <el-button type="success" :icon="Check" @click="handleReview(card.cardId, true)">会</el-button>
          </div>
        </article>
      </div>

      <div class="panel list-panel">
        <div class="panel-title">
          <el-icon><Tickets /></el-icon>
          <h2>卡片库</h2>
          <el-tag effect="plain">{{ cards.length }}</el-tag>
        </div>

        <el-empty v-if="!cards.length" description="还没有卡片" />
        <article v-for="card in cards" :key="card.id" class="library-card">
          <div>
            <h3>{{ card.title }}</h3>
            <p>{{ card.question }}</p>
          </div>
          <div class="card-meta">
            <el-tag>{{ card.tag }}</el-tag>
            <el-tag :type="difficultyType(card.difficulty)" effect="plain">{{ difficultyLabel(card.difficulty) }}</el-tag>
          </div>
        </article>
      </div>
    </section>
  </main>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Calendar, Check, Close, Collection, Plus, Refresh, Tickets } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { createCard, getTodayReviews, listCards, submitReview } from './api'

const cards = ref([])
const reviews = ref([])
const loading = ref(false)
const saving = ref(false)

const form = reactive({
  title: '',
  question: '',
  answer: '',
  tag: 'Java',
  difficulty: 'medium'
})

async function loadAll() {
  loading.value = true
  try {
    const [cardData, reviewData] = await Promise.all([listCards(), getTodayReviews()])
    cards.value = cardData
    reviews.value = reviewData
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

async function handleCreate() {
  if (!form.title.trim() || !form.question.trim() || !form.answer.trim()) {
    ElMessage.warning('标题、问题和答案都要填写')
    return
  }

  saving.value = true
  try {
    await createCard({
      title: form.title,
      question: form.question,
      answer: form.answer,
      tag: form.tag,
      difficulty: form.difficulty
    })
    form.title = ''
    form.question = ''
    form.answer = ''
    await loadAll()
    ElMessage.success('卡片已加入今日复习')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

async function handleReview(cardId, known) {
  try {
    await submitReview(cardId, known)
    await loadAll()
    ElMessage.success(known ? '已安排下次复习' : '明天再来一遍')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

function difficultyLabel(value) {
  return {
    easy: '基础',
    medium: '中等',
    hard: '困难'
  }[value] || value
}

function difficultyType(value) {
  return {
    easy: 'success',
    medium: 'warning',
    hard: 'danger'
  }[value] || 'info'
}

onMounted(loadAll)
</script>
