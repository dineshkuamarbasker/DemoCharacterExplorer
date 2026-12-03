package com.sample.characterexplorer.feature.characters

import androidx.annotation.StringRes
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.model.CharacterStatus

/** The status filter chips displayed above the list. */
enum class StatusFilter(
    val status: CharacterStatus?,
    @StringRes val labelRes: Int,
) {
    ALL(status = null, labelRes = R.string.filter_all),
    ALIVE(status = CharacterStatus.ALIVE, labelRes = R.string.status_alive),
    DEAD(status = CharacterStatus.DEAD, labelRes = R.string.status_dead),
    UNKNOWN(status = CharacterStatus.UNKNOWN, labelRes = R.string.status_unknown),
}
