<template>
  <!-- 出库记录页 -->
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="filter-container" shadow="never">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="商品名称">
          <el-input v-model="queryParams.productName" placeholder="请输入商品名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="出库时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            @change="handleDateChange"
          />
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
        <el-button type="warning" icon="el-icon-upload2" @click="handleStockOut">新增出库</el-button>
      </div>
      <el-table v-loading="loading" :data="logList" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="logNo" label="出库单号" width="180" show-overflow-tooltip />
        <el-table-column prop="productName" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="quantity" label="出库数量" width="100" align="center">
          <template slot-scope="scope">
            <span style="color: #f56c6c">-{{ scope.row.quantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="warehouse" label="仓库" width="140" />
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="createTime" label="出库时间" width="170" />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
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

    <!-- 出库弹窗 -->
    <el-dialog title="新增出库" :visible.sync="dialog.visible" width="500px">
      <el-form ref="outForm" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="商品" prop="productId">
          <el-input v-model="form.productId" placeholder="请输入商品ID" />
        </el-form-item>
        <el-form-item label="出库数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="仓库">
          <el-input v-model="form.warehouse" placeholder="请输入仓库名称" />
        </el-form-item>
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
import { listOutLog } from '@/api/inventory/log'
import { stockOut } from '@/api/inventory/inventory'

export default {
  name: 'InventoryOut',
  data() {
    return {
      loading: false,
      submitLoading: false,
      logList: [],
      total: 0,
      dateRange: [],
      queryParams: { pageNum: 1, pageSize: 10, productName: '', startTime: '', endTime: '' },
      dialog: { visible: false },
      form: { productId: '', quantity: 1, warehouse: '', remark: '' },
      rules: {
        productId: [{ required: true, message: '请输入商品ID', trigger: 'blur' }],
        quantity: [{ required: true, message: '请输入出库数量', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listOutLog(this.queryParams)
        .then((res) => {
          this.logList = res.data.records || res.data.list || res.data || []
          this.total = res.data.total || 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams.productName = ''
      this.queryParams.startTime = ''
      this.queryParams.endTime = ''
      this.dateRange = []
      this.handleQuery()
    },
    handleDateChange(val) {
      if (val && val.length === 2) {
        this.queryParams.startTime = val[0]
        this.queryParams.endTime = val[1]
      } else {
        this.queryParams.startTime = ''
        this.queryParams.endTime = ''
      }
    },
    handleStockOut() {
      this.form = { productId: '', quantity: 1, warehouse: '', remark: '' }
      this.dialog.visible = true
    },
    submitForm() {
      this.$refs.outForm.validate((valid) => {
        if (!valid) return
        this.submitLoading = true
        stockOut(this.form)
          .then(() => {
            this.$message.success('出库成功')
            this.dialog.visible = false
            this.getList()
          })
          .finally(() => {
            this.submitLoading = false
          })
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
