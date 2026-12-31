import CryptoJS from 'crypto-js'

export function md5(value: string): string {
  return CryptoJS.MD5(value).toString()
}
