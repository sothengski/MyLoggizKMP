package com.sothengski.myloggiz.convention

import org.gradle.api.Project

/** Root package of the app. Every module's package and Android namespace derive from it. */
const val BASE_PACKAGE = "com.sothengski.myloggiz"

/** `:feature:search:domain` → `com.sothengski.myloggiz.feature.search.domain` */
fun Project.pathToPackageName(): String =
    BASE_PACKAGE + path.replace(':', '.').lowercase()

/**
 * Gradle group derived from the module path, so modules that share a name
 * (`:core:data`, `:feature:search:data`) still get unique coordinates.
 */
internal fun Project.pathToGroup(): String =
    pathToPackageName().substringBeforeLast('.')
