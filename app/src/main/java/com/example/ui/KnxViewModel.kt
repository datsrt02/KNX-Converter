package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KnxConversion
import com.example.data.KnxConverter
import com.example.data.KnxDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UiTab {
    object Convert : UiTab()
    object History : UiTab()
    object Info : UiTab()
}

data class ConversionExplanation(
    val part1Hex: String = "",
    val part1Bin: String = "",
    val level1Bin: String = "",
    val level2Bin: String = "",
    val level1Dec: String = "",
    val level2Dec: String = "",
    val part2Hex: String = "",
    val part2Dec: String = "",
    val finalHex: String = "",
    val finalKnx: String = ""
)

class KnxViewModel(application: Application) : AndroidViewModel(application) {
    private val database = KnxDatabase.getDatabase(application)
    private val dao = database.knxDao()

    val history: StateFlow<List<KnxConversion>> = dao.getAllConversions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI States
    private val _currentTab = MutableStateFlow<UiTab>(UiTab.Convert)
    val currentTab = _currentTab.asStateFlow()

    // KNX Level Inputs
    private val _level1 = MutableStateFlow("1")
    val level1 = _level1.asStateFlow()

    private val _level2 = MutableStateFlow("3")
    val level2 = _level2.asStateFlow()

    private val _level3 = MutableStateFlow("10")
    val level3 = _level3.asStateFlow()

    // HEX Input
    private val _hexValue = MutableStateFlow("0B0A")
    val hexValue = _hexValue.asStateFlow()

    // Validation/Errors
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    // Dynamic conversion explanation
    private val _explanation = MutableStateFlow(ConversionExplanation())
    val explanation = _explanation.asStateFlow()

    init {
        updateExplanation()
    }

    fun selectTab(tab: UiTab) {
        _currentTab.value = tab
    }

    fun onLevel1Changed(value: String) {
        val filtered = value.filter { it.isDigit() }
        if (filtered.length <= 2) {
            _level1.value = filtered
            _errorMessage.value = null
            // Auto convert if valid
            if (filtered.isNotEmpty()) {
                val num = filtered.toIntOrNull() ?: 0
                if (num in 0..31) {
                    performKnxToHexConversion(silent = true)
                } else {
                    _errorMessage.value = "Level 1 must be between 0 and 31"
                }
            }
        }
    }

    fun onLevel2Changed(value: String) {
        val filtered = value.filter { it.isDigit() }
        if (filtered.length <= 1) {
            _level2.value = filtered
            _errorMessage.value = null
            // Auto convert if valid
            if (filtered.isNotEmpty()) {
                val num = filtered.toIntOrNull() ?: 0
                if (num in 0..7) {
                    performKnxToHexConversion(silent = true)
                } else {
                    _errorMessage.value = "Level 2 must be between 0 and 7"
                }
            }
        }
    }

    fun onLevel3Changed(value: String) {
        val filtered = value.filter { it.isDigit() }
        if (filtered.length <= 3) {
            _level3.value = filtered
            _errorMessage.value = null
            // Auto convert if valid
            if (filtered.isNotEmpty()) {
                val num = filtered.toIntOrNull() ?: 0
                if (num in 0..255) {
                    performKnxToHexConversion(silent = true)
                } else {
                    _errorMessage.value = "Level 3 must be between 0 and 255"
                }
            }
        }
    }

    fun onHexChanged(value: String) {
        // Allow brackets and spaces, but filter down for conversion
        val filtered = value.uppercase().filter { it.isDigit() || it in 'A'..'F' || it == '[' || it == ']' }
        if (filtered.filter { it.isDigit() || it in 'A'..'F' }.length <= 4) {
            _hexValue.value = filtered
            _errorMessage.value = null

            // Auto convert if valid length
            val digitsOnly = filtered.filter { it.isDigit() || it in 'A'..'F' }
            if (digitsOnly.isNotEmpty()) {
                performHexToKnxConversion(silent = true)
            }
        }
    }

    fun triggerKnxToHex() {
        performKnxToHexConversion(silent = false, saveToHistory = true)
    }

    fun triggerHexToKnx() {
        performHexToKnxConversion(silent = false, saveToHistory = true)
    }

