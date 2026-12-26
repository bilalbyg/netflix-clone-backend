// Fills the public buckets catalog-images and catalog-previews from the manifests. Safe to run again: unchanged files are skipped.
import { createHash } from 'node:crypto'
import { mkdir, readFile, writeFile } from 'node:fs/promises'
import { join } from 'node:path'
import { Client } from 'minio'
import { fingerprint, toWebp } from './image.mjs'

const FINGERPRINT = 'fingerprint'
const CACHE = join(import.meta.dirname, '.cache')
// Sources are asked one at a time and slowly.
const PAUSE_MS = 1500
const MAX_WAIT_SECONDS = 900
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms))
const sha256 = (data) => createHash('sha256').update(data).digest('hex')

const endpoint = new URL(process.env.MINIO_URL ?? 'http://localhost:9000')
const minio = new Client({
  endPoint: endpoint.hostname,
  port: Number(endpoint.port) || (endpoint.protocol === 'https:' ? 443 : 80),
  useSSL: endpoint.protocol === 'https:',
  // Defaults of docker-compose.yml, for local development only.
  accessKey: process.env.MINIO_ROOT_USER ?? 'netflix',
  secretKey: process.env.MINIO_ROOT_PASSWORD ?? 'netflix-secret',
})

/** Anyone may read a file whose name they know. Listing and writing stay closed. */
async function prepareBucket(bucket) {
  if (!(await minio.bucketExists(bucket))) await minio.makeBucket(bucket)
  await minio.setBucketPolicy(
    bucket,
    JSON.stringify({
      Version: '2012-10-17',
      Statement: [
        { Effect: 'Allow', Principal: { AWS: ['*'] }, Action: ['s3:GetObject'], Resource: [`arn:aws:s3:::${bucket}/*`] },
      ],
    }),
  )
}

async function isCurrent(bucket, entry, mark) {
  try {
    const { metaData } = await minio.statObject(bucket, entry.file)
    return metaData[FINGERPRINT] === mark
  } catch (error) {
    if (error.code === 'NotFound' || error.code === 'NoSuchKey') return false
    throw error
  }
}

async function download(url) {
  for (let attempt = 1; ; attempt++) {
    const response = await fetch(url, { headers: { 'User-Agent': 'catalog-image-loader/1.0' } })
    if (response.ok) return Buffer.from(await response.arrayBuffer())
    const busy = response.status === 429 || response.status === 503
    const wait = Math.max(30, Number(response.headers.get('retry-after')) || 0)
    if (!busy || attempt === 4 || wait > MAX_WAIT_SECONDS) throw new Error(`HTTP ${response.status} for ${url}`)
    console.log(`  source is busy, waiting ${wait} s`)
    await sleep(wait * 1000)
  }
}

/** Returns the original, from the local cache when it is there, and refuses one that is not the reviewed file. */
async function original(entry) {
  const cached = join(CACHE, entry.sha256)
  const known = await readFile(cached).catch(() => null)
  if (known && sha256(known) === entry.sha256) return known

  const data = await download(entry.downloadUrl)
  await sleep(PAUSE_MS)
  if (sha256(data) !== entry.sha256) throw new Error(`the source changed, review it again: ${entry.sourcePage}`)
  await writeFile(cached, data)
  return data
}

/** Uploads every entry of a manifest. mark changes when the entry has to be uploaded again. */
async function fill(bucket, manifestFile, { mark, convert, contentType }) {
  const manifest = JSON.parse(await readFile(join(import.meta.dirname, manifestFile), 'utf8'))
  await prepareBucket(bucket)

  let uploaded = 0
  let failed = 0
  for (const [index, entry] of manifest.entries()) {
    const label = `[${index + 1}/${manifest.length}] ${entry.title}`
    try {
      if (await isCurrent(bucket, entry, mark(entry))) continue
      const data = await convert(await original(entry), entry)
      await minio.putObject(bucket, entry.file, data, data.length, {
        'Content-Type': contentType(entry),
        'Cache-Control': 'public, max-age=3600',
        [`X-Amz-Meta-${FINGERPRINT}`]: mark(entry),
      })
      uploaded++
      console.log(`${label}: ${Math.round(data.length / 1000)} KB`)
    } catch (error) {
      failed++
      console.error(`${label}: ${error.message}`)
    }
  }

  console.log(`${bucket}: ${uploaded} uploaded, ${manifest.length - uploaded - failed} already current, ${failed} failed`)
  if (failed) process.exitCode = 1
}

await mkdir(CACHE, { recursive: true })
await fill('catalog-images', 'manifest.json', { mark: fingerprint, convert: toWebp, contentType: () => 'image/webp' })
// Videos are stored as they come.
await fill('catalog-previews', 'previews.json', {
  mark: (entry) => entry.sha256,
  convert: (data) => data,
  contentType: (entry) => (entry.file.endsWith('.mp4') ? 'video/mp4' : 'video/webm'),
})
