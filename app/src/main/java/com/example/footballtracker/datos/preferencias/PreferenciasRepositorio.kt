package com.example.footballtracker.datos.preferencias

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.footballtracker.modelo.TemaAplicacion
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferencias")

class PreferenciasRepositorio(private val context: Context) {

    private val preferencias: Flow<Preferences> = context.dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }

    val nombreEquipo: Flow<String> = preferencias.map { datos ->
        datos[CLAVE_NOMBRE_EQUIPO].orEmpty()
    }

    val ultimoRivalId: Flow<Int?> = preferencias.map { datos ->
        datos[CLAVE_ULTIMO_RIVAL_ID]
    }

    val tema: Flow<TemaAplicacion> = preferencias.map { datos ->
        val valor = datos[CLAVE_TEMA]
        TemaAplicacion.entries.firstOrNull { it.name == valor } ?: TemaAplicacion.SISTEMA
    }

    suspend fun guardarNombreEquipo(nombre: String) {
        context.dataStore.edit { datos ->
            datos[CLAVE_NOMBRE_EQUIPO] = nombre.trim()
        }
    }

    suspend fun guardarUltimoRivalId(id: Int) {
        context.dataStore.edit { datos ->
            datos[CLAVE_ULTIMO_RIVAL_ID] = id
        }
    }

    suspend fun guardarTema(tema: TemaAplicacion) {
        context.dataStore.edit { datos ->
            datos[CLAVE_TEMA] = tema.name
        }
    }

    private companion object {
        val CLAVE_NOMBRE_EQUIPO = stringPreferencesKey("nombre_equipo")
        val CLAVE_ULTIMO_RIVAL_ID = intPreferencesKey("ultimo_rival_id")
        val CLAVE_TEMA = stringPreferencesKey("tema")
    }
}
