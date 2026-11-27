package com.sothengski.myloggiz.core.designsystem.icons

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import assertk.assertThat
import assertk.assertions.containsOnly
import assertk.assertions.each
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEmpty
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import kotlin.test.Test

class PocketIconsTest {

    private fun PocketIconSet.all(): List<ImageVector> = listOf(
        Search, Import, Pencil, Eye, Pin, Unpin, More, BackIos, BackAndroid, Close, Export, Trash,
        Check, CheckCircle, Alert, Note, SearchOff, Heading, Bold, Italic, BulletedList, Checklist,
        Quote, Code, Link, Sun, Moon,
    )

    private fun ImageVector.paths(): List<VectorPath> {
        fun VectorGroup.flatten(): List<VectorPath> = flatMap { node ->
            when (node) {
                is VectorPath -> listOf(node)
                is VectorGroup -> node.flatten()
            }
        }
        return root.flatten()
    }

    @Test
    fun `every icon in every set builds on the 24dp grid with drawable paths`() {
        listOf(PocketIcons, PocketIcons.Small, PocketIcons.Large).forEach { set ->
            val icons = set.all()
            assertThat(icons).hasSize(27)
            icons.forEach { icon ->
                assertThat(icon.viewportWidth, name = icon.name).isEqualTo(24f)
                assertThat(icon.viewportHeight, name = icon.name).isEqualTo(24f)
                assertThat(icon.paths(), name = icon.name).isNotEmpty()
                icon.paths().forEach { path ->
                    assertThat(path.pathData, name = icon.name).isNotEmpty()
                }
            }
        }
    }

    @Test
    fun `stroke width follows the set so icons look the same weight at 16 24 and 40dp`() {
        val expected = mapOf(PocketIcons to 1.8f, PocketIcons.Small to 2f, PocketIcons.Large to 1.6f)
        expected.forEach { (set, width) ->
            set.all().filter { it !== set.Bold }.forEach { icon ->
                assertThat(icon.paths().map { it.strokeLineWidth }.toSet(), name = icon.name)
                    .containsOnly(width)
            }
        }
    }

    @Test
    fun `bold keeps its own heavier stroke in every set`() {
        listOf(PocketIcons, PocketIcons.Small, PocketIcons.Large).forEach { set ->
            assertThat(set.Bold.paths().map { it.strokeLineWidth }).each { it.isEqualTo(2.1f) }
        }
    }

    @Test
    fun `only dots are filled and every path is stroked`() {
        PocketIcons.all().forEach { icon ->
            icon.paths().forEach { assertThat(it.stroke, name = icon.name).isNotNull() }
        }
        assertThat(PocketIcons.More.paths().all { it.fill != null }).isTrue()
        assertThat(PocketIcons.Alert.paths().count { it.fill != null }).isEqualTo(1)
        assertThat(PocketIcons.BulletedList.paths().count { it.fill != null }).isEqualTo(3)
        assertThat(PocketIcons.Search.paths().first().fill).isNull()
    }

    @Test
    fun `icons are built once and reused`() {
        assertThat(PocketIcons.Search).isSameInstanceAs(PocketIcons.Search)
    }
}
