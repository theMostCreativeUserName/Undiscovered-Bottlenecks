package edu.hm.severin.thesis.repo.database

import edu.hm.severin.thesis.model.domain.RepoGraphQlQuery

/**
 * Dao service for GraphQl querries
 *
 */
interface IGraphQLDaoService :IRepoService {
    /**
     * Get querries for a specific keyword
     *
     * @param keyword String, aspect of the web application to be queried
     * @return List of RepoGraphQlQuery filtered by keyword
     */
    fun getQuerries(keyword: String):List<RepoGraphQlQuery>

    /**
     * Get querries for view only
     *
     * @return List of RepoGraphQlQuery filtered by view-only
     */
    fun getDataView():List<RepoGraphQlQuery>
}