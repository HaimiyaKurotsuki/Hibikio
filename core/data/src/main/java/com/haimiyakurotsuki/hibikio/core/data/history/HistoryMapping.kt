package com.haimiyakurotsuki.hibikio.core.data.history

import com.haimiyakurotsuki.hibikio.core.data.db.HistoryPolicyEntity
import com.haimiyakurotsuki.hibikio.core.model.library.HistoryPolicy

internal fun HistoryPolicyEntity.toPolicy() = HistoryPolicy(privateMode, listening, searches, listeningEpoch, searchEpoch)
