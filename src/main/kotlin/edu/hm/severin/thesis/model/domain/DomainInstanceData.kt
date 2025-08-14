package edu.hm.severin.thesis.model.domain

data class DomainInstanceData(
    val isProd: Boolean?,
    val azure: List<DomainDataAzureMonitor>?,
    val loki: List<DomainDataLoki>?,
    val prometheus: List<DomainDataPrometheus>?
)