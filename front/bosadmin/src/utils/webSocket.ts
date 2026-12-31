import { store } from '@/store'
import { setGlobalState } from '@/store/slices/globalSlice'
import { JSONParse } from 'json-with-bigint'

/**
 * 将字符串转换为对象，如果无法转换则返回原始值。
 * @param value - 要转换的值。
 * @returns 转换后的对象或原始值。
 */

function toObj(value: unknown) {
  if (typeof value === 'object' && value !== null) {
    return value
  }
  try {
    // 检查值是否为 JSON 字符串
    if (
      value != null &&
      value.toString().trim() !== '' &&
      (value.toString().trim().indexOf('{') === 0 || value.toString().trim().indexOf('[') === 0)
    ) {
      try {
        // 使用 json-with-bigint 解析 JSON 字符串，以处理大整数
        return JSONParse(value as string)
      } catch {
        return value
      }
    }
    return value
  } catch {
    // 如果解析失败，尝试将字符串中的转义换行符替换为实际换行符
    if (typeof value === 'string') {
      return value.replace(/\\n/g, '\n')
    }
    return value
  }
}

/**
 * ReconnectingWebSocket 类实现了一个带有自动重连和心跳检测功能的 WebSocket 客户端。
 * 它允许注册自定义的消息处理函数，并在连接断开时尝试重新连接。
 */

export class ReconnectingWebSocket {
  // 单例实例
  private static instance: ReconnectingWebSocket | null = null

  // WebSocket 实例
  private socket: WebSocket | null = null
  // 重连相关属性
  private reconnectAttempts = 0
  // 最大重连次数和重连间隔
  private maxReconnectAttempts = 200
  // 重连间隔时间（毫秒）
  private reconnectInterval = 5000
  // 标记客户端是否主动关闭连接
  private isClientClose = false
  // 重连定时器
  private reconnectTimer: number | null = null

  // 心跳检测相关属性
  // 心跳间隔时间（毫秒）
  private heartbeatInterval = 30000
  // 心跳超时时间（毫秒）
  private heartbeatTimeout = 10000
  // 心跳定时器和 pong 定时器
  private heartbeatTimer: number | null = null
  // pong 定时器用于检测服务器是否响应心跳
  private pongTimer: number | null = null

  // WebSocket 服务地址，可在 .env 中通过 VITE_WS_URL 修改
  private baseUrl = (() => {
    // 从环境变量中获取 WebSocket URL，如果未设置则使用默认值
    const url = import.meta.env.VITE_WS_URL || 'ws://10.2.2.5:8080/ws/'
    return url.endsWith('/') ? url : `${url}/`
  })()
    // 处理 URL 中的协议部分，确保使用 ws 或 wss 协议
    //这里表示：一个以字符串为键、以函数为值的对象
    //接收一个参数 value，类型是 unknown（比 any 更安全，使用前需类型判断） 没有返回值（void）
    //= {}：初始值为空对象
    
