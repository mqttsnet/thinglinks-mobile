package com.mqttsnet.thinglinks.core.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.darwin.Darwin

internal actual fun platformHttpClient(setup: HttpClientConfig<*>.() -> Unit): HttpClient = HttpClient(Darwin) { setup() }
