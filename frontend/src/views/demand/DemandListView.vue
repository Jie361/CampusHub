<template>
  <div class="demand-list page-content">
    <div class="search-section">
      <div class="search-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索你感兴趣的需求"
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
        />
        <button type="button" class="search-btn" aria-label="搜索" @click="handleSearch">
          <el-icon><Search /></el-icon>
        </button>
      </div>
    </div>

    <div class="filter-row">
      <div class="category-tabs">
        <button
          v-for="tab in categoryTabs"
          :key="tab.value"
          type="button"
          class="category-tab"
          :class="{ active: filterType === tab.value }"
          @click="selectCategory(tab.value)"
        >
          {{ tab.label }}
        </button>
      </div>
      <el-button type="primary" round size="large" class="publish-btn" @click="publishVisible = true">
        发布需求
      </el-button>
    </div>

    <div class="demand-grid" v-loading="loading">
      <article
        v-for="item in list"
        :key="item.id"
        class="demand-card"
        @click="openDetail(item.id)"
      >
        <div class="card-cover">
          <img
            v-if="getCoverImage(item)"
            :src="resolveImageUrl(getCoverImage(item))"
            :alt="item.title"
            loading="lazy"
          />
          <div v-else class="cover-placeholder">
            <span class="placeholder-title">{{ item.title }}</span>
          </div>
        </div>
        <h4 class="card-title">{{ item.title }}</h4>
        <div class="card-footer">
          <div class="publisher">
            <span class="publisher-avatar">{{ item.publisherName?.charAt(0)?.toUpperCase() || '?' }}</span>
            <span class="publisher-name">{{ item.publisherName }}</span>
          </div>
          <el-tag :type="typeTagMap[item.type]" size="small" effect="light" class="type-tag">
            {{ typeNameMap[item.type] || '其他' }}
          </el-tag>
        </div>
      </article>
    </div>

    <el-empty v-if="!loading && list.length === 0" description="暂无需求" />

    <DemandDetailDialog
      v-model="detailVisible"
      :demand-id="selectedDemandId"
      @cancelled="fetchList"
    />

    <DemandPublishDialog
      v-model="publishVisible"
      @published="fetchList"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { demandApi } from '../../api/demand'
import { resolveImageUrl, TYPE_NAME_MAP } from '../../utils/apiMapper'
import DemandDetailDialog from '../../components/DemandDetailDialog.vue'
import DemandPublishDialog from '../../components/DemandPublishDialog.vue'

const route = useRoute()
const keyword = ref('')
const filterType = ref('')
const loading = ref(false)
const list = ref([])
const detailVisible = ref(false)
const selectedDemandId = ref(null)
const publishVisible = ref(false)

const typeNameMap = TYPE_NAME_MAP
const typeTagMap = {
  EXPRESS: '',
  TUTORING: 'success',
  SECONDHAND: 'warning',
  TEAM: 'danger',
  OTHER: 'info'
}

const categoryTabs = [
  { label: '全部', value: '' },
  { label: '快递代取', value: 'EXPRESS' },
  { label: '学习辅导', value: 'TUTORING' },
  { label: '二手交换', value: 'SECONDHAND' },
  { label: '活动组队', value: 'TEAM' },
  { label: '其他', value: 'OTHER' }
]

function getCoverImage(item) {
  return item.images?.[0] || ''
}

function openDetail(id) {
  selectedDemandId.value = id
  detailVisible.value = true
}

function handleSearch() {
  fetchList()
}

function selectCategory(value) {
  filterType.value = value
  fetchList()
}

async function fetchList() {
  loading.value = true
  try {
    const res = await demandApi.getList({
      keyword: keyword.value,
      type: filterType.value
    })
    list.value = (res.data.records || []).filter(Boolean)
  } catch (err) {
    list.value = []
    console.error('加载需求列表失败', err)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await fetchList()
  const queryId = route.query.id
  if (queryId) {
    openDetail(queryId)
  }
  if (route.query.publish === '1') {
    publishVisible.value = true
  }
})
</script>

<style scoped>
.demand-list {
  box-sizing: border-box;
  max-width: 1280px;
}

.search-section {
  display: flex;
  justify-content: center;
  padding: 8px 0 10px;
}

.search-bar {
  display: flex;
  align-items: center;
  width: 100%;
  max-width: 680px;
  height: 52px;
  padding: 0 6px 0 20px;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 999px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  box-sizing: border-box;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  background: transparent;
  padding: 0;
}

.search-input :deep(.el-input__inner) {
  font-size: 16px;
  height: 40px;
}

.search-input :deep(.el-input__clear) {
  transform: translateX(-6px);
}

.search-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  background: #dbeafe;
  color: #1a73e8;
  cursor: pointer;
  flex-shrink: 0;
  transition: background 0.2s;
}

.search-btn:hover {
  background: #bfdbfe;
}

.search-btn .el-icon {
  font-size: 18px;
}

.filter-row {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  min-height: 56px;
  padding: 6px 0 1px;
  margin-bottom: 20px;
  box-sizing: border-box;
}

.category-tabs {
  grid-column: 2;
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px 28px;
}

.category-tab {
  border: none;
  background: transparent;
  padding: 10px 0;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  position: relative;
  transition: color 0.2s;
}

.publish-btn {
  grid-column: 3;
  justify-self: end;
  height: 44px;
  padding: 0 32px;
  font-size: 16px;
  font-weight: 600;
}

.publish-btn :deep(span) {
  font-size: 16px;
}

.category-tab:hover {
  color: #1a73e8;
}

.category-tab.active {
  color: #1a1a1a;
  font-weight: 600;
}

.category-tab.active::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 0;
  transform: translateX(-50%);
  width: 24px;
  height: 3px;
  border-radius: 2px;
  background: #1a73e8;
}

.demand-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  min-height: 120px;
}

.demand-card {
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.2s, box-shadow 0.2s;
}

.demand-card:hover {
  transform: translateY(-2px);
}

.card-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 4 / 5;
  border-radius: 12px;
  overflow: hidden;
  background: #eef2f7;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  box-sizing: border-box;
  background: rgb(250, 244, 227);
}

.placeholder-title {
  color: #333;
  font-size: 32px;
  font-weight: 600;
  text-align: center;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
}

.card-title {
  margin: 12px 6px 10px;
  font-size: 16px;
  font-weight: 500;
  color: #1a1a1a;
  line-height: 1.45;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 0 4px 4px;
}

.publisher {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
  flex: 1;
}

.publisher-avatar {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: #1a73e8;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.publisher-name {
  font-size: 13px;
  color: #888;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-tag {
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .search-bar {
    max-width: 100%;
    height: 48px;
  }

  .filter-row {
    display: flex;
    flex-direction: column;
    align-items: stretch;
    padding: 14px 0;
    min-height: auto;
    gap: 16px;
  }

  .category-tabs {
    grid-column: auto;
    overflow-x: auto;
    flex-wrap: nowrap;
    justify-content: flex-start;
    padding-bottom: 4px;
  }

  .publish-btn {
    grid-column: auto;
    justify-self: stretch;
    width: 100%;
    height: 48px;
  }

  .demand-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
  }
}
</style>
