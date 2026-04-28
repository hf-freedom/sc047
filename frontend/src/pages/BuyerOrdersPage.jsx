import React, { useEffect, useState } from 'react'
import { Card, List, Tag, Button, Spin, Empty, Space, Modal, Form, Input, Select, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { orderApi, productApi, disputeApi } from '../utils/api'
import { useApp } from '../contexts/AppContext'
import { OrderStatusMap } from '../utils/constants'
import { EyeOutlined, PlusOutlined } from '@ant-design/icons'

const BuyerOrdersPage = () => {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [products, setProducts] = useState({})
  const navigate = useNavigate()
  const { currentUser } = useApp()

  useEffect(() => {
    if (currentUser) {
      loadOrders()
    }
  }, [currentUser])

  const loadOrders = async () => {
    try {
      setLoading(true)
      const data = await orderApi.getBuyerOrders(currentUser.id)
      setOrders(data || [])
      
      const productMap = {}
      for (const order of data || []) {
        if (!productMap[order.productId]) {
          try {
            const product = await productApi.getById(order.productId)
            productMap[order.productId] = product
          } catch (e) {
            console.error('获取商品信息失败:', e)
          }
        }
      }
      setProducts(productMap)
    } catch (error) {
      console.error('加载订单失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const getStatusTag = (status) => {
    const info = OrderStatusMap[status]
    return info ? <Tag color={info.color}>{info.text}</Tag> : <Tag>{status}</Tag>
  }

  const handleConfirmReceipt = (order) => {
    Modal.confirm({
      title: '确认收货',
      content: '确定已经收到商品，确认收货后款项将结算给卖家。',
      onOk: async () => {
        try {
          const confirmationId = `CONF_${Date.now()}`
          await orderApi.confirmReceipt({
            orderId: order.id,
            confirmationId: confirmationId,
          })
          message.success('确认收货成功！')
          loadOrders()
        } catch (error) {
          console.error('确认收货失败:', error)
          message.error(error.message || '确认收货失败')
        }
      },
    })
  }

  const handleCreateDispute = (order) => {
    Modal.confirm({
      title: '发起纠纷',
      content: (
        <Form layout="vertical" id="disputeForm">
          <Form.Item
            name="reason"
            label="纠纷原因"
            rules={[{ required: true, message: '请输入纠纷原因' }]}
          >
            <Input placeholder="例如：商品与描述不符" />
          </Form.Item>
          <Form.Item name="description" label="详细描述">
            <Input.TextArea rows={4} placeholder="详细描述问题" />
          </Form.Item>
        </Form>
      ),
      onOk: async () => {
        const form = document.getElementById('disputeForm')
        const formData = new FormData(form)
        const reason = form.querySelector('[name="reason"]')?.value
        const description = form.querySelector('[name="description"]')?.value
        
        if (!reason) {
          message.warning('请输入纠纷原因')
          return Promise.reject()
        }
        
        try {
          await disputeApi.create({
            orderId: order.id,
            initiatorId: currentUser.id,
            reason: reason,
            description: description,
            evidence: [],
          })
          message.success('纠纷已发起！')
          loadOrders()
        } catch (error) {
          console.error('发起纠纷失败:', error)
          message.error(error.message || '发起纠纷失败')
          return Promise.reject()
        }
      },
    })
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 50 }}>
        <Spin size="large" />
      </div>
    )
  }

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Button type="primary" onClick={loadOrders}>
          刷新
        </Button>
      </div>

      <Card title="我买到的商品">
        {orders.length > 0 ? (
          <List
            itemLayout="horizontal"
            dataSource={orders}
            renderItem={(order) => {
              const product = products[order.productId]
              return (
                <List.Item
                  actions={[
                    <Button size="small" icon={<EyeOutlined />} onClick={() => navigate(`/orders/${order.id}`)}>
                      查看详情
                    </Button>,
                    order.status === 'PENDING_RECEIPT' && (
                      <Button size="small" type="primary" onClick={() => handleConfirmReceipt(order)}>
                        确认收货
                      </Button>
                    ),
                    order.status === 'PENDING_RECEIPT' && (
                      <Button size="small" danger onClick={() => handleCreateDispute(order)}>
                        申请退款/纠纷
                      </Button>
                    ),
                  ].filter(Boolean)}
                >
                  <List.Item.Meta
                    title={
                      <Space>
                        <span>{product?.title || order.orderNo}</span>
                        {getStatusTag(order.status)}
                      </Space>
                    }
                    description={
                      <div>
                        <div>订单号: {order.orderNo}</div>
                        <div>金额: ¥{order.amount?.toFixed(2)}</div>
                        {order.logisticsNo && <div>物流: {order.logisticsCompany} - {order.logisticsNo}</div>}
                      </div>
                    }
                  />
                </List.Item>
              )
            }}
          />
        ) : (
          <Empty description="暂无订单" />
        )}
      </Card>
    </div>
  )
}

export default BuyerOrdersPage