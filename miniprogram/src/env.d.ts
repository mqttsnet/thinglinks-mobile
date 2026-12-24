/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** 由 scripts/build-env.ts 写入：dev、test、prod */
  readonly VITE_ENV: string
  readonly VITE_APP_VERSION: string
  /** 警示色，前面是浅色时用的，后面是深色时用的 */
  readonly VITE_DANGER_COLORS: string
  /** design/icons 里有哪些图标，用逗号分开 */
  readonly VITE_ICONS: string
  readonly VITE_BASE_URL: string
  readonly VITE_CLIENT_ID: string
  readonly VITE_CLIENT_SECRET: string
  readonly VITE_TERMS_URL: string
  readonly VITE_PRIVACY_URL: string
  readonly VITE_POLICY_VERSION: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
