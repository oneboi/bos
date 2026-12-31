import { useEffect, useMemo, useState } from 'react'
import { Menu, type MenuProps } from 'antd'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAppSelector } from '@/hooks/store'
import {
  getFirstLeafPath,
  getFirstLevelMenu,
  getOpenKeys,
  menuList,
  type MenuConfigItem,
} from '@/config/menu'

interface LayoutMenuProps {
  mode: MenuProps['mode']
  menuList?: MenuConfigItem[]
  menuSplit?: boolean
}

function toAntdItems(list: MenuConfigItem[]): MenuProps['items'] {
  return list.map((item) => ({
    key: item.key,
    icon: item.icon,
    label: item.label,
    children: item.children?.length ? toAntdItems(item.children) : undefined,
  }))
}

export default function LayoutMenu({ mode, menuList: customList, menuSplit }: LayoutMenuProps) {
  const { pathname } = useLocation()
  const navigate = useNavigate()
  const layout = useAppSelector((state) => state.global.layout)
  const isDark = useAppSelector((state) => state.global.isDark)
  const accordion = useAppSelector((state) => state.global.accordion)
  const isCollapse = useAppSelector((state) => state.global.isCollapse)
  const siderInverted = useAppSelector((state) => state.global.siderInverted)
  const headerInverted = useAppSelector((state) => state.global.headerInverted)

  const list = customList ?? menuList
  const items = useMemo(() => toAntdItems(list), [list])

  const [openKeys, setOpenKeys] = useState<string[]>([])

  useEffect(() => {
    if (menuSplit || !accordion) return
    const timer = window.setTimeout(() => {
      if (!isCollapse) setOpenKeys(getOpenKeys(pathname))
    }, 0)
    return () => window.clearTimeout(timer)
  }, [pathname, isCollapse, accordion, menuSplit])

  const selectedKeys = useMemo(() => {
    if (menuSplit) {
      const first = getFirstLevelMenu(pathname)
      return first ? [first.key] : [pathname]
    }
    return [pathname]
  }, [pathname, menuSplit])

  const isTransverseLayout = layout === 'transverse'
  const isClassicSplit = layout === 'classic' && menuSplit

  const isDarkTheme = useMemo(() => {
    if (isDark) return true
    if (headerInverted && isTransverseLayout) return true
    if (headerInverted && isClassicSplit) return true
    if (siderInverted && !isTransverseLayout && !isClassicSplit) return true
    return false
  }, [isDark, headerInverted, siderInverted, isTransverseLayout, isClassicSplit])

  const handleClick: MenuProps['onClick'] = ({ key }) => {
    const findItem = (items: MenuConfigItem[], target: string): MenuConfigItem | undefined => {
      for (const item of items) {
        if (item.key === target) return item
        if (item.children) {
          const found = findItem(item.children, target)
          if (found) return found
        }
      }
      return undefined
    }
    const item = findItem(list, key)
    if (!item) return
    navigate(getFirstLeafPath(item))
  }

  const onOpenChange: MenuProps['onOpenChange'] = (keys) => {
    if (!accordion) return setOpenKeys(keys)
    if (keys.length === 0 || keys.length === 1) return setOpenKeys(keys)
    const latestOpenKey = keys[keys.length - 1]
    if (latestOpenKey.includes(keys[0])) return setOpenKeys(keys)
    setOpenKeys([latestOpenKey])
  }

  return (
    <Menu
      theme={isDarkTheme ? 'dark' : 'light'}
      mode={mode}
      items={items}
      selectedKeys={selectedKeys}
      onClick={handleClick}
      {...(!isTransverseLayout && mode === 'inline' && accordion && { openKeys, onOpenChange })}
    />
  )
}