  private static actions: Record<string, (value: unknown) => void> = {
    // 处理 sessionId 消息，将其存储在全局状态中
    id: (value) => {
      store.dispatch(setGlobalState({ key: 'sessionId', value: String(value) }))
    },
    // 处理 token 校验失败的情况，设置客户端关闭标志并提示用户重新登录
    verifyError: () => {
      ReconnectingWebSocket.getInstance().setIsClientClose(true)
      console.log('WebSocket Token校验失败，请重新登录')
    },
    // 处理 token 校验成功的情况，提示用户登录成功
    verifySuccess: () => {
      console.log('WebSocket Token校验成功，登录成功')
    },
    // 处理打印消息，将其转换为对象并输出到控制台
    print: (value) => console.log(toObj(value)),
    // 处理错误消息，将其输出到控制台并以红色加粗显示
    error: (value) => console.log(`%c${value}`, 'color: red; font-weight: bold;'),
    // 处理警告消息，将其输出到控制台并以黄色加粗显示
    warn: (value) => console.log(`%c${value}`, 'color: yellow; font-weight: bold;'),
    // 处理信息消息，将其输出到控制台并以蓝色加粗显示
    info: (value) => console.log(`%c${value}`, 'color: blue; font-weight: bold;'),
    // 处理调试消息，将其输出到控制台并以灰色加粗显示
    debug: (value) => console.log(`%c${value}`, 'color: gray; font-weight: bold;'),
    // 处理 dir 消息，将其转换为对象并以目录形式输出到控制台
    dir: (value) => console.dir(toObj(value)),
    // 处理 table 消息，将其转换为对象并以表格形式输出到控制台
    table: (value) => console.table(toObj(value)),
    // 处理 group 消息，将其转换为对象并以分组形式输出到控制台
    group: (value) => console.group(toObj(value)),
    // 处理 groupEnd 消息，结束当前分组
    groupEnd: () => console.groupEnd(),
    // 处理 clear 消息，清空控制台
    clear: () => console.clear(),
    // 处理 groupError 消息，将其输出到控制台并以红色分组显示
    groupError: (value) => console.group(`%c${String(value)}`, 'color: red;'),
    // 处理 groupWarn 消息，将其输出到控制台并以黄色分组显示
    groupSuccess: (value) => console.group(`%c${String(value)}`, 'color: green;'),
  }
    // 注册默认的消息处理函数
  public static getInstance(): ReconnectingWebSocket {
    if (!ReconnectingWebSocket.instance) {
      // 如果实例不存在，则创建一个新的 ReconnectingWebSocket 实例
      ReconnectingWebSocket.instance = new ReconnectingWebSocket()
    }
    // 返回单例实例
    return ReconnectingWebSocket.instance
  }
   // 设置客户端关闭标志
  public setIsClientClose(boolean: boolean) {
    this.isClientClose = boolean
  }
  // 注册自定义的消息处理函数
  public static registerAction(actionType: string, handler: (value: unknown) => void): void {
    // 检查传入的处理函数是否为函数类型
    if (typeof handler === 'function') {
      // 将处理函数注册到 actions 对象中，以便在接收到对应的 actionType 消息时调用
      ReconnectingWebSocket.actions[actionType] = handler
    } else {
      // 如果传入的处理函数不是函数类型，则输出警告信息
      console.warn(`Action handler for "${actionType}" is not a function.`)
    }
  }
    
