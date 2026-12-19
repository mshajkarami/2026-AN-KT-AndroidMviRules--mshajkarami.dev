package dev.mshajkarami.architecture

import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * Zero-dependency Automated Android Architecture Gate (runs inside `./gradlew :app:testDebugUnitTest`).
 * Enforces:
 * 1. Pure Domain Layer (zero Compose / Retrofit / OkHttp / Room / Android Context imports)
 * 2. Presentation UI Isolation (no direct Retrofit or Room DAO imports in Compose UI)
 * 3. File Size Cap (<= 400 lines for all new files; legacy monoliths pinned via LEGACY_FILE_LINE_CAPS)
 * 4. Zero Hardcoded AI / API Secrets across both src/main and src/test
 */
class ArchitectureRulesTest {

    companion object {
        private const val MAX_NEW_FILE_LINES = 400

        /**
         * Retrofit Boy Scout Rule: pin existing legacy files (> 400 lines) at their current count
         * so they can ONLY shrink over time. Keep empty on Greenfield projects.
         */
        private val LEGACY_FILE_LINE_CAPS: Map<String, Int> = emptyMap()

        private val FORBIDDEN_DOMAIN_IMPORTS = listOf(
            "import androidx.compose.",
            "import retrofit2.",
            "import okhttp3.",
            "import androidx.room.",
            "import android.content.",
            "import android.app.",
            "import android.view."
        )

        private val FORBIDDEN_UI_IMPORTS = listOf(
            "import retrofit2.",
            "import okhttp3.",
            "import androidx.room."
        )

        private val SECRET_PATTERNS = listOf(
            Regex("""sk-[A-Za-z0-9]{15,}"""),
            Regex("""AQ\.[A-Za-z0-9_\-]{15,}""")
        )
    }

    private fun resolveSrcDir(subPath: String): File {
        val candidates = listOf(
            File("src/$subPath"),
            File("app/src/$subPath")
        )
        return candidates.firstOrNull { it.exists() && it.isDirectory }
            ?: error("Could not locate Android source directory: src/$subPath")
    }

    private fun kotlinFilesIn(root: File): List<File> =
        root.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

    @Test
    fun `domain layer has zero framework, networking, or UI imports`() {
        val mainDir = resolveSrcDir("main/java")
        val violations = mutableListOf<String>()

        kotlinFilesIn(mainDir)
            .filter { it.invariantSeparatorsPath.contains("/domain/") }
            .forEach { file ->
                file.readLines().forEachIndexed { idx, line ->
                    val trimmed = line.trim()
                    FORBIDDEN_DOMAIN_IMPORTS.firstOrNull { trimmed.startsWith(it) }?.let { bad ->
                        violations.add("${file.name}:${idx + 1} imports forbidden '$bad'")
                    }
                }
            }

        if (violations.isNotEmpty()) {
            fail("Domain purity violations:\n${violations.joinToString("\n")}")
        }
    }

    @Test
    fun `presentation ui composables never import networking or room directly`() {
        val mainDir = resolveSrcDir("main/java")
        val violations = mutableListOf<String>()

        kotlinFilesIn(mainDir)
            .filter { it.invariantSeparatorsPath.contains("/presentation/ui/") }
            .forEach { file ->
                file.readLines().forEachIndexed { idx, line ->
                    val trimmed = line.trim()
                    FORBIDDEN_UI_IMPORTS.firstOrNull { trimmed.startsWith(it) }?.let { bad ->
                        violations.add("${file.name}:${idx + 1} imports forbidden '$bad'")
                    }
                }
            }

        if (violations.isNotEmpty()) {
            fail("Presentation UI layer violations:\n${violations.joinToString("\n")}")
        }
    }

    @Test
    fun `kotlin source files obey 400-line modularity cap`() {
        val mainDir = resolveSrcDir("main/java")
        val violations = mutableListOf<String>()

        kotlinFilesIn(mainDir).forEach { file ->
            val lineCount = file.readLines().size
            val allowedCap = LEGACY_FILE_LINE_CAPS[file.name] ?: MAX_NEW_FILE_LINES
            if (lineCount > allowedCap) {
                violations.add("${file.name}: $lineCount lines (max allowed: $allowedCap)")
            }
        }

        if (violations.isNotEmpty()) {
            fail("Modularity cap violations:\n${violations.joinToString("\n")}")
        }
    }

    @Test
    fun `main and test sources contain zero hardcoded API keys`() {
        val violations = mutableListOf<String>()
        val scanDirs = listOfNotNull(
            runCatching { resolveSrcDir("main/java") }.getOrNull(),
            runCatching { resolveSrcDir("test/java") }.getOrNull()
        )

        scanDirs.flatMap(::kotlinFilesIn)
            .filterNot { it.name == "ArchitectureRulesTest.kt" }
            .forEach { file ->
                file.readLines().forEachIndexed { idx, line ->
                    if (SECRET_PATTERNS.any { it.containsMatchIn(line) }) {
                        violations.add("${file.name}:${idx + 1} matches secret pattern")
                    }
                }
            }

        if (violations.isNotEmpty()) {
            fail("Hardcoded secret violations:\n${violations.joinToString("\n")}")
        }
    }
}
