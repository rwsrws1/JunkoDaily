package com.junko.junkodaily.core.designsystem

import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.window.core.layout.WindowSizeClass

fun WindowAdaptiveInfo.isTabletLandscape(): Boolean =
    this.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) &&
            this.windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) &&
            !this.windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND)

fun WindowAdaptiveInfo.isTabletPortrait(): Boolean =
    windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
            && windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND)

fun WindowAdaptiveInfo.isDoubleFold(): Boolean =
    this.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) &&
            !this.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND) &&
            this.windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) &&
            !this.windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND)

fun WindowAdaptiveInfo.isPhoneLandscape(): Boolean =
    this.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) &&
            !this.windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)

fun WindowAdaptiveInfo.usesNavigationRail(): Boolean = isPhoneLandscape() || isDoubleFold() || isTabletLandscape() || isTabletPortrait()

fun WindowAdaptiveInfo.isLandscapeMedium(): Boolean = isPhoneLandscape() || isDoubleFold() || isTabletLandscape() || isTabletPortrait()

fun WindowAdaptiveInfo.isTablet(): Boolean = isTabletLandscape() || isTabletPortrait()
