package com.efimov.colormatch.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.efimov.colormatch.domain.model.CanvasSettings
import com.efimov.colormatch.domain.model.CanvasSize
import com.efimov.colormatch.domain.model.MarkerStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "canvas_settings")

/**
 * Репозиторий для хранения настроек прямоугольника (канваса)
 */
@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val SIZE = stringPreferencesKey("canvas_size")
        val OPACITY = floatPreferencesKey("canvas_opacity")
        val IS_DASHED = booleanPreferencesKey("canvas_is_dashed")
        val MARKER_STYLE = stringPreferencesKey("marker_style")
    }
    
    private val defaultCanvasSettings = CanvasSettings()
    
    /**
     * Flow настроек канваса
     */
    val canvasSettings: Flow<CanvasSettings> = context.dataStore.data
        .map { preferences ->
            CanvasSettings(
                size = try {
                    CanvasSize.valueOf(preferences[Keys.SIZE] ?: CanvasSize.MEDIUM.name)
                } catch (e: Exception) {
                    CanvasSize.MEDIUM
                },
                opacity = preferences[Keys.OPACITY] ?: defaultCanvasSettings.opacity,
                isDashed = preferences[Keys.IS_DASHED] ?: defaultCanvasSettings.isDashed,
                markerStyle = try {
                    MarkerStyle.valueOf(preferences[Keys.MARKER_STYLE] ?: MarkerStyle.FRAME.name)
                } catch (e: Exception) {
                    MarkerStyle.FRAME
                }
            )
        }
    
    /**
     * Сохранить настройки канваса
     */
    suspend fun saveCanvasSettings(settings: CanvasSettings) {
        context.dataStore.edit { preferences ->
            preferences[Keys.SIZE] = settings.size.name
            preferences[Keys.OPACITY] = settings.opacity
            preferences[Keys.IS_DASHED] = settings.isDashed
            preferences[Keys.MARKER_STYLE] = settings.markerStyle.name
        }
    }
    
    /**
     * Сохранить размер канваса
     */
    suspend fun setSize(size: CanvasSize) {
        context.dataStore.edit { preferences ->
            preferences[Keys.SIZE] = size.name
        }
    }
    
    /**
     * Сохранить прозрачность
     */
    suspend fun setOpacity(opacity: Float) {
        context.dataStore.edit { preferences ->
            preferences[Keys.OPACITY] = opacity
        }
    }
    
    /**
     * Сохранить стиль границы (пунктирный/сплошной)
     */
    suspend fun setDashed(isDashed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.IS_DASHED] = isDashed
        }
    }
    
    /**
     * Сохранить стиль маркера
     */
    suspend fun setMarkerStyle(style: MarkerStyle) {
        context.dataStore.edit { preferences ->
            preferences[Keys.MARKER_STYLE] = style.name
        }
    }
}
