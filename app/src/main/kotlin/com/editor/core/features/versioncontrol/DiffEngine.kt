package com.editor.core.features.versioncontrol

/**
 * Pure Kotlin utility for computing and applying text diffs.
 * Implements line-based diff computation and patch application for version control.
 * No external dependencies; uses efficient line-by-line comparison.
 */
object DiffEngine {

    /**
     * Computes a unified diff format patch between two text versions.
     * Uses a line-by-line comparison algorithm to identify insertions, deletions, and modifications.
     * Returns complete patch in a compact text format.
     *
     * @param oldText Base text version
     * @param newText Modified text version
     * @return Unified diff format string representing the changes
     */
    fun computeDiff(oldText: String, newText: String): String {
        if (oldText == newText) {
            return ""
        }

        val oldLines = oldText.lines()
        val newLines = newText.lines()

        val diffLines = mutableListOf<String>()

        // Simple LCS-like approach for line matching
        val lcs = computeLongestCommonSubsequence(oldLines, newLines)
        var oldIdx = 0
        var newIdx = 0

        for (commonLine in lcs) {
            // Find deletions before this common line
            while (oldIdx < oldLines.size && oldLines[oldIdx] != commonLine) {
                diffLines.add("- ${oldLines[oldIdx]}")
                oldIdx++
            }
            // Find insertions before this common line
            while (newIdx < newLines.size && newLines[newIdx] != commonLine) {
                diffLines.add("+ ${newLines[newIdx]}")
                newIdx++
            }
            // Skip the common line in both
            if (oldIdx < oldLines.size) oldIdx++
            if (newIdx < newLines.size) newIdx++
            diffLines.add("  $commonLine")
        }

        // Add remaining deletions
        while (oldIdx < oldLines.size) {
            diffLines.add("- ${oldLines[oldIdx]}")
            oldIdx++
        }

        // Add remaining insertions
        while (newIdx < newLines.size) {
            diffLines.add("+ ${newLines[newIdx]}")
            newIdx++
        }

        return diffLines.joinToString("\n")
    }

    /**
     * Applies a unified diff format patch to a base text.
     * Reconstructs the modified text by processing patch operations.
     * Handles insertions (+), deletions (-), and context lines.
     *
     * @param baseText Original text to apply patch to
     * @param patchText Unified diff format patch string
     * @return Patched text with all modifications applied
     * @throws IllegalArgumentException if patch cannot be applied
     */
    fun applyPatch(baseText: String, patchText: String): String {
        if (patchText.isBlank()) {
            return baseText
        }

        val baseLines = baseText.lines().toMutableList()
        val patchLines = patchText.lines()

        var baseIdx = 0
        val resultLines = mutableListOf<String>()

        for (patchLine in patchLines) {
            when {
                patchLine.startsWith("+ ") -> {
                    // Insertion operation
                    resultLines.add(patchLine.substring(2))
                }
                patchLine.startsWith("- ") -> {
                    // Deletion operation
                    val expectedLine = patchLine.substring(2)
                    if (baseIdx < baseLines.size && baseLines[baseIdx] == expectedLine) {
                        baseIdx++
                    } else {
                        throw IllegalArgumentException(
                            "Patch mismatch at line: expected '$expectedLine' but got '${
                                baseLines.getOrNull(baseIdx)
                            }'"
                        )
                    }
                }
                patchLine.startsWith("  ") -> {
                    // Context line (unchanged)
                    val contextLine = patchLine.substring(2)
                    if (baseIdx < baseLines.size && baseLines[baseIdx] == contextLine) {
                        resultLines.add(contextLine)
                        baseIdx++
                    } else {
                        throw IllegalArgumentException(
                            "Patch mismatch at context: expected '$contextLine' but got '${
                                baseLines.getOrNull(baseIdx)
                            }'"
                        )
                    }
                }
            }
        }

        // Add remaining lines if patch is incomplete
        while (baseIdx < baseLines.size) {
            resultLines.add(baseLines[baseIdx])
            baseIdx++
        }

        return resultLines.joinToString("\n")
    }

    /**
     * Computes the longest common subsequence of lines between two texts.
     * Used internally for efficient diff computation.
     *
     * @param oldLines Lines from original text
     * @param newLines Lines from modified text
     * @return List of common lines in order
     */
    private fun computeLongestCommonSubsequence(
        oldLines: List<String>,
        newLines: List<String>
    ): List<String> {
        val m = oldLines.size
        val n = newLines.size

        // Dynamic programming table
        val dp = Array(m + 1) { IntArray(n + 1) }

        for (i in 1..m) {
            for (j in 1..n) {
                if (oldLines[i - 1] == newLines[j - 1]) {
                    dp[i][j] = dp[i - 1][j - 1] + 1
                } else {
                    dp[i][j] = maxOf(dp[i - 1][j], dp[i][j - 1])
                }
            }
        }

        // Reconstruct the LCS
        val lcs = mutableListOf<String>()
        var i = m
        var j = n

        while (i > 0 && j > 0) {
            when {
                oldLines[i - 1] == newLines[j - 1] -> {
                    lcs.add(0, oldLines[i - 1])
                    i--
                    j--
                }
                dp[i - 1][j] > dp[i][j - 1] -> {
                    i--
                }
                else -> {
                    j--
                }
            }
        }

        return lcs
    }
}
