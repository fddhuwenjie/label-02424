<template>
  <div class="page-container">
    <div class="page-header">
      <h2>标签管理</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog(null)">新增标签</el-button>
    </div>

    <div class="table-card fade-in-up">
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索标签名称..."
          clearable
          style="width: 280px"
          :prefix-icon="Search"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="标签名称" min-width="200">
          <template #default="{ row }">
            <el-tag size="small" :type="getTagType(row.useCount)">
              {{ row.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="useCount" label="使用次数" width="120" align="center">
          <template #default="{ row }">
            <span :class="{ 'text-highlight': row.useCount > 0 }">{{ row.useCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑标签' : '新增标签'"
      width="480px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="标签名" prop="name">
          <el-input
            v-model="form.name"
            placeholder="请输入标签名称"
            maxlength="20"
            show-word-limit
          />
          <div class="form-tip">标签名最多20个字符，不能重复</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  getTags,
  createTag,
  updateTag,
  deleteTag,
} from '@/api'

const loading = ref(false)
const tableData = ref<any[]>([])
const searchKeyword = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const editId = ref<number>(0)

const form = reactive({
  name: '',
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入标签名称', trigger: 'blur' },
    { max: 20, message: '标签名称不能超过20个字符', trigger: 'blur' },
  ],
}

function getTagType(useCount: number): string {
  if (useCount >= 10) return 'danger'
  if (useCount >= 5) return 'warning'
  if (useCount >= 1) return 'success'
  return 'info'
}

async function fetchData() {
  loading.value = true
  try {
    const params: any = {}
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    const res: any = await getTags(params)
    const data = res.data?.data ?? res.data ?? res
    tableData.value = Array.isArray(data) ? data : data.records || data.list || []
  } catch {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  fetchData()
}

function openDialog(row: any | null) {
  isEdit.value = !!row
  if (row) {
    editId.value = row.id
    form.name = row.name
  } else {
    editId.value = 0
    form.name = ''
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const payload = {
        name: form.name.trim(),
      }
      if (isEdit.value) {
        await updateTag(editId.value, payload)
        ElMessage.success('更新成功')
      } else {
        await createTag(payload)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (e: any) {
      const msg = e?.response?.data?.message || e?.message || '操作失败'
      ElMessage.error(msg)
    } finally {
      submitLoading.value = false
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除标签「${row.name}」吗？`, '确认删除', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消',
    })
    await deleteTag(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e: any) {
    if (e !== 'cancel') {
      const msg = e?.response?.data?.message || e?.message || '删除失败'
      ElMessage.error(msg)
    }
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.search-bar {
  display: flex;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}

.form-tip {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-top: 4px;
}

.text-highlight {
  color: var(--color-primary);
  font-weight: 600;
}
</style>
