// Fills the public catalog-images bucket from manifest.json. Safe to run again: unchanged pictures are skipped.
import { createHash } from 'node:crypto'
import { mkdir, readFile, writeFile } from 'node:fs/promises'
import { join } from 'node:path'
import { Client } from 'minio'
import { fingerprint, toWebp } from './image.mjs'

const BUCKET = 'catalog-images'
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

/** Anyone may read a picture whose name they know. Listing and writing stay closed. */
async function prepareBucket() {
  if (!(await minio.bucketExists(BUCKET))) await minio.makeBucket(BUCKET)
  await minio.setBucketPolicy(
    BUCKET,
    JSON.stringify({
      Version: '2012-10-17',
      Statement: [
        { Effect: 'Allow', Principal: { AWS: ['*'] }, Action: ['s3:GetObject'], Resource: [`arn:aws:s3:::${BUCKET}/*`] },
      ],
    }),
  )
}

async function isCurrent(entry) {
  try {
    const { metaData } = await minio.statObject(BUCKET, entry.file)
    return metaData[FINGERPRINT] === fingerprint(entry)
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

/** Returns the original, from the local cache when it is there, and refuses one that is not the reviewed picture. */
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

const manifest = JSON.parse(await readFile(join(import.meta.dirname, 'manifest.json'), 'utf8'))
await mkdir(CACHE, { recursive: true })
await prepareBucket()

const failures = []
let uploaded = 0
for (const [index, entry] of manifest.entries()) {
  const label = `[${index + 1}/${manifest.length}] ${entry.title}`
  try {
    if (await isCurrent(entry)) continue
    const webp = await toWebp(await original(entry), entry)
    await minio.putObject(BUCKET, entry.file, webp, webp.length, {
      'Content-Type': 'image/webp',
      'Cache-Control': 'public, max-age=3600',
      [`X-Amz-Meta-${FINGERPRINT}`]: fingerprint(entry),
    })
    uploaded++
    console.log(`${label}: ${Math.round(webp.length / 1000)} KB`)
  } catch (error) {
    failures.push(entry.title)
    console.error(`${label}: ${error.message}`)
  }
}

console.log(`${uploaded} uploaded, ${manifest.length - uploaded - failures.length} already current, ${failures.length} failed`)
if (failures.length) process.exitCode = 1
