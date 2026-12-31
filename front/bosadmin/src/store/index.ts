import { configureStore } from '@reduxjs/toolkit'
import authReducer from './slices/authSlice'
import globalReducer from './slices/globalSlice'
import { storage } from '@/utils/storage'

export const store = configureStore({
  reducer: {
    auth: authReducer,
    global: globalReducer,
  },
})

store.subscribe(() => {
  const {
    themeDrawerVisible: _visible,
    socketStatus: _socketStatus,
    sessionId: _sessionId,
    ...global
  } = store.getState().global
  storage.set('globalConfig', global)
})

export type RootState = ReturnType<typeof store.getState>
export type AppDispatch = typeof store.dispatch
