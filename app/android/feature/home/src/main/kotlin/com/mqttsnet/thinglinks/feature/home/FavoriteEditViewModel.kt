package com.mqttsnet.thinglinks.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.feature.space.SpaceDevice
import com.mqttsnet.thinglinks.feature.space.SpaceRepository
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import com.mqttsnet.thinglinks.ui.moved
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 正在编辑的常用设备。[selected] 按首页的显示顺序，[others] 是空间里的其他设备 */
data class FavoriteDraft(val selected: List<SpaceDevice>, val others: List<SpaceDevice>) {
    val full: Boolean get() = selected.size >= SpaceRepository.MAX_FAVORITES

    fun add(device: SpaceDevice) = if (full || device !in others) this else FavoriteDraft(selected + device, others - device)

    fun remove(device: SpaceDevice) = if (device !in selected) this else FavoriteDraft(selected - device, others + device)

    fun move(from: Int, to: Int) = copy(selected = selected.moved(from, to))

    companion object {
        fun of(favorites: List<SpaceDevice>, devices: List<SpaceDevice>): FavoriteDraft {
            val chosen = favorites.map { it.deviceIdentification }.toSet()
            return FavoriteDraft(favorites, devices.filter { it.deviceIdentification !in chosen })
        }
    }
}

class FavoriteEditViewModel(private val client: ThingLinks, private val id: String) : ViewModel() {
    private val mutableDraft = MutableStateFlow<FavoriteDraft?>(null)
    val draft = mutableDraft.asStateFlow()
    private var initial: FavoriteDraft? = null

    /** 只在进入页面时填入，不覆盖正在编辑的内容 */
    val original = Loader(viewModelScope) {
        val devices = client.spaces.detail(id).devices
        val loaded = FavoriteDraft.of(client.spaces.favorites(id), devices)
        if (mutableDraft.compareAndSet(null, loaded)) initial = loaded
    }
    val submission = Submission(viewModelScope, original::handleSpaceError)
    private val mutableSaved = MutableStateFlow(false)
    val saved = mutableSaved.asStateFlow()

    init {
        original.load()
    }

    /** 提交时不能再改，否则看到的和保存的不一样 */
    fun change(edit: FavoriteDraft.() -> FavoriteDraft) {
        if (submission.pending.value == null) mutableDraft.update { it?.edit() }
    }

    /** 有没有还没保存的内容。先移出再加回来的，顺序变了也算 */
    fun changed(draft: FavoriteDraft?) = draft != null && !saved.value && draft.selected != initial?.selected

    fun save() {
        val devices = draft.value?.selected?.map { it.deviceIdentification } ?: return
        submission.launch {
            client.spaces.saveFavorites(id, devices)
            mutableSaved.value = true
        }
    }
}
