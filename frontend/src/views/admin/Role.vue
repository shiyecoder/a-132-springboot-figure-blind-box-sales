<template>
  <!-- 角色管理页面 -->
  <div class="role-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="queryParams.roleName" placeholder="角色名称" clearable style="width: 200px" />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>

    <!-- 角色列表表格 -->
    <el-table :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" min-width="60" />
      <el-table-column prop="roleName" label="角色名称" min-width="120" />
      <el-table-column prop="roleKey" label="角色标识" min-width="120" />
      <el-table-column prop="description" label="描述" min-width="180" />
      <el-table-column label="创建时间" min-width="170">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="handleAssignMenu(row)">分配菜单</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="formVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="500px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="请输入角色标识" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单弹窗 -->
    <el-dialog v-model="menuVisible" title="分配菜单" width="500px">
      <el-tree
        ref="menuTreeRef"
        :data="filteredMenuTree"
        :props="{ label: 'name', children: 'children' }"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        check-strictly
      />
      <template #footer>
        <el-button @click="menuVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMenus">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getRolePage, addRole, updateRole, deleteRole, assignMenus, getMenuIds } from '@/api/role'
import { getMenuTree } from '@/api/menu'
import { formatTime } from '@/utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

// 查询参数
const queryParams = ref({ pageNum: 1, pageSize: 10, roleName: '' })
const tableData = ref([])
const total = ref(0)

// 表单弹窗
const formVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = ref({ roleName: '', roleKey: '', description: '' })
const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

// 菜单分配弹窗
const menuVisible = ref(false)
const menuTreeRef = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

/** 过滤掉"菜单管理"节点 */
const filteredMenuTree = computed(() => {
  return filterMenuTree(menuTreeData.value)
})

/** 递归过滤菜单树，排除"菜单管理"及hidden=1的节点 */
function filterMenuTree(tree) {
  return tree
    .filter(node => node.name !== '菜单管理' && node.hidden !== 1)
    .map(node => ({
      ...node,
      children: node.children ? filterMenuTree(node.children) : []
    }))
}

/** 加载角色列表 */
async function loadData() {
  try {
    const res = await getRolePage(queryParams.value)
    if (res && res.code === 200 && res.data) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载角色列表失败', e)
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.value.pageNum = 1
  loadData()
}

/** 重置 */
function handleReset() {
  queryParams.value.roleName = ''
  queryParams.value.pageNum = 1
  loadData()
}

/** 新增 */
function handleAdd() {
  isEdit.value = false
  formData.value = { roleName: '', roleKey: '', description: '' }
  formVisible.value = true
}

/** 编辑 */
function handleEdit(row) {
  isEdit.value = true
  formData.value = { ...row }
  formVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    const api = isEdit.value ? updateRole : addRole
    const res = await api(formData.value)
    if (res && res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      formVisible.value = false
      loadData()
    } else {
      ElMessage.error(res?.message || '操作失败')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

/** 删除 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该角色？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteRole(row.id)
      if (res && res.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res?.message || '删除失败')
      }
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/** 打开分配菜单弹窗 */
async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  try {
    const [treeRes, idsRes] = await Promise.all([
      getMenuTree(),
      getMenuIds(row.id)
    ])
    if (treeRes && treeRes.code === 200 && treeRes.data) {
      menuTreeData.value = treeRes.data || []
    }
    if (idsRes && idsRes.code === 200 && idsRes.data) {
      checkedMenuIds.value = idsRes.data || []
    }
  } catch (e) {
    console.error('加载菜单数据失败', e)
  }
  menuVisible.value = true
}

/** 保存菜单分配 */
async function handleSaveMenus() {
  const tree = menuTreeRef.value
  if (!tree) return
  const checkedKeys = tree.getCheckedKeys()
  const halfCheckedKeys = tree.getHalfCheckedKeys()
  const menuIds = [...checkedKeys, ...halfCheckedKeys]
  try {
    const res = await assignMenus({ roleId: currentRoleId.value, menuIds })
    if (res && res.code === 200) {
      ElMessage.success('菜单分配成功')
      menuVisible.value = false
    } else {
      ElMessage.error(res?.message || '分配失败')
    }
  } catch (e) {
    ElMessage.error('分配失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.role-page {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
