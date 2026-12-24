package com.mqttsnet.thinglinks.feature.space

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mqttsnet.thinglinks.ThingLinks
import com.mqttsnet.thinglinks.ui.Loader
import com.mqttsnet.thinglinks.ui.Submission
import com.mqttsnet.thinglinks.ui.handleSpaceError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SpaceForm(val name: String = "", val address: String = "", val remark: String = "", val nameMissing: Boolean = false)

/** 创建和修改共用，[id] 为 null 表示创建 */
class SpaceFormViewModel(private val client: ThingLinks, private val id: String?) : ViewModel() {
    val creating = id == null
    private val mutableForm = MutableStateFlow<SpaceForm?>(null)
    val form = mutableForm.asStateFlow()
    private var initial: SpaceForm? = null

    /** 填入原来的内容。身份变化后会再加载一次，不覆盖正在填写的内容 */
    val original = Loader(viewModelScope) {
        val loaded = if (id == null) SpaceForm() else client.spaces.detail(id).run { SpaceForm(spaceName, fullName.orEmpty(), remark.orEmpty()) }
        if (mutableForm.compareAndSet(null, loaded)) initial = loaded
    }
    val submission = Submission(viewModelScope, original::handleSpaceError)
    private val mutableSaved = MutableStateFlow<String?>(null)

    /** 已经保存的空间编号 */
    val saved = mutableSaved.asStateFlow()

    init {
        original.load()
    }

    fun change(form: SpaceForm) {
        mutableForm.value = form.copy(nameMissing = false)
    }

    /** 有没有还没保存的内容 */
    fun changed(form: SpaceForm?) = form != null && saved.value == null && form.copy(nameMissing = false) != initial

    fun save() {
        val form = form.value ?: return
        if (form.name.isBlank()) {
            mutableForm.value = form.copy(nameMissing = true)
            return
        }
        submission.launch {
            if (id != null) client.spaces.update(id, form.name, form.address, form.remark)
            mutableSaved.value = id ?: client.spaces.create(form.name, form.address, form.remark)
        }
    }
}
