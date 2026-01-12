use serde::{Deserialize, Serialize};

/// Representa un sticker individual
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Sticker {
    /// Archivo de imagen del sticker (WebP)
    pub image_file: String,
    
    /// Lista de emojis asociados al sticker
    pub emojis: Vec<String>,
}

/// Representa un paquete de stickers
#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct StickerPack {
    /// Identificador único del paquete
    pub identifier: String,
    
    /// Nombre del paquete de stickers
    pub name: String,
    
    /// Nombre del editor/creador del paquete
    pub publisher: String,
    
    /// Archivo de imagen para el icono de bandeja
    pub tray_image_file: String,
    
    /// URL del sitio web del publisher (opcional)
    #[serde(default)]
    pub publisher_website: String,
    
    /// URL de la política de privacidad (opcional)
    #[serde(default)]
    pub privacy_policy_website: String,
    
    /// URL de la licencia (opcional)
    #[serde(default)]
    pub license_agreement_website: String,
    
    /// Email del publisher (opcional)
    #[serde(default)]
    pub publisher_email: String,
    
    /// Lista de stickers en el paquete
    pub stickers: Vec<Sticker>,
    
    /// Indica si el paquete contiene stickers animados
    #[serde(default)]
    pub animated_sticker_pack: bool,
}

impl StickerPack {
    /// Crea un nuevo StickerPack
    pub fn new(
        identifier: String,
        name: String,
        publisher: String,
        tray_image_file: String,
    ) -> Self {
        Self {
            identifier,
            name,
            publisher,
            tray_image_file,
            publisher_website: String::new(),
            privacy_policy_website: String::new(),
            license_agreement_website: String::new(),
            publisher_email: String::new(),
            stickers: Vec::new(),
            animated_sticker_pack: false,
        }
    }
    
    /// Añade un sticker al paquete
    pub fn add_sticker(&mut self, sticker: Sticker) {
        self.stickers.push(sticker);
    }
    
    /// Obtiene el número de stickers en el paquete
    pub fn sticker_count(&self) -> usize {
        self.stickers.len()
    }
    
    /// Valida que el paquete cumpla con los requisitos de WhatsApp
    pub fn validate(&self) -> Result<(), String> {
        // Validar que tenga al menos 3 stickers
        if self.stickers.len() < 3 {
            return Err("El paquete debe tener al menos 3 stickers".to_string());
        }
        
        // Validar que no tenga más de 30 stickers
        if self.stickers.len() > 30 {
            return Err("El paquete no puede tener más de 30 stickers".to_string());
        }
        
        // Validar que el identificador no esté vacío
        if self.identifier.is_empty() {
            return Err("El identificador no puede estar vacío".to_string());
        }
        
        // Validar que el nombre no esté vacío
        if self.name.is_empty() {
            return Err("El nombre no puede estar vacío".to_string());
        }
        
        // Validar que el publisher no esté vacío
        if self.publisher.is_empty() {
            return Err("El publisher no puede estar vacío".to_string());
        }
        
        // Validar que el tray_image_file no esté vacío
        if self.tray_image_file.is_empty() {
            return Err("El archivo de imagen de bandeja no puede estar vacío".to_string());
        }
        
        Ok(())
    }
}

impl Sticker {
    /// Crea un nuevo Sticker
    pub fn new(image_file: String, emojis: Vec<String>) -> Self {
        Self {
            image_file,
            emojis,
        }
    }
    
    /// Valida que el sticker cumpla con los requisitos
    pub fn validate(&self) -> Result<(), String> {
        // Validar que tenga un archivo de imagen
        if self.image_file.is_empty() {
            return Err("El archivo de imagen no puede estar vacío".to_string());
        }
        
        // Validar que sea un archivo WebP
        if !self.image_file.ends_with(".webp") {
            return Err("El archivo de imagen debe ser WebP".to_string());
        }
        
        // Validar que tenga al menos un emoji
        if self.emojis.is_empty() {
            return Err("El sticker debe tener al menos un emoji asociado".to_string());
        }
        
        Ok(())
    }
}

/// Contenedor para la lista de sticker packs del archivo JSON
#[derive(Debug, Serialize, Deserialize)]
pub struct StickerPacksContainer {
    pub android_play_store_link: String,
    pub ios_app_store_link: String,
    pub sticker_packs: Vec<StickerPack>,
}
