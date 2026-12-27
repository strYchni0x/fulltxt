package me.fulltxt.app.data.open

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.fulltxt.app.data.cloud.CloudConnector
import me.fulltxt.app.data.cloud.magenta.MagentaCloudConnector
import me.fulltxt.app.data.cloud.nextcloud.NextcloudConnector
import me.fulltxt.app.data.cloud.owncloud.OwnCloudConnector
import me.fulltxt.app.data.cloud.strato.StratoConnector
import me.fulltxt.app.data.cloud.yandex.YandexConnector
import me.fulltxt.app.domain.model.CloudFile
import me.fulltxt.app.domain.model.CloudProvider
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Eine Datei, die per ACTION_VIEW an eine Anzeige-App übergeben werden kann. */
data class OpenableFile(val uri: Uri, val mimeType: String)

/**
 * Stellt eine Datei aus den Suchergebnissen für eine Anzeige-App bereit.
 *
 * WebDAV-Anbieter haben keinen Link, der ohne Anmeldung direkt zur Datei führt. Ihre Dateien werden
 * deshalb mit den gespeicherten Zugangsdaten in den privaten Cache geladen und über den FileProvider
 * freigegeben. Dort liegt immer höchstens eine Datei, siehe [clearOpenedFiles].
 */
@Singleton
class FileOpener @Inject constructor(
    @ApplicationContext private val context: Context,
    private val nextcloudConnector: NextcloudConnector,
    private val ownCloudConnector: OwnCloudConnector,
    private val magentaCloudConnector: MagentaCloudConnector,
    private val stratoConnector: StratoConnector,
    private val yandexConnector: YandexConnector
) {
    /** Muss zum <cache-path> in res/xml/file_paths.xml passen. */
    private val openDir get() = File(context.cacheDir, "open")

    /** Lädt [file] herunter und gibt eine teilbare URI zurück. Wirft, wenn der Download scheitert. */
    suspend fun download(file: CloudFile): OpenableFile = withContext(Dispatchers.IO) {
        val connector = webDavConnectorFor(file.cloudProvider)
            ?: throw IllegalArgumentException("Kein WebDAV-Anbieter: ${file.cloudProvider}")
        val bytes = connector.downloadFile(file.fileId, file.accountId)

        clearOpenedFiles()
        // Eigener Unterordner pro Öffnen: Die URI ist dadurch jedes Mal neu, sodass Anzeige-Apps
        // keinen alten Stand einer gleichnamigen Datei zeigen.
        val dir = File(openDir, UUID.randomUUID().toString())
        if (!dir.mkdirs()) throw IOException("Cache-Ordner konnte nicht angelegt werden")
        val target = File(dir, safeFileName(file.fileName))
        target.writeBytes(bytes)

        OpenableFile(
            uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target),
            mimeType = file.mimeType
        )
    }

    /**
     * Lokale Dateien brauchen keine Kopie: Die App hält eine dauerhafte Leseberechtigung für den
     * Ordner und darf sie weitergeben. Wirft, wenn die Datei nicht mehr lesbar ist.
     */
    suspend fun openLocal(file: CloudFile): OpenableFile = withContext(Dispatchers.IO) {
        val uri = Uri.parse(file.fileId)
        context.contentResolver.openInputStream(uri)?.close()
            ?: throw IOException("Lokale Datei nicht lesbar")
        OpenableFile(uri, file.mimeType)
    }

    /**
     * Löscht zuvor zum Öffnen heruntergeladene Dateien. Nicht in Application.onCreate aufrufen: Der
     * Prozess startet auch dann neu, wenn eine Anzeige-App die Datei noch über den FileProvider liest.
     */
    fun clearOpenedFiles() {
        openDir.deleteRecursively()
    }

    private fun webDavConnectorFor(provider: CloudProvider): CloudConnector? = when (provider) {
        CloudProvider.NEXTCLOUD      -> nextcloudConnector
        CloudProvider.OWNCLOUD       -> ownCloudConnector
        CloudProvider.MAGENTA_CLOUD  -> magentaCloudConnector
        CloudProvider.STRATO_HIDRIVE -> stratoConnector
        CloudProvider.YANDEX_DISK    -> yandexConnector
        else -> null
    }
}

/**
 * Macht aus einem vom Server gelieferten Namen einen sicheren lokalen Dateinamen: keine Pfadtrenner,
 * kein "..", und kurz genug für das Dateisystem (255 Byte). Die Endung bleibt erhalten, weil manche
 * Anzeige-Apps den Dateityp daran erkennen.
 */
internal fun safeFileName(name: String): String {
    val cleaned = name
        .map { if (it in "/\\:*?\"<>|" || it.isISOControl()) '_' else it }
        .joinToString("")
        .trim()
        .trimStart('.')
    if (cleaned.isBlank()) return "Datei"
    if (cleaned.length <= MAX_NAME_LENGTH) return cleaned
    val extension = cleaned.substringAfterLast('.', "").take(10)
    return if (extension.isEmpty()) cleaned.take(MAX_NAME_LENGTH)
    else cleaned.take(MAX_NAME_LENGTH - extension.length - 1) + "." + extension
}

/** Ein Zeichen belegt in UTF-8 bis zu 3 Byte (Surrogatpaare 4 Byte je zwei Zeichen): 80 × 3 < 255. */
private const val MAX_NAME_LENGTH = 80
