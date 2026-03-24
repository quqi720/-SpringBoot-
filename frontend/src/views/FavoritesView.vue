<template>
  <div class="favorites-view">
    <el-page-header @back="goBack" content="我的收藏" />
    
    <el-card class="favorites-card">
      <template #header>
        <div class="card-header">
          <h2>收藏的信息</h2>
          <div class="actions">
            <el-button
              type="danger"
              icon="Delete"
              :disabled="selectedFavorites.length === 0"
              @click="batchRemove"
            >
              批量取消收藏
            </el-button>
            <el-button type="primary" icon="Refresh" @click="refreshFavorites">
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="favorites"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <router-link :to="`/info/${row.id}`" class="info-title">
              {{ row.title }}
            </router-link>
          </template>
        </el-table-column>
        <el-table-column prop="sourceName" label="来源" width="120" />
        <el-table-column prop="publishTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="importance" label="重要性" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.importance === 1" type="danger">重要</el-tag>
            <el-tag v-else-if="row.importance === 2" type="warning">一般</el-tag>
            <el-tag v-else type="success">普通</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览数" width="100" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              type="warning"
              icon="Star"
              @click="toggleFavorite(row.id)"
            >
              取消收藏
            </el-button>
            <el-button
              size="small"
              type="primary"
              icon="View"
              @click="viewDetail(row.id)"
            >
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-empty
      v-if="!loading && favorites.length === 0"
      description="暂无收藏信息"
      class="empty-container"
    >
      <el-button type="primary" @click="goToHome">
        去首页浏览信息
      </el-button>
    </el-empty>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFavoriteList, toggleFavorite as apiToggleFavorite } from '@/api/info'
import type { Info } from '@/types/info'

const router = useRouter()

const loading = ref(false)
const favorites = ref<Info[]>([])
const selectedFavorites = ref<Info[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const goBack = () => {
  router.back()
}

const goToHome = () => {
  router.push('/')
}

const formatTime = (time: string) => {
  return new Date(time).toLocaleString('zh-CN')
}

const loadFavorites = async () => {
  try {
    loading.value = true
    const response = await getFavoriteList({
      current: currentPage.value,
      size: pageSize.value
    })
    
    favorites.value = response.records || []
    total.value = response.total || 0
  } catch (error) {
    ElMessage.error('加载收藏列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (selection: any[]) => {
  selectedFavorites.value = selection
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadFavorites()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  loadFavorites()
}

const toggleFavorite = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiToggleFavorite(id)
    
    const index = favorites.value.findIndex(item => item.id === id)
    if (index !== -1) {
      favorites.value.splice(index, 1)
      total.value -= 1
    }
    
    ElMessage.success('取消收藏成功')
    
    // 如果当前页没有数据了，跳转到上一页
    if (favorites.value.length === 0 && currentPage.value > 1) {
      currentPage.value -= 1
      loadFavorites()
    }
  } catch (error) {
    // 用户点击取消
  }
}

const batchRemove = async () => {
  if (selectedFavorites.value.length === 0) {
    ElMessage.warning('请选择要取消收藏的信息')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要取消收藏选中的 ${selectedFavorites.value.length} 条信息吗？`,
      '批量操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const selectedIds = selectedFavorites.value.map(item => item.id)
    favorites.value = favorites.value.filter(item => !selectedIds.includes(item.id))
    total.value = favorites.value.length
    selectedFavorites.value = []
    
    ElMessage.success(`成功取消收藏 ${selectedIds.length} 条信息`)
    
    // 如果当前页没有数据了，跳转到上一页
    if (favorites.value.length === 0 && currentPage.value > 1) {
      currentPage.value -= 1
      loadFavorites()
    }
  } catch (error) {
    // 用户点击取消
  }
}

const refreshFavorites = () => {
  loadFavorites()
  ElMessage.success('收藏列表已刷新')
}

const viewDetail = (id: number) => {
  router.push(`/info/${id}`)
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.favorites-view {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.favorites-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.info-title {
  color: #409eff;
  text-decoration: none;
  font-weight: 500;
}

.info-title:hover {
  text-decoration: underline;
  color: #66b1ff;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.empty-container {
  margin-top: 50px;
}
</style>
