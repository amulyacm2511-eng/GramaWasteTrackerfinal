package com.gramawaste.tracker.model

data class WasteCategory(
    val title: String,
    val titleKannada: String,
    val emoji: String,
    val color: Long,
    val examples: List<String>
)
