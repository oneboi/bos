import { useState } from 'react'
import { App, Button, Checkbox, Form, Input, Typography } from 'antd'
import { LockOutlined, SafetyCertificateOutlined, UserOutlined } from '@ant-design/icons'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAppDispatch, useAppSelector } from '@/hooks/store'
import { login } from '@/store/slices/authSlice'
import type { LoginParams } from '@/types/user'
import './index.css'

const { Title, Text } = Typography

export default function Login() {
  const token = useAppSelector((state) => state.auth.token)
  const loading = useAppSelector((state) => state.auth.loading)
  const dispatch = useAppDispatch()
  const navigate = useNavigate()
  const { message } = App.useApp()
  const [remember, setRemember] = useState(true)

  if (token) {
    return <Navigate to="/" replace />
  }

  const handleFinish = async (values: LoginParams) => {
    try {
      await dispatch(login(values)).unwrap()
      message.success('登录成功')
      navigate('/', { replace: true })
    } catch (err) {
      message.error(err instanceof Error ? err.message : '登录失败')
    }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-brand">
          <div className="login-brand-badge">
            <SafetyCertificateOutlined />
          </div>
          <Title level={2} className="login-brand-title">
            bosadmin
          </Title>
          <Text className="login-brand-desc">
            高效、安全、简洁的后台管理系统
          </Text>
          <ul className="login-brand-list">
            <li>统一权限与账号管理</li>
            <li>实时数据可视化看板</li>
            <li>灵活可扩展的业务模块</li>
          </ul>
        </div>

        <div className="login-panel">
          <Title level={3} className="login-title">
            欢迎登录
          </Title>
          <Text className="login-subtitle">请输入账号信息以继续</Text>

          <Form<LoginParams>
            className="login-form"
            layout="vertical"
            size="large"
            initialValues={{ userName: 'admin', passWord: '123456' }}
            onFinish={handleFinish}
            requiredMark={false}
          >
            <Form.Item
              name="userName"
              label="用户名"
              rules={[{ required: true, message: '请输入用户名' }]}
            >
              <Input prefix={<UserOutlined />} placeholder="admin" autoComplete="username" />
            </Form.Item>

            <Form.Item
              name="passWord"
              label="密码"
              rules={[
                { required: true, message: '请输入密码' },
                { min: 6, message: '密码长度不能少于 6 位' },
              ]}
            >
              <Input.Password
                prefix={<LockOutlined />}
                placeholder="123456"
                autoComplete="current-password"
              />
            </Form.Item>

            <div className="login-options">
              <Checkbox checked={remember} onChange={(e) => setRemember(e.target.checked)}>
                记住我
              </Checkbox>
              <a href="#forgot" onClick={(e) => e.preventDefault()}>
                忘记密码？
              </a>
            </div>

            <Form.Item className="login-submit">
              <Button type="primary" htmlType="submit" block loading={loading}>
                登录
              </Button>
            </Form.Item>
          </Form>
        </div>
      </div>
    </div>
  )
}
