package com.sickworm.intellij.jugg.project

import com.intellij.openapi.diagnostic.Logger
import java.io.File
import java.io.IOException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.attribute.BasicFileAttributes
import java.util.concurrent.TimeUnit

/** Cleans only regular files below the designated Jugg directory, never following symbolic links. */
object ExpiredArtifactCleaner {
    data class CleanupResult(
        val scannedFiles: Int,
        val expiredFiles: Int,
        val deletedFiles: Int,
        val failedFiles: Int,
        val deletedEmptyDirs: Int,
        val rootDirExists: Boolean,
    )

    fun cleanupExpiredFiles(
        rootDir: File,
        logger: Logger,
        retentionDays: Long,
        nowMs: Long = System.currentTimeMillis(),
    ): CleanupResult {
        val root = rootDir.toPath().toAbsolutePath().normalize()
        if (retentionDays <= 0 || !Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS) || hasSymlinkAncestor(root)) {
            logger.debug("Skip unsafe or absent Jugg artifact directory: ${root.fileName}")
            return CleanupResult(0, 0, 0, 0, 0, rootDirExists = false)
        }
        val cutoff = nowMs - TimeUnit.DAYS.toMillis(retentionDays)
        var scanned = 0
        var expired = 0
        var deleted = 0
        var failed = 0
        var pruned = 0

        Files.walkFileTree(root, object : SimpleFileVisitor<Path>() {
            override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult =
                if (hasSymlinkAncestor(dir)) FileVisitResult.SKIP_SUBTREE else FileVisitResult.CONTINUE

            override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
                if (!attrs.isRegularFile || attrs.isSymbolicLink || hasSymlinkAncestor(file)) return FileVisitResult.CONTINUE
                scanned++
                if (attrs.lastModifiedTime().toMillis() > cutoff) return FileVisitResult.CONTINUE
                expired++
                try {
                    val current = Files.readAttributes(file, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                    if (current.isRegularFile && current.lastModifiedTime().toMillis() <= cutoff && !hasSymlinkAncestor(file)) {
                        if (Files.deleteIfExists(file)) deleted++
                    }
                } catch (e: IOException) {
                    failed++
                    logger.warn("Could not delete expired Jugg artifact", e)
                }
                return FileVisitResult.CONTINUE
            }

            override fun visitFileFailed(file: Path, exc: IOException): FileVisitResult {
                failed++
                logger.debug("Cannot visit Jugg artifact", exc)
                return FileVisitResult.CONTINUE
            }

            override fun postVisitDirectory(dir: Path, exc: IOException?): FileVisitResult {
                if (dir == root || exc != null || hasSymlinkAncestor(dir)) return FileVisitResult.CONTINUE
                try {
                    if (Files.isDirectory(dir, LinkOption.NOFOLLOW_LINKS) &&
                        Files.newDirectoryStream(dir).use { !it.iterator().hasNext() } &&
                        Files.deleteIfExists(dir)) pruned++
                } catch (e: IOException) {
                    logger.debug("Cannot prune empty Jugg artifact directory", e)
                }
                return FileVisitResult.CONTINUE
            }
        })
        return CleanupResult(scanned, expired, deleted, failed, pruned, rootDirExists = true)
    }

    private fun hasSymlinkAncestor(path: Path): Boolean {
        var cursor: Path? = path
        while (cursor != null) {
            if (Files.isSymbolicLink(cursor)) return true
            cursor = cursor.parent
        }
        return false
    }
}
