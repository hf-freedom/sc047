import React, { useEffect, useState } from 'react'
import { Card, List, Tag, Button, Spin, Empty, Space, Modal, Form, Input, message, Descriptions, Timeline } from 'antd'
import { useNavigate } from 'react-router-dom'
import { orderApi, productApi } from '../utils/api'
import { useApp } from '../contexts/AppContext'
import { OrderStatusMap } from '../utils/constants'
import { EyeOutlined, TruckOutlined } from '@ant-design/icons'
import dayjs from 'dayjs'

const SellerOrdersPage = () => {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [products, setProducts] = useState({})
  const [shipModalVisible, setShipModalVisible] = useState(false)
  const [currentShipOrder, setCurrentShipOrder] = useState(null)
  const [shipForm] = Form.useForm()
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
      const data = await orderApi.getSellerOrders(currentUser.id)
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

  const handleShip = (order) => {
    setCurrentShipOrder(order)
    shipForm.resetFields()
    setShipModalVisible(true)
  }

  const handleShipSubmit = async () => {
    try {
      const values = await shipForm.validateFields()
      console.log('发货表单值:', values)
      
      await orderApi.ship({
        orderId: currentShipOrder.id,
        logisticsCompany: values.logisticsCompany,
        logisticsNo: values.logisticsNo,
      })
      
      message.success('发货成功！')
      setShipModalVisible(false)
      loadOrders()
    } catch (error) {
      console.error('发货失败:', error)
      if (error.errorFields) {
        message.warning('请填写完整的物流信息')
      } else {
        message.error(error.message || '发货失败')
      }
    }
  }

  const handleCancelOrder = (order) => {
    Modal.confirm({
      title: '取消订单',
      content: '确定要取消该订单吗？取消后款项将退还买家。',
      onOk: async () => {
        try {
          await orderApi.cancel({ orderId: order.id })
          message.success('订单已取消')
          loadOrders()
        } catch (error) {
          console.error('取消订单失败:', error)
          message.error(error.message || '取消失败')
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

      <Card title="我卖出的商品">
        {orders.length > 0 ? (
          <List
            itemLayout="horizontal"
            dataSource={orders}
            renderItem={(order) => {
              const product = products[order.productId]
              const actions = [
                <Button size="small" icon={<EyeOutlined />} onClick={() => navigate(`/orders/${order.id}`)}>
                  查看详情
                </Button>,
              ]
              
              if (order.status === 'PENDING_SHIPMENT') {
                actions.push(
                  <Button size="small" type="primary" icon={<TruckOutlined />} onClick={() => handleShip(order)}>
                    发货
                  </Button>
                )
                actions.push(
                  <Button size="small" danger onClick={() => handleCancelOrder(order)}>
                    取消订单
                  </Button>
                )
              }
              
              return (
                <List.Item actions={actions}>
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

      <Modal
        title="发货"
        open={shipModalVisible}
        onOk={handleShipSubmit}
        onCancel={() => setShipModalVisible(false)}
        okText="确认发货"
        cancelText="取消"
      >
        <Form form={shipForm} layout="vertical">
          <Form.Item
            name="logisticsCompany"
            label="物流公司"
            rules={[{ required: true, message: '请输入物流公司' }]}
          >
            <Input placeholder="例如：顺丰速运" />
          </Form.Item>
          <Form.Item
            name="logisticsNo"
            label="物流单号"
            rules={[{ required: true, message: '请输入物流单号' }]}
          >
            <Input placeholder="请输入运单号" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default SellerOrdersPage