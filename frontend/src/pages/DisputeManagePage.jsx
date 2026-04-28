import React, { useEffect, useState } from 'react'
import { Card, List, Tag, Button, Spin, Empty, Modal, Form, Input, InputNumber, Select, message, Space, Descriptions } from 'antd'
import { useNavigate } from 'react-router-dom'
import { disputeApi, orderApi, inspectionApi } from '../utils/api'
import { useApp } from '../contexts/AppContext'
import { DisputeStatusMap, OrderStatusMap, InspectionStatusMap } from '../utils/constants'
import { EyeOutlined, CheckOutlined, CloseOutlined, ToolOutlined } from '@ant-design/icons'
import dayjs from 'dayjs'

const DisputeManagePage = () => {
  const [disputes, setDisputes] = useState([])
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()
  const { currentUser } = useApp()

  useEffect(() => {
    loadDisputes()
  }, [])

  const loadDisputes = async () => {
    try {
      setLoading(true)
      const data = await disputeApi.getPending()
      setDisputes(data || [])
    } catch (error) {
      console.error('加载纠纷失败:', error)
    } finally {
      setLoading(false)
    }
  }

  const getStatusTag = (status) => {
    const info = DisputeStatusMap[status]
    return info ? <Tag color={info.color}>{info.text}</Tag> : <Tag>{status}</Tag>
  }

  const handleArbitrate = (dispute) => {
    Modal.confirm({
      title: '仲裁处理',
      width: 600,
      content: (
        <Form layout="vertical" id="arbitrationForm">
          <Descriptions column={1} bordered size="small" style={{ marginBottom: 16 }}>
            <Descriptions.Item label="纠纷ID">{dispute.id}</Descriptions.Item>
            <Descriptions.Item label="纠纷原因">{dispute.reason}</Descriptions.Item>
            <Descriptions.Item label="描述">{dispute.description || '-'}</Descriptions.Item>
          </Descriptions>
          
          <Form.Item
            name="resolutionType"
            label="仲裁结果"
            rules={[{ required: true, message: '请选择仲裁结果' }]}
          >
            <Select placeholder="请选择支持哪一方">
              <Select.Option value="BUYER">支持买家 - 退款给买家</Select.Option>
              <Select.Option value="SELLER">支持卖家 - 打款给卖家</Select.Option>
            </Select>
          </Form.Item>
          
          <Form.Item
            name="refundAmount"
            label="退款金额（仅支持买家时有效）"
          >
            <InputNumber
              min={0}
              step={0.01}
              precision={2}
              style={{ width: '100%' }}
              placeholder="留空则全额退款"
            />
          </Form.Item>
          
          <Form.Item
            name="arbitrationResult"
            label="仲裁说明"
          >
            <Input.TextArea rows={3} placeholder="请输入仲裁说明" />
          </Form.Item>
        </Form>
      ),
      onOk: async () => {
        const typeSelect = document.querySelector('#arbitrationForm [name="resolutionType"]')
        const amountInput = document.querySelector('#arbitrationForm [name="refundAmount"]')
        const resultInput = document.querySelector('#arbitrationForm [name="arbitrationResult"]')
        
        if (!typeSelect?.value) {
          message.warning('请选择仲裁结果')
          return Promise.reject()
        }
        
        try {
          const arbitrationId = `ARB_${Date.now()}`
          await disputeApi.arbitrate({
            disputeId: dispute.id,
            arbitrationId: arbitrationId,
            arbitrator: currentUser?.nickname || '系统仲裁员',
            resolutionType: typeSelect.value,
            refundAmount: amountInput?.value ? parseFloat(amountInput.value) : null,
            arbitrationResult: resultInput?.value,
          })
          message.success('仲裁处理成功！')
          loadDisputes()
        } catch (error) {
          message.error(error.message || '处理失败')
          return Promise.reject()
        }
      },
    })
  }

  const handleProcessInspection = () => {
    Modal.confirm({
      title: '验机处理',
      content: (
        <Form layout="vertical" id="inspectionForm">
          <Form.Item
            name="passed"
            label="验机结果"
            rules={[{ required: true, message: '请选择验机结果' }]}
          >
            <Select placeholder="请选择验机是否通过">
              <Select.Option value={true}>验机通过</Select.Option>
              <Select.Option value={false}>验机不通过</Select.Option>
            </Select>
          </Form.Item>
          
          <Form.Item
            name="report"
            label="验机报告"
            rules={[{ required: true, message: '请输入验机报告' }]}
          >
            <Input.TextArea rows={3} placeholder="请输入验机详情" />
          </Form.Item>
          
          <Form.Item
            name="failedReason"
            label="不通过原因（仅不通过时填写）"
          >
            <Input placeholder="请输入不通过原因" />
          </Form.Item>
        </Form>
      ),
      onOk: async () => {
        const passedSelect = document.querySelector('#inspectionForm [name="passed"]')
        const reportInput = document.querySelector('#inspectionForm [name="report"]')
        const reasonInput = document.querySelector('#inspectionForm [name="failedReason"]')
        
        if (passedSelect?.value === undefined || !reportInput?.value) {
          message.warning('请填写完整的验机信息')
          return Promise.reject()
        }
        
        try {
          const orders = await orderApi.getSellerOrders('')
          const pendingInspectionOrders = Object.values(orders || {}).filter(o => o.status === 'PENDING_INSPECTION')
          
          if (pendingInspectionOrders.length === 0) {
            message.warning('当前没有待验机的订单')
            return Promise.reject()
          }
          
          const orderToInspect = pendingInspectionOrders[0]
          
          await inspectionApi.process({
            orderId: orderToInspect.id,
            inspector: currentUser?.nickname || '验机员',
            passed: passedSelect.value === 'true',
            report: reportInput.value,
            failedReason: reasonInput?.value,
            inspectionImages: [],
          })
          message.success('验机处理成功！')
        } catch (error) {
          message.error(error.message || '处理失败')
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
        <Space>
          <Button type="primary" onClick={loadDisputes}>
            刷新
          </Button>
          <Button icon={<ToolOutlined />} onClick={handleProcessInspection}>
            处理验机
          </Button>
        </Space>
      </div>

      <Card title="待仲裁纠纷列表">
        {disputes.length > 0 ? (
          <List
            itemLayout="horizontal"
            dataSource={disputes}
            renderItem={(dispute) => (
              <List.Item
                actions={[
                  <Button
                    size="small"
                    type="primary"
                    onClick={() => handleArbitrate(dispute)}
                  >
                    处理仲裁
                  </Button>,
                ]}
              >
                <List.Item.Meta
                  title={
                    <Space>
                      <span>纠纷ID: {dispute.id}</span>
                      {getStatusTag(dispute.status)}
                    </Space>
                  }
                  description={
                    <div>
                      <div>订单ID: {dispute.orderId}</div>
                      <div>原因: {dispute.reason}</div>
                      <div>发起时间: {dayjs(dispute.createdAt).format('YYYY-MM-DD HH:mm:ss')}</div>
                    </div>
                  }
                />
              </List.Item>
            )}
          />
        ) : (
          <Empty description="暂无待处理的纠纷" />
        )}
      </Card>
    </div>
  )
}

export default DisputeManagePage