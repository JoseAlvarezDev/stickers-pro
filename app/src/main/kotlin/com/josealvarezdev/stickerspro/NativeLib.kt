package com.josealvarezdev.stickerspro

import android.util.Log

/**
 * Interfaz JNI para la biblioteca nativa de Rust
 */
object NativeLib {
    private const val TAG = "NativeLib"
    
    init {
        try {
            System.loadLibrary("whatsapp_stickers_rust")
            Log.d(TAG, "Biblioteca nativa cargada exitosamente")
        } catch (e: UnsatisfiedLinkError) {
            Log.e(TAG, "Error al cargar la biblioteca nativa", e)
            throw e
        }
    }
    
    /**
     * Inicializa el logger de Android en Rust
     */
    external fun initLogger()
    
    /**
     * Carga los stickers desde el contenido JSON
     * @param jsonContent Contenido del archivo contents.json
     * @return Número de paquetes de stickers cargados
     */
    external fun loadStickersFromJson(jsonContent: String): Long
    
    /**
     * Obtiene el número de paquetes de stickers disponibles
     * @return Número de paquetes
     */
    external fun getStickerPackCount(): Long
    
    /**
     * Obtiene el identificador de un paquete por índice
     * @param index Índice del paquete
     * @return Identificador del paquete
     */
    external fun getStickerPackIdentifier(index: Long): String?
    
    /**
     * Obtiene el nombre de un paquete
     * @param identifier Identificador del paquete
     * @return Nombre del paquete
     */
    external fun getStickerPackName(identifier: String): String?
    
    /**
     * Obtiene el publisher de un paquete
     * @param identifier Identificador del paquete
     * @return Publisher del paquete
     */
    external fun getStickerPackPublisher(identifier: String): String?
    
    /**
     * Obtiene el archivo de imagen de bandeja de un paquete
     * @param identifier Identificador del paquete
     * @return Nombre del archivo de imagen de bandeja
     */
    external fun getStickerPackTrayImage(identifier: String): String?
    
    /**
     * Obtiene el número de stickers en un paquete
     * @param identifier Identificador del paquete
     * @return Número de stickers
     */
    external fun getStickerCount(identifier: String): Long
    
    /**
     * Obtiene el archivo de imagen de un sticker
     * @param packIdentifier Identificador del paquete
     * @param stickerIndex Índice del sticker
     * @return Nombre del archivo de imagen
     */
    external fun getStickerImageFile(packIdentifier: String, stickerIndex: Long): String?
    
    /**
     * Obtiene los emojis asociados a un sticker
     * @param packIdentifier Identificador del paquete
     * @param stickerIndex Índice del sticker
     * @return Emojis separados por comas
     */
    external fun getStickerEmojis(packIdentifier: String, stickerIndex: Long): String?
}
