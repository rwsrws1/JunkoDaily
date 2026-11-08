package com.junko.junkodaily.core.common

import androidx.compose.runtime.compositionLocalOf

/**
 * Check-in sound effects stay on unless Settings turns them off.
 */
val LocalSoundEffectsEnabled = compositionLocalOf { true }

/**
 * Button haptics stay on unless Settings turns them off.
 */
val LocalHapticFeedbackEnabled = compositionLocalOf { true }

/**
 * Note images on detail pages start collapsed unless Settings enlarges them.
 */
val LocalNoteImageDefaultExpanded = compositionLocalOf { false }
