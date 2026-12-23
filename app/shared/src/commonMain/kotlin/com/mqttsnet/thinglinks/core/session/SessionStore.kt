package com.mqttsnet.thinglinks.core.session

/** 登录态的安全存储，iOS 用钥匙串，安卓用 Keystore 加密。 */
public interface SessionStore {
    public fun load(): Session?

    /** 传入 null 表示清除 */
    public fun save(session: Session?)
}
