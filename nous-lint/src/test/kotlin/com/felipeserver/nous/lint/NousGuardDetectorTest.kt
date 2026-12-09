package com.felipeserver.nous.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Issue

class NousGuardDetectorTest : LintDetectorTest() {
    override fun getDetector(): Detector = NousGuardDetector()
    override fun getIssues(): List<Issue> = listOf(NousGuardDetector.DIRECT_HAZE, NousGuardDetector.HARDCODED_COLOR)

    fun testDirectHazeWarns() {
        lint().files(
            kotlin("package dev.chrisbanes.haze\nfun hazeGlass() {}"),
            kotlin("package sample\nimport dev.chrisbanes.haze.hazeGlass\nfun component() { hazeGlass() }")
        ).allowMissingSdk().run().expectWarningCount(1)
    }

    fun testUnrelatedMethodIsIgnored() {
        lint().files(kotlin("package sample\nfun hazeGlass() {}\nfun component() { hazeGlass() }"))
            .allowMissingSdk().run().expectClean()
    }
}
