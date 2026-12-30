cmake_minimum_required(VERSION 3.22.1)
project("faylumi_blood_jni" LANGUAGES C)

add_library(faylumi_blood SHARED IMPORTED)
set_target_properties(faylumi_blood PROPERTIES
    IMPORTED_LOCATION "${CMAKE_CURRENT_SOURCE_DIR}/../jniLibs/${ANDROID_ABI}/libfaylumi_blood.so"
)

add_library(faylumi_blood_jni SHARED
    faylumi_blood_jni.c
)

target_include_directories(faylumi_blood_jni PRIVATE "${CMAKE_CURRENT_SOURCE_DIR}")
target_link_libraries(faylumi_blood_jni
    faylumi_blood
    log
)
