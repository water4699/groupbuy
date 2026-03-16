import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useCartStore = defineStore('cart', () => {
  const items = ref(JSON.parse(localStorage.getItem('cart_items') || '[]'))

  const totalCount = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))
  const totalAmount = computed(() => items.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

  const save = () => localStorage.setItem('cart_items', JSON.stringify(items.value))

  const addItem = (product, quantity = 1, activityId = null) => {
    const existing = items.value.find(i => i.productId === product.id && i.activityId === activityId)
    if (existing) {
      existing.quantity += quantity
    } else {
      items.value.push({
        productId: product.id,
        productName: product.name,
        mainImage: product.mainImage || '',
        price: product.groupPrice || product.originalPrice,
        quantity,
        activityId,
        stock: product.stock || 999
      })
    }
    save()
  }

  const updateQuantity = (productId, quantity, activityId = null) => {
    const item = items.value.find(i => i.productId === productId && i.activityId === activityId)
    if (item) {
      item.quantity = Math.max(1, Math.min(quantity, item.stock))
      save()
    }
  }

  const removeItem = (productId, activityId = null) => {
    items.value = items.value.filter(i => !(i.productId === productId && i.activityId === activityId))
    save()
  }

  const clearCart = () => {
    items.value = []
    save()
  }

  return { items, totalCount, totalAmount, addItem, updateQuantity, removeItem, clearCart }
})
