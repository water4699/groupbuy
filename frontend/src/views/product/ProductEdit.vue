<template>
  <div class="product-edit">
    <el-card v-loading="loading">
      <template #header>
        <div class="header">
          <span>{{ isEdit ? '编辑商品' : '新增商品' }}</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 600px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="form.originalPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="团购价" prop="groupPrice">
          <el-input-number v-model="form.groupPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="form.unit" placeholder="如：斤、个、盒" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductDetail, createProduct, updateProduct } from '@/api/product'
import { getCategoryList } from '@/api/category'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const categories = ref([])
const isEdit = computed(() => !!route.params.id)

const form = reactive({
  name: '', categoryId: null, originalPrice: 0, groupPrice: 0, stock: 0, unit: '', description: ''
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  originalPrice: [{ required: true, message: '请输入原价', trigger: 'blur' }],
  groupPrice: [{ required: true, message: '请输入团购价', trigger: 'blur' }]
}

onMounted(async () => {
  const catRes = await getCategoryList({ pageSize: 100 })
  categories.value = catRes.data?.records || []
  if (isEdit.value) {
    loading.value = true
    try {
      const res = await getProductDetail(route.params.id)
      Object.assign(form, res.data)
    } finally { loading.value = false }
  }
})

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateProduct(route.params.id, form)
    } else {
      await createProduct(form)
    }
    ElMessage.success('保存成功')
    router.back()
  } finally { submitting.value = false }
}
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
