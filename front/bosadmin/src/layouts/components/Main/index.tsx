import { Layout } from 'antd'
import { Outlet } from 'react-router-dom'
import LayoutFooter from '../Footer'

const { Content } = Layout

export default function LayoutMain() {
  return (
    <>
      <Content className="layout-content">
        <Outlet />
      </Content>
      <LayoutFooter />
    </>
  )
}
