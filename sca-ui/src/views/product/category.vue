<template>
  <!-- 商品分类管理页：树形表格 -->
  <div class="app-container">
    <el-card shadow="never">
      <div class="action-bar">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd(null)">新增分类</el-button>
        <el-button icon="el-icon-sort" @click="toggleExpandAll">展开/折叠</el-button>
      </div>

      <el-table
        v-if="refreshTable"
        v-loading="loading"
        :data="categoryList"
        row-key="id"
        border
        :default-expand-all="isExpandAll"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      >
        <el-table-column prop="categoryName" label="分类名称" min-width="200" />
        <el-table-column prop="icon" label="图标" width="80" align="center">
          <template slot-scope="scope">
            <i :class="scope.row.icon" v-if="scope.row.icon"></i>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button type="text" icon="el-icon-plus" @click="handleAdd(scope.row)">新增子分类</el-button>
            <el-button type="text" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" icon="el-icon-delete" class="delete-btn" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialog.title" :visible.sync="dialog.visible" width="600px">
      <el-form ref="categoryForm" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级分类">
          <el-cascader
            v-model="form.parentId"
            :options="categoryOptions"
            :props="{ checkStrictly: true, value: 'id', label: 'categoryName', children: 'children' }"
            placeholder="选择上级分类"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分类名称" prop="categoryName">
              <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="显示排序" prop="sort">
              <el-input-number v-model="form.sort" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="如 el-icon-goods" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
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
import { categoryTreeList, addCategory, updateCategory, deleteCategory } from '@/api/product/category'

export default {
  name: 'ProductCategory',
  data() {
    return {
      loading: false,
      submitLoading: false,
      categoryList: [],
      categoryOptions: [],
      isExpandAll: true,
      refreshTable: true,
      dialog: { visible: false, title: '', type: '' },
      form: {
        id: undefined,
        parentId: 0,
        categoryName: '',
        icon: '',
        sort: 0,
        status: 1
      },
      rules: {
        categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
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
      categoryTreeList()
        .then((res) => {
          this.categoryList = res.data || []
          this.categoryOptions = [{ id: 0, categoryName: '顶级分类', children: this.categoryList }]
        })
        .finally(() => {
          this.loading = false
        })
    },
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
      this.dialog.title = '新增分类'
      this.dialog.type = 'add'
      this.dialog.visible = true
    },
    handleEdit(row) {
      this.resetForm()
      this.form = Object.assign({}, row)
      this.dialog.title = '编辑分类'
      this.dialog.type = 'edit'
      this.dialog.visible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除分类「' + row.categoryName + '」吗？', '提示', { type: 'warning' }).then(() => {
        deleteCategory(row.id).then(() => {
          this.$message.success('删除成功')
          this.getList()
        })
      })
    },
    submitForm() {
      this.$refs.categoryForm.validate((valid) => {
        if (!valid) return
        this.submitLoading = true
        const action = this.dialog.type === 'add' ? addCategory : updateCategory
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
      this.form = { id: undefined, parentId: 0, categoryName: '', icon: '', sort: 0, status: 1 }
      this.$nextTick(() => {
        this.$refs.categoryForm && this.$refs.categoryForm.clearValidate()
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
