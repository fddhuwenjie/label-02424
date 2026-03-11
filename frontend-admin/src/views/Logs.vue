<template>
  <div class="page-container">
    <div class="page-header">
      <h2>操作日志</h2>
    </div>

    <div class="table-card fade-in-up">
      <!-- Search Bar -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索操作内容/用户名..."
          clearable
          style="width: 300px"
          :prefix-icon="Search"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      </div>

      <!-- Table -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="操作用户" width="140" />
        <el-table-column label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag
              :type="getOperationTagType(row.operation)"
              size="small"
              effect="light"
            >
              {{ getOperationLabel(row.operation) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operation" label="操作内容" min-width="260" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP 地址" width="150" />
        <el-table-column prop="createdAt" label="操作时间" width="180" />
      </el-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getLogs } from '@/api'

const loading = ref(false)
const tableData = ref<any[]>([])
const searchKeyword = ref('')

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0,
})

function getOperationLabel(operation: string): string {
  if (!operation) return '未知'
  const colon = operation.indexOf(':')
  return colon > -1 ? operation.slice(0, colon).trim() : operation
}

function getOperationTagType(operation: string): '' | 'success' | 'warning' | 'danger' | 'info' {
  if (!operation) return 'info'
  const op = operation.toLowerCase()
  if (op.includes('登录') || op.includes('login')) return 'success'
  if (op.includes('删除') || op.includes('delete')) return 'danger'
  if (op.includes('修改') || op.includes('update') || op.includes('编辑') || op.includes('更新') || op.includes('审核')) return 'warning'
  if (op.includes('新增') || op.includes('create') || op.includes('添加') || op.includes('创建')) return ''
  return 'info'
}

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getLogs({
      page: pagination.page,
      size: pagination.size,
      keyword: searchKeyword.value || undefined,
    })
    const data = res.data ?? res
    tableData.value = data.records || data.list || []
    pagination.total = data.total || 0
  } catch {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
</style>
