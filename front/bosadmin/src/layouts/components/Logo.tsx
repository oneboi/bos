import { SafetyCertificateFilled } from '@ant-design/icons'
import { APP_TITLE } from '@/config'

interface LogoProps {
  collapsed?: boolean
}

export default function Logo({ collapsed }: LogoProps) {
  return (
    <div className="logo">
      <SafetyCertificateFilled className="logo-img" />
      {!collapsed && <span className="logo-text">{APP_TITLE}</span>}
    </div>
  )
}
