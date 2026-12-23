package com.mqttsnet.thinglinks.core.log

// 小程序的部分系统不支持正则的“向前查看”，两端要用同一套写法，所以这里也不用
private const val SECRET_NAME = """[\w-]*(?:token|password|passwd|secret|authorization|sms_?code|auth_?code|phone_?code|ticket)"""
private const val QUOTE = """((?:\\?["'])?)"""
private const val CLAIM_PART = "[2-9A-HJKMNP-Z]{4}"

private val RULES: List<Pair<Regex, String>> = listOf(
    // token=…、"password":"…"、Authorization: Basic …
    Regex("""($SECRET_NAME)$QUOTE(\s*[:=]\s*)$QUOTE(?:(?:basic|bearer)\s+)?[^"'\\\s,;&})\]]+""", RegexOption.IGNORE_CASE) to "$1$2$3$4***",
    Regex("""(basic|bearer)\s+[A-Za-z0-9+/=._-]{8,}""", RegexOption.IGNORE_CASE) to "$1 ***",
    // 验证码和绑定码是字符串，业务错误码是数字，只处理字符串
    Regex("""(\\?"code\\?"\s*:\s*\\?")[^"\\]+""") to "$1***",
    Regex("""([?&]code=)[^&\s]+""") to "$1***",
    Regex("""(^|[^0-9A-Za-z-])$CLAIM_PART-$CLAIM_PART-$CLAIM_PART(?![0-9A-Za-z-])""") to "$1****-****-****",
    Regex("""(^|\D)(1[3-9]\d)\d{4}(\d{4})(?!\d)""") to "$1$2****$3",
)

/** 去掉令牌、密码、验证码、绑定码，手机号只留头尾。规则由 contracts/cases/log-redaction.json 约束 */
internal fun redact(text: String): String = RULES.fold(text) { result, (pattern, replacement) -> pattern.replace(result, replacement) }
