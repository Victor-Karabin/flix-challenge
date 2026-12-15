package com.flix.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class AppDispatchers(val io: CoroutineDispatcher = Dispatchers.IO) {
    companion object {
        fun default(): AppDispatchers = AppDispatchers()
    }
}
