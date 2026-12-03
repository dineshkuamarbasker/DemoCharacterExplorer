package com.sample.characterexplorer.domain.result

/** Expected failures the data layer can report, expressed in business terms. */
enum class DataError {
    NO_INTERNET,
    TIMEOUT,
    NOT_FOUND,
    SERVER,
    SERIALIZATION,
    UNKNOWN,
}
