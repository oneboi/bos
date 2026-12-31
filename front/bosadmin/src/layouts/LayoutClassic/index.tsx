import { Layout } from 'antd'
import { useLocation } from 'react-router-dom'
import { useAppSelector } from '@/hooks/store'
import { getFirstLevelMenu } from '@/config/menu'
import Logo from '../components/Logo'
import LayoutMenu from '../components/Menu'
import LayoutMain from '../components/Main'
import ToolBarLeft from '../components/Header/ToolBarLeft'
import ToolBarRight from '../components/Header/ToolBarRight'

const { Header, Sider } = Layout

export default function LayoutClassic() {
  const { pathname } = useLocation()
  const isCollapse = useAppSelector((state) => state.global.isCollapse)
  const menuSplit = useAppSelector((state) => state.global.menuSplit)

  const firstLevel = getFirstLevelMenu(pathname)
  const subMenuList = firstLevel?.children ?? []

  return (
    <section className="layout-classic">
      <Header>
        <div className="header-lf">
          <Logo />
          {menuSplit ? <LayoutMenu mode="horizontal" menuSplit /> : <ToolBarLeft />}
        </div>
        <ToolBarRight />
      </Header>
      <div className="classic-content">
        <Sider
          width={210}
          collapsed={isCollapse}
          className={`${menuSplit && !subMenuList.length ? 'not-sider' : ''}`}
        >
          {menuSplit ? (
            subMenuList.length ? (
              <LayoutMenu mode="inline" menuList={subMenuList} />
            ) : null
          ) : (
            <LayoutMenu mode="inline" />
          )}
        </Sider>
        <div className="classic-main">
          <LayoutMain />
        </div>
      </div>
    </section>
  )
}
