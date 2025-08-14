package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.RepoGraphQlQuery
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@EnableAutoConfiguration
@Repository
interface IGraphQLDao : JpaRepository<RepoGraphQlQuery, Long>