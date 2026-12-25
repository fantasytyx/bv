// JNI 桥：把 signalsmith-stretch 的 C++ API 暴露给 Kotlin 的 SignalsmithStretchEngine。
// 输入/输出均为交错（interleaved）16-bit PCM，放在 direct ByteBuffer 里由 native 通过
// GetDirectBufferAddress 直接读写（与 media3 AudioProcessor 的 direct ByteBuffer 一致，无额外拷贝）。

#include <jni.h>

#include <cmath>
#include <cstdint>
#include <new>
#include <vector>

#include "signalsmith-stretch.h"

namespace {

// 支持到 7.1.4（12 声道）与 9.1.6（16 声道）的多声道 PCM 输出
constexpr int kMaxChannels = 32;

struct StretchHandle {
    signalsmith::stretch::SignalsmithStretch<float> stretch;
    int channels;
    int sampleRate;
    std::vector<float> inputScratch;
    std::vector<float> outputScratch;
    std::vector<float*> inputChannelPtrs;
    std::vector<float*> outputChannelPtrs;

    StretchHandle(int channelCount, int rate, bool cheaper)
            : channels(channelCount), sampleRate(rate) {
        if (cheaper) {
            // presetCheaper：更短的分析窗 + splitComputation（计算摊到每个输出采样上），CPU 更省
            stretch.presetCheaper(channels, static_cast<float>(sampleRate));
        } else {
            stretch.presetDefault(channels, static_cast<float>(sampleRate));
        }
        inputChannelPtrs.resize(static_cast<size_t>(channels));
        outputChannelPtrs.resize(static_cast<size_t>(channels));
    }
};

StretchHandle* ToHandle(jlong handle) {
    return reinterpret_cast<StretchHandle*>(handle);
}

// 校验 direct ByteBuffer 容量并返回本次访问的起始地址；不是 direct 或容量不足时返回 nullptr
jbyte* DirectRegion(JNIEnv* env, jobject buffer, jint byteOffset, jint frames, int channels) {
    if (buffer == nullptr || byteOffset < 0 || frames < 0) return nullptr;
    auto* base = static_cast<jbyte*>(env->GetDirectBufferAddress(buffer));
    const jlong capacity = env->GetDirectBufferCapacity(buffer);
    if (base == nullptr || capacity < 0) return nullptr;
    const jlong bytes = static_cast<jlong>(frames) * channels * 2;
    if (static_cast<jlong>(byteOffset) > capacity - bytes) return nullptr;
    return base + byteOffset;
}

// 交错 PCM16 → 分声道 float（signalsmith-stretch 的 process/seek 需要分声道数组）
void ReadPcm16(const jbyte* bytes, StretchHandle* h, int frames) {
    const auto* samples = reinterpret_cast<const int16_t*>(bytes);
    h->inputScratch.resize(static_cast<size_t>(h->channels) * frames);
    for (int c = 0; c < h->channels; ++c) {
        auto* channel = h->inputScratch.data() + static_cast<size_t>(c) * frames;
        for (int i = 0; i < frames; ++i) {
            channel[i] = samples[static_cast<size_t>(i) * h->channels + c] / 32768.0f;
        }
        h->inputChannelPtrs[c] = channel;
    }
}

// 分声道 float → 交错 PCM16，直接写进 direct ByteBuffer（跳过前 skipFrames 帧预卷）
void WritePcm16(StretchHandle* h, int frames, int skipFrames, jbyte* bytes) {
    auto* samples = reinterpret_cast<int16_t*>(bytes);
    size_t dst = 0;
    for (int i = skipFrames; i < frames; ++i) {
        for (int c = 0; c < h->channels; ++c) {
            float value = h->outputScratch[static_cast<size_t>(c) * frames + i];
            if (value > 1.0f) value = 1.0f;
            if (value < -1.0f) value = -1.0f;
            samples[dst++] = static_cast<int16_t>(std::lrintf(value * 32767.0f));
        }
    }
}

}  // namespace

