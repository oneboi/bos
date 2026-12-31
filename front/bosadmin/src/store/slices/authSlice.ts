import { createAsyncThunk, createSlice, type PayloadAction } from '@reduxjs/toolkit'
import { login as loginApi } from '@/api/user'
import { md5 } from '@/utils/md5'
import { storage } from '@/utils/storage'
import type { LoginParams, UserInfo } from '@/types/user'

interface AuthState {
  token: string | null
  userInfo: UserInfo | null
  loading: boolean
}

const initialState: AuthState = {
  token: storage.get<string>('token'),
  userInfo: storage.get<UserInfo>('userInfo'),
  loading: false,
}

export const login = createAsyncThunk('auth/login', async (params: LoginParams) => {
  const res = await loginApi({
    userName: params.userName,
    passWord: md5(params.passWord),
  })
  return res.data
})

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setToken(state, action: PayloadAction<string>) {
      state.token = action.payload
      storage.set('token', action.payload)
    },
    logout(state) {
      state.token = null
      state.userInfo = null
      storage.remove('token')
      storage.remove('userInfo')
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(login.pending, (state) => {
        state.loading = true
      })
      .addCase(login.fulfilled, (state, action) => {
        state.loading = false
        state.token = action.payload.access_token
        state.userInfo = action.payload.user
        storage.set('token', action.payload.access_token)
        storage.set('userInfo', action.payload.user)
      })
      .addCase(login.rejected, (state) => {
        state.loading = false
      })
  },
})

export const { setToken, logout } = authSlice.actions
export default authSlice.reducer
