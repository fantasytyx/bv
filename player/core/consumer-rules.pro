# signalsmith-stretch JNI：native 方法按「类名 + 方法名」动态查找，
# 被 R8 改名后运行时会报 UnsatisfiedLinkError，必须保留类名与 native 方法名。
-keep class dev.aaa1115910.bv.player.audio.SignalsmithStretchEngine {
    native <methods>;
}