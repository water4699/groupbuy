<template>
  <div class="address-list">
    <el-card>
      <template #header>
        <div class="header">
          <span>收货地址</span>
          <el-button type="primary" @click="openDialog()">新增地址</el-button>
        </div>
      </template>
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="receiverPhone" label="电话" width="120" />
        <el-table-column prop="fullAddress" label="地址" />
        <el-table-column prop="isDefault" label="默认" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault" type="success">默认</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="success" v-if="!row.isDefault" @click="handleSetDefault(row.id)">设为默认</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button size="small" type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editId ? '编辑地址' : '新增地址'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="form.receiverName" />
        </el-form-item>
        <el-form-item label="电话" prop="receiverPhone">
          <el-input v-model="form.receiverPhone" />
        </el-form-item>
        <el-form-item label="省份">
          <el-input v-model="form.province" placeholder="如：广东省" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="form.city" placeholder="如：深圳市" />
        </el-form-item>
        <el-form-item label="区县">
          <el-input v-model="form.district" placeholder="如：南山区" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="form.detailAddress" type="textarea" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getAddressList, createAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api/address'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const editId = ref(null)

const form = reactive({
  receiverName: '', receiverPhone: '', province: '', city: '', district: '', detailAddress: '', isDefault: false
})

const rules = {
  receiverName: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  receiverPhone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAddressList(userStore.user?.id)
    list.value = res.data || []
  } finally { loading.value = false }
}

const openDialog = (row = null) => {
  editId.value = row?.id || null
  form.receiverName = row?.receiverName || ''
  form.receiverPhone = row?.receiverPhone || ''
  form.province = row?.province || ''
  form.city = row?.city || ''
  form.district = row?.district || ''
  form.detailAddress = row?.detailAddress || ''
  form.isDefault = row?.isDefault || false
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = { ...form, userId: userStore.user?.id }
    if (editId.value) {
      await updateAddress(editId.value, data)
    } else {
      await createAddress(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } finally { submitting.value = false }
}

const handleSetDefault = async id => {
  await setDefaultAddress(userStore.user?.id, id)
  ElMessage.success('设置成功')
  fetchData()
}

const handleDelete = async id => {
  await deleteAddress(id)
  ElMessage.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
</style>
