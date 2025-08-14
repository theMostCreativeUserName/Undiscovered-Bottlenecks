package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.*

interface IComparisonDaoService : IRepoService {
    fun getLokiData(): List<RepoLokiMatch>
    fun getPrometheusData(): List<DomainDataPrometheus>
    fun getAzureData(): List<DomainDataAzureMonitor>
    fun getAllData(): RepoComparisonInstanceData
    fun add(comparison: RepoLokiMatch): RepoLokiMatch
    fun add(comparison: DomainDataPrometheus): DomainDataPrometheus
    fun add(comparison: DomainDataAzureMonitor): DomainDataAzureMonitor
    fun add(comparison: RepoComparisonInstanceData): RepoComparisonInstanceData
    fun remove(comparison: RepoLokiMatch)
    fun remove(comparison: DomainDataPrometheus)
    fun remove(comparison: DomainDataAzureMonitor)
    fun remove(comparison: RepoComparisonInstanceData)



}