import React, { useEffect, useState } from 'react'
import { Card, List, Tag, Button, Spin, Empty, Descriptions, Space } from 'antd'
import { flowApi } from '../utils/api'
import { useApp } from '../contexts/AppContext'
import { FlowTypeMap } from '../utils/constants'
import dayjs from 'dayjs'

const UserFlowsPage = () => {
  const [flows, setFlows] = useState([])
  const [platformFlows, setPlatformFlows] = useState([])
  const [loading, setLoading] = useState(true)
  const { currentUser } = useApp()

  useEffect(() => {
    if (currentUser) {
      loadFlows()
    }
  }, [currentUser])

  const loadFlows = async () => {
    try {
      setLoading(true)
      const userFlows = await flowApi.getUserFlows(currentUser.id)
      setFlows(userFlows || [])
      
      try {
        const platformData = await flowApi.getPlatformFlows()
        setPlatformFlows(platformData || [])
      } catch (e) {
        // Ignore
      }
    } catch (error) {
      console.error('加载流水失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const getFlowTag = (type) => {
    const info = FlowTypeMap[type]
    return info ? <Tag color={info.color}>{info.text}</Tag> : <Tag>{type}</Tag>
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
        <Button type="primary" onClick={loadFlows}>
          刷新
        </Button>
      </div>

      <Card
        title={`我的资金流水 - ${currentUser?.nickname}`}
        extra={<Tag color="blue">余额: ¥{currentUser?.balance?.toFixed(2)}</Tag>}
      >
        {flows.length > 0 ? (
          <List
            dataSource={flows}
            renderItem={(flow) => (
              <List.Item>
                <List.Item.Meta
                  title={
                    <Space>
                      <span>订单ID: {flow.orderId || '-'}</span>
                      {getFlowTag(flow.type)}
                    </Space>
                  }
                  description={
                    <div>
                      <div>金额: {flow.amount?.toFixed(2)}</div>
                      <div>描述: {flow.description}</div>
                      <div>时间: {dayjs(flow.createdAt).format('YYYY-MM-DD HH:mm:ss')}</div>
                    </div>
                  }
                />
              </List.Item>
            )}
          />
        ) : (
          <Empty description="暂无资金流水" />
        )}
      </Card>

      {platformFlows.length > 0 && (
        <Card title="平台资金流水（管理员视图）" style={{ marginTop: 16 }}>
          <List
            dataSource={platformFlows}
            renderItem={(flow) => (
              <List.Item>
                <List.Item.Meta
                  title={
                    <Space>
                      <span>订单ID: {flow.orderId || '-'}</span>
                      {getFlowTag(flow.type)}
                    </Space>
                  }
                  description={
                    <div>
                      <div>金额: {flow.amount?.toFixed(2)}</div>
                      <div>买家ID: {flow.buyerId}</div>
                      <div>卖家ID: {flow.sellerId}</div>
                      <div>描述: {flow.description}</div>
                      <div>时间: {dayjs(flow.createdAt).format('YYYY-MM-DD HH:mm:ss')}</div>
                    </div>
                  }
                />
              </List.Item>
            )}
          />
        </Card>
      )}
    </div>
  )
}

export default UserFlowsPage