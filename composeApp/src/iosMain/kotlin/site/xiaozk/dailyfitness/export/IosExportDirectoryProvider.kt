package site.xiaozk.dailyfitness.export

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import site.xiaozk.dailyfitness.settings.ui.ExportDirectoryProvider
import site.xiaozk.dailyfitness.settings.ui.ExportTarget

/**
 * iOS implementation of [ExportDirectoryProvider].
 *
 * Android asks the user for a folder through the Storage Access Framework because
 * scoped storage forbids raw writes anywhere else. iOS has no such model: the app owns
 * its Documents directory, so the export is written to `Documents/exports/<fileName>`
 * directly and no picker is involved. [ExportTarget.displayPath] therefore shows the
 * real sandbox path, and the file can be reached from the Files app when document
 * sharing is enabled.
 *
 * A share sheet (`UIActivityViewController`) would be the nicer UX and can be added
 * later without touching `:settings-ui`: it only has to produce the same [ExportTarget].
 */
@OptIn(ExperimentalForeignApi::class)
class IosExportDirectoryProvider : ExportDirectoryProvider {

    override suspend fun createExportTarget(fileName: String): ExportTarget? {
        val directory = "${documentsDirectory()}/exports"
        return withContext(Dispatchers.Default) {
            runCatching {
                val directoryPath = Path(directory)
                SystemFileSystem.createDirectories(directoryPath)
                val filePath = Path(directory, fileName)
                ExportTarget(
                    displayPath = filePath.toString(),
                    sink = SystemFileSystem.sink(filePath).buffered(),
                )
            }.getOrNull()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun documentsDirectory(): String = NSSearchPathForDirectoriesInDomains(
        directory = NSDocumentDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true,
    ).first() as String
}
