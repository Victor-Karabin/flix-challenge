package com.flix.shared

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.flix.presentation.timetable.TimetableViewModel

class TimetableViewModelOwner {
    private val store = ViewModelStore()

    val viewModel: TimetableViewModel = ViewModelProvider.create(
        store = store,
        factory = viewModelFactory { initializer { AppGraph.timetableViewModel() } },
    )[TimetableViewModel::class]

    fun clear() = store.clear()
}
