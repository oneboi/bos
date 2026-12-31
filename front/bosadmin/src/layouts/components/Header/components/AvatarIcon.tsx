import { App, Avatar, Dropdown, type MenuProps } from 'antd'
import {
  ExclamationCircleOutlined,
  HomeOutlined,
  LoginOutlined,
  UserOutlined,
} from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { useAppDispatch, useAppSelector } from '@/hooks/store'
import { logout } from '@/store/slices/authSlice'
import { APP_HOME_URL, LOGIN_URL } from '@/config'

export default function AvatarIcon() {
  const navigate = useNavigate()
  const dispatch = useAppDispatch()
  const userInfo = useAppSelector((state) => state.auth.userInfo)
  const { modal, message } = App.useApp()

  const handleLogout = () => {
    modal.confirm({
      title: '温馨提示',
      icon: <ExclamationCircleOutlined />,
      content: '是否确认退出登录？',
      okText: '确认',
      cancelText: '取消',
      onOk: () => {
        dispatch(logout())
        navigate(LOGIN_URL, { replace: true })
        message.success('退出登录成功')
      },
    })
  }

  const items: MenuProps['items'] = [
    {
      key: 'home',
      icon: <HomeOutlined />,
      label: '首页',
      onClick: () => navigate(APP_HOME_URL),
    },
    { type: 'divider' },
    {
      key: 'logout',
      icon: <LoginOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ]

  return (
    <Dropdown menu={{ items }} trigger={['click']} placement="bottomRight" arrow>
      <div className="avatar-box">
        <span className="username">{userInfo?.userName ?? 'admin'}</span>
        <Avatar size={34} icon={<UserOutlined />} className="avatar" />
      </div>
    </Dropdown>
  )
}
