<template>
  <!-- 部门管理页：树形表格 -->
  <div class="app-container">
    <el-card shadow="never">
      <div class="action-bar">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd(null)">新增部门</el-button>
        <el-button icon="el-icon-sort" @click="toggleExpandAll">展开/折叠</el-button>
      </div>

      <el-table
        v-if="refreshTable"
        v-loading="loading"
        :data="deptList"
        row-key="id"
        border
        :default-expand-all="isExpandAll"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      >
        <el-table-column prop="deptName" label="部门名称" min-width="200" />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button type="text" icon="el-icon-plus" @click="handleAdd(scope.row)">新增子部门</el-button>
            <el-button type="text" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" icon="el-icon-delete" class="delete-btn" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialog.title" :visible.sync="dialog.visible" width="600px">
      <el-form ref="deptForm" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级部门">
          <el-cascader
            v-model="form.parentId"
            :options="deptOptions"
            :props="{ checkStrictly: true, value: 'id', label: 'deptName', children: 'children' }"
            placeholder="选择上级部门"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="部门名称" prop="deptName">
              <el-input v-model="form.deptName" placeholder="请输入部门名称" />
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
            <el-form-item label="负责人">
              <el-input v-model="form.leader" placeholder="请输入负责人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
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
import { deptTreeList, addDept, updateDept, deleteDept } from '@/api/system/dept'

export default {
  name: 'SystemDept',
  data() {
    return {
      loading: false,
      submitLoading: false,
      deptList: [],
      deptOptions: [],
      isExpandAll: true,
      refreshTable: true,
      dialog: { visible: false, title: '', type: '' },
      form: {
        id: undefined,
        parentId: 0,
        deptName: '',
        sort: 0,
        leader: '',
        phone: '',
        email: '',
        status: 1
      },
      rules: {
        deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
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
      deptTreeList()
        .then((res) => {
          this.deptList = res.data || []
          this.deptOptions = [{ id: 0, deptName: '顶级部门', children: this.deptList }]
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
      this.dialog.title = '新增部门'
      this.dialog.type = 'add'
      this.dialog.visible = true
    },
    handleEdit(row) {
      this.resetForm()
      this.form = Object.assign({}, row)
      this.dialog.title = '编辑部门'
      this.dialog.type = 'edit'
      this.dialog.visible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除部门「' + row.deptName + '」吗？', '提示', {
        type: 'warning'
      }).then(() => {
        deleteDept(row.id).then(() => {
          this.$message.success('删除成功')
          this.getList()
        })
      })
    },
    submitForm() {
      this.$refs.deptForm.validate((valid) => {
        if (!valid) return
        this.submitLoading = true
        const action = this.dialog.type === 'add' ? addDept : updateDept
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
        deptName: '',
        sort: 0,
        leader: '',
        phone: '',
        email: '',
        status: 1
      }
      this.$nextTick(() => {
        this.$refs.deptForm && this.$refs.deptForm.clearValidate()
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
