import { useEffect } from 'react'
import { theme } from 'antd'
import { useAppSelector } from '@/hooks/store'
import { setStyleProperty, getLightColor, getDarkColor } from '@/utils/theme'
import globalTheme from '@/styles/theme/global'
import siderTheme from '@/styles/theme/sider'
import headerTheme from '@/styles/theme/header'

type ThemeType = 'light' | 'inverted' | 'dark'

export default function useTheme() {
  const { token } = theme.useToken()
  const isDark = useAppSelector((state) => state.global.isDark)
  const primary = useAppSelector((state) => state.global.primary)
  const isGrey = useAppSelector((state) => state.global.isGrey)
  const isWeak = useAppSelector((state) => state.global.isWeak)
  const siderInverted = useAppSelector((state) => state.global.siderInverted)
  const headerInverted = useAppSelector((state) => state.global.headerInverted)

  useEffect(() => {
    document.documentElement.setAttribute('class', isDark ? 'dark' : '')
  }, [isDark])

  useEffect(() => {
    const type: ThemeType = isDark ? 'dark' : 'light'
    Object.entries(globalTheme[type]).forEach(([key, val]) => setStyleProperty(key, val))
    Object.entries(token).forEach(([key, val]) => {
      if (typeof val === 'string' || typeof val === 'number') {
        setStyleProperty(`--hooks-${key}`, String(val))
      }
    })
    for (let i = 1; i <= 9; i++) {
      setStyleProperty(
        `--hooks-colorPrimary${i}`,
        isDark ? getDarkColor(primary, i / 10) : getLightColor(primary, i / 10),
      )
    }
  }, [token, primary, isDark])

  useEffect(() => {
    const html = document.documentElement
    html.style.filter = isWeak ? 'invert(80%)' : isGrey ? 'grayscale(1)' : ''
  }, [isGrey, isWeak])

  useEffect(() => {
    const type: ThemeType = isDark ? 'dark' : siderInverted ? 'inverted' : 'light'
    Object.entries(siderTheme[type]).forEach(([key, val]) => setStyleProperty(key, val))
  }, [isDark, siderInverted])

  useEffect(() => {
    const type: ThemeType = isDark ? 'dark' : headerInverted ? 'inverted' : 'light'
    Object.entries(headerTheme[type]).forEach(([key, val]) => setStyleProperty(key, val))
  }, [isDark, headerInverted])
}
