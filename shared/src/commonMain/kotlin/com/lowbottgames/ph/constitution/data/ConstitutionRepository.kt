package com.lowbottgames.ph.constitution.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import philippineconstitution.shared.generated.resources.Res

class ConstitutionRepository(
    private val readJson: suspend () -> String = {
        Res.readBytes("files/constitution.json").decodeToString()
    },
) {
    suspend fun getConstitution(): Constitution = withContext(Dispatchers.Default) {
        Json.decodeFromString<Constitution>(readJson())
    }
}
