# Keep source file and line numbers for readable crash stack traces
-keepattributes SourceFile,LineNumberTable,*Annotation*,InnerClasses,Signature

# kotlinx.serialization
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class app.faylumi.**$$serializer { *; }
-keepclassmembers class app.faylumi.** { *** Companion; }

# Keep @Serializable Room entities & backup payload fields intact for JSON export/restore
-keep class app.faylumi.data.database.entities.** { *; }
-keep class app.faylumi.domain.usecase.FaylumiBackupPayload { *; }
-keep class app.faylumi.domain.usecase.SharedCardPayload { *; }

# Keep WorkManager worker constructor invoked reflectively
-keep class app.faylumi.core.notifications.ReminderWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
