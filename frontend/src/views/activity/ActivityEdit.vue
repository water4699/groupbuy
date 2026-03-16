<template>
  <div class="activity-edit">
    <el-card v-loading="loading">
      <template #header>
        <div class="header">
          <span>{{ isEdit ? '编辑活动' : '新建活动' }}</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 700px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="活动时间" prop="timeRange">
          <el-date-picker v-model="form.timeRange" type="datetimerange" start-placeholder="开始时间" end-placeholder="结束时间" />
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="活动商品">
          <el-button type="primary" size="small" @click="addProduct">添加商品</el-button>
          <el-table :data="form.products" style="margin-top: 10px">
            <el-table-column prop="productId" label="商品ID" width="100" />
            <el-table-column label="活动价" width="150">
              <template #default="{ row }"><el-input-number v-model="row.activityPrice" :min="0" :precision="2" size="small" /></template>
            </el-table-column>
            <el-table-column label="活动库存" width="150">
              <template #default="{ row }"><el-input-number v-model="row.activityStock" :min="0" size="small" /></template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ $index }"><el-button size="small" type="danger" @click="form.products.splice($index, 1)">删除</el-button></template>
            </el-table-column>
          </el-table>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="productDialogVisible" title="选择商品" width="600px">
      <el-table :data="productList" @row-click="selectProduct" highlight-current-row>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="商品名称" />
        <el-table-column prop="groupPrice" label="团购价" width="100" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getActivityDetail, createActivity, updateActivity } from '@/api/activity'
import { getProductList } from '@/api/product'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const productDialogVisible = ref(false)
const productList = ref([])
const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '', description: '', timeRange: [], products: []
})

const rules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  timeRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
}

const addProduct = async () => {
  const res = await getProductList({ pageSize: 50, status: 1 })
  productList.value = res.data?.records || []
  productDialogVisible.value = true
}

const selectProduct = row => {
  if (form.products.find(p => p.productId === row.id)) {
    ElMessage.warning('商品已添加')
    return
  }
  form.products.push({ productId: row.id, activityPrice: row.groupPrice, activityStock: row.stock })
  productDialogVisible.value = false
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = {
      title: form.title,
      description: form.description,
      leaderId: userStore.user?.id,
      startTime: form.timeRange[0],
      endTime: form.timeRange[1],
      productIds: form.products.map(p => p.productId)
    }
    if (isEdit.value) {
      await updateActivity(route.params.id, data)
    } else {
      await createActivity(data)
    }
    ElMessage.success('保存成功')
    router.back()
  } finally { submitting.value = false }
}

onMounted(async () => {
  if (isEdit.value) {
    loading.value = true
    try {
      const res = await getActivityDetail(route.params.id)
      const d = res.data || {}
      form.title = d.title
      form.description = d.description
      form.timeRange = [d.startTime, d.endTime]
      form.products = d.products || []
    } finally { loading.value = false }
  }
})
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
