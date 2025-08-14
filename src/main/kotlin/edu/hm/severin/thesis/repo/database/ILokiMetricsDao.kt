package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.RepoLokiMetricEntity
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * Metrics Dao interface for Loki
 */
@EnableAutoConfiguration
@Repository
interface ILokiMetricsDao: JpaRepository<RepoLokiMetricEntity, Long>