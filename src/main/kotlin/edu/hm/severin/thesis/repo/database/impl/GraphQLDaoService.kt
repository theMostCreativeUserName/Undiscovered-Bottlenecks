package edu.hm.severin.thesis.repo.database.impl

import com.google.gson.Gson
import com.google.gson.stream.JsonReader
import edu.hm.severin.thesis.model.domain.LoggerEnum
import edu.hm.severin.thesis.model.domain.RepoGraphQlQuery
import edu.hm.severin.thesis.model.external.web.GraphQLKeywordEnum
import edu.hm.severin.thesis.repo.database.IGraphQLDao
import edu.hm.severin.thesis.repo.database.IGraphQLDaoService
import jakarta.transaction.Transactional
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.io.EOFException
import java.io.FileNotFoundException
import java.io.FileReader

@Service
@Transactional
class GraphQLDaoService(
    repository: IGraphQLDao
) : IGraphQLDaoService {
    private val _repo = repository
    private val _logger = KotlinLogging.logger {}
    private val _resourcePath = "/src/main/resources/gql"
    private var _data = listOf<RepoGraphQlQuery>()

    init {
        val qlFile = getAllFilesInResources(_resourcePath)
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "Found the following datafiles: $qlFile" }
        qlFile.forEach { file ->
            try {
                val reader = JsonReader(FileReader(file))
                Gson().fromJson<Array<RepoGraphQlQuery>>(reader, Array<RepoGraphQlQuery>::class.java)
                    .toList()
                    .forEach { add(it) }
            }catch (e: FileNotFoundException) {
                _logger.info { LoggerEnum.APP_FACTORY.logPrefix + "No GraphQL metrics are saved" }
            } catch (e: EOFException) {
                _logger.info { LoggerEnum.APP_FACTORY.logPrefix + "GraphQL query data was not formatted correctly: Please check $file" }
            }
        }
        _data = _repo.findAll()
    }

    override fun getQuerries(keyword: String): List<RepoGraphQlQuery> {
        when (keyword) {
            GraphQLKeywordEnum.CLOUD_CONNECTOR.keyword -> {
                return _data.filter { it.keyword == GraphQLKeywordEnum.CLOUD_CONNECTOR.keyword }
            }

            GraphQLKeywordEnum.USERS.keyword -> {
                return _data.filter { it.keyword == GraphQLKeywordEnum.USERS.keyword }
            }

            GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword -> {
                return _data.filter { it.keyword == GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword }
            }

            GraphQLKeywordEnum.LOCATION.keyword -> {
                return _data.filter { it.keyword == GraphQLKeywordEnum.LOCATION.keyword }
            }

            GraphQLKeywordEnum.EVENT_BLOCKING_RULE.keyword -> {
                return _data.filter { it.keyword == GraphQLKeywordEnum.EVENT_BLOCKING_RULE.keyword }
            }

            else -> {
                _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "Keyword $keyword is not valid" }
                return listOf()
            }
        }
    }

    override fun getDataView(): List<RepoGraphQlQuery> = _data.filter { it.usedInProd }

    override fun shutdown() = Unit

    private fun add(query: RepoGraphQlQuery) = _repo.save(query)
}