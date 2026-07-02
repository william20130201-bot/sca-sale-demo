<template>
  <!-- 商品列表页：表格 + 搜索 + 新增/编辑 + 上架/下架 -->
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="filter-container" shadow="never">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="商品名称">
          <el-input v-model="queryParams.productName" placeholder="请输入商品名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="分类">
          <el-cascader
            v-model="queryParams.categoryId"
            :options="categoryOptions"
            :props="{ checkStrictly: true, value: 'id', label: 'categoryName', children: 'children' }"
            placeholder="选择分类"
            clearable
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="已上架" value="1" />
            <el-option label="已下架" value="0" />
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
      <div class="action-bar">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增商品</el-button>
      </div>
      <el-table v-loading="loading" :data="productList" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="productName" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="price" label="价格(元)" width="110" align="right">
          <template slot-scope="scope">
            ￥{{ Number(scope.row.price).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="90" align="center" />
        <el-table-column prop="sales" label="销量" width="90" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '已上架' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button type="text" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="scope.row.status === 0" type="text" icon="el-icon-top" @click="handlePublish(scope.row)">上架</el-button>
            <el-button v-if="scope.row.status === 1" type="text" icon="el-icon-bottom" @click="handleUnpublish(scope.row)">下架</el-button>
            <el-button type="text" icon="el-icon-delete" class="delete-btn" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="queryParams.pageNum"
          :page-sizes="[10, 20, 50]"
          :page-size="queryParams.pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialog.title" :visible.sync="dialog.visible" width="680px">
      <el-form ref="productForm" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品分类">
              <el-cascader
                v-model="form.categoryId"
                :options="categoryOptions"
                :props="{ checkStrictly: true, value: 'id', label: 'categoryName', children: 'children' }"
                placeholder="选择分类"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">上架</el-radio>
                <el-radio :label="0">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品图片">
          <el-input v-model="form.imageUrl" placeholder="请输入图片地址" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入商品描述" />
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
import { listProduct, getProduct, addProduct, updateProduct, deleteProduct, publishProduct, unpublishProduct } from '@/api/product/product'
import { categoryTreeList } from '@/api/product/category'

export default {
  name: 'ProductList',
  data() {
    return {
      loading: false,
      submitLoading: false,
      productList: [],
      total: 0,
      categoryOptions: [],
      queryParams: { pageNum: 1, pageSize: 10, productName: '', categoryId: '', status: '' },
      dialog: { visible: false, title: '', type: '' },
      form: {
        id: undefined,
        productName: '',
        categoryId: '',
        price: 0,
        stock: 0,
        status: 0,
        imageUrl: '',
        description: ''
      },
      rules: {
        productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
        price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
        stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
    this.getCategories()
  },
  methods: {
    getList() {
      this.loading = true
      listProduct(this.queryParams)
        .then((res) => {
          this.productList = res.data.records || res.data.list || res.data || []
          this.total = res.data.total || 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    getCategories() {
      categoryTreeList().then((res) => {
        this.categoryOptions = res.data || []
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams.productName = ''
      this.queryParams.categoryId = ''
      this.queryParams.status = ''
      this.handleQuery()
    },
    handleAdd() {
      this.resetForm()
      this.dialog.title = '新增商品'
      this.dialog.type = 'add'
      this.dialog.visible = true
    },
    handleEdit(row) {
      this.resetForm()
      getProduct(row.id).then((res) => {
        this.form = Object.assign({}, this.form, res.data || row)
        this.dialog.title = '编辑商品'
        this.dialog.type = 'edit'
        this.dialog.visible = true
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除商品「' + row.productName + '」吗？', '提示', { type: 'warning' }).then(() => {
        deleteProduct(row.id).then(() => {
          this.$message.success('删除成功')
          this.getList()
        })
      })
    },
    // 上架
    handlePublish(row) {
      this.$confirm('确定要上架商品「' + row.productName + '」吗？', '提示', { type: 'warning' }).then(() => {
        publishProduct(row.id).then(() => {
          this.$message.success('上架成功')
          this.getList()
        })
      })
    },
    // 下架
    handleUnpublish(row) {
      this.$confirm('确定要下架商品「' + row.productName + '」吗？', '提示', { type: 'warning' }).then(() => {
        unpublishProduct(row.id).then(() => {
          this.$message.success('下架成功')
          this.getList()
        })
      })
    },
    submitForm() {
      this.$refs.productForm.validate((valid) => {
        if (!valid) return
        this.submitLoading = true
        const action = this.dialog.type === 'add' ? addProduct : updateProduct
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
      this.form = { id: undefined, productName: '', categoryId: '', price: 0, stock: 0, status: 0, imageUrl: '', description: '' }
      this.$nextTick(() => {
        this.$refs.productForm && this.$refs.productForm.clearValidate()
      })
    },
    handleSizeChange(val) {
      this.queryParams.pageSize = val
      this.getList()
    },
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