    private fun performKnxToHexConversion(silent: Boolean, saveToHistory: Boolean = false) {
        val l1 = _level1.value.toIntOrNull()
        val l2 = _level2.value.toIntOrNull()
        val l3 = _level3.value.toIntOrNull()

        if (l1 == null || l2 == null || l3 == null) {
            if (!silent) _errorMessage.value = "Please fill in all KNX address fields"
            return
        }

        if (l1 !in 0..31 || l2 !in 0..7 || l3 !in 0..255) {
            if (!silent) _errorMessage.value = "Invalid KNX values. L1: 0-31, L2: 0-7, L3: 0-255."
            return
        }

        _errorMessage.value = null
        val hex = KnxConverter.knxToHex(l1, l2, l3)
        _hexValue.value = hex

        updateExplanation()

        if (saveToHistory) {
            saveConversion(l1, l2, l3, hex, "KNX_TO_HEX")
        }
    }

    private fun performHexToKnxConversion(silent: Boolean, saveToHistory: Boolean = false) {
        val cleanHex = _hexValue.value.uppercase()
            .replace("[", "")
            .replace("]", "")
            .replace(" ", "")

        if (cleanHex.isEmpty()) {
            if (!silent) _errorMessage.value = "Please enter a hexadecimal value"
            return
        }

        val result = KnxConverter.hexToKnx(cleanHex)
        if (result == null) {
            if (!silent) _errorMessage.value = "Invalid hex value. Enter up to 4 characters (e.g., 0B0A)"
            return
        }

        _errorMessage.value = null
        _level1.value = result.first.toString()
        _level2.value = result.second.toString()
        _level3.value = result.third.toString()

        updateExplanation()

        if (saveToHistory) {
            saveConversion(result.first, result.second, result.third, cleanHex.padStart(4, '0'), "HEX_TO_KNX")
        }
    }

    private fun updateExplanation() {
        val l1 = _level1.value.toIntOrNull() ?: 0
        val l2 = _level2.value.toIntOrNull() ?: 0
        val l3 = _level3.value.toIntOrNull() ?: 0

        val highByte = ((l1.coerceIn(0, 31) shl 3) or l2.coerceIn(0, 7))
        val lowByte = l3.coerceIn(0, 255)

        val part1Hex = "%02X".format(highByte)
        val part2Hex = "%02X".format(lowByte)

        // Part 1 binary representation
        val part1BinStr = highByte.toString(2).padStart(8, '0')
        // split into 5 bits and 3 bits
        val l1BinStr = part1BinStr.substring(0, 5)
        val l2BinStr = part1BinStr.substring(5, 8)

        _explanation.value = ConversionExplanation(
            part1Hex = part1Hex,
            part1Bin = part1BinStr,
            level1Bin = l1BinStr,
            level2Bin = l2BinStr,
            level1Dec = l1.toString(),
            level2Dec = l2.toString(),
            part2Hex = part2Hex,
            part2Dec = lowByte.toString(),
            finalHex = "$part1Hex$part2Hex",
            finalKnx = "$l1/$l2/$lowByte"
        )
    }

    private fun saveConversion(l1: Int, l2: Int, l3: Int, hex: String, direction: String) {
        viewModelScope.launch {
            try {
                // Check if last conversion in history is identical, to avoid spam
                val newConv = KnxConversion(
                    timestamp = System.currentTimeMillis(),
                    level1 = l1,
                    level2 = l2,
                    level3 = l3,
                    hexValue = hex,
                    direction = direction
                )
                dao.insertConversion(newConv)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadConversion(conversion: KnxConversion) {
        _level1.value = conversion.level1.toString()
        _level2.value = conversion.level2.toString()
        _level3.value = conversion.level3.toString()
        _hexValue.value = conversion.hexValue
        _errorMessage.value = null
        updateExplanation()
        _currentTab.value = UiTab.Convert
    }

    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch {
            try {
                dao.deleteConversion(id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            try {
                dao.clearAllConversions()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleFavorite(conversion: KnxConversion) {
        viewModelScope.launch {
            try {
                dao.updateFavorite(conversion.id, !conversion.isFavorite)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
