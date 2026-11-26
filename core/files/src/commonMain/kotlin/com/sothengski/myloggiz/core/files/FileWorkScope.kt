package com.sothengski.myloggiz.core.files

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Runs the work that follows a picker result: reading or copying the file and
 * delivering the result. It outlives the composable on purpose. If the screen
 * is recreated (rotation) while a file is read, the result still reaches the
 * latest `onResult`, which forwards it to the ViewModel that survived.
 */
internal val fileWorkScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
