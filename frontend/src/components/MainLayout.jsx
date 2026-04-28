import React from 'react'
import { Layout, Menu, Avatar, Dropdown, Button, Tag } from 'antd'
import { useNavigate, useLocation } from 'react-router-dom'
import {
  ShoppingOutlined,
  ShopOutlined,
  HistoryOutlined,
  SafetyCertificateOutlined,
  WalletOutlined,
  LogoutOutlined,
  UserOutlined,
} from '@ant-design/icons'
import { useApp } from '../contexts/AppContext'

const { Header, Sider } = Layout

const MainLayout = ({ children }) => {
  const { currentUser, logout } = useApp()
  const navigate = useNavigate()
  const location = useLocation()

  const menuItems = [
    {
      key: '/products',
      icon: <ShoppingOutlined />,
      label: '商品列表',
      onClick: () => navigate('/products'),
    },
    {
      key: '/create-product',
      icon: <ShopOutlined />,
      label: '发布商品',
      onClick: () => navigate('/create-product'),
    },
    {
      key: '/buyer-orders',
      icon: <HistoryOutlined />,
      label: '我买的',
      onClick: () => navigate('/buyer-orders'),
    },
    {
      key: '/seller-orders',
      icon: <ShopOutlined />,
      label: '我卖的',
      onClick: () => navigate('/seller-orders'),
    },
    {
      key: '/disputes',
      icon: <SafetyCertificateOutlined />,
      label: '纠纷管理',
      onClick: () => navigate('/disputes'),
    },
    {
      key: '/flows',
      icon: <WalletOutlined />,
      label: '资金流水',
      onClick: () => navigate('/flows'),
    },
  ]

  const userMenuItems = [
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: () => {
        logout()
        navigate('/login')
      },
    },
  ]

  return (
    <Layout className="main-layout">
      <Header style={{ display: 'flex', alignItems: 'center', background: '#001529' }}>
        <div
          style={{
            color: 'white',
            fontSize: 20,
            fontWeight: 'bold',
            marginRight: 24,
          }}
        >
          二手交易平台
        </div>
        <div style={{ flex: 1 }} />
        {currentUser && (
          <div className="header-user-info">
            <div style={{ color: 'white' }}>
              <Tag color="blue">余额: ¥{currentUser.balance?.toFixed(2) || '0.00'}</Tag>
            </div>
            <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
              <div style={{ display: 'flex', alignItems: 'center', cursor: 'pointer', color: 'white' }}>
                <Avatar size={32} icon={<UserOutlined />} src={currentUser.avatar} />
                <span style={{ marginLeft: 8 }}>{currentUser.nickname}</span>
              </div>
            </Dropdown>
          </div>
        )}
      </Header>
      <Layout>
        <Sider width={200} theme="light">
          <Menu
            mode="inline"
            selectedKeys={[location.pathname]}
            style={{ height: '100%', borderRight: 0 }}
            items={menuItems}
          />
        </Sider>
        <Layout style={{ padding: '0 24px 24px' }}>
          {children}
        </Layout>
      </Layout>
    </Layout>
  )
}

export default MainLayout