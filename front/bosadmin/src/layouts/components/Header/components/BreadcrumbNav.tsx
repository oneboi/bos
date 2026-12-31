import { useMemo } from 'react'
import { Breadcrumb } from 'antd'
import { Link, useLocation } from 'react-router-dom'
import { useAppSelector } from '@/hooks/store'
import { getBreadcrumbItems } from '@/config/menu'

export default function BreadcrumbNav() {
  const { pathname } = useLocation()
  const breadcrumb = useAppSelector((state) => state.global.breadcrumb)

  const items = useMemo(() => {
    const list = getBreadcrumbItems(pathname)
    return list.map((item, index) => {
      const isLast = index === list.length - 1
      return {
        title: !isLast && item.path ? <Link to={item.path}>{item.title}</Link> : item.title,
      }
    })
  }, [pathname])

  if (!breadcrumb || !items.length) return null
  return <Breadcrumb items={items} />
}
