package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FtpServerState(
    val isRunning: Boolean = false,
    val ipAddress: String = "127.0.0.1",
    val port: Int = 2121,
    val anonymousAllowed: Boolean = true,
    val username: String = "oretm",
    val password: String = "2026",
    val activeConnections: Int = 0,
    val logs: List<String> = emptyList(),
) {
    val url: String get() = "ftp://$ipAddress:$port"
}

/**
 * Lightweight embedded RFC-959 FTP server for transferring files between phone and PC over Wi-Fi.
 * Supports USER/PASS, SYST, FEAT, PWD, CWD, CDUP, TYPE, PASV, LIST, NLST, RETR, SIZE, QUIT.
 */
class FtpServerManager(private val rootProvider: () -> File) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null

    private val _state = MutableStateFlow(FtpServerState(ipAddress = detectLocalIp()))
    val state: StateFlow<FtpServerState> = _state.asStateFlow()

    private fun log(msg: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val current = _state.value.logs
        _state.value = _state.value.copy(logs = (listOf("[$ts] $msg") + current).take(30))
    }

    fun start(anonymous: Boolean = true, port: Int = 2121) {
        if (_state.value.isRunning) return
        val ip = detectLocalIp()
        val pin = (1000..9999).random().toString()
        _state.value = _state.value.copy(
            isRunning = true,
            ipAddress = ip,
            port = port,
            anonymousAllowed = anonymous,
            password = pin,
        )
        acceptJob = scope.launch {
            runCatching {
                val ss = ServerSocket(port)
                serverSocket = ss
                log("FTP запущен: ftp://$ip:$port")
                while (!ss.isClosed) {
                    val client = ss.accept()
                    launch { handleClient(client, rootProvider()) }
                }
            }.onFailure { err ->
                if (_state.value.isRunning) {
                    log("Ошибка: ${err.message}")
                    stop()
                }
            }
        }
    }

    fun stop() {
        runCatching { serverSocket?.close() }
        serverSocket = null
        acceptJob?.cancel()
        acceptJob = null
        _state.value = _state.value.copy(isRunning = false, activeConnections = 0)
        log("FTP сервер остановлен")
    }

    fun refreshIp() {
        _state.value = _state.value.copy(ipAddress = detectLocalIp())
    }

    private fun handleClient(socket: Socket, root: File) {
        val clientAddr = socket.inetAddress?.hostAddress ?: "client"
        _state.value = _state.value.copy(activeConnections = _state.value.activeConnections + 1)
        log("Подключён: $clientAddr")
        var currentDir = root.canonicalFile
        var pasvSocket: ServerSocket? = null
        var authed = _state.value.anonymousAllowed
        var lastUser = ""

        try {
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val writer = PrintWriter(socket.getOutputStream(), true)
            writer.print("220 ORETM Files Conductor FTP Ready\r\n")
            writer.flush()

            while (true) {
                val line = reader.readLine() ?: break
                val parts = line.split(" ", limit = 2)
                val cmd = parts[0].uppercase(Locale.ROOT)
                val arg = parts.getOrElse(1) { "" }

                when (cmd) {
                    "USER" -> {
                        lastUser = arg
                        if (_state.value.anonymousAllowed || arg.equals("anonymous", true)) {
                            writer.print("230 Login OK\r\n"); authed = true
                        } else {
                            writer.print("331 Password required\r\n")
                        }
                    }
                    "PASS" -> {
                        if (_state.value.anonymousAllowed ||
                            (lastUser == _state.value.username && arg == _state.value.password)
                        ) {
                            authed = true
                            writer.print("230 Login OK\r\n")
                        } else {
                            writer.print("530 Invalid credentials\r\n")
                        }
                    }
                    "SYST" -> writer.print("215 UNIX Type: L8\r\n")
                    "FEAT" -> writer.print("211-Features:\r\n UTF8\r\n SIZE\r\n PASV\r\n211 End\r\n")
                    "OPTS" -> writer.print("200 OK\r\n")
                    "TYPE" -> writer.print("200 Type set to $arg\r\n")
                    "PWD", "XPWD" -> {
                        val rel = currentDir.canonicalPath.removePrefix(root.canonicalPath).ifEmpty { "/" }
                        writer.print("257 \"$rel\" is current directory\r\n")
                    }
                    "CWD" -> {
                        if (!authed) { writer.print("530 Not logged in\r\n"); writer.flush(); continue }
                        val candidate = if (arg.startsWith("/")) File(root, arg.removePrefix("/")) else File(currentDir, arg)
                        val canonical = candidate.canonicalFile
                        if (canonical.exists() && canonical.isDirectory && canonical.path.startsWith(root.canonicalPath)) {
                            currentDir = canonical
                            writer.print("250 Directory changed\r\n")
                        } else {
                            writer.print("550 Directory not found\r\n")
                        }
                    }
                    "CDUP" -> {
                        val parent = currentDir.parentFile?.canonicalFile
                        if (parent != null && parent.path.startsWith(root.canonicalPath)) currentDir = parent
                        writer.print("200 OK\r\n")
                    }
                    "PASV" -> {
                        runCatching { pasvSocket?.close() }
                        val ps = ServerSocket(0)
                        pasvSocket = ps
                        val port = ps.localPort
                        val ipNums = detectLocalIp().split(".")
                        val h = if (ipNums.size == 4) ipNums.joinToString(",") else "127,0,0,1"
                        writer.print("227 Entering Passive Mode ($h,${port / 256},${port % 256})\r\n")
                    }
                    "LIST", "NLST" -> {
                        if (!authed) { writer.print("530 Not logged in\r\n"); writer.flush(); continue }
                        val ps = pasvSocket
                        if (ps == null) { writer.print("425 Use PASV first\r\n"); writer.flush(); continue }
                        writer.print("150 Opening data connection\r\n"); writer.flush()
                        runCatching {
                            ps.accept().use { dataSock ->
                                val dw = PrintWriter(dataSock.getOutputStream(), true)
                                val df = SimpleDateFormat("MMM dd HH:mm", Locale.US)
                                currentDir.listFiles().orEmpty().forEach { f ->
                                    if (cmd == "NLST") {
                                        dw.print("${f.name}\r\n")
                                    } else {
                                        val type = if (f.isDirectory) "d" else "-"
                                        dw.print("${type}rwxr-xr-x 1 oretm oretm ${f.length()} ${df.format(Date(f.lastModified()))} ${f.name}\r\n")
                                    }
                                }
                                dw.flush()
                            }
                        }
                        runCatching { ps.close() }
                        pasvSocket = null
                        writer.print("226 Transfer complete\r\n")
                    }
                    "SIZE" -> {
                        val target = File(currentDir, arg.removePrefix("/")).canonicalFile
                        if (target.exists() && target.isFile && target.path.startsWith(root.canonicalPath)) {
                            writer.print("213 ${target.length()}\r\n")
                        } else {
                            writer.print("550 File not found\r\n")
                        }
                    }
                    "RETR" -> {
                        if (!authed) { writer.print("530 Not logged in\r\n"); writer.flush(); continue }
                        val target = File(currentDir, arg.removePrefix("/")).canonicalFile
                        val ps = pasvSocket
                        if (ps == null || !target.exists() || !target.isFile || !target.path.startsWith(root.canonicalPath)) {
                            writer.print("550 File unavailable\r\n")
                        } else {
                            writer.print("150 Sending ${target.name}\r\n"); writer.flush()
                            runCatching {
                                ps.accept().use { dataSock ->
                                    target.inputStream().use { input -> input.copyTo(dataSock.getOutputStream()) }
                                }
                            }
                            log("Отправлен: ${target.name}")
                            runCatching { ps.close() }
                            pasvSocket = null
                            writer.print("226 Transfer complete\r\n")
                        }
                    }
                    "QUIT" -> {
                        writer.print("221 Goodbye\r\n"); writer.flush(); break
                    }
                    else -> writer.print("202 Command not implemented\r\n")
                }
                writer.flush()
            }
        } catch (_: Exception) {
        } finally {
            runCatching { pasvSocket?.close() }
            runCatching { socket.close() }
            _state.value = _state.value.copy(activeConnections = (_state.value.activeConnections - 1).coerceAtLeast(0))
            log("Отключён: $clientAddr")
        }
    }

    private fun detectLocalIp(): String {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        return addr.hostAddress ?: "127.0.0.1"
                    }
                }
            }
            "127.0.0.1"
        }.getOrDefault("127.0.0.1")
    }
}
