package com.example.writeit.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel: ViewModel() {
    private val _enteredState = MutableStateFlow(false)
    val enteredState = _enteredState.asStateFlow()

    fun showHideActivitySurface(show: Boolean) {
        _enteredState.value = show
    }
}