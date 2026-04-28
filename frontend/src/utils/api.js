import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

api.interceptors.response.use(
  (response) => {
    if (response.data.success) {
      return response.data.data
    }
    return Promise.reject(new Error(response.data.message || '请求失败'))
  },
  (error) => {
    console.log('API Error:', error)
    console.log('Error Response:', error.response)
    
    if (error.response && error.response.data) {
      if (typeof error.response.data === 'string') {
        return Promise.reject(new Error(error.response.data))
      }
      if (error.response.data.message) {
        return Promise.reject(new Error(error.response.data.message))
      }
      if (error.response.data.msg) {
        return Promise.reject(new Error(error.response.data.msg))
      }
      return Promise.reject(new Error(JSON.stringify(error.response.data)))
    }
    
    if (error.message) {
      return Promise.reject(new Error(error.message))
    }
    
    return Promise.reject(new Error('网络请求失败'))
  }
)

export const productApi = {
  getList: () => api.get('/products'),
  getById: (id) => api.get(`/products/${id}`),
  getSellerProducts: (sellerId) => api.get(`/seller/${sellerId}/products`),
  create: (data) => api.post('/products', data),
}

export const orderApi = {
  create: (data) => api.post('/orders', data),
  getById: (id) => api.get(`/orders/${id}`),
  getByNo: (orderNo) => api.get(`/orders/no/${orderNo}`),
  getBuyerOrders: (buyerId) => api.get(`/buyer/${buyerId}/orders`),
  getSellerOrders: (sellerId) => api.get(`/seller/${sellerId}/orders`),
  pay: (data) => api.post('/orders/pay', data),
  ship: (data) => api.post('/orders/ship', data),
  confirmReceipt: (data) => api.post('/orders/receipt', data),
  cancel: (data) => api.post('/orders/cancel', data),
}

export const inspectionApi = {
  process: (data) => api.post('/inspection/process', data),
}

export const disputeApi = {
  create: (data) => api.post('/disputes', data),
  getById: (id) => api.get(`/disputes/${id}`),
  getByOrderId: (orderId) => api.get(`/disputes/order/${orderId}`),
  getPending: () => api.get('/disputes/pending'),
  arbitrate: (data) => api.post('/disputes/arbitrate', data),
}

export const userApi = {
  getAll: () => api.get('/users'),
  getById: (id) => api.get(`/users/${id}`),
  getByUsername: (username) => api.get(`/users/username/${username}`),
}

export const flowApi = {
  getUserFlows: (userId) => api.get(`/user/${userId}/flows`),
  getPlatformFlows: () => api.get('/platform/flows'),
}

export default api