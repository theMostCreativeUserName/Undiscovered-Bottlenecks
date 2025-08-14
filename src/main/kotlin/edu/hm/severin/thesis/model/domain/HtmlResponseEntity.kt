package edu.hm.severin.thesis.model.domain

import retrofit2.http.Headers

data class HtmlResponseEntity(
    val headers: List<HtmlResponseHeader?>,
    val body: String?
)

data class HtmlResponseHeader(
    val title: String?,
    val value: String?
)