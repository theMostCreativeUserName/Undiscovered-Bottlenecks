package edu.hm.severin.thesis.model.domain

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import org.jetbrains.annotations.NotNull

data class RepoComparisonInstanceData (
    val isProd: Boolean?,
    val azure: MutableList<DomainDataAzureMonitor>?,
    val loki: MutableList<RepoLokiMatch>?,
    val prometheus: MutableList<DomainDataPrometheus>?
)

data class ComparisonInstanceData (
    val time: Long?,
    val data: RepoComparisonInstanceData
)

@Entity
data class RepoLokiMatch(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val type: String = "",
    @get: NotNull
    val time: Long = 0,
    @get: NotNull
    val isProd: Boolean? = false,
    @get: NotNull
    val application: String = "",
    @get: NotNull
    val job: String = "",
    @get: NotNull
    val filename: String = "",
    @get: NotNull
    val log: String = ""
)