# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# --- Reglas para kotlinx.serialization y Enums del Dominio ---
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Conservar las clases serializables del dominio, modelos locales y navegación
-keep @kotlinx.serialization.Serializable class * { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keepclassmembers class *$$serializer {
    *** INSTANCE;
}
-keepclassmembers class * extends kotlinx.serialization.KSerializer {
     <init>(...);
}

# Conservar intactos todos los Enums y modelos de dominio/navegación
-keepclassmembers enum * { *; }
-keep class com.nanduky.mycontrolflix.domain.model.** { *; }
-keep class com.nanduky.mycontrolflix.data.local.model.** { *; }
-keep class com.nanduky.mycontrolflix.view.core.navigation.** { *; }