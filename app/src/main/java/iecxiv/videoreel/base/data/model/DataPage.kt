package iecxiv.videoreel.base.data.model

class DataPage<T>(
    val items: List<T>,
    val nextCursor: String,
    val isLast: Boolean,
)