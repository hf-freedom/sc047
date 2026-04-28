import React, { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Row, Col, Spin, Button, Descriptions, Tag, Image, Modal, message, Space } from 'antd'
import { ShoppingCartOutlined, ArrowLeftOutlined } from '@ant-design/icons'
import { productApi, orderApi } from '../utils/api'
import { StockStatusMap, ProductConditionMap, InspectionStatusMap } from '../utils/constants'
import { useApp } from '../contexts/AppContext'

const ProductDetailPage = () => {
  const { id } = useParams()
  const [product, setProduct] = useState(null)
  const [loading, setLoading] = useState(true)
  const [buying, setBuying] = useState(false)
  const navigate = useNavigate()
  const { currentUser } = useApp()

  useEffect(() => {
    loadProduct()
  }, [id])

  const loadProduct = async () => {
    try {
      setLoading(true)
      const data = await productApi.getById(id)
      setProduct(data)
    } catch (error) {
      console.error('加载商品失败:', error)
      message.error('加载商品失败')
    } finally {
      setLoading(false)
    }
  }

  const handleBuy = async () => {
    console.log('=== handleBuy 开始 ===')
    console.log('currentUser:', currentUser)
    console.log('product:', product)

    if (!currentUser) {
      message.warning('请先登录')
      return
    }

    if (!currentUser.id) {
      console.error('currentUser.id 为空:', currentUser)
      message.error('用户信息异常，请重新登录')
      return
    }

    if (!product.id) {
      console.error('product.id 为空:', product)
      message.error('商品信息异常')
      return
    }

    if (currentUser.id === product.sellerId) {
      message.warning('不能购买自己的商品')
      return
    }

    if (!product.price || product.price <= 0) {
      message.error('商品价格无效')
      return
    }

    console.log('检查通过，准备创建订单')
    console.log('product.id:', product.id)
    console.log('currentUser.id:', currentUser.id)
    console.log('product.price:', product.price)

    Modal.confirm({
      title: '确认购买',
      content: `确定要以 ¥${product.price?.toFixed ? product.price.toFixed(2) : product.price} 购买该商品吗？`,
      onOk: async () => {
        try {
          setBuying(true)
          
          console.log('=== 创建订单 ===')
          console.log('参数:', {
            productId: product.id,
            buyerId: currentUser.id,
            amount: product.price,
          })
          
          const order = await orderApi.create({
            productId: product.id,
            buyerId: currentUser.id,
            amount: Number(product.price),
          })
          
          console.log('订单创建成功:', order)
          
          const paymentId = `PAY_${Date.now()}`
          console.log('=== 支付订单 ===')
          console.log('paymentId:', paymentId)
          
          await orderApi.pay({
            orderId: order.id,
            paymentId: paymentId,
          })
          
          console.log('支付成功')
          message.success('下单成功，已支付！')
          navigate(`/orders/${order.id}`)
        } catch (error) {
          console.error('=== 下单失败 ===')
          console.error('error:', error)
          console.error('error.message:', error.message)
          console.error('error.response:', error.response)
          console.error('error.response?.data:', error.response?.data)
          message.error(error.message || error.response?.data?.message || '下单失败')
        } finally {
          setBuying(false)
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

  if (!product) {
    return <div>商品不存在</div>
  }

  const canBuy = product.stockStatus === 'IN_STOCK' && currentUser?.id !== product.sellerId

  return (
    <div>
      <Button
        icon={<ArrowLeftOutlined />}
        onClick={() => navigate(-1)}
        style={{ marginBottom: 16 }}
      >
        返回
      </Button>

      <Card>
        <Row gutter={32}>
          <Col xs={24} md={10}>
            {product.images && product.images.length > 0 ? (
              <Image.PreviewGroup>
                <Row gutter={[8, 8]}>
                  <Col span={24}>
                    <Image
                      src={product.images[0]}
                      alt={product.title}
                      className="product-detail-image"
                    />
                  </Col>
                  {product.images.slice(1).map((img, idx) => (
                    <Col span={6} key={idx}>
                      <Image
                        src={img}
                        alt={`${product.title}-${idx}`}
                        style={{ height: 80, objectFit: 'cover', borderRadius: 4 }}
                      />
                    </Col>
                  ))}
                </Row>
              </Image.PreviewGroup>
            ) : (
              <div
                style={{
                  height: 300,
                  background: '#f5f5f5',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  color: '#999',
                }}
              >
                暂无图片
              </div>
            )}
          </Col>

          <Col xs={24} md={14}>
            <h1 style={{ fontSize: 24, marginBottom: 16 }}>{product.title}</h1>
            
            <div className="price-text" style={{ fontSize: 28, marginBottom: 16 }}>
              ¥{product.price?.toFixed(2)}
            </div>

            <Descriptions column={1} bordered size="small">
              <Descriptions.Item label="成色">
                {ProductConditionMap[product.condition]?.text || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="品牌">
                {product.brand || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="型号">
                {product.model || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="分类">
                {product.category || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="库存状态">
                {StockStatusMap[product.stockStatus] ? (
                  <Tag color={StockStatusMap[product.stockStatus].color}>
                    {StockStatusMap[product.stockStatus].text}
                  </Tag>
                ) : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="验机状态">
                {InspectionStatusMap[product.inspectionStatus] ? (
                  <Tag color={InspectionStatusMap[product.inspectionStatus].color}>
                    {InspectionStatusMap[product.inspectionStatus].text}
                  </Tag>
                ) : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="是否需要验机">
                {product.needInspection ? (
                  <Tag color="purple">需要验机</Tag>
                ) : (
                  <Tag color="default">无需验机</Tag>
                )}
              </Descriptions.Item>
            </Descriptions>

            {product.description && (
              <div style={{ marginTop: 24 }}>
                <h4>商品描述</h4>
                <p style={{ color: '#666', lineHeight: 1.8 }}>{product.description}</p>
              </div>
            )}

            <div style={{ marginTop: 24 }}>
              <Space>
                <Button
                  type="primary"
                  size="large"
                  icon={<ShoppingCartOutlined />}
                  onClick={handleBuy}
                  loading={buying}
                  disabled={!canBuy}
                >
                  {canBuy ? '立即购买' : product.stockStatus === 'IN_STOCK' ? '不能购买自己的商品' : '商品不可购买'}
                </Button>
              </Space>
            </div>
          </Col>
        </Row>
      </Card>
    </div>
  )
}

export default ProductDetailPage