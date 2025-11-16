<template>
  <div>
    <!-- 搜索栏 -->
    <a-card style="margin-bottom: 16px;">
      <a-form layout="inline">
        <a-form-item label="关键词">
          <a-input
            v-model:value="searchForm.keyword"
            placeholder="车牌号/客户"
            style="width: 180px;"
            @pressEnter="handleSearch"
          />
        </a-form-item>
        <a-form-item label="开始时间">
          <a-date-picker
            v-model:value="searchForm.startTime"
            placeholder="请选择"
            style="width: 150px;"
          />
        </a-form-item>
        <a-form-item label="结束时间">
          <a-date-picker
            v-model:value="searchForm.endTime"
            placeholder="请选择"
            style="width: 150px;"
          />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch">
              <SearchOutlined />
              查询
            </a-button>
            <a-button @click="handleReset">
              <RedoOutlined />
              重置
            </a-button>
            <a-button type="primary" @click="handleAdd">
              <PlusOutlined />
              新增
            </a-button>
            <a-button @click="handleExport">
              <DownloadOutlined />
              导出
            </a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>

    <!-- 表格 -->
    <a-card>
      <a-table
        :columns="columns"
        :data-source="tableData"
        :loading="loading"
        :pagination="pagination"
        @change="handleTableChange"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'cost'">
            <span style="color: #faad14; font-weight: bold;">¥{{ record.cost }}</span>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">
                编辑
              </a-button>
              <a-popconfirm
                title="确定删除该记录吗？"
                ok-text="确定"
                cancel-text="取消"
                @confirm="handleDelete(record.id)"
              >
                <a-button type="link" danger size="small">
                  删除
                </a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      :confirm-loading="modalLoading"
      @ok="handleModalOk"
      width="700px"
    >
      <a-form :model="formData" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item label="车辆" required>
          <a-select
            v-model:value="formData.vehicleId"
            placeholder="请选择车辆"
            show-search
            :filter-option="filterOption"
            @change="handleVehicleChange"
          >
            <a-select-option v-for="vehicle in vehicleList" :key="vehicle.id" :value="vehicle.id" :vehicle="vehicle">
              {{ vehicle.plateNumber }} - {{ vehicle.brand }} {{ vehicle.model }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="保养日期" required>
          <a-date-picker
            v-model:value="formData.maintenanceDate"
            show-time
            style="width: 100%;"
            placeholder="请选择保养日期"
          />
        </a-form-item>
        <a-form-item label="保养类型" required>
          <a-input v-model:value="formData.maintenanceType" placeholder="如：常规保养、大保养" />
        </a-form-item>
        <a-form-item label="保养项目" required>
          <a-textarea v-model:value="formData.maintenanceItems" placeholder="请输入保养项目" :rows="3" />
        </a-form-item>
        <a-form-item label="当前里程">
          <a-input-number
            v-model:value="formData.mileage"
            :min="0"
            placeholder="公里"
            style="width: 100%;"
          />
        </a-form-item>
        <a-form-item label="保养费用" required>
          <a-input-number
            v-model:value="formData.cost"
            :min="0"
            :precision="2"
            placeholder="元"
            style="width: 100%;"
          />
        </a-form-item>
        <a-form-item label="经办人">
          <a-input v-model:value="formData.operator" placeholder="请输入经办人" />
        </a-form-item>
        <a-form-item label="备注">
          <a-textarea v-model:value="formData.remark" placeholder="请输入备注" :rows="2" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import {
  getMaintenancePage,
  addMaintenance,
  updateMaintenance,
  deleteMaintenance,
  exportMaintenance
} from '@/api/maintenance'
import { getVehiclePage } from '@/api/vehicle'
import {
  SearchOutlined,
  RedoOutlined,
  PlusOutlined,
  DownloadOutlined
} from '@ant-design/icons-vue'
import dayjs from 'dayjs'

const loading = ref(false)
const tableData = ref([])
const vehicleList = ref([])
const searchForm = reactive({
  keyword: '',
  startTime: null,
  endTime: null
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: total => `共 ${total} 条`
})

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
  { title: '车牌号', dataIndex: 'plateNumber', key: 'plateNumber', width: 100 },
  { title: '客户', dataIndex: 'customerName', key: 'customerName', width: 100 },
  { title: '保养日期', dataIndex: 'maintenanceDate', key: 'maintenanceDate', width: 160 },
  { title: '保养类型', dataIndex: 'maintenanceType', key: 'maintenanceType', width: 100 },
  { title: '保养项目', dataIndex: 'maintenanceItems', key: 'maintenanceItems', ellipsis: true },
  { title: '费用', dataIndex: 'cost', key: 'cost', width: 100 },
  { title: '经办人', dataIndex: 'operator', key: 'operator', width: 80 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
]

const modalVisible = ref(false)
const modalLoading = ref(false)
const modalTitle = ref('新增保养记录')
const isEdit = ref(false)
const formData = reactive({
  id: null,
  vehicleId: null,
  customerId: null,
  maintenanceDate: null,
  maintenanceType: '',
  maintenanceItems: '',
  mileage: 0,
  cost: 0,
  operator: '',
  remark: ''
})

// 加载车辆列表
const loadVehicleList = async () => {
  try {
    const res = await getVehiclePage({ current: 1, size: 1000 })
    vehicleList.value = res.data.records
  } catch (error) {
    console.error('加载车辆列表失败：', error)
  }
}

// 加载表格数据
const loadTableData = async () => {
  loading.value = true
  try {
    const res = await getMaintenancePage({
      current: pagination.current,
      size: pagination.pageSize,
      keyword: searchForm.keyword,
      startTime: searchForm.startTime ? dayjs(searchForm.startTime).format('YYYY-MM-DD') : null,
      endTime: searchForm.endTime ? dayjs(searchForm.endTime).format('YYYY-MM-DD') : null
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载数据失败：', error)
  } finally {
    loading.value = false
  }
}

// 车辆选择变化
const handleVehicleChange = (value) => {
  const vehicle = vehicleList.value.find(v => v.id === value)
  if (vehicle) {
    formData.customerId = vehicle.customerId
    formData.mileage = vehicle.mileage
  }
}

// 查询
const handleSearch = () => {
  pagination.current = 1
  loadTableData()
}

// 重置
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.startTime = null
  searchForm.endTime = null
  pagination.current = 1
  loadTableData()
}

// 表格分页变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadTableData()
}

// 新增
const handleAdd = () => {
  modalTitle.value = '新增保养记录'
  isEdit.value = false
  Object.assign(formData, {
    id: null,
    vehicleId: null,
    customerId: null,
    maintenanceDate: dayjs(),
    maintenanceType: '',
    maintenanceItems: '',
    mileage: 0,
    cost: 0,
    operator: '',
    remark: ''
  })
  modalVisible.value = true
}

// 编辑
const handleEdit = (record) => {
  modalTitle.value = '编辑保养记录'
  isEdit.value = true
  Object.assign(formData, {
    ...record,
    maintenanceDate: record.maintenanceDate ? dayjs(record.maintenanceDate) : null
  })
  modalVisible.value = true
}

// 删除
const handleDelete = async (id) => {
  try {
    await deleteMaintenance(id)
    message.success('删除成功')
    loadTableData()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 导出
const handleExport = async () => {
  try {
    const res = await exportMaintenance({
      keyword: searchForm.keyword,
      startTime: searchForm.startTime ? dayjs(searchForm.startTime).format('YYYY-MM-DD') : null,
      endTime: searchForm.endTime ? dayjs(searchForm.endTime).format('YYYY-MM-DD') : null
    })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `保养记录_${dayjs().format('YYYYMMDD')}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    message.success('导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    message.error('导出失败')
  }
}

// 弹窗确认
const handleModalOk = async () => {
  if (!formData.vehicleId || !formData.maintenanceDate || !formData.maintenanceType || !formData.maintenanceItems) {
    message.warning('请填写必填项')
    return
  }
  
  modalLoading.value = true
  try {
    const data = {
      ...formData,
      maintenanceDate: formData.maintenanceDate ? dayjs(formData.maintenanceDate).format('YYYY-MM-DD HH:mm:ss') : null
    }
    
    if (isEdit.value) {
      await updateMaintenance(data)
      message.success('更新成功')
    } else {
      await addMaintenance(data)
      message.success('新增成功')
    }
    modalVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('操作失败：', error)
  } finally {
    modalLoading.value = false
  }
}

// 选择器筛选
const filterOption = (input, option) => {
  return option.children[0].children.toLowerCase().includes(input.toLowerCase())
}

onMounted(() => {
  loadVehicleList()
  loadTableData()
})
</script>

<style scoped>
</style>

