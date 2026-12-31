import { Badge, Tooltip } from 'antd'
import { useAppSelector } from '@/hooks/store'
import ThemeSetting from './components/ThemeSetting'
import Fullscreen from './components/Fullscreen'
import AvatarIcon from './components/AvatarIcon'

export default function ToolBarRight() {
  const socketStatus = useAppSelector((state) => state.global.socketStatus)

  return (
    <div className="tool-bar-ri">
      <div className="header-icon">
        <Tooltip title={socketStatus ? 'WebSocket 已连接' : 'WebSocket 未连接'}>
          <span className={`ws-status ${socketStatus ? 'ws-status-online' : 'ws-status-offline'}`}>
            <Badge status={socketStatus ? 'success' : 'error'} />
            {socketStatus ? '已连接' : '未连接'}
          </span>
        </Tooltip>
        <ThemeSetting />
        <Fullscreen />
      </div>
      <AvatarIcon />
    </div>
  )
}