  //  创建 WebSocket 连接
  public createWebSocket(token = ''): void {
    // 如果已经存在 WebSocket 连接，则先关闭它
    if (this.socket) {
    // 调用 disposeSocket 方法释放 WebSocket 资源并关闭连接
      this.disposeSocket()
    }
    // 尝试创建新的 WebSocket 连接
    try {
      this.socket = new WebSocket(`${this.baseUrl}${token}`)
      // 重置客户端关闭标志为 false，表示连接不是由客户端主动关闭的
      this.isClientClose = false
      // 停止心跳检测，以防止在连接建立前发送心跳
      this.stopHeartbeat()
    } catch {
      // 如果创建 WebSocket 连接失败，则尝试重新连接
      this.reconnect(token)
      return
    }
    // 设置 WebSocket 事件处理函数
    this.socket.onopen = () => {
      // 当 WebSocket 连接成功建立时，重置重连尝试次数为 0
      this.reconnectAttempts = 0
      // 更新全局状态，表示 WebSocket 连接已建立
      store.dispatch(setGlobalState({ key: 'socketStatus', value: true }))
      // 开始心跳检测，以确保连接保持活跃
      this.startHeartbeat()
    }
    // 设置 WebSocket 消息接收处理函数
    // MessageEvent 是 WebSocket 接收消息时触发的事件类型，包含接收到的消息数据,是原始的 
    this.socket.onmessage = (event: MessageEvent) => {
      // 尝试解析接收到的消息，并根据 action 字段调用相应的处理函数
      try {
        // 使用 JSON.parse 解析接收到的消息数据
        const match = JSON.parse(event.data)
        // 如果接收到的消息是心跳响应，则清除 pong 定时器
        //{"action": "heartbeat","message": "pong"}
        if (match?.action === 'heartbeat') {
          // 清除 pong 定时器，表示服务器已响应心跳
          //这里为什么要清除 pong 定时器呢？因为在发送心跳消息后，客户端会启动一个 pong 定时器，如果在指定时间内没有收到服务器的响应（pong），则认为连接可能已经断开，会尝试关闭连接或重新连接。当收到服务器的心跳响应（pong）时，说明连接仍然有效，因此需要清除 pong 定时器，以防止误判连接断开。
          this.clearPongTimer()
          return
        }
        // 如果接收到的消息包含 action 字段，则查找并调用相应的处理函数
        if (match?.action) {
          // 根据 action 字段查找对应的处理函数
          const fn = ReconnectingWebSocket.actions[match.action]
          // 如果找到处理函数，则调用它并传入消息内容；否则输出警告信息
          if (fn) {
            // 调用处理函数，并将消息内容作为参数传入
            fn(match.message)
          } else {
            // 如果没有找到对应的处理函数，则输出警告信息，提示未注册该 action 的处理函数
            console.warn(`Message from server:${event.data}`)
          }
        } else {
          // 如果接收到的消息不包含 action 字段，则输出警告信息，提示消息格式不正确
          console.warn(`Message from server:${event.data}`)
        }
      } catch {
        // 如果解析消息失败，则输出警告信息，提示消息格式不正确
        console.warn(`Message from server:${event.data}`)
      }
    }
   // 设置 WebSocket 连接关闭处理函数
    this.socket.onclose = () => {
      // 当 WebSocket 连接关闭时，更新全局状态，表示 WebSocket 连接已断开
      store.dispatch(setGlobalState({ key: 'socketStatus', value: false }))
      //
      this.stopHeartbeat()
      // 如果连接是由客户端主动关闭的，则输出警告信息；否则尝试重新连接
      if (this.isClientClose) {
        console.warn('ws连接已主动关闭')
      } else {
        // 如果连接是非正常关闭的，则输出警告信息，并尝试重新连接
        console.warn('ws非正常关闭')
        // 尝试重新连接，传入 token 以便重新验证身份
        this.reconnect(token)
      }
    }
    // 设置 WebSocket 错误处理函数
    this.socket.onerror = () => {
      // 当 WebSocket 发生错误时，输出错误信息，并停止心跳检测和关闭连接
      console.log('WebSocket error')
      this.stopHeartbeat()
      this.socket?.close()
    }
  }
//  开始心跳检测
  private startHeartbeat(): void {
    // 停止之前的心跳检测，以防止重复发送心跳
    this.stopHeartbeat()
    // 立即发送一次心跳消息，以确保连接保持活跃
    this.sendHeartbeat()
    // 设置定时器，每隔 heartbeatInterval 毫秒发送一次心跳消息
    this.heartbeatTimer = window.setInterval(() => {
      console.log('Sending heartbeat...')
      // 发送心跳消息
      this.sendHeartbeat()
      // 如果在 heartbeatTimeout 毫秒内没有收到服务器的响应，则关闭连接
    }, this.heartbeatInterval)
  }
  // 停止心跳检测
  private stopHeartbeat(): void {
    // 清除心跳定时器，以停止发送心跳消息
    if (this.heartbeatTimer) {
      // 清除心跳定时器
      clearInterval(this.heartbeatTimer)
      //  将心跳定时器设置为 null，表示心跳检测已停止
      this.heartbeatTimer = null
    }
    // 清除 pong 定时器，以停止等待服务器的响应
    this.clearPongTimer()
  }
   
