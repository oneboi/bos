import { createSlice, type PayloadAction } from '@reduxjs/toolkit'
import { DEFAULT_PRIMARY } from '@/config'
import { storage } from '@/utils/storage'
import type { GlobalState } from '@/types/global'

const defaultState: GlobalState = {
  socketStatus: false,
  sessionId: '',
  layout: 'vertical',
  primary: DEFAULT_PRIMARY,
  isDark: false,
  isGrey: false,
  isWeak: false,
  compactAlgorithm: false,
  borderRadius: 6,
  menuSplit: true,
  siderInverted: false,
  headerInverted: false,
  isCollapse: false,
  accordion: true,
  watermark: false,
  breadcrumb: true,
  footer: true,
  themeDrawerVisible: false,
}

const savedState = storage.get<Partial<GlobalState>>('globalConfig')

const initialState: GlobalState = {
  ...defaultState,
  ...(savedState ?? {}),
  socketStatus: false,
  sessionId: '',
  themeDrawerVisible: false,
}

const globalSlice = createSlice({
  name: 'global',
  initialState,
  reducers: {
    setGlobalState(
      state,
      action: PayloadAction<{ key: keyof GlobalState; value: GlobalState[keyof GlobalState] }>,
    ) {
      const { key, value } = action.payload
      ;(state as Record<string, unknown>)[key] = value
    },
  },
})

export const { setGlobalState } = globalSlice.actions
export default globalSlice.reducer
