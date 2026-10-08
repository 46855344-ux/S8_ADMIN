package com.example.crocanti_chiken_s5.util

import kotlinx.coroutines.flow.Flow

interface ConnectivityObserver {

    enum class Status {
        Available,
        Unavailable,
        Losing,
        Lost
    }

    fun observe(): Flow<Status>
}
