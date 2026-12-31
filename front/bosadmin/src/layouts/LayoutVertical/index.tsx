import { Layout } from 'antd'
import { useAppSelector } from '@/hooks/store'
import Logo from '../components/Logo'
import LayoutMenu from '../components/Menu'
import LayoutMain from '../components/Main'
import ToolBarLeft from '../components/Header/ToolBarLeft'
import ToolBarRight from '../components/Header/ToolBarRight'

const { Header, Sider } = Layout

export default function LayoutVertical() {
  const isCollapse = useAppSelector((state) => state.global.isCollapse)

  return (
    <section className="layout-vertical">
      <Sider width={210} collapsed={isCollapse}>
        <Logo collapsed={isCollapse} />
        <LayoutMenu mode="inline" />
      </Sider>
      <Layout>
        <Header>
          <ToolBarLeft />
          <ToolBarRight />
        </Header>
        <LayoutMain />
      </Layout>
    </section>
  )
}