  // 清除 pong 定时器
  private clearPongTimer(): void {
    // 如果存在 pong 定时器，则清除它，以停止等待服务器的响应
    if (this.pongTimer) {
      clearTimeout(this.pongTimer)
      this.pongTimer = null
    }
  }

//  发送心跳消息
  private sendHeartbeat(): void {
    try {
      // 发送心跳消息，使用 JSON.stringify 将消息对象转换为字符串
      this.sendMessage(JSON.stringify({ action: 'heartbeat', message: 'ping' }))
      // 清除之前的 pong 定时器，以防止重复设置定时器
      this.clearPongTimer()
      // 设置 pong 定时器，如果在 heartbeatTimeout 毫秒内没有收到服务器的响应，则关闭连接
      this.pongTimer = window.setTimeout(() => {
        // 如果在 heartbeatTimeout 毫秒内没有收到服务器的响应，则关闭连接
        this.pongTimer = null
        console.warn('Heartbeat timeout, closing connection...')
        this.socket?.close()
      }, this.heartbeatTimeout)
    } catch {
      //  如果发送心跳消息失败，则输出警告信息，并关闭连接
      console.warn('Heartbeat failed, attempting to reconnect...')
      this.socket?.close()
    }
  }
   
  // 尝试重新连接 WebSocket
  private reconnect(token: string): void {
    // 如果客户端主动关闭连接，则不进行重连
    if (this.isClientClose) return
    // 如果已经达到最大重连次数，则输出警告信息并停止重连
    if (this.reconnectAttempts >= this.maxReconnectAttempts) {
      console.warn('Max reconnect attempts reached, giving up.')
      return
    }
    // 增加重连尝试次数
    this.reconnectAttempts++
    // 输出重连尝试次数和重连间隔时间的日志信息
    if (this.reconnectTimer) clearTimeout(this.reconnectTimer)
      // 设置定时器，在 reconnectInterval 毫秒后尝试重新连接 WebSocket
    this.reconnectTimer = window.setTimeout(() => {
      // 输出重连尝试次数和重连间隔时间的日志信息
      this.reconnectTimer = null
      // 尝试重新创建 WebSocket 连接，传入 token 以便重新验证身份
      this.createWebSocket(token)
      // 输出重连尝试次数和重连间隔时间的日志信息 
    }, this.reconnectInterval)
  }

  //  发送消息到 WebSocket 服务器
  public sendMessage(message: string): void {
    // 如果 WebSocket 连接存在且处于打开状态，则发送消息
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      // 使用 WebSocket 的 send 方法发送消息
      this.socket.send(message)
    } else {
      // 如果 WebSocket 连接不存在或未处于打开状态，则输出警告信息，并尝试关闭连接
      console.warn('WebSocket is not open. Cannot send message.')
      if (!this.isClientClose && this.socket) {
        this.socket.close()
      }
    }
  }
  
  // 释放 WebSocket 资源
  private disposeSocket(): void {
    // 如果 WebSocket 实例不存在，则直接返回
    if (!this.socket) return
    this.socket.onopen = null
    this.socket.onmessage = null
    this.socket.onclose = null
    this.socket.onerror = null
    if (
      // 如果 WebSocket 连接处于打开或正在连接状态，则关闭连接
      this.socket.readyState === WebSocket.OPEN ||
      this.socket.readyState === WebSocket.CONNECTING
    ) {
      // 调用 WebSocket 的 close 方法关闭连接
      this.socket.close()
    }
    this.socket = null
  }
  // 主动关闭 WebSocket 连接
  public close(): void {
    // 停止心跳检测，以防止在关闭连接后继续发送心跳
    this.stopHeartbeat()
    if (this.reconnectTimer) {
      // 如果存在重连定时器，则清除它，以防止在关闭连接后继续尝试重连
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    // 设置客户端关闭标志为 true，表示连接是由客户端主动关闭的
    this.isClientClose = true
    // 调用 disposeSocket 方法释放 WebSocket 资源并关闭连接
    this.disposeSocket()
    // 更新全局状态，表示 WebSocket 连接已断开
    store.dispatch(setGlobalState({ key: 'socketStatus', value: false }))
  }
}
