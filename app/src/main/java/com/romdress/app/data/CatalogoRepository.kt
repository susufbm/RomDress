package com.romdress.app.data

import android.content.Context
import com.romdress.app.data.local.CatalogoDao
import com.romdress.app.data.local.CatalogoItemJson
import com.romdress.app.data.local.asEntity
import com.romdress.app.data.local.asExternalModel
import com.romdress.app.domain.CatalogoItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Catálogo de prendas para el escáner. Vive en assets/catalogo.json y se vuelca en Room
 * la primera vez que se consulta (o si la tabla está vacía). Sin red, sin API de tiendas.
 */
@Singleton
class CatalogoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: CatalogoDao,
) {
    private val precarga = Mutex()
    private var precargado = false

    /** Busca un código de barras en el catálogo; null si no está. */
    suspend fun buscarPorCodigo(codigo: String): CatalogoItem? {
        precargarSiVacio()
        return dao.getByCodigoBarras(codigo.trim())?.asExternalModel()
    }

    /** Vuelca el JSON en la tabla si está vacía. Idempotente y protegido contra llamadas simultáneas. */
    suspend fun precargarSiVacio() {
        if (precargado) return
        precarga.withLock {
            if (precargado) return
            if (dao.count() == 0) {
                val items = withContext(Dispatchers.IO) {
                    val texto = context.assets.open("catalogo.json").bufferedReader().use { it.readText() }
                    Json { ignoreUnknownKeys = true }.decodeFromString<List<CatalogoItemJson>>(texto)
                }
                dao.insertAll(items.map { it.asEntity() })
            }
            precargado = true
        }
    }
}
