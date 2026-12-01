package dev.nexterm

import android.os.Handler
import android.os.Looper
import java.io.File
import java.util.concurrent.Executors
import kotlin.concurrent.thread

/** Uma sessão = um processo real /system/bin/sh com stdin aberto. */
class Session(val id: Int, home: File) {
    private val ui = Handler(Looper.getMainLooper())
    private val writer = Executors.newSingleThreadExecutor()
    private val proc: Process
    val buffer = StringBuilder()
    var onChange: (() -> Unit)? = null

    init {
        val pb = ProcessBuilder("/system/bin/sh").directory(home).redirectErrorStream(true)
        pb.environment().apply { put("HOME", home.path); put("TERM", "dumb"); put("PWD", home.path) }
        proc = pb.start()
        thread(isDaemon = true) {
            val buf = CharArray(2048)
            proc.inputStream.bufferedReader().use { r ->
                while (true) { val n = r.read(buf); if (n < 0) break; append(String(buf, 0, n)) }
            }
            append("\n[sessão encerrada, código ${runCatching { proc.waitFor() }.getOrDefault(-1)}]\n")
        }
    }

    private fun append(s: String) = ui.post {
        buffer.append(s)
        if (buffer.length > 200_000) buffer.delete(0, buffer.length - 150_000)
        onChange?.invoke()
    }

    fun run(cmd: String) {
        append("$ $cmd\n")
        writer.execute {
            runCatching {
                proc.outputStream.write("$cmd\necho \"[exit: \$?]\"\n".toByteArray())
                proc.outputStream.flush()
            }
        }
    }

    fun close() { proc.destroy(); writer.shutdownNow() }
}
