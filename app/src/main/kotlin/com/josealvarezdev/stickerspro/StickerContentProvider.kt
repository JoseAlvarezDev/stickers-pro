package com.josealvarezdev.stickerspro

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.UriMatcher
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.text.TextUtils
import android.util.Log
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

/**
 * ContentProvider para compartir stickers con WhatsApp
 * Implementado en Kotlin con backend en Rust
 */
class StickerContentProvider : ContentProvider() {
    
    companion object {
        private const val TAG = "StickerContentProvider"
        
        // URIs
        private const val METADATA = 1
        private const val METADATA_CODE = 2
        private const val STICKERS = 3
        private const val STICKERS_ASSET = 4
        
        // Columnas para metadata
        private val METADATA_COLUMNS = arrayOf(
            "sticker_pack_identifier",
            "sticker_pack_name",
            "sticker_pack_publisher",
            "tray_image_file",
            "android_play_store_link",
            "ios_app_store_link",
            "publisher_email",
            "publisher_website",
            "privacy_policy_website",
            "license_agreement_website"
        )
        
        // Columnas para stickers
        private val STICKERS_COLUMNS = arrayOf(
            "sticker_file_name",
            "sticker_emoji"
        )
        
        private lateinit var uriMatcher: UriMatcher
        private var authority: String = ""
        
        private fun buildUriMatcher(authority: String): UriMatcher {
            val matcher = UriMatcher(UriMatcher.NO_MATCH)
            matcher.addURI(authority, "metadata", METADATA)
            matcher.addURI(authority, "metadata/*", METADATA_CODE)
            matcher.addURI(authority, "stickers/*", STICKERS)
            matcher.addURI(authority, "stickers_asset/*/*", STICKERS_ASSET)
            return matcher
        }
    }
    
    private var initialized = false
    
    override fun onCreate(): Boolean {
        val context = context ?: return false
        
        // Obtener la authority del manifest
        authority = context.packageName + ".stickercontentprovider"
        uriMatcher = buildUriMatcher(authority)
        
        // Inicializar la biblioteca nativa
        try {
            NativeLib.initLogger()
            loadStickersFromAssets(context)
            initialized = true
            Log.d(TAG, "ContentProvider inicializado correctamente")
        } catch (e: Exception) {
            Log.e(TAG, "Error al inicializar ContentProvider", e)
            return false
        }
        
        return true
    }
    
    private fun loadStickersFromAssets(context: Context) {
        try {
            val jsonContent = context.assets.open("contents.json").bufferedReader().use { it.readText() }
            val packCount = NativeLib.loadStickersFromJson(jsonContent)
            Log.d(TAG, "Cargados $packCount paquetes de stickers")
        } catch (e: IOException) {
            Log.e(TAG, "Error al leer contents.json", e)
            throw e
        }
    }
    
    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        if (!initialized) {
            Log.e(TAG, "ContentProvider no inicializado")
            return null
        }
        
        return when (uriMatcher.match(uri)) {
            METADATA -> getMetadataCursor()
            METADATA_CODE -> getMetadataForPackCursor(uri)
            STICKERS -> getStickersCursor(uri)
            else -> {
                Log.e(TAG, "URI no reconocida: $uri")
                null
            }
        }
    }
    
    private fun getMetadataCursor(): Cursor {
        val cursor = MatrixCursor(METADATA_COLUMNS)
        val packCount = NativeLib.getStickerPackCount()
        
        for (i in 0 until packCount) {
            val identifier = NativeLib.getStickerPackIdentifier(i) ?: continue
            val name = NativeLib.getStickerPackName(identifier) ?: ""
            val publisher = NativeLib.getStickerPackPublisher(identifier) ?: ""
            val trayImage = NativeLib.getStickerPackTrayImage(identifier) ?: ""
            
            cursor.addRow(arrayOf(
                identifier,
                name,
                publisher,
                trayImage,
                "", // android_play_store_link
                "", // ios_app_store_link
                "", // publisher_email
                "", // publisher_website
                "", // privacy_policy_website
                ""  // license_agreement_website
            ))
        }
        
        return cursor
    }
    
    private fun getMetadataForPackCursor(uri: Uri): Cursor {
        val cursor = MatrixCursor(METADATA_COLUMNS)
        val identifier = uri.lastPathSegment ?: return cursor
        
        val name = NativeLib.getStickerPackName(identifier) ?: ""
        val publisher = NativeLib.getStickerPackPublisher(identifier) ?: ""
        val trayImage = NativeLib.getStickerPackTrayImage(identifier) ?: ""
        
        cursor.addRow(arrayOf(
            identifier,
            name,
            publisher,
            trayImage,
            "",
            "",
            "",
            "",
            "",
            ""
        ))
        
        return cursor
    }
    
    private fun getStickersCursor(uri: Uri): Cursor {
        val cursor = MatrixCursor(STICKERS_COLUMNS)
        val identifier = uri.lastPathSegment ?: return cursor
        
        val stickerCount = NativeLib.getStickerCount(identifier)
        
        for (i in 0 until stickerCount) {
            val imageFile = NativeLib.getStickerImageFile(identifier, i) ?: continue
            val emojis = NativeLib.getStickerEmojis(identifier, i) ?: ""
            
            cursor.addRow(arrayOf(imageFile, emojis))
        }
        
        return cursor
    }
    
    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            METADATA -> "vnd.android.cursor.dir/vnd.$authority.metadata"
            METADATA_CODE -> "vnd.android.cursor.item/vnd.$authority.metadata"
            STICKERS -> "vnd.android.cursor.dir/vnd.$authority.stickers"
            STICKERS_ASSET -> "image/webp"
            else -> null
        }
    }
    
    override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor? {
        if (uriMatcher.match(uri) != STICKERS_ASSET) {
            return null
        }
        
        val pathSegments = uri.pathSegments
        if (pathSegments.size < 3) {
            return null
        }
        
        val packIdentifier = pathSegments[1]
        val fileName = pathSegments[2]
        
        val assetPath = "stickers/$packIdentifier/$fileName"
        
        return try {
            context?.assets?.openFd(assetPath)
        } catch (e: IOException) {
            Log.e(TAG, "Error al abrir asset: $assetPath", e)
            null
        }
    }
    
    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        throw UnsupportedOperationException("No soportado")
    }
    
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        throw UnsupportedOperationException("No soportado")
    }
    
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException("No soportado")
    }
}
