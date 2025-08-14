package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.RepoPrometheusMetricEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * Metrics Dao interface for Prometheus
 */
@Repository
interface IPrometheusMetricsDao: JpaRepository<RepoPrometheusMetricEntity, Long>