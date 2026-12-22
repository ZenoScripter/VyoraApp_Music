cmake_minimum_required(VERSION 3.22.1)

project(vyora_native_audio C CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(BUILD_SHARED_LIBS OFF)

if(NOT DEFINED VYORA_NATIVE_DEPS_DIR)
    message(FATAL_ERROR "VYORA_NATIVE_DEPS_DIR is required. Run the prepareNativeAudioDependencies task.")
endif()

set(vyora_ffmpeg_dir "${VYORA_NATIVE_DEPS_DIR}/ffmpeg/${ANDROID_ABI}")
set(vyora_oboe_dir "${VYORA_NATIVE_DEPS_DIR}/oboe")

if(NOT EXISTS "${vyora_ffmpeg_dir}/lib/libavcodec.a")
    message(FATAL_ERROR "FFmpeg static libraries missing for ${ANDROID_ABI} in ${vyora_ffmpeg_dir}")
endif()
if(NOT EXISTS "${vyora_oboe_dir}/CMakeLists.txt")
    message(FATAL_ERROR "Oboe sources missing in ${vyora_oboe_dir}")
endif()

add_compile_options(
        "-ffile-prefix-map=${CMAKE_CURRENT_SOURCE_DIR}=."
        "-ffile-prefix-map=${VYORA_NATIVE_DEPS_DIR}=deps")

set(vyora_link_options "-Wl,-z,max-page-size=16384" "-Wl,--gc-sections" "-Wl,--exclude-libs,ALL" "-Wl,--no-undefined")

foreach(ffmpeg_lib avcodec swresample avutil)
    add_library(${ffmpeg_lib} STATIC IMPORTED)
    set_target_properties(${ffmpeg_lib} PROPERTIES
            IMPORTED_LOCATION "${vyora_ffmpeg_dir}/lib/lib${ffmpeg_lib}.a")
endforeach()

find_library(android_log_lib log)

add_library(ffmpegJNI SHARED ffmpeg/ffmpeg_jni.cc)
target_include_directories(ffmpegJNI PRIVATE "${vyora_ffmpeg_dir}/include")
target_link_libraries(ffmpegJNI PRIVATE avcodec swresample avutil android m ${android_log_lib})
target_link_options(ffmpegJNI PRIVATE ${vyora_link_options})
if(ANDROID_ABI STREQUAL "arm64-v8a")
    target_link_options(ffmpegJNI PRIVATE "-Wl,-Bsymbolic")
endif()

add_subdirectory("${vyora_oboe_dir}" "${CMAKE_CURRENT_BINARY_DIR}/oboe" EXCLUDE_FROM_ALL)

add_library(vyora_oboe SHARED
        oboe/VyoraOboeOutput.cpp
        oboe/vyora_oboe_jni.cpp)
target_compile_options(vyora_oboe PRIVATE -Wall -Wextra -fvisibility=hidden)
target_link_libraries(vyora_oboe PRIVATE oboe ${android_log_lib})
target_link_options(vyora_oboe PRIVATE ${vyora_link_options})

add_library(vyora_puredirect SHARED
        puredirect/UsbAudioDescriptors.cpp
        puredirect/PcmStream.cpp
        puredirect/UsbFsDevice.cpp
        puredirect/PureDirectJni.cpp)
target_compile_options(vyora_puredirect PRIVATE -Wall -Wextra -Werror -fvisibility=hidden)
target_link_options(vyora_puredirect PRIVATE ${vyora_link_options})
