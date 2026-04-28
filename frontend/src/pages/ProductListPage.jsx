import React, { useEffect, useState } from 'react'
import { Card, Row, Col, Spin, Tag, Empty, Image, Button } from 'antd'
import { useNavigate } from 'react-router-dom'
import { productApi } from '../utils/api'
import { StockStatusMap, ProductConditionMap } from '../utils/constants'

const { Meta } = Card

const ProductListPage = () => {
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()

  useEffect(() => {
    loadProducts()
  }, [])

  const loadProducts = async () => {
    try {
      setLoading(true)
      const data = await productApi.getList()
      setProducts(data || [])
    } catch (error) {
      console.error('加载商品失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const getConditionTag = (condition) => {
    const info = ProductConditionMap[condition]
    return info ? <Tag color={info.color}>{info.text}</Tag> : null
  }

  const getStockTag = (status) => {
    const info = StockStatusMap[status]
    return info ? <Tag color={info.color}>{info.text}</Tag> : null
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
        <Button type="primary" onClick={loadProducts}>
          刷新列表
        </Button>
      </div>
      
      {products.length > 0 ? (
        <Row gutter={[16, 16]}>
          {products.map((product) => (
            <Col xs={24} sm={12} md={8} lg={6} key={product.id}>
              <Card
                hoverable
                className="product-card"
                cover={
                  product.images && product.images.length > 0 ? (
                    <Image
                      src={product.images[0]}
                      alt={product.title}
                      preview={false}
                      style={{ height: 200, objectFit: 'cover' }}
                    />
                  ) : (
                    <div
                      style={{
                        height: 200,
                        background: '#f5f5f5',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        color: '#999',
                      }}
                    >
                      暂无图片
                    </div>
                  )
                }
                onClick={() => navigate(`/products/${product.id}`)}
              >
                <Meta
                  title={
                    <div style={{ fontSize: 14, fontWeight: 'bold', marginBottom: 8 }}>
                      {product.title.length > 20 ? product.title.substring(0, 20) + '...' : product.title}
                    </div>
                  }
                  description={
                    <div>
                      <div className="price-text">¥{product.price?.toFixed(2)}</div>
                      <div style={{ marginTop: 8 }}>
                        {getConditionTag(product.condition)}
                        {getStockTag(product.stockStatus)}
                        {product.needInspection && <Tag color="purple">需验机</Tag>}
                      </div>
                    </div>
                  }
                />
              </Card>
            </Col>
          ))}
        </Row>
      ) : (
        <Empty description="暂无商品" />
      )}
    </div>
  )
}

export default ProductListPage