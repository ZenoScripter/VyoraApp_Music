cmake_minimum_required(VERSION 3.22)
project(vyora_beat CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(ORT_ROOT "" CACHE PATH "Minimal onnxruntime build directory")
set(ORT_SOURCE "" CACHE PATH "onnxruntime source checkout")

file(GLOB_RECURSE ORT_STATIC_LIBS "${ORT_ROOT}/*.a")
list(FILTER ORT_STATIC_LIBS EXCLUDE REGEX ".*(_test|gtest|gmock|benchmark).*")

add_library(vyora_beat SHARED beat_this_jni.cpp)
target_include_directories(vyora_beat PRIVATE "${ORT_SOURCE}/include/onnxruntime/core/session")
target_compile_options(vyora_beat PRIVATE -O2 -fvisibility=hidden -ffunction-sections -fdata-sections)
target_link_options(vyora_beat PRIVATE
    -Wl,--gc-sections
    -Wl,--exclude-libs,ALL
    -Wl,-z,max-page-size=16384
    -Wl,--build-id=none
    -Wl,--hash-style=gnu)
target_link_libraries(vyora_beat PRIVATE -Wl,--start-group ${ORT_STATIC_LIBS} -Wl,--end-group log m dl)
