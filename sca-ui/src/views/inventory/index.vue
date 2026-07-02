<template>
  <!-- 库存查询页 -->
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="filter-container" shadow="never">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="商品名称">
          <el-input v-model="queryParams.productName" placeholder="请输入商品名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="库存状态">
          <el-select v-model="queryParams.stockStatus" placeholder="全部" clearable style="width: 140px">
            <el-option label="充足" value="sufficient" />
            <el-option label="预警" value="warning" />
            <el-option label="缺货" value="out" />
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
        <el-button type="primary" icon="el-icon-download" @click="handleStockIn">入库</el-button>
        <el-button type="warning" icon="el-icon-upload2" @click="handleStockOut">出库</el-button>
      </div>
      <el-table v-loading="loading" :data="inventoryList" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="productName" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sku" label="SKU" width="140" />
        <el-table-column prop="stock" label="当前库存" width="110" align="center">
          <template slot-scope="scope">
            <span :class="stockClass(scope.row)">{{ scope.row.stock }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="warnStock" label="预警库存" width="110" align="center" />
        <el-table-column label="库存状态" width="100" align="center">
          <template slot-scope="scope">
            <el-tag :type="stockTagType(scope.row)">{{ stockStatusText(scope.row) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warehouseName" label="仓库" width="140" />
        <el-table-column prop="updateTime" label="更新时间" width="170" />
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button type="text" icon="el-icon-view" @click="handleDetail(scope.row)">详情</el-button>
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

    <!-- 入库弹窗 -->
    <el-dialog title="商品入库" :visible.sync="inDialog.visible" width="500px">
      <el-form ref="inForm" :model="inForm" :rules="inRules" label-width="100px">
        <el-form-item label="商品" prop="productId">
          <el-input v-model="inForm.productId" placeholder="请输入商品ID" />
        </el-form-item>
        <el-form-item label="入库数量" prop="quantity">
          <el-input-number v-model="inForm.quantity" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="仓库">
          <el-input v-model="inForm.warehouse" placeholder="请输入仓库名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="inForm.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="inDialog.visible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitIn">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 出库弹窗 -->
    <el-dialog title="商品出库" :visible.sync="outDialog.visible" width="500px">
      <el-form ref="outForm" :model="outForm" :rules="outRules" label-width="100px">
        <el-form-item label="商品" prop="productId">
          <el-input v-model="outForm.productId" placeholder="请输入商品ID" />
        </el-form-item>
        <el-form-item label="出库数量" prop="quantity">
          <el-input-number v-model="outForm.quantity" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="仓库">
          <el-input v-model="outForm.warehouse" placeholder="请输入仓库名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="outForm.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="outDialog.visible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitOut">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listInventory, stockIn, stockOut, getInventoryByProduct } from '@/api/inventory/inventory'

export default {
  name: 'InventoryList',
  data() {
    return {
      loading: false,
      submitLoading: false,
      inventoryList: [],
      total: 0,
      queryParams: { pageNum: 1, pageSize: 10, productName: '', stockStatus: '' },
      // 入库弹窗
      inDialog: { visible: false },
      inForm: { productId: '', quantity: 1, warehouse: '', remark: '' },
      inRules: {
        productId: [{ required: true, message: '请输入商品ID', trigger: 'blur' }],
        quantity: [{ required: true, message: '请输入入库数量', trigger: 'blur' }]
      },
      // 出库弹窗
      outDialog: { visible: false },
      outForm: { productId: '', quantity: 1, warehouse: '', remark: '' },
      outRules: {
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
      listInventory(this.queryParams)
        .then((res) => {
          this.inventoryList = res.data.records || res.data.list || res.data || []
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
      this.queryParams.stockStatus = ''
      this.handleQuery()
    },
    // 库存状态文本
    stockStatusText(row) {
      if (row.stock <= 0) return '缺货'
      if (row.warnStock && row.stock <= row.warnStock) return '预警'
      return '充足'
    },
    stockTagType(row) {
      if (row.stock <= 0) return 'danger'
      if (row.warnStock && row.stock <= row.warnStock) return 'warning'
      return 'success'
    },
    stockClass(row) {
      if (row.stock <= 0) return 'stock-out'
      if (row.warnStock && row.stock <= row.warnStock) return 'stock-warning'
      return ''
    },
    // 详情
    handleDetail(row) {
      getInventoryByProduct(row.productId || row.id).then((res) => {
        const info = res.data || row
        this.$alert(JSON.stringify(info, null, 2), '库存详情', {
          confirmButtonText: '确定'
        })
      })
    },
    // 入库
    handleStockIn() {
      this.inForm = { productId: '', quantity: 1, warehouse: '', remark: '' }
      this.inDialog.visible = true
    },
    submitIn() {
      this.$refs.inForm.validate((valid) => {
        if (!valid) return
        this.submitLoading = true
        stockIn(this.inForm)
          .then(() => {
            this.$message.success('入库成功')
            this.inDialog.visible = false
            this.getList()
          })
          .finally(() => {
            this.submitLoading = false
          })
      })
    },
    // 出库
    handleStockOut() {
      this.outForm = { productId: '', quantity: 1, warehouse: '', remark: '' }
      this.outDialog.visible = true
    },
    submitOut() {
      this.$refs.outForm.validate((valid) => {
        if (!valid) return
        this.submitLoading = true
        stockOut(this.outForm)
          .then(() => {
            this.$message.success('出库成功')
            this.outDialog.visible = false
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

<style scoped>
.stock-warning {
  color: #e6a23c;
  font-weight: bold;
}
.stock-out {
  color: #f56c6c;
  font-weight: bold;
}
</style>
