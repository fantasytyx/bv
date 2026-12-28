import java.io.File
import java.util.Properties

object AppConfiguration {
    const val appId = "dev.aaa1115910.bv"
    const val applicationId = "dev.aaa1115910.bv2"
    const val compileSdk = 37
    const val minSdk = 23
    const val targetSdk = 36
    private const val preferredNdkVersion = "27.3.13750724"

    // 优先使用固定版本，本机未完整安装时回退到 SDK 下已完整安装的最高版本
    val ndkVersion: String by lazy { resolveNdkVersion(preferredNdkVersion) }
    const val jdk = 21
    private const val major = 0
    private const val minor = 3
    private const val patch = 0
    private const val hotFix = 0

    @Suppress("KotlinConstantConditions")
    val versionName: String by lazy {
        "$major.$minor.$patch${".$hotFix".takeIf { hotFix != 0 } ?: ""}" +
                ".r${versionCode}.${"git rev-list HEAD --abbrev-commit --max-count=1".exec()}"
    }
    val versionCode: Int by lazy { "git rev-list --count HEAD".exec().toInt() }
    const val libVLCVersion = "3.0.18"
    const val blacklistUrl =
        "https://raw.githubusercontent.com/aaa1115910/bv-blacklist/main/blacklist.bin"
}

fun String.exec() = String(Runtime.getRuntime().exec(this).inputStream.readBytes()).trim()

private fun resolveNdkVersion(preferred: String): String {
    val ndkRoot = resolveAndroidSdkDir()?.resolve("ndk")?.takeIf { it.isDirectory } ?: return preferred
    fun isInstalled(version: String) = ndkRoot.resolve(version).let {
        it.resolve("source.properties").isFile && it.resolve("toolchains").isDirectory
    }
    if (isInstalled(preferred)) return preferred
    return ndkRoot.listFiles()
        ?.map { it.name }
        ?.filter { isInstalled(it) }
        ?.maxWithOrNull { a, b -> compareNdkVersions(a, b) }
        ?: preferred
}

private fun resolveAndroidSdkDir(): File? =
    listOfNotNull(
        localProperties()?.getProperty("sdk.dir"),
        System.getenv("ANDROID_HOME"),
        System.getenv("ANDROID_SDK_ROOT"),
    ).map(::File).firstOrNull { it.isDirectory }

private fun localProperties(): Properties? {
    val file = File(System.getProperty("user.dir"), "local.properties")
    if (!file.isFile) return null
    return Properties().apply {
        file.inputStream().use { load(it) }
    }
}

private fun compareNdkVersions(a: String, b: String): Int {
    val left = a.split('.', '-')
    val right = b.split('.', '-')
    for (i in 0 until maxOf(left.size, right.size)) {
        val diff = (left.getOrNull(i)?.toIntOrNull() ?: 0) - (right.getOrNull(i)?.toIntOrNull() ?: 0)
        if (diff != 0) return diff
    }
    return 0
}
