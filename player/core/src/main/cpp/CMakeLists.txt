cmake_minimum_required(VERSION 3.22.1)

project("bv_player_audio" CXX)

# signalsmith-stretch 是 header-only 的 C++ 时间伸缩库（含 signalsmith-linear 的 FFT）。
# 版本：signalsmith-stretch 1.4.0（MIT）https://github.com/Signalsmith-Audio/signalsmith-stretch
#       signalsmith-linear  0.6.6（MIT）https://github.com/Signalsmith-Audio/linear
# 这里把它编译成 JNI 共享库，供 SignalsmithStretchAudioProcessor 调用。
add_library(signalsmith_stretch SHARED signalsmith_stretch_jni.cpp)

target_include_directories(signalsmith_stretch PRIVATE
        ${CMAKE_CURRENT_SOURCE_DIR}/third_party/signalsmith-stretch)

target_compile_features(signalsmith_stretch PRIVATE cxx_std_17)

target_compile_options(signalsmith_stretch PRIVATE
        -O3
        -ffast-math)

find_library(log-lib log)
target_link_libraries(signalsmith_stretch PRIVATE c++_shared ${log-lib})
