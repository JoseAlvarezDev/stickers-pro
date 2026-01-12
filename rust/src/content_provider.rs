/// Módulo para manejar la lógica del ContentProvider
/// 
/// Este módulo proporciona utilidades para gestionar el ContentProvider
/// que WhatsApp utiliza para acceder a los stickers.



pub struct ContentProviderHelper;

impl ContentProviderHelper {
    /// Genera el URI base para el ContentProvider
    pub fn get_base_uri(authority: &str) -> String {
        format!("content://{}", authority)
    }
    
    /// Genera el URI para obtener metadata de sticker packs
    pub fn get_metadata_uri(authority: &str) -> String {
        format!("content://{}/metadata", authority)
    }
    
    /// Genera el URI para obtener un sticker específico
    pub fn get_sticker_uri(authority: &str, pack_id: &str, sticker_file: &str) -> String {
        format!("content://{}/stickers_asset/{}/{}", authority, pack_id, sticker_file)
    }
    
    /// Genera el URI para obtener el icono de bandeja
    pub fn get_tray_image_uri(authority: &str, pack_id: &str, tray_file: &str) -> String {
        format!("content://{}/stickers_asset/{}/{}", authority, pack_id, tray_file)
    }
    
    /// Valida que un archivo sea un WebP válido
    pub fn is_valid_webp_file(filename: &str) -> bool {
        filename.ends_with(".webp")
    }
    
    /// Obtiene el MIME type para archivos WebP
    pub fn get_webp_mime_type() -> &'static str {
        "image/webp"
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    
    #[test]
    fn test_get_base_uri() {
        let uri = ContentProviderHelper::get_base_uri("com.example.stickers");
        assert_eq!(uri, "content://com.example.stickers");
    }
    
    #[test]
    fn test_get_metadata_uri() {
        let uri = ContentProviderHelper::get_metadata_uri("com.example.stickers");
        assert_eq!(uri, "content://com.example.stickers/metadata");
    }
    
    #[test]
    fn test_get_sticker_uri() {
        let uri = ContentProviderHelper::get_sticker_uri(
            "com.example.stickers",
            "pack1",
            "01.webp"
        );
        assert_eq!(uri, "content://com.example.stickers/stickers_asset/pack1/01.webp");
    }
    
    #[test]
    fn test_is_valid_webp_file() {
        assert!(ContentProviderHelper::is_valid_webp_file("test.webp"));
        assert!(!ContentProviderHelper::is_valid_webp_file("test.png"));
        assert!(!ContentProviderHelper::is_valid_webp_file("test.jpg"));
    }
}
