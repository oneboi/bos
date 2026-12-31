import { BgColorsOutlined } from '@ant-design/icons'
import { useAppDispatch } from '@/hooks/store'
import { setGlobalState } from '@/store/slices/globalSlice'

export default function ThemeSetting() {
  const dispatch = useAppDispatch()

  return (
    <BgColorsOutlined
      className="header-action"
      onClick={() => dispatch(setGlobalState({ key: 'themeDrawerVisible', value: true }))}
    />
  )
}
