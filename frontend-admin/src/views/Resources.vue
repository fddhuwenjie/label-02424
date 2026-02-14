<template>
  <div class="page-container">
    <div class="page-header">
      <h2>资源管理</h2>
      <el-button type="primary" @click="openCreateDialog">新建资源</el-button>
    </div>

    <div class="table-card fade-in-up">
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索资源名称..."
          clearable
          style="width: 280px"
          :prefix-icon="Search"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="searchStatus"
          placeholder="状态筛选"
          clearable
          style="width: 140px"
          @change="handleSearch"
        >
          <el-option label="已上架" :value="1" />
          <el-option label="已下架" :value="0" />
          <el-option label="待审核" :value="2" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="分类" width="130">
          <template #default="{ row }">
            {{ row.categoryName || getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" align="center" />
        <el-table-column prop="favoriteCount" label="收藏数" width="100" align="center" />
        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              active-text="上架"
              inactive-text="下架"
              inline-prompt
              @change="(val: boolean) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetailDialog(row)">详情</el-button>
            <el-button link type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
            <template v-if="row.status === 2">
              <el-button link type="success" size="small" @click="handleApprove(row)">通过</el-button>
              <el-button link type="warning" size="small" @click="handleReject(row)">拒绝</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="资源详情" width="560px" destroy-on-close>
      <template v-if="detailResource">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="标题">{{ detailResource.title }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ getCategoryName(detailResource.categoryId) }}</el-descriptions-item>
          <el-descriptions-item label="描述">{{ detailResource.description || '—' }}</el-descriptions-item>
          <el-descriptions-item label="链接">
            <a v-if="detailResource.url" :href="detailResource.url" target="_blank" rel="noopener">{{ detailResource.url }}</a>
            <span v-else>—</span>
          </el-descriptions-item>
          <el-descriptions-item label="类型">{{ detailResource.fileType || '—' }}</el-descriptions-item>
          <el-descriptions-item label="浏览量">{{ detailResource.viewCount ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="收藏数">{{ detailResource.favoriteCount ?? 0 }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            {{ detailResource.status === 1 ? '已上架' : detailResource.status === 2 ? '待审核' : '已下架' }}
          </el-descriptions-item>
        </el-descriptions>
      </template>
    </el-dialog>

    <!-- 新建/编辑弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="formMode === 'create' ? '新建资源' : '编辑资源'"
      width="560px"
      destroy-on-close
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="资源标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类" clearable style="width: 100%">
            <el-option
              v-for="c in categoryList"
              :key="c.id"
              :label="c.name"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="资源描述" />
        </el-form-item>
        <el-form-item label="链接">
          <el-input v-model="form.url" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.coverImage" placeholder="封面图片 URL" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.fileType" placeholder="类型" clearable style="width: 100%">
            <el-option label="链接" value="link" />
            <el-option label="文档" value="document" />
            <el-option label="视频" value="video" />
            <el-option label="音频" value="audio" />
            <el-option label="图片" value="image" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="form.tagIds" multiple placeholder="选择标签" clearable style="width: 100%">
            <el-option v-for="t in tagList" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="formSubmitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  getResources,
  updateResourceStatus,
  approveResource,
  rejectResource,
  getResourceDetail,
  createResource,
  updateResource,
  deleteResource,
  getCategoryList,
  getTags,
} from '@/api'

const loading = ref(false)
const tableData = ref<any[]>([])
const searchKeyword = ref('')
const searchStatus = ref<number | string>('')
const categoryList = ref<any[]>([])
const categoryIdNameMap = ref<Record<number, string>>({})
const tagList = ref<any[]>([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
})

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getResources({
      page: pagination.page,
      size: pagination.size,
      keyword: searchKeyword.value || undefined,
      status: searchStatus.value !== '' ? searchStatus.value : undefined,
    })
    const data = res.data?.data ?? res.data ?? res
    tableData.value = data?.records ?? data?.list ?? []
    pagination.total = data?.total ?? 0
  } catch {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function getCategoryName(categoryId: number | null | undefined): string {
  if (categoryId == null) return '—'
  return categoryIdNameMap.value[categoryId] ?? tableData.value.find((r) => r.categoryId === categoryId)?.categoryName ?? '—'
}

function handleSearch() {
  pagination.page = 1
  fetchData()
}

async function loadCategoriesAndTags() {
  try {
    const [catRes, tagRes] = await Promise.all([getCategoryList(), getTags()])
    const catData = catRes.data?.data ?? catRes.data ?? []
    const tagData = tagRes.data?.data ?? tagRes.data ?? []
    categoryList.value = Array.isArray(catData) ? catData : []
    tagList.value = Array.isArray(tagData) ? tagData : []
    categoryIdNameMap.value = categoryList.value.reduce((acc: Record<number, string>, c: any) => {
      acc[c.id] = c.name
      return acc
    }, {})
  } catch { /* ignore */ }
}

// 详情
const detailVisible = ref(false)
const detailResource = ref<any>(null)
async function openDetailDialog(row: any) {
  try {
    const res = await getResourceDetail(row.id)
    detailResource.value = res.data?.data ?? res.data
    detailVisible.value = true
  } catch {
    ElMessage.error('获取详情失败')
  }
}

// 新建/编辑
const formVisible = ref(false)
const formMode = ref<'create' | 'edit'>('create')
const formRef = ref<FormInstance>()
const formSubmitting = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  title: '',
  description: '',
  url: '',
  coverImage: '',
  fileType: '',
  fileSize: undefined as number | undefined,
  categoryId: undefined as number | undefined,
  tagIds: [] as number[],
})
const formRules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
}

