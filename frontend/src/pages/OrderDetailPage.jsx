import React, { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Descriptions, Tag, Button, Spin, Modal, Form, Input, message, Space, Timeline, Divider, Row, Col } from 'antd'
import { ArrowLeftOutlined, ClockCircleOutlined, CheckCircleOutlined, CloseCircleOutlined, ExclamationCircleOutlined } from '@ant-design/icons'
import { orderApi, productApi, disputeApi } from '../utils/api'
import { OrderStatusMap } from '../utils/constants'
import { useApp } from '../contexts/AppContext'
import dayjs from 'dayjs'

const OrderDetailPage = () => {
  const { id } = useParams()
  const [order, setOrder] = useState(null)
  const [product, setProduct] = useState(null)
  const [dispute, setDispute] = useState(null)
  const [loading, setLoading] = useState(true)
  const [disputeModalVisible, setDisputeModalVisible] = useState(false)
  const [disputeForm] = Form.useForm()
  const navigate = useNavigate()
  const { currentUser } = useApp()

  useEffect(() => {
    loadData()
  }, [id])

  const loadData = async () => {
    try {
      setLoading(true)
      const orderData = await orderApi.getById(id)
      setOrder(orderData)
      
      const productData = await productApi.getById(orderData.productId)
      setProduct(productData)
      
      try {
        const disputeData = await disputeApi.getByOrderId(id)
        setDispute(disputeData)
      } catch (e) {
        // Ignore if no dispute
      }
    } catch (error) {
      console.error('加载订单失败:', error)
      message.error('加载订单失败')
    } finally {
      setLoading(false)
    }
  }

  const getStatusTag = (status) => {
    const info = OrderStatusMap[status]
    return info ? <Tag color={info.color}>{info.text}</Tag> : <Tag>{status}</Tag>
  }

  const getOrderTimeline = () => {
    const items = []
    
    if (order.createdAt) {
      items.push({
        color: 'blue',
        dot: <ClockCircleOutlined />,
        children: <p>订单创建: {dayjs(order.createdAt).format('YYYY-MM-DD HH:mm:ss')}</p>,
      })
    }
    
    if (order.paymentConfirmed) {
      items.push({
        color: 'blue',
        dot: <CheckCircleOutlined />,
        children: <p>支付成功: 金额 ¥{order.amount?.toFixed(2)} 已进入平台担保账户</p>,
      })
    }
    
    if (order.shippedAt) {
      items.push({
        color: 'blue',
        dot: <CheckCircleOutlined />,
        children: <p>已发货: {order.logisticsCompany} - {order.logisticsNo}</p>,
      })
    }
    
    if (order.status === 'PENDING_INSPECTION') {
      items.push({
        color: 'orange',
        dot: <ClockCircleOutlined />,
        children: <p>待平台验机</p>,
      })
    }
    
    if (order.status === 'INSPECTION_FAILED') {
      items.push({
        color: 'red',
        dot: <CloseCircleOutlined />,
        children: <p>验机失败，已退款</p>,
      })
    }
    
    if (order.status === 'PENDING_RECEIPT') {
      items.push({
        color: 'orange',
        dot: <ClockCircleOutlined />,
        children: (
          <p>
            待确认收货
            {order.autoConfirmDeadline && (
              <span style={{ marginLeft: 8, color: '#666' }}>
                (自动确认截止: {dayjs(order.autoConfirmDeadline).format('YYYY-MM-DD HH:mm:ss')})
              </span>
            )}
          </p>
        ),
      })
    }
    
    if (order.status === 'IN_DISPUTE') {
      items.push({
        color: 'red',
        dot: <ExclamationCircleOutlined />,
        children: <p style={{ color: '#ff4d4f' }}>纠纷处理中</p>,
      })
    }
    
    if (order.receivedAt) {
      items.push({
        color: 'green',
        dot: <CheckCircleOutlined />,
        children: <p>确认收货: 款项已结算给卖家</p>,
      })
    }
    
    if (order.status === 'CANCELLED') {
      items.push({
        color: 'default',
        dot: <CloseCircleOutlined />,
        children: <p>订单已取消</p>,
      })
    }
    
    if (order.status === 'REFUNDED') {
      items.push({
        color: 'default',
        dot: <CloseCircleOutlined />,
        children: <p>已退款</p>,
      })
    }
    
    return items
  }

  const handleConfirmReceipt = () => {
    Modal.confirm({
      title: '确认收货',
      content: '确认已收到商品？确认后担保金额将结算给卖家。',
      onOk: async () => {
        try {
          const confirmationId = `CONF_${Date.now()}`
          await orderApi.confirmReceipt({
            orderId: order.id,
            confirmationId: confirmationId,
          })
          message.success('确认收货成功！')
          loadData()
        } catch (error) {
          message.error(error.message || '操作失败')
        }
      },
    })
  }

  const handleCreateDispute = () => {
    disputeForm.resetFields()
    setDisputeModalVisible(true)
  }

  const handleDisputeSubmit = async () => {
    try {
      const values = await disputeForm.validateFields()
      console.log('纠纷表单值:', values)
      
      await disputeApi.create({
        orderId: order.id,
        initiatorId: currentUser.id,
        reason: values.reason,
        description: values.description || '',
        evidence: [],
      })
      
      message.success('纠纷已发起！')
      setDisputeModalVisible(false)
      loadData()
    } catch (error) {
      console.error('发起纠纷失败:', error)
      if (error.errorFields) {
        message.warning('请输入纠纷原因')
      } else {
        message.error(error.message || '发起失败')
      }
    }
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 50 }}>
        <Spin size="large" />
      </div>
    )
  }

  if (!order) {
    return <div>订单不存在</div>
  }

  const isBuyer = currentUser?.id === order.buyerId
  const canConfirmReceipt = isBuyer && order.status === 'PENDING_RECEIPT'
  const canCreateDispute = isBuyer && (order.status === 'PENDING_RECEIPT' || order.status === 'IN_DISPUTE')

  return (
    <div>
      <Button icon={<ArrowLeftOutlined />} onClick={() => navigate(-1)} style={{ marginBottom: 16 }}>
        返回
      </Button>

      <Card title={`订单详情 - ${order.orderNo}`} extra={getStatusTag(order.status)}>
        <Row gutter={32}>
          <Col xs={24} md={16}>
            <Descriptions bordered column={1}>
              <Descriptions.Item label="订单号">{order.orderNo}</Descriptions.Item>
              <Descriptions.Item label="商品名称">{product?.title || '-'}</Descriptions.Item>
              <Descriptions.Item label="商品价格">¥{product?.price?.toFixed(2)}</Descriptions.Item>
              <Descriptions.Item label="订单金额">
                <span className="price-text">¥{order.amount?.toFixed(2)}</span>
              </Descriptions.Item>
              <Descriptions.Item label="担保金额">¥{order.guaranteeAmount?.toFixed(2)}</Descriptions.Item>
              <Descriptions.Item label="物流公司">
                {order.logisticsCompany || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="物流单号">{order.logisticsNo || '-'}</Descriptions.Item>
              <Descriptions.Item label="创建时间">
                {order.createdAt ? dayjs(order.createdAt).format('YYYY-MM-DD HH:mm:ss') : '-'}
              </Descriptions.Item>
              {order.shippedAt && (
                <Descriptions.Item label="发货时间">
                  {dayjs(order.shippedAt).format('YYYY-MM-DD HH:mm:ss')}
                </Descriptions.Item>
              )}
              {order.receivedAt && (
                <Descriptions.Item label="收货时间">
                  {dayjs(order.receivedAt).format('YYYY-MM-DD HH:mm:ss')}
                </Descriptions.Item>
              )}
            </Descriptions>
          </Col>
          <Col xs={24} md={8}>
            <Timeline items={getOrderTimeline()} />
          </Col>
        </Row>

        <Divider />

        <Space>
          {canConfirmReceipt && (
            <Button type="primary" onClick={handleConfirmReceipt}>
              确认收货
            </Button>
          )}
          {canCreateDispute && order.status !== 'IN_DISPUTE' && (
            <Button danger onClick={handleCreateDispute}>
              申请纠纷/退款
            </Button>
          )}
        </Space>

        {dispute && (
          <>
            <Divider />
            <Card title="纠纷信息" size="small" style={{ background: '#fffbe6' }}>
              <Descriptions column={1} size="small">
                <Descriptions.Item label="纠纷原因">{dispute.reason}</Descriptions.Item>
                <Descriptions.Item label="详细描述">{dispute.description || '-'}</Descriptions.Item>
                <Descriptions.Item label="仲裁结果">
                  {dispute.arbitrationResult || '待仲裁'}
                </Descriptions.Item>
              </Descriptions>
            </Card>
          </>
        )}
      </Card>

      <Modal
        title="发起纠纷"
        open={disputeModalVisible}
        onOk={handleDisputeSubmit}
        onCancel={() => setDisputeModalVisible(false)}
        okText="提交"
        cancelText="取消"
      >
        <Form form={disputeForm} layout="vertical">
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
      </Modal>
    </div>
  )
}

export default OrderDetailPage