package com.vokalab.app.ui.tools

import androidx.lifecycle.ViewModel
import com.vokalab.app.util.BpmCalculator
import com.vokalab.app.util.BpmSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TapBpmViewModel(
    private val calculator: BpmCalculator = BpmCalculator()
) : ViewModel() {

    private val _snapshot = MutableStateFlow(BpmSnapshot())
    val snapshot: StateFlow<BpmSnapshot> = _snapshot.asStateFlow()

    fun onTap() {
        _snapshot.value = calculator.recordTap(System.currentTimeMillis())
    }

    fun onReset() {
        _snapshot.value = calculator.reset()
    }
}
