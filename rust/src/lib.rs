use jni::JNIEnv;
use jni::objects::{JClass, JString, JObject};
use jni::sys::{jstring, jlong};

use std::sync::Mutex;
use log::{info, error};

mod models;
mod content_provider;
mod json_parser;

use models::StickerPack;
use json_parser::JsonParser;

// Global state para almacenar los sticker packs cargados
lazy_static::lazy_static! {
    static ref STICKER_PACKS: Mutex<Vec<StickerPack>> = Mutex::new(Vec::new());
}

/// Inicializa el logger de Android
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_initLogger(
    _env: JNIEnv,
    _class: JClass,
) {
    android_logger::init_once(
        android_logger::Config::default()
            .with_max_level(log::LevelFilter::Debug)
            .with_tag("WhatsAppStickersRust"),
    );
    info!("Logger initialized successfully");
}

/// Carga el archivo contents.json desde los assets
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_loadStickersFromJson(
    mut env: JNIEnv,
    _class: JClass,
    json_content: JString,
) -> jlong {
    let json_str: String = match env.get_string(&json_content) {
        Ok(s) => s.into(),
        Err(e) => {
            error!("Failed to get JSON string: {:?}", e);
            return 0;
        }
    };

    info!("Parsing JSON content...");
    
    match JsonParser::parse_sticker_packs(&json_str) {
        Ok(packs) => {
            let count = packs.len();
            let mut sticker_packs = STICKER_PACKS.lock().unwrap();
            *sticker_packs = packs;
            info!("Successfully loaded {} sticker packs", count);
            count as jlong
        }
        Err(e) => {
            error!("Failed to parse JSON: {:?}", e);
            0
        }
    }
}

/// Obtiene el número de sticker packs disponibles
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_getStickerPackCount(
    _env: JNIEnv,
    _class: JClass,
) -> jlong {
    let sticker_packs = STICKER_PACKS.lock().unwrap();
    sticker_packs.len() as jlong
}

/// Obtiene el identificador de un sticker pack por índice
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_getStickerPackIdentifier(
    env: JNIEnv,
    _class: JClass,
    index: jlong,
) -> jstring {
    let sticker_packs = STICKER_PACKS.lock().unwrap();
    
    if let Some(pack) = sticker_packs.get(index as usize) {
        match env.new_string(&pack.identifier) {
            Ok(s) => s.into_raw(),
            Err(e) => {
                error!("Failed to create Java string: {:?}", e);
                JObject::null().into_raw()
            }
        }
    } else {
        JObject::null().into_raw()
    }
}

/// Obtiene el nombre de un sticker pack por identificador
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_getStickerPackName(
    mut env: JNIEnv,
    _class: JClass,
    identifier: JString,
) -> jstring {
    let id: String = match env.get_string(&identifier) {
        Ok(s) => s.into(),
        Err(e) => {
            error!("Failed to get identifier string: {:?}", e);
            return JObject::null().into_raw();
        }
    };

    let sticker_packs = STICKER_PACKS.lock().unwrap();
    
    if let Some(pack) = sticker_packs.iter().find(|p| p.identifier == id) {
        match env.new_string(&pack.name) {
            Ok(s) => s.into_raw(),
            Err(e) => {
                error!("Failed to create Java string: {:?}", e);
                JObject::null().into_raw()
            }
        }
    } else {
        JObject::null().into_raw()
    }
}

/// Obtiene el publisher de un sticker pack
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_getStickerPackPublisher(
    mut env: JNIEnv,
    _class: JClass,
    identifier: JString,
) -> jstring {
    let id: String = match env.get_string(&identifier) {
        Ok(s) => s.into(),
        Err(e) => {
            error!("Failed to get identifier string: {:?}", e);
            return JObject::null().into_raw();
        }
    };

    let sticker_packs = STICKER_PACKS.lock().unwrap();
    
    if let Some(pack) = sticker_packs.iter().find(|p| p.identifier == id) {
        match env.new_string(&pack.publisher) {
            Ok(s) => s.into_raw(),
            Err(e) => {
                error!("Failed to create Java string: {:?}", e);
                JObject::null().into_raw()
            }
        }
    } else {
        JObject::null().into_raw()
    }
}

