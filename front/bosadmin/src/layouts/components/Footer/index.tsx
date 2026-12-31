import { Layout } from 'antd'
import { useAppSelector } from '@/hooks/store'
import { APP_TITLE } from '@/config'

const { Footer } = Layout

export default function LayoutFooter() {
  const footer = useAppSelector((state) => state.global.footer)

  if (!footer) return null

  return (
    <Footer className="layout-footer">
      2026 © {APP_TITLE} · React + Vite + TypeScript + Axios + Redux
    </Footer>
  )
}
