<template>
  <div class="versions">
    <h1 class="page-title">版本管理</h1>
    <p class="page-subtitle">管理租户系统版本</p>

    <el-card class="content-card">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12">
          <el-select v-model="selectedTenant" placeholder="选择租户" @change="loadVersions">
            <el-option
              v-for="tenant in tenants"
              :key="tenant.id"
              :label="tenant.name"
              :value="tenant.id"
            />
          </el-select>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="content-card" v-if="selectedTenant">
      <template #header>
        <div class="card-header">
          <span>{{ selectedTenantName }} - 版本列表</span>
          <el-button type="primary" size="small" @click="handleAddVersion">创建版本</el-button>
        </div>
      </template>
      <el-table :data="versions" v-loading="loading" stripe>
        <el-table-column prop="version" label="版本号" width="120" />
        <el-table-column prop="description" label="描述" width="200" />
        <el-table-column label="激活时间" width="150">
          <template #default="{ row }">
            {{ row.activatedAt ? formatDate(row.activatedAt) : '未激活' }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="150">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button
              v-if="!row.activatedAt"
              link
              type="primary"
              @click="handleActivateVersion(row)"
            >
              激活
            </el-button>
            <span v-else style="color: #67c23a">已激活</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 创建版本对话框 -->
    <el-dialog v-model="dialogVisible" title="创建版本" width="500px">
      <el-form :model="formData" label-width="100px">
        <el-form-item label="版本号">
          <el-input v-model="formData.version" placeholder="例如: v1.0.1" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="formData.description"
            type="textarea"
            placeholder="请输入版本描述"
            rows="4"
          />
        </el-form-item>
        <el-form-item label="立即激活">
          <el-switch v-model="formData.activate" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveVersion">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { tenantApi, versionApi } from '@/services/api'

const loading = ref(false)
const tenants = ref<any[]>([])
const versions = ref<any[]>([])
const selectedTenant = ref<number | null>(null)
const dialogVisible = ref(false)
const formData = ref({
  version: '',
  description: '',
  activate: false,
})

const selectedTenantName = computed(() => {
  const tenant = tenants.value.find(t => t.id === selectedTenant.value)
  return tenant?.name || ''
})

const loadTenants = async () => {
  try {
    const res = await tenantApi.list(1, 1000)
    tenants.value = res.data.data.items || []
    if (tenants.value.length > 0) {
      selectedTenant.value = tenants.value[0].id
      loadVersions()
    }
  } catch (error) {
    ElMessage.error('加载租户列表失败')
  }
}

const loadVersions = async () => {
  if (!selectedTenant.value) return
  loading.value = true
  try {
    const res = await versionApi.list(selectedTenant.value)
    versions.value = res.data.data || []
  } catch (error) {
    ElMessage.error('加载版本列表失败')
  } finally {
    loading.value = false
  }
}

const handleActivateVersion = async (version: any) => {
  try {
    await versionApi.activate(version.id)
    ElMessage.success('版本已激活')
    loadVersions()
  } catch (error) {
    ElMessage.error('激活失败')
  }
}

const handleAddVersion = () => {
  formData.value = {
    version: '',
    description: '',
    activate: false,
  }
  dialogVisible.value = true
}

const handleSaveVersion = async () => {
  try {
    const activatedAt = formData.value.activate ? new Date().toISOString() : undefined
    await versionApi.create(
      selectedTenant.value!,
      formData.value.version,
      formData.value.description,
      activatedAt
    )
    ElMessage.success('版本已创建')
    dialogVisible.value = false
    loadVersions()
  } catch (error) {
    ElMessage.error('创建失败')
  }
}

const formatDate = (date: string | Date | undefined) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

onMounted(() => {
  loadTenants()
})
</script>

<style scoped>
.versions {
  padding: 20px;
}

.page-title {
  font-size: 32px;
  font-family: 'Playfair Display', serif;
  margin: 0 0 10px 0;
  color: #333;
}

.page-subtitle {
  font-size: 14px;
  color: #999;
  margin: 0 0 20px 0;
}

.content-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
