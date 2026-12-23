package com.mqttsnet.thinglinks.feature.tenant

import kotlinx.serialization.Serializable

/** 我所在的企业 */
@Serializable
public data class Tenant(
    val id: String,
    val name: String,
    val isDefault: Boolean? = null,
    val state: Boolean? = null,
    val employeeState: Boolean? = null,
) {
    /** 企业被停用，或者我在企业里被停用时不能进入 */
    val available: Boolean get() = state != false && employeeState != false
}

/** 允许自助加入的企业 */
@Serializable
public data class JoinableTenant(val id: String, val name: String, val abbreviation: String? = null, val describe: String? = null)

/** 要进入一家企业还差哪一步 */
public enum class TenantStep {
    /** 就是当前企业 */
    NONE,

    /** 已经在这家企业，切换过去就行 */
    SWITCH,

    /** 企业被停用，或者我在企业里被停用 */
    DISABLED,

    /** 还没有加入。能不能自助加入由服务端判断，不允许时会返回原因 */
    JOIN,
}

/** @property name 查不到时为 null */
public data class TenantEntry(val id: String, val step: TenantStep, val name: String?)

/** 规则由 contracts/cases/tenant-entry.json 约束 */
internal fun tenantEntry(id: String, current: String?, mine: List<Tenant>, joinable: List<JoinableTenant>): TenantEntry {
    val tenant = mine.find { it.id == id }
    val step = when {
        id == current -> TenantStep.NONE
        tenant == null -> TenantStep.JOIN
        tenant.available -> TenantStep.SWITCH
        else -> TenantStep.DISABLED
    }
    return TenantEntry(id, step, tenant?.name ?: joinable.find { it.id == id }?.name)
}
