<template>
  <div class="dashboard">
    <h1 class="page-title">运营看板</h1>
    <p class="page-subtitle">租户资源消耗统计与分析</p>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <template #header>
            <div class="card-header">
              <span>总租户数</span>
            </div>
          </template>
          <div class="stat-value">{{ stats.totalTenants }}</div>
          <div class="stat-label">活跃: {{ stats.activeTenants }}</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <template #header>
            <div class="card-header">
              <span>总消耗成本</span>
            </div>
          </template>
          <div class="stat-value">¥{{ stats.totalCost.toFixed(2) }}</div>
          <div class="stat-label">{{ dateRange }}天内</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <template #header>
            <div class="card-header">
              <span>资源使用量</span>
            </div>
          </template>
          <div class="stat-value">{{ stats.totalQuantity.toFixed(0) }}</div>
          <div class="stat-label">总计数量</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <template #header>
            <div class="card-header">
              <span>资源类型</span>
            </div>
          </template>
          <div class="stat-value">{{ stats.resourceTypes }}</div>
          <div class="stat-label">不同类型</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 时间范围选择 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>时间范围</span>
          <el-select v-model="dateRange" @change="handleDateRangeChange" class="date-select">
            <el-option label="最近 7 天" :value="7" />
            <el-option label="最近 30 天" :value="30" />
            <el-option label="最近 90 天" :value="90" />
          </el-select>
        </div>
      </template>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="content-card">
      <template #header>
        <div class="card-header">
          <span>租户资源消耗 TOP 10</span>
        </div>
      </template>
      <el-table :data="topTenants" v-loading="loading" stripe>
        <el-table-column prop="name" label="租户名称" width="200" />
        <el-table-column prop="total" label="总成本" width="150">
          <template #default="{ row }">
            ¥{{ row.total.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { tenantApi, resourceApi } from '@/services/api'

const loading = ref(false)
const dateRange = ref(30)
const stats = ref({
  totalTenants: 0,
  activeTenants: 0,
  totalCost: 0,
  totalQuantity: 0,
  resourceTypes: 0,
})
const topTenants = ref<any[]>([])

const loadData = async () => {
  loading.value = true
  try {
    // 加载租户数据
    const tenantsRes = await tenantApi.list(1, 100)
    const tenants = tenantsRes.data.data.items || []
    stats.value.totalTenants = tenantsRes.data.data.total || 0
    stats.value.activeTenants = tenants.filter((t: any) => t.status === 'active').length

    // 加载资源统计
    const now = new Date()
    const startDate = new Date(now.getTime() - dateRange.value * 24 * 60 * 60 * 1000)
    const resourceRes = await resourceApi.getStats(
      startDate.toISOString(),
      now.toISOString()
    )
    const resourceStats = resourceRes.data.data || []
    
    stats.value.totalCost = resourceStats.reduce((sum: number, r: any) => sum + parseFloat(r.totalCost || 0), 0)
    stats.value.totalQuantity = resourceStats.reduce((sum: number, r: any) => sum + parseFloat(r.totalQuantity || 0), 0)
    stats.value.resourceTypes = new Set(resourceStats.map((r: any) => r.resourceType)).size

    // 获取TOP 10租户
    const tenantStats = new Map()
    resourceStats.forEach((r: any) => {
      const current = tenantStats.get(r.tenantId) || { name: r.tenantName, total: 0 }
      current.total += parseFloat(r.totalCost || 0)
      tenantStats.set(r.tenantId, current)
    })
    topTenants.value = Array.from(tenantStats.values())
      .sort((a: any, b: any) => b.total - a.total)
      .slice(0, 10)
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleDateRangeChange = () => {
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard {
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

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin: 10px 0;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

.content-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.date-select {
  width: 150px;
}
</style>
