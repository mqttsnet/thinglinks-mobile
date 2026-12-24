import { defineStore } from 'pinia'
import { createLocalCache } from '@/core/local-cache'
import { useSession } from '@/core/session'
import { cacheStore } from '@/platform/cache-store'

/** 本地缓存的唯一实例。登录态变化由 session-change 通知 */
export const useLocalCache = defineStore('local-cache', () => createLocalCache(cacheStore, useSession().session))
