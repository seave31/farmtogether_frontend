package com.farmtogether.app.core.network

import kotlinx.serialization.Serializable

/**
 * One page of a list: `{ "data": [ … ], "nextCursor": "…" }`.
 * Pass [nextCursor] back as `?cursor=` for the next page; it is null on the last page.
 */
@Serializable
data class PagedResponse<T>(
    val data: List<T>,
    val nextCursor: String? = null,
)
