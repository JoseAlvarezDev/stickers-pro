# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep NativeLib class
-keep class com.whatsapp.stickers.rust.NativeLib { *; }

# Keep ContentProvider
-keep class com.whatsapp.stickers.rust.StickerContentProvider { *; }

# Keep data classes
-keep class com.whatsapp.stickers.rust.StickerPackInfo { *; }
