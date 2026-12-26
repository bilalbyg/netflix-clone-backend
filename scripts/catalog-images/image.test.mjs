import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'
import { join } from 'node:path'
import { test } from 'node:test'
import sharp from 'sharp'
import { cropBox, fingerprint, toWebp } from './image.mjs'

const read = async (name) => JSON.parse(await readFile(join(import.meta.dirname, name), 'utf8'))
const manifest = await read('manifest.json')
const previews = await read('previews.json')

test('should keep the crop inside the picture when the focus is at the edge', () => {
  assert.deepEqual(cropBox(1600, 1200, { x: 0, y: 1 }), { left: 0, top: 300, width: 1600, height: 900 })
})

test('should centre the crop on the focus point', () => {
  assert.deepEqual(cropBox(3200, 1800, { x: 0.25, y: 0.5, zoom: 2 }), { left: 0, top: 450, width: 1600, height: 900 })
})

test('should change the fingerprint when the crop changes', () => {
  assert.notEqual(fingerprint({ sha256: 'a' }), fingerprint({ sha256: 'a', focus: { x: 0.2 } }))
})

test('should list every picture once and with its origin', () => {
  for (const field of ['file', 'sha256', 'downloadUrl']) {
    assert.equal(new Set(manifest.map((entry) => entry[field])).size, manifest.length, `${field} is not unique`)
  }
  for (const entry of manifest) {
    assert.match(entry.license, /^(CC0 1\.0|Public domain|CC BY [34]\.0)$/, entry.title)
    assert.match(entry.file, /^[a-z0-9-]+\.webp$/, entry.title)
    assert.match(entry.sha256, /^[0-9a-f]{64}$/, entry.title)
    for (const field of ['sourcePage', 'downloadUrl', 'author']) assert.ok(entry[field], `${entry.title}: ${field}`)
  }
})

test('should put a drawing whole on its background colour', async () => {
  const drawing = Buffer.from('<svg xmlns="http://www.w3.org/2000/svg" width="50" height="60"><rect width="50" height="60" fill="#0000ff"/></svg>')
  const webp = await toWebp(drawing, { background: '#ff0000' })
  const { data, info } = await sharp(webp).raw().toBuffer({ resolveWithObject: true })
  const pixel = (x, y) => [...data.subarray((y * info.width + x) * info.channels).subarray(0, 3)]
  assert.deepEqual([info.width, info.height], [1280, 720])
  assert.ok(pixel(5, 5)[0] > 200 && pixel(5, 5)[2] < 60, 'corner has the background colour')
  assert.ok(pixel(640, 360)[2] > 200, 'the drawing is in the centre')
})

test('should list every preview once, with its origin and the credit its license asks for', () => {
  for (const field of ['file', 'sha256', 'downloadUrl']) {
    assert.equal(new Set(previews.map((entry) => entry[field])).size, previews.length, `${field} is not unique`)
  }
  for (const entry of previews) {
    assert.match(entry.license, /^CC BY [34]\.0$/, entry.title)
    assert.ok(entry.credit.endsWith(entry.license), entry.title)
    assert.match(entry.file, /^[a-z0-9-]+\.(webm|mp4)$/, entry.title)
    assert.match(entry.sha256, /^[0-9a-f]{64}$/, entry.title)
    for (const field of ['sourcePage', 'downloadUrl', 'author']) assert.ok(entry[field], `${entry.title}: ${field}`)
  }
})
