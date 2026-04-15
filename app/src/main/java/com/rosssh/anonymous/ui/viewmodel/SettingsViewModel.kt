package com.rosssh.anonymous.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.rosssh.anonymous.data.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("anonymous_prefs", Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(loadPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private fun loadPreferences(): UserPreferences {
        return UserPreferences(
            gender = prefs.getString("gender", "any") ?: "any",
            preferredGender = prefs.getString("preferredGender", "any") ?: "any",
            countryCode = prefs.getString("countryCode", "") ?: "",
            autoCameraOn = prefs.getBoolean("autoCameraOn", true),
            autoMicOn = prefs.getBoolean("autoMicOn", true),
            agreedToTerms = prefs.getBoolean("agreedToTerms", false)
        )
    }

    fun updateGender(gender: String) {
        prefs.edit().putString("gender", gender).apply()
        _preferences.value = _preferences.value.copy(gender = gender)
    }

    fun updatePreferredGender(preferredGender: String) {
        prefs.edit().putString("preferredGender", preferredGender).apply()
        _preferences.value = _preferences.value.copy(preferredGender = preferredGender)
    }

    fun updateCountryCode(countryCode: String) {
        prefs.edit().putString("countryCode", countryCode).apply()
        _preferences.value = _preferences.value.copy(countryCode = countryCode)
    }

    fun updateAutoCameraOn(enabled: Boolean) {
        prefs.edit().putBoolean("autoCameraOn", enabled).apply()
        _preferences.value = _preferences.value.copy(autoCameraOn = enabled)
    }

    fun updateAutoMicOn(enabled: Boolean) {
        prefs.edit().putBoolean("autoMicOn", enabled).apply()
        _preferences.value = _preferences.value.copy(autoMicOn = enabled)
    }

    fun agreeToTerms() {
        prefs.edit().putBoolean("agreedToTerms", true).apply()
        _preferences.value = _preferences.value.copy(agreedToTerms = true)
    }

    fun hasAgreedToTerms(): Boolean = _preferences.value.agreedToTerms
}
