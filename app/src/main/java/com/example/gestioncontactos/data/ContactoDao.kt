package com.example.gestioncontactos.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactoDao {
    @Insert
    suspend fun insertar(contacto: Contacto)

    @Update
    suspend fun actualizar(contacto: Contacto)

    @Delete
    suspend fun eliminar(contactos: List<Contacto>)

    @Query(
        """SELECT * FROM contactos
       WHERE :texto = ''
       OR nombre LIKE '%' || :texto || '%'
       OR apellido LIKE '%' || :texto || '%'
       OR telefono LIKE '%' || :texto || '%'
       OR correo LIKE '%' || :texto || '%'
       ORDER BY nombre"""
    )
    fun buscar(texto: String): Flow<List<Contacto>>

    @Query("SELECT COUNT(*) FROM contactos WHERE telefono = :telefono AND id != :excluirId")
    suspend fun contarTelefono(telefono: String, excluirId: Int = 0): Int

    @Query("SELECT * FROM contactos WHERE telefono = :telefono LIMIT 1")
    suspend fun obtenerPorTelefono(telefono: String): Contacto?
}