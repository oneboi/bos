import { MenuFoldOutlined, MenuUnfoldOutlined } from '@ant-design/icons'
import { useAppDispatch, useAppSelector } from '@/hooks/store'
import { setGlobalState } from '@/store/slices/globalSlice'

export default function CollapseIcon() {
  const dispatch = useAppDispatch()
  const isCollapse = useAppSelector((state) => state.global.isCollapse)

  return (
    <>
      {isCollapse ? (
        <MenuUnfoldOutlined
          className="collapsed"
          onClick={() => dispatch(setGlobalState({ key: 'isCollapse', value: false }))}
        />
      ) : (
        <MenuFoldOutlined
          className="collapsed"
          onClick={() => dispatch(setGlobalState({ key: 'isCollapse', value: true }))}
        />
      )}
    </>
  )
}
