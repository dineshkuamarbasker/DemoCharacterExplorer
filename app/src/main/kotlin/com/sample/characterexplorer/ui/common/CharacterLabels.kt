package com.sample.characterexplorer.ui.common

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.model.CharacterStatus
import com.sample.characterexplorer.domain.model.Gender
import com.sample.characterexplorer.ui.theme.StatusAlive
import com.sample.characterexplorer.ui.theme.StatusDead
import com.sample.characterexplorer.ui.theme.StatusUnknown

@get:StringRes
val CharacterStatus.labelRes: Int
    get() = when (this) {
        CharacterStatus.ALIVE -> R.string.status_alive
        CharacterStatus.DEAD -> R.string.status_dead
        CharacterStatus.UNKNOWN -> R.string.status_unknown
    }

val CharacterStatus.color: Color
    get() = when (this) {
        CharacterStatus.ALIVE -> StatusAlive
        CharacterStatus.DEAD -> StatusDead
        CharacterStatus.UNKNOWN -> StatusUnknown
    }

@get:StringRes
val Gender.labelRes: Int
    get() = when (this) {
        Gender.FEMALE -> R.string.gender_female
        Gender.MALE -> R.string.gender_male
        Gender.GENDERLESS -> R.string.gender_genderless
        Gender.UNKNOWN -> R.string.gender_unknown
    }
