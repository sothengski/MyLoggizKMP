package com.sothengski.myloggiz.core.domain

/**
 * Errors from data sources. The app is offline-only, so there is no network
 * variant; add cases here only when a data source can actually produce them.
 */
sealed interface DataError : Error {
    enum class Local : DataError {
        DISK_FULL,
        NOT_FOUND,
        UNKNOWN,
    }
}
