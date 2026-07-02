<template>
  <!-- 菜单管理页：树形表格 -->
  <div class="app-container">
    <el-card shadow="never">
      <div class="action-bar">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd(null)">新增菜单</el-button>
        <el-button icon="el-icon-sort" @click="toggleExpandAll">展开/折叠</el-button>
      </div>

      <el-table
        v-if="refreshTable"
        v-loading="loading"
        :data="menuList"
        row-key="id"
        border
        :default-expand-all="isExpandAll"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="200" />
        <el-table-column prop="icon" label="图标" width="80" align="center">
          <template slot-scope="scope">
            <i :class="scope.row.icon" v-if="scope.row.icon"></i>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="path" label="路由地址" min-width="120" show-overflow-tooltip />
        <el-table-column prop="perms" label="权限标识" min-width="150" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="80" align="center">
          <template slot-scope="scope">
            <el-tag :type="typeTag(scope.row.type)">{{ typeText(scope.row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="visible" label="显示" width="80" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.visible === 1 ? 'success' : 'info'">
              {{ scope.row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button type="text" icon="el-icon-plus" @click="handleAdd(scope.row)">新增子菜单</el-button>
            <el-button type="text" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" icon="el-icon-delete" class="delete-btn" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialog.title" :visible.sync="dialog.visible" width="680px">
      <el-form ref="menuForm" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="上级菜单">
              <el-cascader
                v-model="form.parentId"
                :options="menuOptions"
                :props="{ checkStrictly: true, value: 'id', label: 'menuName', children: 'children' }"
                placeholder="选择上级菜单"
                clearable
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="菜单类型">
              <el-radio-group v-model="form.type">
                <el-radio :label="0">目录</el-radio>
                <el-radio :label="1">菜单</el-radio>
                <el-radio :label="2">按钮</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="显示排序" prop="sort">
              <el-input-number v-model="form.sort" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="菜单名称" prop="menuName">
              <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="图标">
              <el-input v-model="form.icon" placeholder="如 el-icon-menu" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="路由地址">
              <el-input v-model="form.path" placeholder="请输入路由地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="权限标识">
              <el-input v-model="form.perms" placeholder="如 system:user:list" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="是否显示">
          <el-radio-group v-model="form.visible">
            <el-radio :label="1">显示</el-radio>
            <el-radio :label="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialog.visible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { menuTreeList, addMenu, updateMenu, deleteMenu } from '@/api/system/menu'

export default {
  name: 'SystemMenu',
  data() {
    return {
      loading: false,
      submitLoading: false,
      menuList: [],
      menuOptions: [],
      isExpandAll: true,
      refreshTable: true,
      dialog: { visible: false, title: '', type: '' },
      form: {
        id: undefined,
        parentId: 0,
        menuName: '',
        type: 1,
        icon: '',
        path: '',
        perms: '',
        sort: 0,
        visible: 1
      },
      rules: {
        menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
        sort: [{ required: true, message: '请输入显示排序', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      menuTreeList()
        .then((res) => {
          this.menuList = res.data || []
          this.menuOptions = [{ id: 0, menuName: '主类目', children: this.menuList }]
        })
        .finally(() => {
          this.loading = false
        })
    },
    // 类型文本
    typeText(type) {
      const map = { 0: '目录', 1: '菜单', 2: '按钮' }
      return map[type] || '菜单'
    },
    typeTag(type) {
      const map = { 0: 'primary', 1: 'success', 2: 'warning' }
      return map[type] || 'success'
    },
    // 切换展开折叠
    toggleExpandAll() {
      this.refreshTable = false
      this.isExpandAll = !this.isExpandAll
      this.$nextTick(() => {
        this.refreshTable = true
      })
    },
    handleAdd(row) {
      this.resetForm()
      if (row && row.id) {
        this.form.parentId = row.id
      }
      this.dialog.title = '新增菜单'
      this.dialog.type = 'add'
      this.dialog.visible = true
    },
    handleEdit(row) {
      this.resetForm()
      this.form = Object.assign({}, row)
      this.dialog.title = '编辑菜单'
      this.dialog.type = 'edit'
      this.dialog.visible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除菜单「' + row.menuName + '」吗？存在子菜单将一并删除。', '提示', {
        type: 'warning'
      }).then(() => {
        deleteMenu(row.id).then(() => {
          this.$message.success('删除成功')
          this.getList()
        })
      })
    },
    submitForm() {
      this.$refs.menuForm.validate((valid) => {
        if (!valid) return
        this.submitLoading = true
        const action = this.dialog.type === 'add' ? addMenu : updateMenu
        action(this.form)
          .then(() => {
            this.$message.success(this.dialog.type === 'add' ? '新增成功' : '修改成功')
            this.dialog.visible = false
            this.getList()
          })
          .finally(() => {
            this.submitLoading = false
          })
      })
    },
    resetForm() {
      this.form = {
        id: undefined,
        parentId: 0,
        menuName: '',
        type: 1,
        icon: '',
        path: '',
        perms: '',
        sort: 0,
        visible: 1
      }
      this.$nextTick(() => {
        this.$refs.menuForm && this.$refs.menuForm.clearValidate()
      })
    }
  }
}
</script>

<style scoped>
.delete-btn {
  color: #f56c6c;
}
</style>
