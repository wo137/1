package com.silverguard.app.core

enum class AddictionLevel {
    NONE,
    MILD,
    MODERATE,
    SEVERE;

    fun isMoreSevereThan(other: AddictionLevel): Boolean {
        return this.ordinal > other.ordinal
    }

    fun displayName(): String {
        return when (this) {
            NONE -> "正常"
            MILD -> "轻度沉迷"
            MODERATE -> "中度沉迷"
            SEVERE -> "重度沉迷"
        }
    }
}