/// Obtiene el icono de bandeja de un sticker pack
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_getStickerPackTrayImage(
    mut env: JNIEnv,
    _class: JClass,
    identifier: JString,
) -> jstring {
    let id: String = match env.get_string(&identifier) {
        Ok(s) => s.into(),
        Err(e) => {
            error!("Failed to get identifier string: {:?}", e);
            return JObject::null().into_raw();
        }
    };

    let sticker_packs = STICKER_PACKS.lock().unwrap();
    
    if let Some(pack) = sticker_packs.iter().find(|p| p.identifier == id) {
        match env.new_string(&pack.tray_image_file) {
            Ok(s) => s.into_raw(),
            Err(e) => {
                error!("Failed to create Java string: {:?}", e);
                JObject::null().into_raw()
            }
        }
    } else {
        JObject::null().into_raw()
    }
}

/// Obtiene el número de stickers en un pack
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_getStickerCount(
    mut env: JNIEnv,
    _class: JClass,
    identifier: JString,
) -> jlong {
    let id: String = match env.get_string(&identifier) {
        Ok(s) => s.into(),
        Err(e) => {
            error!("Failed to get identifier string: {:?}", e);
            return 0;
        }
    };

    let sticker_packs = STICKER_PACKS.lock().unwrap();
    
    if let Some(pack) = sticker_packs.iter().find(|p| p.identifier == id) {
        pack.stickers.len() as jlong
    } else {
        0
    }
}

/// Obtiene el archivo de imagen de un sticker específico
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_getStickerImageFile(
    mut env: JNIEnv,
    _class: JClass,
    pack_identifier: JString,
    sticker_index: jlong,
) -> jstring {
    let id: String = match env.get_string(&pack_identifier) {
        Ok(s) => s.into(),
        Err(e) => {
            error!("Failed to get identifier string: {:?}", e);
            return JObject::null().into_raw();
        }
    };

    let sticker_packs = STICKER_PACKS.lock().unwrap();
    
    if let Some(pack) = sticker_packs.iter().find(|p| p.identifier == id) {
        if let Some(sticker) = pack.stickers.get(sticker_index as usize) {
            match env.new_string(&sticker.image_file) {
                Ok(s) => s.into_raw(),
                Err(e) => {
                    error!("Failed to create Java string: {:?}", e);
                    JObject::null().into_raw()
                }
            }
        } else {
            JObject::null().into_raw()
        }
    } else {
        JObject::null().into_raw()
    }
}

/// Obtiene los emojis asociados a un sticker
#[no_mangle]
pub extern "C" fn Java_com_josealvarezdev_stickerspro_NativeLib_getStickerEmojis(
    mut env: JNIEnv,
    _class: JClass,
    pack_identifier: JString,
    sticker_index: jlong,
) -> jstring {
    let id: String = match env.get_string(&pack_identifier) {
        Ok(s) => s.into(),
        Err(e) => {
            error!("Failed to get identifier string: {:?}", e);
            return JObject::null().into_raw();
        }
    };

    let sticker_packs = STICKER_PACKS.lock().unwrap();
    
    if let Some(pack) = sticker_packs.iter().find(|p| p.identifier == id) {
        if let Some(sticker) = pack.stickers.get(sticker_index as usize) {
            let emojis_str = sticker.emojis.join(",");
            match env.new_string(&emojis_str) {
                Ok(s) => s.into_raw(),
                Err(e) => {
                    error!("Failed to create Java string: {:?}", e);
                    JObject::null().into_raw()
                }
            }
        } else {
            JObject::null().into_raw()
        }
    } else {
        JObject::null().into_raw()
    }
}
