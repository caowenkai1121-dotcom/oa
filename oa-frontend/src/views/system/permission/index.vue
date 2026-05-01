<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <span>权限菜单</span>
      </template>
      <el-table :data="permTree" border stripe row-key="id" default-expand-all>
        <el-table-column prop="permissionName" label="权限名称" min-width="200" />
        <el-table-column prop="permissionCode" label="权限编码" width="150" />
        <el-table-column prop="permissionType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.permissionType === 1 ? 'primary' : 'success'">
              {{ row.permissionType === 1 ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路径" width="180" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMenuTree } from '@/api/permission'

const permTree = ref([])

const getList = async () => {
  const res = await getMenuTree()
  permTree.value = res.data
}

onMounted(() => {
  getList()
})
</script>
