package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.RepoAzureMonitorMetricEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * Metrics Dao interface for Azure Monitor
 */
@Repository
interface IAzureMonitorMetricsDao: JpaRepository<RepoAzureMonitorMetricEntity, Long>