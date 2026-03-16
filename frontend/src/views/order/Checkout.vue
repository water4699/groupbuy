<template>
  <div class="checkout">
    <el-card>
      <template #header><span>确认订单</span></template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="收货地址" prop="addressId">
          <el-select v-model="form.addressId" placeholder="请选择收货地址" style="width: 400px">
            <el-option v-for="a in addresses" :key="a.id" :label="`${a.receiverName} ${a.receiverPhone} ${a.fullAddress}`" :value="a.id" />
          </el-select>
          <el-button type="text" @click="$router.push('/addresses')">管理地址</el-button>
        </el-form-item>
        <el-form-item label="活动" prop="activityId">
          <el-select v-model="form.activityId" placeholder="请选择团购活动" @change="loadActivityProducts">
            <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品">
          <el-table :data="form.items" style="width: 600px">
            <el-table-column prop="productName" label="商品" />
            <el-table-column prop="price" label="单价" width="100">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column label="数量" width="150">
              <template #default="{ row }"><el-input-number v-model="row.quantity" :min="1" size="small" /></template>
            </el-table-column>
          </el-table>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" style="width: 400px" />
        </el-form-item>
        <el-form-item label="合计">
          <span style="font-size: 20px; color: #f56c6c; font-weight: bold">¥{{ totalAmount }}</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交订单</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getAddressList } from '@/api/address'
import { getActivityList, getActivityDetail } from '@/api/activity'
import { createOrder } from '@/api/order'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const submitting = ref(false)
const addresses = ref([])
const activities = ref([])

const form = reactive({
  addressId: null, activityId: null, items: [], remark: ''
})

const rules = {
  addressId: [{ required: true, message: '请选择收货地址', trigger: 'change' }],
  activityId: [{ required: true, message: '请选择团购活动', trigger: 'change' }]
}

const totalAmount = computed(() => form.items.reduce((sum, i) => sum + i.price * i.quantity, 0).toFixed(2))

const loadActivityProducts = async () => {
  if (!form.activityId) return
  const res = await getActivityDetail(form.activityId)
  form.items = (res.data?.products || []).map(p => ({
    productId: p.productId, productName: p.productName, price: p.activityPrice, quantity: 1
  }))
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (form.items.length === 0) {
    ElMessage.warning('请选择商品')
    return
  }
  submitting.value = true
  try {
    const addr = addresses.value.find(a => a.id === form.addressId)
    await createOrder({
      userId: userStore.user?.id,
      activityId: form.activityId,
      receiverName: addr?.receiverName,
      receiverPhone: addr?.receiverPhone,
      receiverAddress: addr?.fullAddress,
      remark: form.remark,
      items: form.items.map(i => ({ productId: i.productId, quantity: i.quantity }))
    })
    ElMessage.success('下单成功')
    router.push('/orders')
  } finally { submitting.value = false }
}

onMounted(async () => {
  const [addrRes, actRes] = await Promise.all([
    getAddressList(userStore.user?.id),
    getActivityList({ status: 1, pageSize: 50 })
  ])
  addresses.value = addrRes.data || []
  activities.value = actRes.data?.records || []
})
</script>
