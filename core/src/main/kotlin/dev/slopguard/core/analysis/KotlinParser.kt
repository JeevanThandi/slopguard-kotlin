package dev.slopguard.core.analysis

import org.jetbrains.kotlin.CoreEnvironmentDeprecation
import org.jetbrains.kotlin.cli.common.messages.MessageCollector
import org.jetbrains.kotlin.cli.create
import org.jetbrains.kotlin.cli.jvm.compiler.EnvironmentConfigFiles
import org.jetbrains.kotlin.cli.jvm.compiler.KotlinCoreEnvironment
import org.jetbrains.kotlin.com.intellij.openapi.Disposable
import org.jetbrains.kotlin.com.intellij.openapi.util.Disposer
import org.jetbrains.kotlin.com.intellij.psi.PsiFileFactory
import org.jetbrains.kotlin.config.CommonConfigurationKeys
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.idea.KotlinLanguage
import org.jetbrains.kotlin.psi.KtFile

/**
 * Wraps the Kotlin compiler's PSI front-end to turn source text into a [KtFile]
 * syntax tree — the Kotlin analogue of slopguard-swift's SwiftSyntax parser and
 * slopguard-typescript's `ts.createSourceFile`. No semantic analysis, no
 * bytecode: just parsing.
 *
 * The (relatively heavy) compiler environment is created once and reused across
 * every file in a scan. Call [close] when finished.
 */
class KotlinParser : AutoCloseable {
    private val disposable: Disposable = Disposer.newDisposable("slopguard-kotlin-parser")

    // KotlinCoreEnvironment is the compiler's standalone PSI entry point (detekt and
    // ktlint use it the same way). Kotlin 2.x marks it for a future rework, so its use
    // is an explicit opt-in; revisit when the compiler ships the replacement API.
    @OptIn(CoreEnvironmentDeprecation::class)
    private val factory: PsiFileFactory by lazy {
        val configuration = CompilerConfiguration.create(messageCollector = MessageCollector.NONE).apply {
            put(CommonConfigurationKeys.MODULE_NAME, "slopguard")
        }
        val environment = KotlinCoreEnvironment.createForProduction(
            disposable,
            configuration,
            EnvironmentConfigFiles.JVM_CONFIG_FILES,
        )
        PsiFileFactory.getInstance(environment.project)
    }

    /**
     * Parse [text] (reported under [name]) into a [KtFile]. Line separators are
     * normalized to `\n` first, as the compiler does when it reads a file: the
     * PSI lexer treats `\r` as a bad character. Line numbers are unchanged.
     */
    fun parse(name: String, text: String): KtFile {
        val psi = factory.createFileFromText(name, KotlinLanguage.INSTANCE, normalizeLineSeparators(text))
        return psi as? KtFile
            ?: throw IllegalStateException("PSI factory did not return a KtFile for $name")
    }

    override fun close() {
        Disposer.dispose(disposable)
    }

    companion object {
        /** `\r\n` and a lone `\r` become `\n`. Returns [text] itself when it holds no `\r`. */
        fun normalizeLineSeparators(text: String): String =
            if ('\r' !in text) text else text.replace("\r\n", "\n").replace('\r', '\n')
    }
}
