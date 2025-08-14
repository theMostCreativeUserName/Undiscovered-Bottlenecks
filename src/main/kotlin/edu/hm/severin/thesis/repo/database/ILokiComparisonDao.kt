package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.RepoLokiMatch
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * Dao interface for Loki comparisons
 */
@EnableAutoConfiguration
@Repository
interface ILokiComparisonDao: JpaRepository<RepoLokiMatch, Long>