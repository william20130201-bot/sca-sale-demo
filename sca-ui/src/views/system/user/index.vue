<template>
  <!-- 用户管理页：完整 CRUD 示例 -->
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="filter-container" shadow="never">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="queryParams.userName" placeholder="请输入用户名" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="queryParams.phone" placeholder="请输入手机号" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleQuery">查询</el-button>
          <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区 -->
    <el-card shadow="never">
      <!-- 操作按钮 -->
      <div class="action-bar">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增用户</el-button>
        <el-button type="danger" icon="el-icon-delete" :disabled="multiple" @click="handleBatchDelete">批量删除</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="userList"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="userName" label="用户名" min-width="120" show-overflow-tooltip />
        <el-table-column prop="nickName" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button type="text" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" icon="el-icon-key" @click="handleResetPwd(scope.row)">重置密码</el-button>
            <el-button type="text" icon="el-icon-delete" class="delete-btn" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="queryParams.pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="queryParams.pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialog.title" :visible.sync="dialog.visible" width="600px" @close="resetForm">
      <el-form ref="userForm" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="用户名" prop="userName">
              <el-input v-model="form.userName" placeholder="请输入用户名" :disabled="dialog.type === 'edit'" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="昵称" prop="nickName">
              <el-input v-model="form.nickName" placeholder="请输入昵称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item v-if="dialog.type === 'add'" label="密码" prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门">
              <el-input v-model="form.deptName" placeholder="请输入部门" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="角色">
              <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%">
                <el-option v-for="item in roleOptions" :key="item.id" :label="item.roleName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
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
import { listUser, getUser, addUser, updateUser, deleteUser } from '@/api/system/user'
import { listRole } from '@/api/system/role'

export default {
  name: 'SystemUser',
  data() {
    return {
      // 加载状态
      loading: false,
      submitLoading: false,
      // 用户列表数据
      userList: [],
      // 总条数
      total: 0,
      // 多选选中数据
      ids: [],
      multiple: true,
      // 角色下拉选项
      roleOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userName: '',
        phone: '',
        status: ''
      },
      // 弹窗配置
      dialog: {
        visible: false,
        title: '',
        type: ''
      },
      // 表单数据
      form: {
        id: undefined,
        userName: '',
        nickName: '',
        password: '',
        phone: '',
        email: '',
        deptName: '',
        roleIds: [],
        status: 1,
        remark: ''
      },
      // 表单校验规则
      rules: {
        userName: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        nickName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }],
        phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
    this.getRoles()
  },
  methods: {
    // 查询用户列表
    getList() {
      this.loading = true
      listUser(this.queryParams)
        .then((res) => {
          this.userList = res.data.records || res.data.list || res.data || []
          this.total = res.data.total || 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    // 获取角色下拉
    getRoles() {
      listRole().then((res) => {
        this.roleOptions = res.data.records || res.data.list || res.data || []
      })
    },
    // 搜索
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    // 重置
    resetQuery() {
      this.queryParams.userName = ''
      this.queryParams.phone = ''
      this.queryParams.status = ''
      this.handleQuery()
    },
    // 新增
    handleAdd() {
      this.resetForm()
      this.dialog.title = '新增用户'
      this.dialog.type = 'add'
      this.dialog.visible = true
    },
    // 编辑
    handleEdit(row) {
      this.resetForm()
      this.dialog.title = '编辑用户'
      this.dialog.type = 'edit'
      // 拉取详情
      getUser(row.id).then((res) => {
        this.form = Object.assign({}, this.form, res.data || row)
        this.dialog.visible = true
      })
    },
    // 删除
    handleDelete(row) {
      this.$confirm('确定要删除用户「' + row.userName + '」吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteUser(row.id).then(() => {
          this.$message.success('删除成功')
          this.getList()
        })
      })
    },
    // 批量删除
    handleBatchDelete() {
      if (this.ids.length === 0) return
      this.$confirm('确定要删除选中的 ' + this.ids.length + ' 条数据吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 批量删除依次调用
        const promises = this.ids.map((id) => deleteUser(id))
        Promise.all(promises).then(() => {
          this.$message.success('批量删除成功')
          this.getList()
        })
      })
    },
    // 重置密码
    handleResetPwd(row) {
      this.$prompt('请输入新密码', '重置密码', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /^.{6,20}$/,
        inputErrorMessage: '密码长度在 6 到 20 个字符'
      }).then(({ value }) => {
        updateUser({ id: row.id, password: value }).then(() => {
          this.$message.success('密码重置成功')
        })
      })
    },
    // 提交表单
    submitForm() {
      this.$refs.userForm.validate((valid) => {
        if (!valid) return
        this.submitLoading = true
        const action = this.dialog.type === 'add' ? addUser : updateUser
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
    // 重置表单
    resetForm() {
      this.form = {
        id: undefined,
        userName: '',
        nickName: '',
        password: '',
        phone: '',
        email: '',
        deptName: '',
        roleIds: [],
        status: 1,
        remark: ''
      }
      this.$nextTick(() => {
        this.$refs.userForm && this.$refs.userForm.clearValidate()
      })
    },
    // 多选
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item.id)
      this.multiple = selection.length === 0
    },
    // 每页条数变化
    handleSizeChange(val) {
      this.queryParams.pageSize = val
      this.getList()
    },
    // 当前页变化
    handleCurrentChange(val) {
      this.queryParams.pageNum = val
      this.getList()
    }
  }
}
</script>

<style scoped>
.delete-btn {
  color: #f56c6c;
}
</style>
