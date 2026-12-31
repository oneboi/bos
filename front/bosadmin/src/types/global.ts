export type LayoutType = 'vertical' | 'classic' | 'transverse' | 'columns'

export interface GlobalState {
  socketStatus: boolean
  sessionId: string
  layout: LayoutType
  primary: string
  isDark: boolean
  isGrey: boolean
  isWeak: boolean
  compactAlgorithm: boolean
  borderRadius: number
  menuSplit: boolean
  siderInverted: boolean
  headerInverted: boolean
  isCollapse: boolean
  accordion: boolean
  watermark: boolean
  breadcrumb: boolean
  footer: boolean
  themeDrawerVisible: boolean
}
