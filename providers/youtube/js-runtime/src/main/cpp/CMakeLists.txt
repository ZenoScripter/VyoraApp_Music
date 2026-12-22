cmake_minimum_required(VERSION 3.22.1)
project(vyorajs C)

set(QUICKJS_NG_DIR ${CMAKE_CURRENT_SOURCE_DIR}/../../../../../../vendor/quickjs-ng)

add_library(vyorajs SHARED
    vyora_js_jni.c
    ${QUICKJS_NG_DIR}/quickjs-amalgam.c
)
target_include_directories(vyorajs PRIVATE ${QUICKJS_NG_DIR})
target_compile_definitions(vyorajs PRIVATE _GNU_SOURCE NDEBUG)
target_compile_options(vyorajs PRIVATE -O2 -fvisibility=hidden -ffunction-sections -fdata-sections -w)
target_link_options(vyorajs PRIVATE -Wl,--gc-sections -Wl,-z,max-page-size=16384)
target_link_libraries(vyorajs PRIVATE m)
