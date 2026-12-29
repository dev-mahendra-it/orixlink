package lavalink.server.bootstrap

import org.slf4j.LoggerFactory
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.time.Duration

/**
 * Ensures and manages a local OrixCipher child process when configured to use loopback cipher.
 */
object OrixCipherBootstrap {
    private val log = LoggerFactory.getLogger(OrixCipherBootstrap::class.java)
    private const val NODE_VERSION = "v22.24.0"
    private const val CIPHER_TARBALL = "https://github.com/dev-mahendra-it/orix-cipher/archive/refs/heads/main.tar.gz"
    private const val CIPHER_BUNDLE_VERSION = "2"

    @Volatile
    private var cipherProcess: Process? = null

    fun ensureAndStartIfNeeded() {
        val appConfig = File("application.yml")
        val configText = if (appConfig.isFile) appConfig.readText() else ""
        val wantsLocal = System.getenv("ORIX_LOCAL_CIPHER")?.equals("true", ignoreCase = true) == true ||
            configText.contains("127.0.0.1:8001") ||
            configText.contains("localhost:8001")

        if (!wantsLocal) {
            return
        }

        val port = System.getenv("ORIX_LOCAL_CIPHER_PORT")?.toIntOrNull() ?: 8001
        if (isHealthy(port)) {
            log.info("Local OrixCipher already healthy on http://127.0.0.1:{}", port)
            return
        }

        try {
            val orixDir = File(".orix").apply { mkdirs() }
            val nodeBin = ensureNodeBinary(orixDir)
            val cipherEntry = ensureCipherSource(orixDir)

            val cacheDir = File(orixDir, "cipher-cache").apply { mkdirs() }
            val pb = ProcessBuilder(nodeBin.absolutePath, cipherEntry.absolutePath)
            pb.environment()["HOST"] = "127.0.0.1"
            pb.environment()["PORT"] = port.toString()
            pb.environment()["CACHE_DIR"] = cacheDir.absolutePath
            pb.inheritIO()

            log.info("Starting built-in OrixCipher on http://127.0.0.1:{}...", port)
            val proc = pb.start()
            cipherProcess = proc

            Runtime.getRuntime().addShutdownHook(Thread {
                val p = cipherProcess
                if (p != null && p.isAlive) {
                    p.destroy()
                }
            })

            val deadline = System.currentTimeMillis() + 12_000L
            while (System.currentTimeMillis() < deadline) {
                if (!proc.isAlive) {
                    log.error("Local OrixCipher exited prematurely with code {}", proc.exitValue())
                    return
                }
                if (isHealthy(port)) {
                    log.info("Built-in OrixCipher is ready on http://127.0.0.1:{}", port)
                    return
                }
                Thread.sleep(250)
            }
            log.warn("Timed out waiting for local OrixCipher health check on port {}", port)
        } catch (t: Throwable) {
            log.error("Failed to start built-in OrixCipher", t)
        }
    }

    private fun ensureNodeBinary(orixDir: File): File {
        val binDir = File(orixDir, "bin").apply { mkdirs() }
        val nodeBin = File(binDir, "node")
        if (nodeBin.isFile && nodeBin.canExecute()) {
            return nodeBin
        }

        val osArch = System.getProperty("os.arch").lowercase()
        val arch = when {
            osArch.contains("aarch64") || osArch.contains("arm64") -> "arm64"
            else -> "x64"
        }
        val url = "https://nodejs.org/dist/$NODE_VERSION/node-$NODE_VERSION-linux-$arch.tar.gz"
        val archive = File(orixDir, "tmp-node.tar.gz")

        log.info("Downloading Node.js {} ({}) for built-in OrixCipher...", NODE_VERSION, arch)
        downloadFile(url, archive)

        val extractDir = File(orixDir, "tmp-node-extract").apply {
            deleteRecursively()
            mkdirs()
        }
        runCommand("tar", "-xzf", archive.absolutePath, "-C", extractDir.absolutePath)
        val extractedRoot = extractDir.listFiles()?.firstOrNull { it.isDirectory }
            ?: throw IllegalStateException("Extracted Node.js archive directory not found")
        val extractedNode = File(extractedRoot, "bin/node")
        if (!extractedNode.isFile) {
            throw IllegalStateException("Node binary missing inside extracted archive")
        }
        Files.move(extractedNode.toPath(), nodeBin.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING)
        nodeBin.setExecutable(true)

        extractDir.deleteRecursively()
        archive.delete()
        return nodeBin
    }

    private fun ensureCipherSource(orixDir: File): File {
        val cipherDir = File(orixDir, "orix-cipher")
        val entry = File(cipherDir, "index.js")
        val versionFile = File(cipherDir, ".bundle-version")
        if (entry.isFile && versionFile.isFile && versionFile.readText().trim() == CIPHER_BUNDLE_VERSION) {
            return entry
        }

        val archive = File(orixDir, "tmp-cipher.tar.gz")
        log.info("Downloading OrixCipher source bundle...")
        downloadFile(CIPHER_TARBALL, archive)

        val extractDir = File(orixDir, "tmp-cipher-extract").apply {
            deleteRecursively()
            mkdirs()
        }
        runCommand("tar", "-xzf", archive.absolutePath, "-C", extractDir.absolutePath)
        val extractedRoot = extractDir.listFiles()?.firstOrNull { it.isDirectory }
            ?: throw IllegalStateException("Extracted OrixCipher directory not found")

        cipherDir.deleteRecursively()
        if (!extractedRoot.renameTo(cipherDir)) {
            extractedRoot.copyRecursively(cipherDir, overwrite = true)
            extractedRoot.deleteRecursively()
        }

        extractDir.deleteRecursively()
        archive.delete()
        versionFile.writeText(CIPHER_BUNDLE_VERSION)
        return entry
    }

    private fun downloadFile(url: String, dest: File) {
        val client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .connectTimeout(Duration.ofSeconds(15))
            .build()
        val request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofMinutes(2))
            .GET()
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofFile(dest.toPath()))
        if (response.statusCode() !in 200..299) {
            throw IllegalStateException("Failed to download $url (HTTP ${response.statusCode()})")
        }
    }

    private fun runCommand(vararg cmd: String) {
        val proc = ProcessBuilder(*cmd)
            .redirectErrorStream(true)
            .start()
        val output = proc.inputStream.bufferedReader().readText()
        val exit = proc.waitFor()
        if (exit != 0) {
            throw IllegalStateException("Command ${cmd.joinToString(" ")} failed ($exit): $output")
        }
    }

    private fun isHealthy(port: Int): Boolean {
        return try {
            val client = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(800)).build()
            val req = HttpRequest.newBuilder(URI.create("http://127.0.0.1:$port/health"))
                .timeout(Duration.ofMillis(800))
                .GET()
                .build()
            val resp = client.send(req, HttpResponse.BodyHandlers.discarding())
            resp.statusCode() == 200
        } catch (_: Throwable) {
            false
        }
    }
}