function openCreateDialog() {
  formMode.value = 'create'
  editingId.value = null
  form.title = ''
  form.description = ''
  form.url = ''
  form.coverImage = ''
  form.fileType = ''
  form.fileSize = undefined
  form.categoryId = undefined
  form.tagIds = []
  formVisible.value = true
}

async function openEditDialog(row: any) {
  formMode.value = 'edit'
  editingId.value = row.id
  try {
    const res = await getResourceDetail(row.id)
    const data = res.data?.data ?? res.data
    if (!data) {
      ElMessage.error('获取资源失败')
      return
    }
    form.title = data.title ?? ''
    form.description = data.description ?? ''
    form.url = data.url ?? ''
    form.coverImage = data.coverImage ?? ''
    form.fileType = data.fileType ?? ''
    form.fileSize = data.fileSize
    form.categoryId = data.categoryId
    const tagNamesStr = data.tagNames
    const tagNamesArray = typeof tagNamesStr === 'string' ? tagNamesStr.split(',').map((s: string) => s.trim()).filter(Boolean) : []
    form.tagIds = tagList.value.filter((t: any) => tagNamesArray.includes(t.name)).map((t: any) => t.id)
    formVisible.value = true
  } catch {
    ElMessage.error('获取资源失败')
  }
}

function resetForm() {
  formRef.value?.resetFields()
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  formSubmitting.value = true
  try {
    const payload = {
      title: form.title,
      description: form.description || undefined,
      url: form.url || undefined,
      coverImage: form.coverImage || undefined,
      fileType: form.fileType || undefined,
      fileSize: form.fileSize,
      categoryId: form.categoryId,
      tagIds: form.tagIds,
    }
    if (formMode.value === 'create') {
      await createResource(payload)
      ElMessage.success('新建成功')
    } else if (editingId.value != null) {
      await updateResource(editingId.value, payload)
      ElMessage.success('更新成功')
    }
    formVisible.value = false
    fetchData()
  } catch (e: any) {
    if (e?.message !== undefined) ElMessage.error(e.message || '操作失败')
  } finally {
    formSubmitting.value = false
  }
}

// 删除
async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定删除资源「${row.title}」吗？`, '删除确认', {
      type: 'warning',
    })
    await deleteResource(row.id)
    ElMessage.success('已删除')
    fetchData()
  } catch (e: any) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleStatusChange(row: any, val: boolean) {
  const newStatus = val ? 1 : 0
  try {
    await updateResourceStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  } catch {
    ElMessage.error('操作失败')
  }
}

async function handleApprove(row: any) {
  try {
    await approveResource(row.id)
    row.status = 1
    ElMessage.success('审核通过')
  } catch {
    ElMessage.error('操作失败')
  }
}

async function handleReject(row: any) {
  try {
    await rejectResource(row.id)
    row.status = 0
    ElMessage.success('已拒绝')
  } catch {
    ElMessage.error('操作失败')
  }
}

onMounted(async () => {
  await loadCategoriesAndTags()
  fetchData()
})
</script>

<style lang="scss" scoped>
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-6);
}

.search-bar {
  display: flex;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}

.pagination-wrapper {
  margin-top: var(--space-4);
}
</style>
