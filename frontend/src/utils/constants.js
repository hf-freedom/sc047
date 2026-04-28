export const OrderStatusMap = {
  PENDING_PAYMENT: { text: '待支付', color: 'warning' },
  PENDING_SHIPMENT: { text: '待发货', color: 'processing' },
  PENDING_INSPECTION: { text: '待验机', color: 'processing' },
  INSPECTION_FAILED: { text: '验机失败', color: 'error' },
  PENDING_RECEIPT: { text: '待收货', color: 'processing' },
  COMPLETED: { text: '已完成', color: 'success' },
  CANCELLED: { text: '已取消', color: 'default' },
  IN_DISPUTE: { text: '纠纷中', color: 'warning' },
  REFUNDED: { text: '已退款', color: 'default' },
}

export const InspectionStatusMap = {
  NOT_REQUIRED: { text: '无需验机', color: 'default' },
  PENDING: { text: '待验机', color: 'warning' },
  IN_PROGRESS: { text: '验机中', color: 'processing' },
  PASSED: { text: '验机通过', color: 'success' },
  FAILED: { text: '验机失败', color: 'error' },
}

export const StockStatusMap = {
  IN_STOCK: { text: '在售', color: 'success' },
  RESERVED: { text: '已预定', color: 'warning' },
  SOLD: { text: '已售出', color: 'default' },
  OUT_OF_STOCK: { text: '缺货', color: 'error' },
}

export const ProductConditionMap = {
  NEW: { text: '全新', color: 'success' },
  LIKE_NEW: { text: '几乎全新', color: 'success' },
  EXCELLENT: { text: '9成新', color: 'processing' },
  GOOD: { text: '8成新', color: 'default' },
  FAIR: { text: '一般', color: 'warning' },
  POOR: { text: '较差', color: 'error' },
}

export const DisputeStatusMap = {
  PENDING: { text: '待仲裁', color: 'warning' },
  RESOLVED_BUYER: { text: '支持买家', color: 'success' },
  RESOLVED_SELLER: { text: '支持卖家', color: 'success' },
  CANCELLED: { text: '已取消', color: 'default' },
}

export const FlowTypeMap = {
  DEPOSIT: { text: '存入', color: 'success' },
  WITHDRAW: { text: '取出', color: 'error' },
  TRANSFER_IN: { text: '转入', color: 'success' },
  TRANSFER_OUT: { text: '转出', color: 'error' },
  REFUND: { text: '退款', color: 'success' },
  SETTLEMENT: { text: '结算', color: 'success' },
  FROZEN: { text: '冻结', color: 'warning' },
  UNFROZEN: { text: '解冻', color: 'success' },
}