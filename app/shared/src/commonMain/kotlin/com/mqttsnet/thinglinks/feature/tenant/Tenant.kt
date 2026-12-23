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
