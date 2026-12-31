import { Layout } from 'antd'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAppSelector } from '@/hooks/store'
import { getFirstLeafPath, getFirstLevelMenu, menuList } from '@/config/menu'
import LayoutMenu from '../components/Menu'
import LayoutMain from '../components/Main'
import ToolBarLeft from '../components/Header/ToolBarLeft'
import ToolBarRight from '../components/Header/ToolBarRight'

const { Header, Sider } = Layout

export default function LayoutColumns() {
  const { pathname } = useLocation()
  const navigate = useNavigate()
  const isCollapse = useAppSelector((state) => state.global.isCollapse)
  const activeFirst = getFirstLevelMenu(pathname)
  const subMenuList = activeFirst?.children ?? []

  return (
    <section className="layout-columns">
      <div className="sider-split">
        <div className="menu-list">
          {menuList.map((item) => (
            <div
              key={item.key}
              className={`menu-item ${activeFirst?.key === item.key ? 'menu-active' : ''}`}
              onClick={() => navigate(getFirstLeafPath(item))}
            >
              <span className="menu-icon">{item.icon}</span>
              <span className="title sle">{item.label}</span>
            </div>
          ))}
        </div>
      </div>
      <Sider width={210} collapsed={isCollapse} className={`${!subMenuList.length ? 'not-sider' : ''}`}>
        {subMenuList.length ? <LayoutMenu mode="inline" menuList={subMenuList} /> : null}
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
