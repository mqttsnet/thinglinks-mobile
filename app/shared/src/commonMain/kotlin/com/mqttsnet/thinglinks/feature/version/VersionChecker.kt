package com.mqttsnet.thinglinks.feature.version

import com.mqttsnet.thinglinks.core.log.Log
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 服务端给出的版本要求。
 *
 * @property minimum 低于它就必须更新，没有要求时为 null
 * @property url 去哪里更新，没有时由界面打开应用商店
 */
public data class VersionPolicy(val latest: String, val minimum: String? = null, val notes: String? = null, val url: String? = null)

/** 从哪里取版本要求。服务端还没有接口，先留着 */
public interface VersionSource {
    public suspend fun fetch(): VersionPolicy
}

/** 记住用户跳过的版本，由两端实现 */
public interface SkippedVersionStore {
    public fun load(): String?
    public fun save(version: String)
}

public enum class UpdateAdvice { NONE, OPTIONAL, REQUIRED }

public data class Update(val advice: UpdateAdvice, val policy: VersionPolicy)

/** @param source 没有配置时不检查 */
public class VersionChecker(private val current: String, private val source: VersionSource?, private val skipped: SkippedVersionStore) {
    /** 需要提醒时返回内容。查不到、超时、内容看不懂都返回 null，不影响启动 */
    @Throws(CancellationException::class)
    public suspend fun check(): Update? = try {
        val policy = withTimeoutOrNull(TIMEOUT) { source?.fetch() }
        policy?.let { Update(advise(current, it, skipped.load()), it) }?.takeIf { it.advice != UpdateAdvice.NONE }
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Log.info("version", "没有取得版本要求：${error.message}")
        null
    }

    /** 这个版本不再提醒。必须更新的不能跳过 */
    public fun skip(update: Update) {
        if (update.advice == UpdateAdvice.OPTIONAL) skipped.save(update.policy.latest)
    }

    private companion object {
        val TIMEOUT = 5.seconds
    }
}

/** 规则由 contracts/cases/version-check.json 约束 */
internal fun advise(current: String, policy: VersionPolicy, skipped: String?): UpdateAdvice {
    val now = numbers(current) ?: return UpdateAdvice.NONE
    val minimum = policy.minimum?.let(::numbers)
    val latest = numbers(policy.latest)
    return when {
        minimum != null && compare(now, minimum) < 0 -> UpdateAdvice.REQUIRED
        latest != null && compare(now, latest) < 0 && policy.latest != skipped -> UpdateAdvice.OPTIONAL
        else -> UpdateAdvice.NONE
    }
}

/** `1.10.0-beta.1` 只看前面的数字，不是数字时返回 null */
private fun numbers(version: String): List<Int>? = version.trim().substringBefore('-').substringBefore('+').split('.').map { it.toIntOrNull() ?: return null }

private fun compare(a: List<Int>, b: List<Int>): Int {
    for (index in 0 until maxOf(a.size, b.size)) {
        val difference = a.getOrElse(index) { 0 }.compareTo(b.getOrElse(index) { 0 })
        if (difference != 0) return difference
    }
    return 0
}
