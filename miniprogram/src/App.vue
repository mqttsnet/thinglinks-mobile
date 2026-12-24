<script setup lang="ts">
import { reportUncaughtErrors } from '@/app/error-report'
import { watchAppLifecycle } from '@/app/lifecycle'

watchAppLifecycle()
reportUncaughtErrors()
</script>

<style>
page {
  min-height: 100%;
  color: var(--tl-color-text-primary);
  background: var(--tl-color-surface-page);
}
</style>
