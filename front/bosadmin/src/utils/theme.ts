export function setStyleProperty(key: string, val: string) {
  document.documentElement.style.setProperty(key, val)
}

export function hexToRgb(str: string): number[] | null {
  if (!/^#?[0-9A-Fa-f]{6}$/.test(str)) return null
  const hex = str.replace('#', '')
  const hexs = hex.match(/../g)
  if (!hexs) return null
  return hexs.map((item) => parseInt(item, 16))
}

export function rgbToHex(r: number, g: number, b: number): string {
  const hexs = [r, g, b].map((item) => {
    const hex = item.toString(16)
    return hex.length === 1 ? `0${hex}` : hex
  })
  return `#${hexs.join('')}`
}

export function getDarkColor(color: string, level: number): string {
  const rgb = hexToRgb(color)
  if (!rgb) return color
  const darker = rgb.map((item) => Math.round(20.5 * level + item * (1 - level)))
  return rgbToHex(darker[0], darker[1], darker[2])
}

export function getLightColor(color: string, level: number): string {
  const rgb = hexToRgb(color)
  if (!rgb) return color
  const lighter = rgb.map((item) => Math.round(255 * level + item * (1 - level)))
  return rgbToHex(lighter[0], lighter[1], lighter[2])
}
