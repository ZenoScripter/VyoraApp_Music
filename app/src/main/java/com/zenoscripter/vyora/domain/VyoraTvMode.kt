package com.zenoscripter.vyora.domain

enum class VyoraTvMode(val storageId: String) {
    Auto("auto"),
    Always("always"),
    Never("never");

    fun activeOn(television: Boolean): Boolean = when (this) {
        Auto -> television
        Always -> true
        Never -> false
    }

    companion object {
        fun from(value: String?): VyoraTvMode = entries.firstOrNull { it.storageId == value } ?: Auto
    }
}
