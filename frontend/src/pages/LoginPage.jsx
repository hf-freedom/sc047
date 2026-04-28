import React, { useEffect } from 'react'
import { Card, List, Avatar, Button, Spin, Empty, Tag } from 'antd'
import { useNavigate } from 'react-router-dom'
import { useApp } from '../contexts/AppContext'
import { UserOutlined } from '@ant-design/icons'

const LoginPage = () => {
  const { users, loading, login, loadUsers } = useApp()
  const navigate = useNavigate()

  useEffect(() => {
    loadUsers()
  }, [])

  const handleLogin = (user) => {
    login(user)
    navigate('/')
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '100px' }}>
        <Spin size="large" />
      </div>
    )
  }

  return (
    <div className="login-card">
      <Card title="选择用户登录" bordered={false}>
        <p style={{ marginBottom: 16, color: '#666' }}>
          请选择一个测试用户进行登录：
        </p>
        {users && users.length > 0 ? (
          <List
            dataSource={users}
            renderItem={(user) => (
              <List.Item
                actions={[
                  <Button type="primary" onClick={() => handleLogin(user)}>
                    登录
                  </Button>,
                ]}
              >
                <List.Item.Meta
                  avatar={<Avatar src={user.avatar} icon={<UserOutlined />} />}
                  title={
                    <span>
                      {user.nickname}
                      <Tag style={{ marginLeft: 8 }} color={user.username.includes('seller') ? 'orange' : 'blue'}>
                        {user.username.includes('seller') ? '卖家' : '买家'}
                      </Tag>
                    </span>
                  }
                  description={
                    <span>
                      用户名: {user.username} | 余额: ¥{user.balance?.toFixed(2)}
                    </span>
                  }
                />
              </List.Item>
            )}
          />
        ) : (
          <Empty description="暂无用户数据，请确保后端服务已启动" />
        )}
      </Card>
    </div>
  )
}

export default LoginPage