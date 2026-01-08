<template>
  <div class="tenant-detail">
    <el-button @click="goBack" style="margin-bottom: 20px">← 返回</el-button>

    <h1 class="page-title">{{ tenant?.name }}</h1>
    <p class="page-subtitle">{{ tenant?.companyName }}</p>

    <!-- 基本信息 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>基本信息</span>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12">
          <div class="info-item">
            <span class="label">租户名称:</span>
            <span class="value">{{ tenant?.name }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div class="info-item">
            <span class="label">公司名称:</span>
            <span class="value">{{ tenant?.companyName }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div class="info-item">
            <span class="label">联系人:</span>
            <span class="value">{{ tenant?.contactPerson }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div class="info-item">
            <span class="label">邮箱:</span>
            <span class="value">{{ tenant?.contactEmail }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div class="info-item">
            <span class="label">电话:</span>
            <span class="value">{{ tenant?.contactPhone }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div class="info-item">
            <span class="label">状态:</span>
            <el-tag :type="getStatusType(tenant?.status)">{{ getStatusLabel(tenant?.status) }}</el-tag>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div class="info-item">
            <span class="label">当前版本:</span>
            <span class="value">{{ tenant?.currentVersion }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div class="info-item">
            <span class="label">创建时间:</span>
            <span class="value">{{ formatDate(tenant?.createdAt) }}</span>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 功能开关 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>功能开关</span>
          <el-button type="primary" size="small" @click="handleAddFeature">添加功能</el-button>
        </div>
      </template>
      <el-table :data="features" v-loading="featureLoading" stripe>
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

    <!-- 版本历史 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>版本历史</span>
          <el-button type="primary" size="small" @click="handleAddVersion">创建版本</el-button>
        </div>
      </template>
      <el-table :data="versions" v-loading="versionLoading" stripe>
        <el-table-column prop="version" label="版本号" width="120" />
        <el-table-column prop="description" label="描述" width="200" />
        <el-table-column label="激活时间" width="150">
          <template #default="{ row }">
            {{ row.activatedAt ? formatDate(row.activatedAt) : '未激活' }}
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

    <!-- 资源使用 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>资源使用记录</span>
        </div>
      </template>
      <el-table :data="resourceUsage" v-loading="resourceLoading" stripe>
        <el-table-column prop="resourceType" label="资源类型" width="120" />
        <el-table-column prop="resourceName" label="资源名称" width="150" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="cost" label="成本" width="100" />
        <el-table-column label="记录时间" width="150">
          <template #default="{ row }">
            {{ formatDate(row.recordedAt) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { tenantApi, featureApi, versionApi, resourceApi } from '@/services/api'

const router = useRouter()
const route = useRoute()
const tenantId = parseInt(route.params.id as string)

const tenant = ref<any>(null)
const features = ref<any[]>([])
const versions = ref<any[]>([])
const resourceUsage = ref<any[]>([])
const featureLoading = ref(false)
const versionLoading = ref(false)
const resourceLoading = ref(false)

const loadTenantDetail = async () => {
  try {
    const res = await tenantApi.get(tenantId)
    tenant.value = res.data.data
  } catch (error) {
    ElMessage.error('加载租户信息失败')
  }
}

const loadFeatures = async () => {
  featureLoading.value = true
  try {
    const res = await featureApi.list(tenantId)
    features.value = res.data.data || []
  } catch (error) {
    ElMessage.error('加载功能列表失败')
  } finally {
    featureLoading.value = false
  }
}

const loadVersions = async () => {
  versionLoading.value = true
  try {
    const res = await versionApi.list(tenantId)
    versions.value = res.data.data || []
  } catch (error) {
    ElMessage.error('加载版本列表失败')
  } finally {
    versionLoading.value = false
  }
}

const loadResourceUsage = async () => {
  resourceLoading.value = true
  try {
    const res = await resourceApi.getUsage(tenantId, 50)
    resourceUsage.value = res.data.data || []
  } catch (error) {
    ElMessage.error('加载资源使用失败')
  } finally {
    resourceLoading.value = false
  }
}

const handleToggleFeature = async (feature: any) => {
  try {
    await featureApi.toggle(tenantId, feature.featureKey, feature.enabled)
    ElMessage.success('功能状态已更新')
  } catch (error) {
    ElMessage.error('更新失败')
    loadFeatures()
  }
}

const handleDeleteFeature = async (feature: any) => {
  try {
    await featureApi.delete(tenantId, feature.featureKey)
    ElMessage.success('功能已删除')
    loadFeatures()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const handleActivateVersion = async (version: any) => {
  try {
    await versionApi.activate(version.id)
    ElMessage.success('版本已激活')
    loadVersions()
    loadTenantDetail()
  } catch (error) {
    ElMessage.error('激活失败')
  }
}

const handleAddFeature = () => {
  ElMessage.info('功能开发中')
}

const handleAddVersion = () => {
  ElMessage.info('功能开发中')
}

const goBack = () => {
  router.back()
}

const formatDate = (date: string | Date | undefined) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const getStatusType = (status: string) => {
  const types: Record<string, string> = {
    active: 'success',
    inactive: 'info',
    suspended: 'danger',
  }
  return types[status] || 'info'
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    active: '活跃',
    inactive: '未激活',
    suspended: '已暂停',
  }
  return labels[status] || status
}

onMounted(() => {
  loadTenantDetail()
  loadFeatures()
  loadVersions()
  loadResourceUsage()
})
</script>

<style scoped>
.tenant-detail {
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

.info-item {
  margin-bottom: 15px;
}

.label {
  color: #999;
  margin-right: 10px;
  min-width: 80px;
  display: inline-block;
}

.value {
  color: #333;
  font-weight: 500;
}
</style>
