package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.routerDataStore: DataStore<Preferences> by preferencesDataStore(name = "ont_router_prefs")

data class SavedRouterProfile(
    val model: OntModelProfile = OntModelProfile.ZTE,
    val gatewayIp: String = OntModelProfile.ZTE.defaultIp,
    val username: String = OntModelProfile.ZTE.defaultUser,
    val isSimulation: Boolean = true,
)

class RouterPreferencesRepository(private val context: Context) {

    private object Keys {
        val MODEL_ID = stringPreferencesKey("model_id")
        val GATEWAY_IP = stringPreferencesKey("gateway_ip")
        val USERNAME = stringPreferencesKey("username")
        val IS_SIMULATION = booleanPreferencesKey("is_simulation")
    }

    val profileFlow: Flow<SavedRouterProfile> = context.routerDataStore.data.map { prefs ->
        val model = OntModelProfile.fromId(prefs[Keys.MODEL_ID])
        SavedRouterProfile(
            model = model,
            gatewayIp = prefs[Keys.GATEWAY_IP] ?: model.defaultIp,
            username = prefs[Keys.USERNAME] ?: model.defaultUser,
            isSimulation = prefs[Keys.IS_SIMULATION] ?: true,
        )
    }

    suspend fun saveProfile(
        model: OntModelProfile,
        gatewayIp: String,
        username: String,
        isSimulation: Boolean,
    ) {
        context.routerDataStore.edit { prefs ->
            prefs[Keys.MODEL_ID] = model.id
            prefs[Keys.GATEWAY_IP] = gatewayIp
            prefs[Keys.USERNAME] = username
            prefs[Keys.IS_SIMULATION] = isSimulation
        }
    }
}
