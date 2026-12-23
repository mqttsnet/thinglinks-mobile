package com.mqttsnet.thinglinks.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.core.network.ApiException
import com.mqttsnet.thinglinks.core.session.Session
import com.mqttsnet.thinglinks.feature.space.SpaceSummary
import com.mqttsnet.thinglinks.ui.LoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class HomeViewModel(private val client: ThingLinks) : ViewModel() {
    val session: StateFlow<Session?> = client.session
    private val attempt = MutableStateFlow(0)
    private val mutableSpaces = MutableStateFlow<LoadState<List<SpaceSummary>>>(LoadState.Loading)
    val spaces = mutableSpaces.asStateFlow()

    init {
        viewModelScope.launch {
            // 切换企业或重试时重新加载，并放弃上一次还没返回的请求
            combine(session.map { it?.tenantId }.distinctUntilChanged(), attempt) { tenant, _ -> tenant }.collectLatest { tenant ->
                if (tenant == null) return@collectLatest
                mutableSpaces.value = LoadState.Loading
                mutableSpaces.value = try {
                    LoadState.Loaded(client.spaces.mine())
                } catch (error: ApiException) {
                    LoadState.failure(error)
                }
            }
        }
    }

    fun retry() {
        attempt.value++
    }
}
