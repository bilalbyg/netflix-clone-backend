import { createHash } from 'node:crypto'
import sharp from 'sharp'

const RATIO = 16 / 9
const CARD = { width: 1280, maxBytes: 150_000 }
const BANNER = { width: 1920, maxBytes: 400_000 }

const MAX_PIXELS = 200_000_000

const clamp = (value, max) => Math.round(Math.min(Math.max(value, 0), max))

/** Largest 16:9 box around the focus point, given as fractions of the picture. A zoom above 1 cuts closer. */
export function cropBox(width, height, { x = 0.5, y = 0.5, zoom = 1 } = {}) {
  const boxWidth = Math.round(Math.min(width, height * RATIO) / zoom)
  const boxHeight = Math.min(height, Math.round(boxWidth / RATIO))
  return {
    left: clamp(x * width - boxWidth / 2, width - boxWidth),
    top: clamp(y * height - boxHeight / 2, height - boxHeight),
    width: boxWidth,
    height: boxHeight,
  }
}

/** Changes when the source or the way it is processed changes, so an unchanged picture is skipped. */
export function fingerprint(entry) {
  const recipe = { sha256: entry.sha256, focus: entry.focus ?? null, background: entry.background ?? null, banner: entry.banner ?? false, version: 1 }
  return createHash('sha256').update(JSON.stringify(recipe)).digest('hex')
}

async function cropped(source, width, height, focus) {
  const upright = await sharp(source, { limitInputPixels: MAX_PIXELS }).rotate().toBuffer({ resolveWithObject: true })
  return sharp(upright.data, { limitInputPixels: MAX_PIXELS })
    .extract(cropBox(upright.info.width, upright.info.height, focus))
    .resize(width, height)
    .toColourspace('srgb')
    .png()
    .toBuffer()
}

/** For drawings without a scene: the whole drawing on a plain colour, small enough for the vertical card. */
async function onBackground(source, width, height, background) {
  const drawing = await sharp(source, { density: 200 })
    .resize({ width: Math.round(height * 0.62), height: Math.round(height * 0.86), fit: 'inside' })
    .png()
    .toBuffer()
  return sharp({ create: { width, height, channels: 3, background } }).composite([{ input: drawing }]).png().toBuffer()
}

/** Crops, resizes and compresses until the picture fits its size limit. */
export async function toWebp(source, entry) {
  const { width, maxBytes } = entry.banner ? BANNER : CARD
  const height = Math.round(width / RATIO)
  const pixels = entry.background ? await onBackground(source, width, height, entry.background) : await cropped(source, width, height, entry.focus)
  let webp
  for (let quality = 82; quality >= 40; quality -= 6) {
    webp = await sharp(pixels).webp({ quality, effort: 5 }).toBuffer()
    if (webp.length <= maxBytes) break
  }
  return webp
}
