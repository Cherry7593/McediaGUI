package org.mcediagui

import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.sql.Connection
import java.sql.DriverManager

/**
 * 数据库连接管理器
 * 使用单一持久连接，避免频繁创建/关闭连接导致文件描述符泄漏
 */
object DatabaseManager {
    @Volatile
    private var connection: Connection? = null
    private lateinit var plugin: JavaPlugin
    private val lock = Any()

    fun init(plugin: JavaPlugin) {
        this.plugin = plugin
        val dbFile = File(plugin.dataFolder, "mcediagui.db")
        plugin.dataFolder.mkdirs()
        connection = DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}")
        plugin.logger.info("数据库连接已建立")
    }

    fun getConnection(): Connection? {
        synchronized(lock) {
            val conn = connection
            if (conn == null || conn.isClosed) {
                val dbFile = File(plugin.dataFolder, "mcediagui.db")
                connection = DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}")
            }
            return connection
        }
    }

    fun close() {
        synchronized(lock) {
            try {
                connection?.close()
                connection = null
            } catch (_: Exception) {}
        }
    }
}
