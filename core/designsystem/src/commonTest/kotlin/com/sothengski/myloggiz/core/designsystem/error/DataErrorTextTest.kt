package com.sothengski.myloggiz.core.designsystem.error

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_disk_full
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_load_failed
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_save_failed
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.presentation.UiText
import kotlin.test.Test

class DataErrorTextTest {

    @Test
    fun `a full disk says so for writes and reads`() {
        assertThat(DataError.Local.DISK_FULL.toWriteErrorText()).isEqualTo(UiText.Resource(Res.string.error_disk_full))
        assertThat(DataError.Local.DISK_FULL.toLoadErrorText()).isEqualTo(UiText.Resource(Res.string.error_disk_full))
    }

    @Test
    fun `other errors say the save or the load failed`() {
        listOf(DataError.Local.NOT_FOUND, DataError.Local.UNKNOWN).forEach { error ->
            assertThat(error.toWriteErrorText(), name = "$error write").isEqualTo(UiText.Resource(Res.string.error_save_failed))
            assertThat(error.toLoadErrorText(), name = "$error load").isEqualTo(UiText.Resource(Res.string.error_load_failed))
        }
    }
}
