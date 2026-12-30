package app.faylumi.bloodlab

/**
 * Direct JNI bridge to the native arm64-v8a Blood v0.0.27 library (libfaylumi_blood.so).
 */
object BloodNative {
    init {
        System.loadLibrary("faylumi_blood")
        System.loadLibrary("faylumi_blood_jni")
    }

    external fun stats(input: String): String
    external fun search(input: String, query: String): String
    external fun checkPath(name: String): Boolean
}
