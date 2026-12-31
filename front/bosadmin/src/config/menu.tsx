import type { ReactNode } from 'react'
import {
  ApiOutlined,
  ApartmentOutlined,
  DashboardOutlined,
  InfoCircleOutlined,
  SettingOutlined,
  TeamOutlined,
  UserOutlined,
} from '@ant-design/icons'

export interface MenuConfigItem {
  key: string
  label: string
  icon?: ReactNode
  children?: MenuConfigItem[]
}

export const menuList: MenuConfigItem[] = [
  {
    key: '/dashboard',
    label: '首页',
    icon: <DashboardOutlined />,
  },
  {
    key: '/system',
    label: '系统管理',
    icon: <SettingOutlined />,
    children: [
      {
        key: '/system/user',
        label: '用户管理',
        icon: <UserOutlined />,
      },
      {
        key: '/system/role',
        label: '角色管理',
        icon: <TeamOutlined />,
      },
    ],
  },
  {
    key: '/process',
    label: '流程管理',
    icon: <ApartmentOutlined />,
    children: [
      {
        key: '/process/open-api',
        label: '开放接口',
        icon: <ApiOutlined />,
      },
    ],
  },
  {
    key: '/about',
    label: '关于',
    icon: <InfoCircleOutlined />,
  },
]

export function getFirstLevelMenu(pathname: string): MenuConfigItem | undefined {
  return menuList.find(
    (item) => pathname === item.key || pathname.startsWith(`${item.key}/`),
  )
}

export function getFirstLeafPath(item: MenuConfigItem): string {
  if (item.children?.length) return getFirstLeafPath(item.children[0])
  return item.key
}

export function getOpenKeys(pathname: string): string[] {
  const first = getFirstLevelMenu(pathname)
  if (first?.children?.length) return [first.key]
  return []
}

export interface BreadcrumbItem {
  title: string
  path?: string
}

export function getBreadcrumbItems(pathname: string): BreadcrumbItem[] {
  const first = getFirstLevelMenu(pathname)
  if (!first) return []
  if (pathname === first.key) return [{ title: first.label }]

  const items: BreadcrumbItem[] = [{ title: '首页', path: '/dashboard' }, { title: first.label }]
  const child = first.children?.find((item) => pathname === item.key)
  if (child) {
    items.push({ title: child.label })
  }
  return items
}
