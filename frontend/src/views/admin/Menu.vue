<template>
  <!-- 菜单管理页面 -->
  <div class="menu-page">
    <!-- 操作栏 -->
    <div class="search-bar">
      <el-button type="primary" @click="handleAdd(null)">新增顶级菜单</el-button>
    </div>

    <!-- 菜单树形表格 -->
    <el-table :data="menuTree" border stripe row-key="id" :tree-props="{ children: 'children' }">
      <el-table-column prop="name" label="菜单名称" min-width="150" />
      <el-table-column prop="path" label="路由路径" min-width="150" />
      <el-table-column prop="component" label="组件路径" min-width="180" />
      <el-table-column label="图标" min-width="80">
        <template #default="{ row }">
          <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" min-width="60" />
      <el-table-column label="是否隐藏" min-width="90">
        <template #default="{ row }">
          <el-tag v-if="row.hidden === 1" type="danger">隐藏</el-tag>
          <el-tag v-else type="success">显示</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="success" link @click="handleAdd(row)">添加子菜单</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="formVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="550px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="90px">
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="formData.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="上级菜单" prop="parentId">
          <el-select v-model="formData.parentId" placeholder="请选择上级菜单" style="width: 200px">
            <el-option label="顶级菜单" :value="0" />
            <el-option
              v-for="m in topMenus"
              :key="m.id"
              :label="m.name"
              :value="m.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="是否隐藏" prop="hidden">
          <el-radio-group v-model="formData.hidden">
            <el-radio :value="0">显示</el-radio>
            <el-radio :value="1">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '@/api/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

// 菜单树数据
const menuTree = ref([])

// 所有顶级菜单（用于上级菜单选择）
const topMenus = computed(() => {
  return menuTree.value.map(m => ({ id: m.id, name: m.name }))
})

// 表单弹窗
const formVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = ref({
  name: '', path: '', component: '', icon: '', sortOrder: 0, parentId: 0, hidden: 0
})
const formRules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

/** 加载菜单树 */
async function loadData() {
  try {
    const res = await getMenuTree()
    if (res && res.code === 200 && res.data) {
      menuTree.value = res.data || []
    }
  } catch (e) {
    console.error('加载菜单树失败', e)
  }
}

/** 新增菜单（parentRow为null表示顶级菜单，否则为子菜单） */
function handleAdd(parentRow) {
  isEdit.value = false
  formData.value = {
    name: '',
    path: '',
    component: '',
    icon: '',
    sortOrder: 0,
    parentId: parentRow ? parentRow.id : 0,
    hidden: 0
  }
  formVisible.value = true
}

/** 编辑菜单 */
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
    const api = isEdit.value ? updateMenu : addMenu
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

/** 删除菜单 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该菜单？如有子菜单将一并删除！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteMenu(row.id)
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

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.menu-page {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
