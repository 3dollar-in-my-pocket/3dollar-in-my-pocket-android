package com.threedollar.detekt.rules

import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType

internal fun KtFile.declaredClassNames(): List<String> =
    collectDescendantsOfType<KtClass>().mapNotNull { it.name }

internal fun KtFile.declaresClassEndingWith(suffixes: List<String>): Boolean =
    declaredClassNames().any { name -> suffixes.any { name.endsWith(it) } }

internal fun String.matchesAnyPrefix(prefixes: List<String>): String? =
    prefixes.firstOrNull { this == it || startsWith(it) }
