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
        -ffast-math
        -fvisibility=hidden
        -fvisibility-inlines-hidden)

find_library(log-lib log)
# 显式链接静态 STL：Windows 下 ninja 可能以 8.3 短路径调用 clang++.exe，
# clang 会按 C 驱动模式处理而忽略 -static-libstdc++ 的隐式 libc++，导致 C++ 符号未解析。
target_link_libraries(signalsmith_stretch PRIVATE c++_static c++abi ${log-lib})
# 静态 STL（c++_static）避免把整份 libc++_shared.so 打进 APK；静态库符号不导出，
# 配合 gc-sections / ICF 去掉未引用与重复代码。
target_link_options(signalsmith_stretch PRIVATE
        -Wl,--gc-sections
        -Wl,--exclude-libs,ALL
        -Wl,--icf=all)
