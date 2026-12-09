package com.felipeserver.nous.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.detector.api.CURRENT_API
import com.android.tools.lint.client.api.Vendor

class NousIssueRegistry : IssueRegistry() {
    override val api: Int = CURRENT_API
    override val minApi: Int = CURRENT_API
    override val issues = listOf(NousGuardDetector.DIRECT_HAZE, NousGuardDetector.HARDCODED_COLOR, NousGuardDetector.HARDCODED_SHAPE)
    override val vendor = Vendor(vendorName = "NOUS", identifier = "com.felipeserver.nous", feedbackUrl = "https://github.com/felipeolimadev/Design-System-NOUS/issues")
}
