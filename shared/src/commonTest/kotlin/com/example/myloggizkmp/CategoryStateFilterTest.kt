package com.example.myloggizkmp

import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.ui.home.category.CategoryState
import kotlin.test.Test
import kotlin.test.assertEquals

class CategoryStateFilterTest {

    private val categories = listOf(
        Category(id = "1", name = "Work",     description = "Office tasks"),
        Category(id = "2", name = "Personal", description = "Home errands"),
        Category(id = "3", name = "Shopping", description = "Things to buy"),
    )

    @Test
    fun `empty query returns all categories`() {
        val state = CategoryState(categories = categories, searchQuery = "")
        assertEquals(3, state.filteredCategories.size)
    }

    @Test
    fun `search by name is case insensitive`() {
        val state = CategoryState(categories = categories, searchQuery = "work")
        assertEquals(1, state.filteredCategories.size)
        assertEquals("Work", state.filteredCategories.first().name)
    }

    @Test
    fun `search by description`() {
        val state = CategoryState(categories = categories, searchQuery = "errands")
        assertEquals(1, state.filteredCategories.size)
        assertEquals("Personal", state.filteredCategories.first().name)
    }

    @Test
    fun `no match returns empty list`() {
        val state = CategoryState(categories = categories, searchQuery = "zzznomatch")
        assertEquals(0, state.filteredCategories.size)
    }
}
