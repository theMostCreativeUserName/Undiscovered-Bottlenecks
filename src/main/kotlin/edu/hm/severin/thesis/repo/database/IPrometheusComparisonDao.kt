package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.DomainDataPrometheus
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * Dao interface for Prometheus Comparisons
 */
@EnableAutoConfiguration
@Repository
interface IPrometheusComparisonDao: JpaRepository<DomainDataPrometheus, Long>