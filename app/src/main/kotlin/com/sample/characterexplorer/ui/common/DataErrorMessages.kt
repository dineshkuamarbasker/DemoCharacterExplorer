package com.sample.characterexplorer.ui.common

import androidx.annotation.StringRes
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.result.DataError

/** Maps a domain error to a message the user can understand. */
@StringRes
fun DataError.toMessageRes(): Int = when (this) {
    DataError.NO_INTERNET -> R.string.error_no_internet
    DataError.TIMEOUT -> R.string.error_timeout
    DataError.NOT_FOUND -> R.string.error_not_found
    DataError.SERVER -> R.string.error_server
    DataError.SERIALIZATION, DataError.UNKNOWN -> R.string.error_unknown
}
