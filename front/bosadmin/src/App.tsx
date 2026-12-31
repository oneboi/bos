import { useEffect } from 'react'
import { ConfigProvider, App as AntdApp, theme } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import { RouterProvider } from 'react-router-dom'
import { useAppSelector } from '@/hooks/store'
import useTheme from '@/hooks/useTheme'
import { ReconnectingWebSocket } from '@/utils/webSocket'
import { router } from '@/router'

// 主题应用组件
function ThemeApplier() {
  // 调用自定义的 useTheme 钩子函数来应用主题设置
  useTheme()
  return null
}

export default function App() {
  // 从 Redux store 中获取全局状态，包括主题颜色、暗黑模式、紧凑算法、边框半径和用户令牌
  const primary = useAppSelector((state) => state.global.primary)
  // 获取当前主题是否为暗黑模式
  const isDark = useAppSelector((state) => state.global.isDark)
  // 获取当前是否启用紧凑算法
  const compactAlgorithm = useAppSelector((state) => state.global.compactAlgorithm)
  // 获取当前的边框半径设置
  const borderRadius = useAppSelector((state) => state.global.borderRadius)
  // 获取当前用户的身份验证令牌
  const token = useAppSelector((state) => state.auth.token)
  // 使用 useEffect 钩子函数来管理 WebSocket 连接的生命周期
  useEffect(() => {
    // 获取 ReconnectingWebSocket 的单例实例
    const ws = ReconnectingWebSocket.getInstance()
    // 在组件挂载时关闭现有的 WebSocket 连接，以确保不会有多个连接同时存在
    ws.close()
    // 如果存在有效的令牌，则创建 WebSocket 连接
    if (token && token.trim()) {
      // 调用 createWebSocket 方法来创建 WebSocket 连接，并传入令牌作为参数
      ws.createWebSocket(token)
    }
    // 在组件卸载时关闭 WebSocket 连接，以释放资源
    return () => {
      ws.close()
    }
    // 依赖项数组中包含 token，当 token 发生变化时，useEffect 会重新执行，从而管理 WebSocket 连接的创建和关闭
  }, [token])
  
  // 定义一个函数来根据当前主题设置返回相应的算法列表
  const algorithm = () => {
    const list = isDark ? [theme.darkAlgorithm] : [theme.defaultAlgorithm]
    if (compactAlgorithm) list.push(theme.compactAlgorithm)
    return list
  }

  return (
    // 使用 Ant Design 的 ConfigProvider 组件来提供全局配置，包括语言包和主题设置
    <ConfigProvider
      locale={zhCN}
      theme={{
        token: { colorPrimary: primary, borderRadius },
        algorithm: algorithm(),
      }}
    >
      {/* 使用 AntdApp 组件来应用主题设置，并渲染路由提供器 */}
      <AntdApp>
        {/* 使用 ThemeApplier 组件来应用主题设置 */}
        <ThemeApplier />
        {/* 使用 RouterProvider 组件来提供路由配置，并渲染应用的路由 */}
        <RouterProvider router={router} />
      </AntdApp>
    </ConfigProvider>
  )
}
