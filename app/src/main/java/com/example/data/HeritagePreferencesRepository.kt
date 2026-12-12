package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.BitwiseHeritageEngine
import com.example.util.PackedHeritageRegister
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.istoryaDataStore: DataStore<Preferences> by preferencesDataStore(name = "istorya_prefs")

/**
 * Persistence repository powered by a single 64-bit packed integer register
 * ([PackedHeritageRegister]) stored under [Keys.PACKED_HERITAGE_REGISTER], with
 * automatic migration from legacy keys on first read.
 */
class HeritagePreferencesRepository(private val context: Context) {

    private object Keys {
        val PACKED_HERITAGE_REGISTER = longPreferencesKey("packed_heritage_register")
        val LEGACY_OFFLINE_MODE_READY = booleanPreferencesKey("offline_mode_ready")
        val LEGACY_VISITED_PASSPORT_IDS = stringSetPreferencesKey("visited_passport_ids")
        val LEGACY_BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
    }

    val packedRegisterFlow: Flow<PackedHeritageRegister> =
        context.istoryaDataStore.data.map { prefs ->
            val storedBits = prefs[Keys.PACKED_HERITAGE_REGISTER]
            if (storedBits != null) {
                PackedHeritageRegister(storedBits)
            } else {
                // Migrate legacy fields into the 64-bit packed register using bit-shifting and masking
                var migrated = PackedHeritageRegister(BitwiseHeritageEngine.DEFAULT_PACKED_REGISTER)
                val legacyOffline = prefs[Keys.LEGACY_OFFLINE_MODE_READY] ?: true
                migrated = migrated.withOfflineMode(legacyOffline)

                val legacyPassport = prefs[Keys.LEGACY_VISITED_PASSPORT_IDS] ?: emptySet()
                HeritageCatalog.landmarks.forEachIndexed { index, landmark ->
                    if (legacyPassport.contains(landmark.id) && !migrated.isLandmarkStamped(index)) {
                        migrated = migrated.toggleLandmarkStamp(index)
                    }
                }

                val legacyBest = prefs[Keys.LEGACY_BEST_QUIZ_SCORE] ?: 0
                migrated = migrated.withBestQuizScore(legacyBest)
                migrated
            }
        }

    suspend fun updatePackedRegister(transform: (PackedHeritageRegister) -> PackedHeritageRegister) {
        context.istoryaDataStore.edit { prefs ->
            val currentBits = prefs[Keys.PACKED_HERITAGE_REGISTER] ?: BitwiseHeritageEngine.DEFAULT_PACKED_REGISTER
            val updated = transform(PackedHeritageRegister(currentBits))
            prefs[Keys.PACKED_HERITAGE_REGISTER] = updated.rawBits
        }
    }
}
