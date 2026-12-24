package com.mqttsnet.thinglinks.feature.me.about

import org.json.JSONObject

/**
 * 安装包里用到的一个开源组件
 *
 * @property copyright MIT 和 BSD 要求附上版权声明，其他协议没有
 */
data class License(val name: String, val version: String, val license: String, val url: String, val copyright: String? = null)

/** 开源许可的全部内容，由脚本从协议登记表生成 */
class LicenseBook(val components: List<License>, private val texts: Map<String, String>) {
    /** 协议全文，一段一项。原文按 80 列折行，在手机上会断成长短不齐的行，所以把同一段接起来 */
    fun paragraphs(license: License): List<String> =
        texts[license.license].orEmpty().split("\n\n").map { it.trim().replace(SPACES, " ") }.filter(String::isNotEmpty)

    companion object {
        private val SPACES = Regex("\\s+")

        fun parse(json: String): LicenseBook {
            val book = JSONObject(json)
            val components = book.getJSONArray("components").let { array -> List(array.length(), array::getJSONObject) }
            val texts = book.getJSONObject("texts")
            return LicenseBook(
                components.map { License(it.getString("name"), it.getString("version"), it.getString("license"), it.getString("url"), it.optString("copyright").ifEmpty { null }) },
                texts.keys().asSequence().associateWith(texts::getString),
            )
        }
    }
}
