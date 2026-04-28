import React, { useState } from 'react'
import { Card, Form, Input, InputNumber, Select, Switch, Button, message, Space } from 'antd'
import { useNavigate } from 'react-router-dom'
import { productApi } from '../utils/api'
import { useApp } from '../contexts/AppContext'
import { SaveOutlined } from '@ant-design/icons'

const { TextArea } = Input

const conditionOptions = [
  { value: 'NEW', label: '全新' },
  { value: 'LIKE_NEW', label: '几乎全新' },
  { value: 'EXCELLENT', label: '9成新' },
  { value: 'GOOD', label: '8成新' },
  { value: 'FAIR', label: '一般' },
  { value: 'POOR', label: '较差' },
]

const categoryOptions = [
  { value: '手机数码', label: '手机数码' },
  { value: '笔记本电脑', label: '笔记本电脑' },
  { value: '台式电脑', label: '台式电脑' },
  { value: '耳机音响', label: '耳机音响' },
  { value: '游戏设备', label: '游戏设备' },
  { value: '家电', label: '家电' },
  { value: '家居', label: '家居' },
  { value: '其他', label: '其他' },
]

const CreateProductPage = () => {
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()
  const { currentUser } = useApp()

  const onFinish = async (values) => {
    try {
      setLoading(true)
      
      const imageUrls = values.imageUrls
        ? values.imageUrls.split(',').map(u => u.trim()).filter(u => u)
        : []
      
      const productData = {
        sellerId: currentUser.id,
        title: values.title,
        description: values.description,
        images: imageUrls,
        price: values.price,
        condition: values.condition,
        brand: values.brand,
        model: values.model,
        category: values.category,
        needInspection: values.needInspection,
        quantity: values.quantity || 1,
      }
      
      await productApi.create(productData)
      message.success('商品发布成功！')
      navigate('/seller-orders')
    } catch (error) {
      console.error('发布商品失败:', error)
      message.error(error.message || '发布失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <Card title="发布商品">
      <Form
        form={form}
        layout="vertical"
        onFinish={onFinish}
        initialValues={{
          needInspection: true,
          quantity: 1,
        }}
        style={{ maxWidth: 800 }}
      >
        <Form.Item
          name="title"
          label="商品标题"
          rules={[{ required: true, message: '请输入商品标题' }]}
        >
          <Input placeholder="例如：iPhone 13 Pro Max 256GB 远峰蓝色" />
        </Form.Item>

        <Form.Item name="description" label="商品描述">
          <TextArea rows={4} placeholder="详细描述商品情况" />
        </Form.Item>

        <Form.Item name="imageUrls" label="商品图片（多个图片用英文逗号分隔）">
          <TextArea
            rows={2}
            placeholder="例如：https://example.com/img1.jpg,https://example.com/img2.jpg"
          />
        </Form.Item>

        <Form.Item
          name="price"
          label="商品价格"
          rules={[{ required: true, message: '请输入价格' }]}
        >
          <InputNumber
            min={0.01}
            step={0.01}
            precision={2}
            style={{ width: 200 }}
            placeholder="¥"
            addonBefore="¥"
          />
        </Form.Item>

        <Form.Item
          name="condition"
          label="商品成色"
          rules={[{ required: true, message: '请选择成色' }]}
        >
          <Select options={conditionOptions} placeholder="请选择成色" style={{ width: 200 }} />
        </Form.Item>

        <Form.Item name="brand" label="品牌">
          <Input placeholder="例如：Apple" style={{ width: 300 }} />
        </Form.Item>

        <Form.Item name="model" label="型号">
          <Input placeholder="例如：iPhone 13 Pro Max" style={{ width: 300 }} />
        </Form.Item>

        <Form.Item name="category" label="分类">
          <Select options={categoryOptions} placeholder="请选择分类" style={{ width: 200 }} />
        </Form.Item>

        <Form.Item name="needInspection" label="是否需要平台验机" valuePropName="checked">
          <Switch checkedChildren="需要" unCheckedChildren="不需要" />
        </Form.Item>

        <Form.Item name="quantity" label="库存数量">
          <InputNumber min={1} style={{ width: 150 }} />
        </Form.Item>

        <Form.Item>
          <Space>
            <Button type="primary" htmlType="submit" loading={loading} icon={<SaveOutlined />}>
              发布商品
            </Button>
            <Button onClick={() => navigate(-1)}>取消</Button>
          </Space>
        </Form.Item>
      </Form>
    </Card>
  )
}

export default CreateProductPage