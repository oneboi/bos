import {
  CheckCircleFilled,
  FireOutlined,
  LayoutOutlined,
  SettingOutlined,
} from '@ant-design/icons'
import {
  ColorPicker,
  Divider,
  Drawer,
  InputNumber,
  Switch,
  Tooltip,
} from 'antd'
import { useAppDispatch, useAppSelector } from '@/hooks/store'
import { setGlobalState } from '@/store/slices/globalSlice'
import type { GlobalState, LayoutType } from '@/types/global'

const presetColors = [
  '#2563EB',
  '#1677FF',
  '#00B96B',
  '#E0282E',
  '#DAA96E',
  '#0C819F',
  '#409EFF',
  '#FF5C93',
  '#E74C3C',
  '#27AE60',
  '#FD726D',
  '#F39C12',
  '#9B59B6',
]

const layoutOptions: { key: LayoutType; title: string }[] = [
  { key: 'vertical', title: '纵向' },
  { key: 'classic', title: '经典' },
  { key: 'transverse', title: '横向' },
  { key: 'columns', title: '分栏' },
]

export default function ThemeDrawer() {
  const dispatch = useAppDispatch()
  const global = useAppSelector((state) => state.global)

  const set = <K extends keyof GlobalState>(key: K, value: GlobalState[K]) => {
    dispatch(setGlobalState({ key, value }))
  }

  return (
    <Drawer
      title="主题配置"
      width={290}
      zIndex={999}
      closable={false}
      maskClosable
      open={global.themeDrawerVisible}
      className="theme-drawer"
      onClose={() => set('themeDrawerVisible', false)}
    >
      <Divider className="divider">
        <LayoutOutlined />
        布局样式
      </Divider>
      <div className="layout-box">
        {layoutOptions.map((option) => (
          <Tooltip key={option.key} placement="top" title={option.title} arrow mouseEnterDelay={0.2}>
            <div
              className={`layout-item layout-${option.key} ${
                global.layout === option.key ? 'layout-active' : ''
              }`}
              onClick={() => set('layout', option.key)}
            >
              <div className="layout-dark" />
              {option.key !== 'transverse' && option.key !== 'columns' && (
                <div className="layout-container">
                  <div className="layout-light" />
                  <div className="layout-content" />
                </div>
              )}
              {option.key === 'transverse' && <div className="layout-content" />}
              {option.key === 'columns' && (
                <>
                  <div className="layout-light" />
                  <div className="layout-content" />
                </>
              )}
              {global.layout === option.key && <CheckCircleFilled />}
            </div>
          </Tooltip>
        ))}
      </div>
      <div className="theme-item">
        <span>
          菜单分割
          <Tooltip title="经典模式下生效">
            <span className="tip-icon">?</span>
          </Tooltip>
        </span>
        <Switch
          disabled={global.layout !== 'classic'}
          checked={global.menuSplit}
          onChange={(value) => set('menuSplit', value)}
        />
      </div>
      <div className="theme-item">
        <span>侧边栏反转色</span>
        <Switch
          checked={global.siderInverted}
          onChange={(value) => set('siderInverted', value)}
        />
      </div>
      <div className="theme-item mb35">
        <span>头部反转色</span>
        <Switch
          checked={global.headerInverted}
          onChange={(value) => set('headerInverted', value)}
        />
      </div>

      <Divider className="divider">
        <FireOutlined />
        全局主题
      </Divider>
      <div className="theme-item">
        <span>主题颜色</span>
        <ColorPicker
          value={global.primary}
          presets={[{ label: '推荐', colors: presetColors }]}
          onChangeComplete={(color) => set('primary', color.toHexString().toUpperCase())}
        >
          <label className="primary" style={{ background: global.primary }} />
        </ColorPicker>
      </div>
      <div className="theme-item">
        <span>暗黑模式</span>
        <Switch checked={global.isDark} onChange={(value) => set('isDark', value)} />
      </div>
      <div className="theme-item">
        <span>灰色模式</span>
        <Switch
          checked={global.isGrey}
          onChange={(value) => {
            if (global.isWeak) set('isWeak', false)
            set('isGrey', value)
          }}
        />
      </div>
      <div className="theme-item">
        <span>色弱模式</span>
        <Switch
          checked={global.isWeak}
          onChange={(value) => {
            if (global.isGrey) set('isGrey', false)
            set('isWeak', value)
          }}
        />
      </div>
      <div className="theme-item">
        <span>紧凑主题</span>
        <Switch
          checked={global.compactAlgorithm}
          onChange={(value) => set('compactAlgorithm', value)}
        />
      </div>
      <div className="theme-item mb35">
        <span>圆角大小</span>
        <InputNumber
          min={1}
          max={20}
          style={{ width: 80 }}
          value={global.borderRadius}
          formatter={(value) => `${value}px`}
          parser={(value) => Number((value ?? '').replace('px', '')) || 6}
          onChange={(value) => set('borderRadius', value ?? 6)}
        />
      </div>

      <Divider className="divider">
        <SettingOutlined />
        界面设置
      </Divider>
      <div className="theme-item">
        <span>菜单折叠</span>
        <Switch checked={global.isCollapse} onChange={(value) => set('isCollapse', value)} />
      </div>
      <div className="theme-item">
        <span>菜单手风琴</span>
        <Switch checked={global.accordion} onChange={(value) => set('accordion', value)} />
      </div>
      <div className="theme-item">
        <span>水印</span>
        <Switch checked={global.watermark} onChange={(value) => set('watermark', value)} />
      </div>
      <div className="theme-item">
        <span>面包屑</span>
        <Switch checked={global.breadcrumb} onChange={(value) => set('breadcrumb', value)} />
      </div>
      <div className="theme-item">
        <span>页脚</span>
        <Switch checked={global.footer} onChange={(value) => set('footer', value)} />
      </div>
    </Drawer>
  )
}
