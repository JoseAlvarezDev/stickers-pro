use crate::models::{StickerPack, StickerPacksContainer};
use serde_json;

pub struct JsonParser;

impl JsonParser {
    /// Parsea el contenido del archivo contents.json
    pub fn parse_sticker_packs(json_content: &str) -> Result<Vec<StickerPack>, String> {
        let container: StickerPacksContainer = serde_json::from_str(json_content)
            .map_err(|e| format!("Error al parsear JSON: {}", e))?;
        
        // Validar cada paquete
        for pack in &container.sticker_packs {
            pack.validate()?;
            
            // Validar cada sticker del paquete
            for sticker in &pack.stickers {
                sticker.validate()?;
            }
        }
        
        Ok(container.sticker_packs)
    }
    
    /// Convierte un StickerPack a JSON
    pub fn sticker_pack_to_json(pack: &StickerPack) -> Result<String, String> {
        serde_json::to_string_pretty(pack)
            .map_err(|e| format!("Error al convertir a JSON: {}", e))
    }
    
    /// Convierte una lista de StickerPacks a JSON
    pub fn sticker_packs_to_json(packs: &[StickerPack]) -> Result<String, String> {
        let container = StickerPacksContainer {
            android_play_store_link: String::new(),
            ios_app_store_link: String::new(),
            sticker_packs: packs.to_vec(),
        };
        
        serde_json::to_string_pretty(&container)
            .map_err(|e| format!("Error al convertir a JSON: {}", e))
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::models::{Sticker, StickerPack};
    
    #[test]
    fn test_parse_valid_json() {
        let json = r#"{
            "android_play_store_link": "",
            "ios_app_store_link": "",
            "sticker_packs": [{
                "identifier": "test_pack",
                "name": "Test Pack",
                "publisher": "Test Publisher",
                "tray_image_file": "tray.webp",
                "stickers": [
                    {"image_file": "01.webp", "emojis": ["😀"]},
                    {"image_file": "02.webp", "emojis": ["😃"]},
                    {"image_file": "03.webp", "emojis": ["😄"]}
                ]
            }]
        }"#;
        
        let result = JsonParser::parse_sticker_packs(json);
        assert!(result.is_ok());
        
        let packs = result.unwrap();
        assert_eq!(packs.len(), 1);
        assert_eq!(packs[0].identifier, "test_pack");
        assert_eq!(packs[0].stickers.len(), 3);
    }
    
    #[test]
    fn test_parse_invalid_json_too_few_stickers() {
        let json = r#"{
            "android_play_store_link": "",
            "ios_app_store_link": "",
            "sticker_packs": [{
                "identifier": "test_pack",
                "name": "Test Pack",
                "publisher": "Test Publisher",
                "tray_image_file": "tray.webp",
                "stickers": [
                    {"image_file": "01.webp", "emojis": ["😀"]}
                ]
            }]
        }"#;
        
        let result = JsonParser::parse_sticker_packs(json);
        assert!(result.is_err());
    }
}
