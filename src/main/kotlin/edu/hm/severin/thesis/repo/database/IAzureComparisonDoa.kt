package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.DomainDataAzureMonitor
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * Dao interface for Azure MOnitor Comparisons
 */
@EnableAutoConfiguration
@Repository
interface IAzureComparisonDoa: JpaRepository<DomainDataAzureMonitor, Long>