package com.cappielloantonio.tempo

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.cappielloantonio.tempo.github.Github
import com.cappielloantonio.tempo.helper.ThemeHelper
import com.cappielloantonio.tempo.subsonic.Subsonic
import com.cappielloantonio.tempo.subsonic.SubsonicPreferences
import com.cappielloantonio.tempo.util.Preferences
import com.google.android.material.color.DynamicColors

class App : Application() {

    val preferences: SharedPreferences
        get() {
            var prefs = companionPreferences
            if (prefs == null) {
                prefs = PreferenceManager.getDefaultSharedPreferences(getContext())
                companionPreferences = prefs
            }
            return prefs!!
        }

    override fun onCreate() {
        super.onCreate()

        DynamicColors.applyToActivitiesIfAvailable(this)

        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(applicationContext)
        val themePref = sharedPreferences.getString(Preferences.THEME, ThemeHelper.DEFAULT_MODE) ?: ThemeHelper.DEFAULT_MODE
        ThemeHelper.applyTheme(themePref)

        instance = App()
        context = applicationContext
        companionPreferences = PreferenceManager.getDefaultSharedPreferences(this)
    }

    companion object {
        private var instance: App? = null
        private var context: Context? = null
        private var subsonic: Subsonic? = null
        private var github: Github? = null
        private var companionPreferences: SharedPreferences? = null

        @JvmStatic
        fun getInstance(): App {
            if (instance == null) {
                instance = App()
            }
            return instance!!
        }

        @JvmStatic
        fun getContext(): Context {
            if (context == null) {
                context = getInstance()
            }
            return context!!
        }

        @JvmStatic
        fun getSubsonicClientInstance(override: Boolean): Subsonic {
            if (subsonic == null || override) {
                subsonic = getSubsonicClient()
            }
            return subsonic!!
        }

        @JvmStatic
        fun getGithubClientInstance(): Github {
            if (github == null) {
                github = Github()
            }
            return github!!
        }

        @JvmStatic
        fun refreshSubsonicClient() {
            subsonic = getSubsonicClient()
        }

        private fun getSubsonicClient(): Subsonic {
            val subsonicPreferences = getSubsonicPreferences()

            val auth = subsonicPreferences.authentication
            if (auth != null) {
                if (auth.password != null) {
                    Preferences.setPassword(auth.password)
                }
                if (auth.token != null) {
                    Preferences.setToken(auth.token)
                }
                if (auth.salt != null) {
                    Preferences.setSalt(auth.salt)
                }
            }

            return Subsonic(subsonicPreferences)
        }

        private fun getSubsonicPreferences(): SubsonicPreferences {
            val server = Preferences.getInUseServerAddress()
            val username = Preferences.getUser()
            val password = Preferences.getPassword()
            val token = Preferences.getToken()
            val salt = Preferences.getSalt()
            val isLowSecurity = Preferences.isLowScurity()

            val subsonicPreferences = SubsonicPreferences()
            subsonicPreferences.serverUrl = server
            subsonicPreferences.username = username
            subsonicPreferences.setAuthentication(password, token, salt, isLowSecurity)

            return subsonicPreferences
        }
    }
}
