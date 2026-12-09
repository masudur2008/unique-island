# Настройки хранятся через kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class com.masud.uniqueisland.data.**$$serializer { *; }
-keepclassmembers class com.masud.uniqueisland.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.masud.uniqueisland.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
