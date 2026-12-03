package com.ts.touchdownstudy.data.remote

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("touchdown_user_prefs", Context.MODE_PRIVATE)
    }

    private val _themeIndexState = MutableStateFlow(prefs.getInt("selected_theme_index", 0))
    val themeIndexState: StateFlow<Int> = _themeIndexState.asStateFlow()

    var userId: Int
        get() = prefs.getInt("user_id", -1)
        set(value) = prefs.edit().putInt("user_id", value).apply()

    var username: String?
        get() = prefs.getString("username", null)
        set(value) = prefs.edit().putString("username", value).apply()

    var activeSessionId: Int?
        get() {
            val id = prefs.getInt("active_session_id", -1)
            return if (id == -1) null else id
        }
        set(value) = prefs.edit().putInt("active_session_id", value ?: -1).apply()

    var selectedThemeIndex: Int
        get() = prefs.getInt("selected_theme_index", 0)
        set(value) {
            prefs.edit().putInt("selected_theme_index", value).apply()
            _themeIndexState.value = value
        }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