extern "C" JNIEXPORT jlong JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeCreate(
        JNIEnv*, jobject, jint channels, jint sampleRate, jboolean cheaper) {
    if (channels <= 0 || channels > kMaxChannels || sampleRate <= 0) return 0;
    try {
        auto* handle = new (std::nothrow) StretchHandle(channels, sampleRate, cheaper != JNI_FALSE);
        return reinterpret_cast<jlong>(handle);
    } catch (...) {
        // preset 内部 vector 分配失败等异常不能越过 JNI 边界（会直接 terminate 进程）
        return 0;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeDestroy(
        JNIEnv*, jobject, jlong handle) {
    delete ToHandle(handle);
}

extern "C" JNIEXPORT jint JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeInputLatency(
        JNIEnv*, jobject, jlong handle) {
    if (handle == 0) return 0;
    return ToHandle(handle)->stretch.inputLatency();
}

extern "C" JNIEXPORT jint JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeOutputLatency(
        JNIEnv*, jobject, jlong handle) {
    if (handle == 0) return 0;
    return ToHandle(handle)->stretch.outputLatency();
}

// 流开头对齐用：拿开头 inputLatency() 帧作为 seek 的预卷，让处理时间与输入起点对齐。
extern "C" JNIEXPORT void JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeSeek(
        JNIEnv* env, jobject, jlong handle, jobject input, jint inputFrames, jfloat speed) {
    StretchHandle* h = ToHandle(handle);
    if (h == nullptr || inputFrames <= 0) return;
    jbyte* in = DirectRegion(env, input, 0, inputFrames, h->channels);
    if (in == nullptr) return;
    try {
        ReadPcm16(in, h, inputFrames);
    } catch (...) {
        return;
    }
    h->stretch.seek(h->inputChannelPtrs.data(), inputFrames, static_cast<double>(speed));
}

extern "C" JNIEXPORT void JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeProcess(
        JNIEnv* env, jobject, jlong handle,
        jobject input, jint inputByteOffset, jint inputFrames,
        jobject output, jint outputByteOffset, jint outputFrames, jint outputSkipFrames) {
    StretchHandle* h = ToHandle(handle);
    if (h == nullptr || inputFrames <= 0 || outputFrames <= 0) return;
    jbyte* in = DirectRegion(env, input, inputByteOffset, inputFrames, h->channels);
    if (in == nullptr) return;
    if (outputSkipFrames < 0) outputSkipFrames = 0;
    jbyte* out = nullptr;
    if (outputSkipFrames < outputFrames) {
        out = DirectRegion(env, output, outputByteOffset, outputFrames - outputSkipFrames, h->channels);
        if (out == nullptr) return;
    }
    try {
        ReadPcm16(in, h, inputFrames);
        h->outputScratch.resize(static_cast<size_t>(h->channels) * outputFrames);
    } catch (...) {
        return;
    }
    for (int c = 0; c < h->channels; ++c) {
        h->outputChannelPtrs[c] = h->outputScratch.data() + static_cast<size_t>(c) * outputFrames;
    }
    h->stretch.process(h->inputChannelPtrs.data(), inputFrames,
                       h->outputChannelPtrs.data(), outputFrames);
    if (out != nullptr) {
        WritePcm16(h, outputFrames, outputSkipFrames, out);
    }
}

// 没有更多输入后，把算法内部未吐出的输出抽干（尾部）。
extern "C" JNIEXPORT void JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeFlush(
        JNIEnv* env, jobject, jlong handle, jobject output, jint outputByteOffset,
        jint outputFrames, jint outputSkipFrames) {
    StretchHandle* h = ToHandle(handle);
    if (h == nullptr || outputFrames <= 0) return;
    if (outputSkipFrames < 0) outputSkipFrames = 0;
    jbyte* out = nullptr;
    if (outputSkipFrames < outputFrames) {
        out = DirectRegion(env, output, outputByteOffset, outputFrames - outputSkipFrames, h->channels);
        if (out == nullptr) return;
    }
    try {
        h->outputScratch.resize(static_cast<size_t>(h->channels) * outputFrames);
    } catch (...) {
        return;
    }
    for (int c = 0; c < h->channels; ++c) {
        h->outputChannelPtrs[c] = h->outputScratch.data() + static_cast<size_t>(c) * outputFrames;
    }
    h->stretch.flush(h->outputChannelPtrs.data(), outputFrames);
    if (out != nullptr) {
        WritePcm16(h, outputFrames, outputSkipFrames, out);
    }
}

extern "C" JNIEXPORT void JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeSetTransposeFactor(
        JNIEnv*, jobject, jlong handle, jfloat factor) {
    if (handle == 0) return;
    ToHandle(handle)->stretch.setTransposeFactor(factor);
}

extern "C" JNIEXPORT void JNICALL
Java_dev_aaa1115910_bv_player_audio_SignalsmithStretchEngine_nativeReset(
        JNIEnv*, jobject, jlong handle) {
    if (handle == 0) return;
    ToHandle(handle)->stretch.reset();
}
