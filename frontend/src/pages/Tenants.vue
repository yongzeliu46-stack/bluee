<template>
  <div class="tenants">
    <h1 class="page-title">租户管理</h1>
    <p class="page-subtitle">管理平台租户信息</p>

    <!-- 操作栏 -->
    <el-card class="action-card">
      <div class="action-bar">
        <el-input
          v-model="searchText"
          placeholder="搜索租户名称、公司名或邮箱"
          style="width: 300px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="statusFilter" placeholder="筛选状态" style="width: 150px; margin-left: 10px">
          <el-option label="全部" value="" />
          <el-option label="活跃" value="active" />
          <el-option label="未激活" value="inactive" />
          <el-option label="已暂停" value="suspended" />
        </el-select>
        <el-button type="primary" @click="handleSearch" style="margin-left: 10px">搜索</el-button>
        <el-button @click="handleExportCSV" style="margin-left: 10px">导出 CSV</el-button>
        <el-button @click="handleExportExcel" style="margin-left: 10px">导出 Excel</el-button>
        <el-button type="success" @click="handleCreate" style="margin-left: 10px">新建租户</el-button>
      </div>
    </el-card>

    <!-- 租户列表 -->
    <el-card class="content-card">
      <el-table :data="tenants" v-loading="loading" stripe @row-click="handleRowClick">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="租户名称" width="150" />
        <el-table-column prop="companyName" label="公司名称" width="150" />
        <el-table-column prop="contactPerson" label="联系人" width="120" />
        <el-table-column prop="contactEmail" label="邮箱" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="currentVersion" label="当前版本" width="120" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click.stop="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; text-align: right"
        @current-change="loadData"
        @size-change="loadData"
      />
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑租户' : '新建租户'" width="500px">
      <el-form :model="formData" label-width="100px">
        <el-form-item label="租户名称">
          <el-input v-model="formData.name" placeholder="请输入租户名称" />
        </el-form-item>
        <el-form-item label="公司名称">
          <el-input v-model="formData.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="formData.contactEmail" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="formData.contactPhone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="formData.status">
            <el-option label="活跃" value="active" />
            <el-option label="未激活" value="inactive" />
            <el-option label="已暂停" value="suspended" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { tenantApi, exportApi } from '@/services/api'
import { useRouter } from 'vue-router'

const router = useRouter()
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const searchText = ref('')
const statusFilter = ref('')
const tenants = ref<any[]>([])
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formData = ref({
  name: '',
  companyName: '',
  contactPerson: '',
  contactEmail: '',
  contactPhone: '',
  status: 'active',
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await tenantApi.list(currentPage.value, pageSize.value, searchText.value, statusFilter.value)
    tenants.value = res.data.data.items || []
    total.value = res.data.data.total || 0
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadData()
}

const handleCreate = () => {
  editingId.value = null
  formData.value = {
    name: '',
    companyName: '',
    contactPerson: '',
    contactEmail: '',
    contactPhone: '',
    status: 'active',
  }
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  editingId.value = row.id
  formData.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (editingId.value) {
      await tenantApi.update(editingId.value, formData.value)
      ElMessage.success('更新成功')
    } else {
      await tenantApi.create(formData.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定删除该租户吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await tenantApi.delete(row.id)
        ElMessage.success('删除成功')
        loadData()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

const handleRowClick = (row: any) => {
  router.push(`/tenants/${row.id}`)
}

const handleExportCSV = async () => {
  try {
    const res = await exportApi.exportTenantsCSV(searchText.value, statusFilter.value)
    downloadFile(res.data, 'tenants.csv')
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const handleExportExcel = async () => {
  try {
    const res = await exportApi.exportTenantsExcel(searchText.value, statusFilter.value)
    downloadFile(res.data, 'tenants.xlsx')
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const downloadFile = (blob: Blob, filename: string) => {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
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
  loadData()
})
</script>

<style scoped>
.tenants {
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

.action-card {
  margin-bottom: 20px;
}

.action-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.content-card {
  margin-bottom: 20px;
}
</style>
