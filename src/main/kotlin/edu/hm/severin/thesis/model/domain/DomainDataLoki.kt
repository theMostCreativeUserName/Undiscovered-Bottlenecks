package edu.hm.severin.thesis.model.domain

data class DomainDataLoki(
    val type: String = "",
    val application: String,
    val job: String,
    val filename: String,
    val values: List<Pair<Long, String>>
)