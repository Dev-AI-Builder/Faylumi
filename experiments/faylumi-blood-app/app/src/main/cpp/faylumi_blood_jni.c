#include <jni.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
#include "faylumi_blood.h"

#define OUT_BUF_SIZE 65536

static jstring make_utf8_string(JNIEnv *env, const uint8_t *buf, size_t len) {
    char *tmp = (char *)malloc(len + 1);
    if (!tmp) return (*env)->NewStringUTF(env, "ERROR: Out of memory");
    if (len > 0) memcpy(tmp, buf, len);
    tmp[len] = '\0';
    jstring result = (*env)->NewStringUTF(env, tmp);
    free(tmp);
    return result;
}

JNIEXPORT jstring JNICALL
Java_app_faylumi_bloodlab_BloodNative_stats(JNIEnv *env, jobject thiz, jstring input) {
    (void)thiz;
    if (!input) return (*env)->NewStringUTF(env, "ERROR: Empty input");
    const char *in_str = (*env)->GetStringUTFChars(env, input, NULL);
    if (!in_str) return (*env)->NewStringUTF(env, "ERROR: Failed to read input");
    size_t in_len = strlen(in_str);

    uint8_t *out = (uint8_t *)malloc(OUT_BUF_SIZE);
    if (!out) {
        (*env)->ReleaseStringUTFChars(env, input, in_str);
        return (*env)->NewStringUTF(env, "ERROR: Out of memory");
    }

    blood_thread_enter();
    uint64_t written = faylumi_blood_stats((const uint8_t *)in_str, in_len, out, OUT_BUF_SIZE - 1);
    int32_t trap = blood_last_trap_code();
    const char *trap_msg = trap != 0 ? blood_last_trap_msg() : NULL;
    blood_thread_leave();

    (*env)->ReleaseStringUTFChars(env, input, in_str);

    jstring res;
    if (trap != 0) {
        res = (*env)->NewStringUTF(env, trap_msg ? trap_msg : "ERROR: Blood runtime trap");
    } else {
        if (written >= OUT_BUF_SIZE) written = OUT_BUF_SIZE - 1;
        res = make_utf8_string(env, out, (size_t)written);
    }
    free(out);
    return res;
}

JNIEXPORT jstring JNICALL
Java_app_faylumi_bloodlab_BloodNative_search(JNIEnv *env, jobject thiz, jstring input, jstring query) {
    (void)thiz;
    if (!input || !query) return (*env)->NewStringUTF(env, "ERROR: Empty input or query");
    const char *in_str = (*env)->GetStringUTFChars(env, input, NULL);
    const char *q_str = (*env)->GetStringUTFChars(env, query, NULL);
    if (!in_str || !q_str) {
        if (in_str) (*env)->ReleaseStringUTFChars(env, input, in_str);
        if (q_str) (*env)->ReleaseStringUTFChars(env, query, q_str);
        return (*env)->NewStringUTF(env, "ERROR: Failed to read input");
    }

    uint8_t *out = (uint8_t *)malloc(OUT_BUF_SIZE);
    if (!out) {
        (*env)->ReleaseStringUTFChars(env, input, in_str);
        (*env)->ReleaseStringUTFChars(env, query, q_str);
        return (*env)->NewStringUTF(env, "ERROR: Out of memory");
    }

    blood_thread_enter();
    uint64_t written = faylumi_blood_search(
        (const uint8_t *)in_str, strlen(in_str),
        (const uint8_t *)q_str, strlen(q_str),
        out, OUT_BUF_SIZE - 1
    );
    int32_t trap = blood_last_trap_code();
    const char *trap_msg = trap != 0 ? blood_last_trap_msg() : NULL;
    blood_thread_leave();

    (*env)->ReleaseStringUTFChars(env, input, in_str);
    (*env)->ReleaseStringUTFChars(env, query, q_str);

    jstring res;
    if (trap != 0) {
        res = (*env)->NewStringUTF(env, trap_msg ? trap_msg : "ERROR: Blood runtime trap");
    } else {
        if (written >= OUT_BUF_SIZE) written = OUT_BUF_SIZE - 1;
        res = make_utf8_string(env, out, (size_t)written);
    }
    free(out);
    return res;
}

JNIEXPORT jboolean JNICALL
Java_app_faylumi_bloodlab_BloodNative_checkPath(JNIEnv *env, jobject thiz, jstring name) {
    (void)thiz;
    if (!name) return JNI_FALSE;
    const char *n_str = (*env)->GetStringUTFChars(env, name, NULL);
    if (!n_str) return JNI_FALSE;

    blood_thread_enter();
    uint8_t ok = faylumi_blood_check_path((const uint8_t *)n_str, strlen(n_str));
    int32_t trap = blood_last_trap_code();
    blood_thread_leave();

    (*env)->ReleaseStringUTFChars(env, name, n_str);
    return (trap == 0 && ok == 1) ? JNI_TRUE : JNI_FALSE;
}
