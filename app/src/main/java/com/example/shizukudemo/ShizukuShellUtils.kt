package com.example.shizukudemo

import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.lang.reflect.Method

/**
 * Helper untuk menjalankan perintah shell melalui proses milik Shizuku,
 * yaitu proses yang berjalan dengan identitas shell/ADB (bukan identitas
 * aplikasi biasa) — sehingga bisa menjalankan perintah yang normalnya
 * butuh `adb shell`, tanpa root.
 *
 * Shizuku.newProcess() sengaja disembunyikan (hidden API) oleh pengembang
 * Shizuku agar developer lebih memilih membuat AIDL UserService untuk
 * kebutuhan produksi yang lebih kompleks/efisien. Untuk contoh sederhana
 * seperti ini, memanggilnya lewat reflection adalah cara yang sama yang
 * dipakai pada project demo resmi Shizuku-API.
 */
object ShizukuShellUtils {

    private var newProcessMethod: Method? = null

    @Throws(Exception::class)
    fun exec(command: Array<String>, env: Array<String>? = null, dir: String? = null): String {
        val method = getNewProcessMethod()
        val process = method.invoke(null, command, env, dir) as Process

        val stdout = readStream(process.inputStream)
        val stderr = readStream(process.errorStream)
        val exitCode = process.waitFor()

        return buildString {
            if (stdout.isNotBlank()) append(stdout)
            if (stderr.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append("[stderr]\n").append(stderr)
            }
            if (isEmpty()) append("(tidak ada output, exit code: $exitCode)")
        }
    }

    private fun readStream(stream: InputStream): String {
        return BufferedReader(InputStreamReader(stream)).use { reader ->
            reader.readText().trim()
        }
    }

    @Synchronized
    private fun getNewProcessMethod(): Method {
        var method = newProcessMethod
        if (method == null) {
            method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            newProcessMethod = method
        }
        return method
    }
}
