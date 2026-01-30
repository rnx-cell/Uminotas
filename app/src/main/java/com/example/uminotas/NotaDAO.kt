package com.example.uminotas
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(nota: Nota)

    @Query("SELECT * FROM notas WHERE titulo = :titulo LIMIT 1")
    suspend fun obtenerNotaPorTitulo(titulo: String): Nota?

    @Update
    suspend fun actualizar(nota: Nota)

    @Query("SELECT * FROM notas ORDER BY id ASC")
    fun getAllNotas(): Flow<List<Nota>>

    @Delete
    suspend fun eliminar(nota: Nota)

}
