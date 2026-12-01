package com.haimiyakurotsuki.hibikio.app

import com.haimiyakurotsuki.hibikio.core.model.*

data class CatalogState(
    val query: String = "",
    val kind: CatalogKind = CatalogKind.SONG,
    val page: CatalogPage? = null,
    val loading: Boolean = false,
    val error: SourceFailure? = null,
    val inCollection: Boolean = false,
)

