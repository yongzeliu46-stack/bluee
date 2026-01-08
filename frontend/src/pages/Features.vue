<template>
  <div class="features">
    <h1 class="page-title">功能开关管理</h1>
    <p class="page-subtitle">为租户配置和管理功能模块</p>

    <el-card class="content-card">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12">
          <el-select v-model="selectedTenant" placeholder="选择租户" @change="loadFeatures">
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
          <span>{{ selectedTenantName }} - 功能列表</span>
          <el-button type="primary" size="small" @click="handleAddFeature">添加功能</el-button>
        </div>
      </template>
      <el-table :data="features" v-loading="loading" stripe>
        <el-table-column prop="featureName" label="功能名称" width="150" />
        <el-table-column prop="featureKey" label="功能标识" width="150" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.enabled"
              :active-value="1"
              :inactive-value="0"
              @change="handleToggleFeature(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleDeleteFeature(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加功能对话框 -->
    <el-dialog v-model="dialogVisible" title="添加功能" width="500px">
      <el-form :model="formData" label-width="100px">
        <el-form-item label="功能名称">
          <el-input v-model="formData.featureName" placeholder="请输入功能名称" />
        </el-form-item>
        <el-form-item label="功能标识">
          <el-input v-model="formData.featureKey" placeholder="请输入功能标识" />
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="formData.enabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveFeature">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { tenantApi, featureApi } from '@/services/api'

const loading = ref(false)
const tenants = ref<any[]>([])
const features = ref<any[]>([])
const selectedTenant = ref<number | null>(null)
const dialogVisible = ref(false)
const formData = ref({
  featureName: '',
  featureKey: '',
  enabled: 1,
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
      loadFeatures()
    }
  } catch (error) {
    ElMessage.error('加载租户列表失败')
  }
}

const loadFeatures = async () => {
  if (!selectedTenant.value) return
  loading.value = true
  try {
    const res = await featureApi.list(selectedTenant.value)
    features.value = res.data.data || []
  } catch (error) {
    ElMessage.error('加载功能列表失败')
  } finally {
    loading.value = false
  }
}

const handleToggleFeature = async (feature: any) => {
  try {
    await featureApi.toggle(selectedTenant.value!, feature.featureKey, feature.enabled)
    ElMessage.success('功能状态已更新')
  } catch (error) {
    ElMessage.error('更新失败')
    loadFeatures()
  }
}

const handleDeleteFeature = (feature: any) => {
  ElMessageBox.confirm('确定删除该功能吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await featureApi.delete(selectedTenant.value!, feature.featureKey)
        ElMessage.success('功能已删除')
        loadFeatures()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

const handleAddFeature = () => {
  formData.value = {
    featureName: '',
    featureKey: '',
    enabled: 1,
  }
  dialogVisible.value = true
}

const handleSaveFeature = async () => {
  try {
    await featureApi.upsert(
      selectedTenant.value!,
      formData.value.featureName,
      formData.value.featureKey,
      formData.value.enabled
    )
    ElMessage.success('功能已添加')
    dialogVisible.value = false
    loadFeatures()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

onMounted(() => {
  loadTenants()
})
</script>

<style scoped>
.features {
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
