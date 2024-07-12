package com.example.dermaadvisor.utils

import android.content.Context
import android.os.Build
import androidx.annotation.Keep
import java.util.Locale

@Keep
object LocaleHelper {
    private const val SELECTED_LANGUAGE = "Locale.Helper.Selected.Language"
    private const val LANGUAGE_PREF = "language_pref"

    fun onAttach(context: Context): Context {
        return onAttach(context, Locale.getDefault().language)
    }

    private fun onAttach(context: Context, defaultLanguage: String): Context {
        val lang = getPersistedData(context, defaultLanguage)
        return context.setLocale(lang)
    }

    fun getLanguage(context: Context): String {
        return getPersistedData(context, Locale.getDefault().language)
    }

    fun Context.setLocale(language: String): Context {
        persist(this, language)
        return updateResourcesLegacy(language)
    }

    private fun getPersistedData(context: Context, defaultLanguage: String): String {
        val preferences = context.getSharedPreferences(LANGUAGE_PREF, Context.MODE_PRIVATE)
        return preferences.getString(SELECTED_LANGUAGE, defaultLanguage) ?: "en"
    }

    private fun persist(context: Context, language: String?) {
        val preferences = context.getSharedPreferences(LANGUAGE_PREF, Context.MODE_PRIVATE)
        val editor = preferences.edit()
        editor.putString(SELECTED_LANGUAGE, language)
        editor.apply()
    }


    private fun Context.updateResourcesLegacy(language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val resources = resources
        val configuration = resources.configuration
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) configuration.setLocale(locale)
        else configuration.locale = locale
        configuration.setLayoutDirection(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)
        return this
    }
}