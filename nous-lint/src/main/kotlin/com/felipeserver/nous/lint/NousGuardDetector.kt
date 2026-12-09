package com.felipeserver.nous.lint

import com.android.tools.lint.detector.api.*
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.ULiteralExpression

class NousGuardDetector : Detector(), SourceCodeScanner {
    override fun getApplicableMethodNames() = listOf("hazeSource", "hazeGlass", "hazeBlur", "Color", "RoundedCornerShape")

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        val owner = method.containingClass?.qualifiedName ?: return
        val path = context.file.invariantSeparatorsPath.lowercase()
        if (path.contains("/designsystem/src/") || path.contains("/catalog/src/")) return
        if (owner.startsWith("dev.chrisbanes.haze.") && method.name.startsWith("haze")) {
            context.report(DIRECT_HAZE, node, context.getLocation(node),
                "Shared optical controls must use the NOUS material APIs; migrate this direct Haze call.")
            return
        }
        // These are advisory: product-specific visualization and platform assets may require constants.
        if (path.contains("/theme/") || path.contains("/designsystem/")) return
        val first = node.valueArguments.firstOrNull() ?: return
        if (method.name == "Color" && owner.startsWith("androidx.compose.ui.graphics.") && first is ULiteralExpression) {
            context.report(HARDCODED_COLOR, node, context.getLocation(node), "Use a semantic NOUS color token or document a product-specific exception.")
        }
        if (method.name == "RoundedCornerShape" && owner.startsWith("androidx.compose.foundation.shape.") &&
            first.asSourceString().matches(Regex("[0-9]+\\.dp"))) {
            context.report(HARDCODED_SHAPE, node, context.getLocation(node), "Use a NOUS shape token or document a structural exception.")
        }
    }

    companion object {
        private val impl = Implementation(NousGuardDetector::class.java, Scope.JAVA_FILE_SCOPE)
        val DIRECT_HAZE: Issue = Issue.create("NousDirectHazeUsage", "Direct Haze engine usage",
            "Optical effects must be encapsulated by the shared design system; existing product-specific uses require reviewed migration.",
            Category.CORRECTNESS, 6, Severity.WARNING, impl)
        val HARDCODED_COLOR: Issue = Issue.create("NousHardcodedColor", "Hardcoded UI color",
            "Shared interface colors should use semantic tokens. Product-specific visualizations may document exceptions.",
            Category.CORRECTNESS, 4, Severity.WARNING, impl)
        val HARDCODED_SHAPE: Issue = Issue.create("NousHardcodedShape", "Hardcoded UI shape",
            "Shared shapes should use centrally maintained tokens. Product-specific structural values may be exceptions.",
            Category.CORRECTNESS, 4, Severity.WARNING, impl)
    }
}
