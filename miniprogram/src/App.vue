<script setup lang="ts">
import { onHide, onShow } from '@dcloudio/uni-app'
import { focusManager } from '@tanstack/vue-query'
import { reportUncaughtErrors } from '@/error-report'

onShow(() => focusManager.setFocused(true))
onHide(() => focusManager.setFocused(false))
reportUncaughtErrors()
</script>

<style>
page {
  min-height: 100%;
  color: var(--tl-color-text-primary);
  background: var(--tl-color-surface-page);
}
</style>
