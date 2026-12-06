package com.echm.database

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.TransactionManager
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File
import java.sql.Connection

object DatabaseFactory {
    fun init(archivo: String = "data/contactos.db") {
        File(archivo).absoluteFile.parentFile?.mkdirs()

        Database.connect(
            url = "jdbc:sqlite:$archivo",
            driver = "org.sqlite.JDBC"
        )
        // Recomendado por Exposed para SQLite
        TransactionManager.manager.defaultIsolationLevel = Connection.TRANSACTION_SERIALIZABLE

        transaction {
            SchemaUtils.create(ContactoTabla)
        }
    }
}
