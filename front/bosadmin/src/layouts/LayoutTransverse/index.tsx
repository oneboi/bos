import { Layout } from 'antd'
import Logo from '../components/Logo'
import LayoutMenu from '../components/Menu'
import LayoutMain from '../components/Main'
import ToolBarRight from '../components/Header/ToolBarRight'

const { Header } = Layout

export default function LayoutTransverse() {
  return (
    <section className="layout-transverse">
      <Header>
        <Logo />
        <LayoutMenu mode="horizontal" />
        <ToolBarRight />
      </Header>
      <Layout>
        <LayoutMain />
      </Layout>
    </section>
  )
}
