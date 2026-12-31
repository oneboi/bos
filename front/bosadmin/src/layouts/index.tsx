import { Watermark } from 'antd'
import { Navigate } from 'react-router-dom'
import { useAppSelector } from '@/hooks/store'
import LayoutVertical from './LayoutVertical'
import LayoutClassic from './LayoutClassic'
import LayoutTransverse from './LayoutTransverse'
import LayoutColumns from './LayoutColumns'
import ThemeDrawer from './components/ThemeDrawer'
import { APP_TITLE, LOGIN_URL } from '@/config'
import './index.css'

const layoutMap = {
  vertical: LayoutVertical,
  classic: LayoutClassic,
  transverse: LayoutTransverse,
  columns: LayoutColumns,
}

export default function LayoutIndex() {
  const token = useAppSelector((state) => state.auth.token)
  const layout = useAppSelector((state) => state.global.layout)
  const watermark = useAppSelector((state) => state.global.watermark)

  if (!token) {
    return <Navigate to={LOGIN_URL} replace />
  }

  const LayoutComponent = layoutMap[layout]

  return (
    <Watermark className="watermark-content" zIndex={1001} content={watermark ? [APP_TITLE] : []}>
      <LayoutComponent />
      <ThemeDrawer />
    </Watermark>
  )
}
