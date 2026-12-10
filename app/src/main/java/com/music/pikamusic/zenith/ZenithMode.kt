package com.music.pikamusic.zenith

import android.content.Context

/**
 * Zenith's two modes, owned by rev.
 *
 * - [MUSIC] is the listening experience inherited from PikaMusic: Home,
 *   Explore, Radio, Library and Search tabs, all audio-first.
 * - [VIDEO] is the watch experience: a full YouTube surface (search, home
 *   feed, subscriptions, Shorts and fullscreen playback) inside the same app.
 *
 * The bottom tab bar is the switch: tapping the Videos tab enters video mode,
 * tapping any music tab (or the "Music" segment on the video screen) returns.
 * The last mode is remembered in SharedPreferences so the choice survives
 * restarts; the tab state itself stays the source of truth while running.
 */
enum class ZenithMode {
    MUSIC,
    VIDEO,
    ;

    companion object {
        private const val PREFS = "zenith_prefs"
        private const val KEY_MODE = "mode"

        /** Tab indices must match MainActivity's TAB_* constants. */
        fun modeForTab(tab: Int): ZenithMode =
            if (tab == TAB_VIDEO) VIDEO else MUSIC

        fun isVideoTab(tab: Int): Boolean = tab == TAB_VIDEO

        fun save(context: Context, mode: ZenithMode) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_MODE, mode.name)
                .apply()
        }

        fun load(context: Context): ZenithMode {
            val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_MODE, null)
            return entries.firstOrNull { it.name == name } ?: MUSIC
        }
    }
}

/** Returned to the music tabs from the Videos tab (see MainActivity). */
const val TAB_VIDEO = 4
