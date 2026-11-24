package com.sothengski.myloggiz.core.domain

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import assertk.assertions.messageContains
import kotlin.test.Test

class ResultTest {

    private enum class TestError : Error { FIRST, SECOND }

    private val success: Result<Int, TestError> = Result.Success(41)
    private val failure: Result<Int, TestError> = Result.Error(TestError.SECOND)

    @Test
    fun `map transforms the data of a success exactly once`() {
        var calls = 0

        val mapped = success.map { calls++; it + 1 }

        assertThat(mapped).isEqualTo(Result.Success(42))
        assertThat(calls).isEqualTo(1)
    }

    @Test
    fun `map never calls the transform on an error and keeps the original error`() {
        var called = false

        val mapped = failure.map { called = true; it.toString() }

        assertThat(mapped).isEqualTo(Result.Error(TestError.SECOND))
        assertThat(called).isEqualTo(false)
    }

    @Test
    fun `map to null stays a success instead of becoming an error`() {
        val mapped: Result<String?, TestError> = success.map { null }

        assertThat(mapped).isInstanceOf<Result.Success<String?>>()
        assertThat((mapped as Result.Success).data).isNull()
    }

    @Test
    fun `an exception thrown by the transform propagates instead of becoming an error`() {
        assertFailure {
            success.map { error("boom") }
        }.messageContains("boom")
    }

    @Test
    fun `onSuccess runs once with the data and returns the same result`() {
        val seen = mutableListOf<Int>()

        val returned = success.onSuccess { seen += it }

        assertThat(seen).isEqualTo(listOf(41))
        assertThat(returned).isSameInstanceAs(success)
    }

    @Test
    fun `onSuccess does not run on an error and returns the same result`() {
        var called = false

        val returned = failure.onSuccess { called = true }

        assertThat(called).isEqualTo(false)
        assertThat(returned).isSameInstanceAs(failure)
    }

    @Test
    fun `onFailure runs once with the error and returns the same result`() {
        val seen = mutableListOf<TestError>()

        val returned = failure.onFailure { seen += it }

        assertThat(seen).isEqualTo(listOf(TestError.SECOND))
        assertThat(returned).isSameInstanceAs(failure)
    }

    @Test
    fun `onFailure does not run on a success and returns the same result`() {
        var called = false

        val returned = success.onFailure { called = true }

        assertThat(called).isEqualTo(false)
        assertThat(returned).isSameInstanceAs(success)
    }

    @Test
    fun `chaining onSuccess and onFailure runs exactly one branch per result`() {
        val log = mutableListOf<String>()

        success.onSuccess { log += "success" }.onFailure { log += "failure" }
        failure.onSuccess { log += "success" }.onFailure { log += "failure" }

        assertThat(log).isEqualTo(listOf("success", "failure"))
    }

    @Test
    fun `asEmptyResult turns a success into Unit`() {
        assertThat(success.asEmptyResult()).isEqualTo(Result.Success(Unit))
    }

    @Test
    fun `asEmptyResult keeps the specific error`() {
        val empty = Result.Error(TestError.FIRST).asEmptyResult()

        assertThat(empty).isEqualTo(Result.Error(TestError.FIRST))
        assertThat(empty is Result.Error).isTrue()
    }
}
