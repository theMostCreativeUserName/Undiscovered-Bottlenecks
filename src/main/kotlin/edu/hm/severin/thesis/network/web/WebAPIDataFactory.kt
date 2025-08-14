package edu.hm.severin.thesis.network.web

import com.google.gson.Gson
import com.google.gson.JsonObject
import edu.hm.severin.thesis.model.domain.*
import edu.hm.severin.thesis.model.external.web.*
import edu.hm.severin.thesis.network.*
import edu.hm.severin.thesis.network.web.utils.AGQLJsonBuilder
import edu.hm.severin.thesis.repo.database.IGraphQLDaoService
import kotlinx.coroutines.async
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import org.springframework.context.annotation.PropertySource
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.ResponseBody
import retrofit2.Response
import java.lang.Exception
import java.net.SocketTimeoutException
import java.time.Duration
import java.util.*
import kotlin.system.measureTimeMillis

@Service
@PropertySource("classpath:config.properties")
class WebAPIDataFactory(
    private val urlProperties: ConfigWebUrlProperties,
    private val urlSecrets: ConfigWebSecrets,
    private val webLoad: ConfigWebLoad,
    private val database: IGraphQLDaoService
) {
    private final val _name = "bachelor-pse"
    private val _logger = KotlinLogging.logger {}
    private var _tokenTest = AppTokenResponse()
    private var _tokenProd = AppTokenResponse()
    private val _updateTimer: Timer = Timer()
    private val _genCloudConnector = mutableListOf<DomainDataWebCloudConnector>()
    private val _genUsers = mutableListOf<DomainDataWebUser>()
    private val _genNotifRule = mutableListOf<DomainDataWebEventNotificationRule>()
    private val _genLocation = mutableListOf<DomainDataWebLocation>()
    private val _genLocationChild = mutableListOf<DomainDataWebLocation>()
    private val _genBlockingRule = mutableListOf<DomainDataWebEventBlockingRule>()

    /**
     * Initiate the Factory with a Timer class updating the token, as soon as it expires
     */
    init {
        updateToken()
        _updateTimer.scheduleAtFixedRate(
            TimerUpdater(this), _tokenTest.expiresIn?.toLong()!! * 1000, _tokenTest.expiresIn?.toLong()!! * 1000
        )
    }

    /**
     * Get access bearer token for testing instance
     *
     * @return String, access token class
     */
    fun getTokenTest(): AppTokenResponse {
        return _tokenTest
    }

    /**
     * Get access bearer token for production instance
     *
     * @return String, access token class
     */
    fun getTokenProd(): AppTokenResponse {
        return _tokenProd
    }

    /**
     * Test application
     *
     * @return List<DomainDataWebCallResult>, Resulting elapsed time for each test
     */
    fun testApp(): List<DomainDataWebCallResult> {
        val result = mutableListOf<DomainDataWebCallResult>()
        val users = database.getQuerries(GraphQLKeywordEnum.USERS.keyword)
        val locations = database.getQuerries(GraphQLKeywordEnum.LOCATION.keyword)

        runBlocking {
            try {
                val userJob = async { result.addAll(testUsers(users)) }
                val notifJob = async {
                    result.addAll(
                        testNotifRule(
                            database.getQuerries(GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword),
                            users.first { it.operation == GraphQLOperationEnum.ADD.operation }.query,
                            users.first { it.operation == GraphQLOperationEnum.DELETE.operation }.query,
                            locations.first { it.operation == GraphQLOperationEnum.ADD.operation }.query,
                            locations.first { it.operation == GraphQLOperationEnum.DELETE.operation }.query
                        )
                    )
                }
                val blockingJob =
                    async { result.addAll(testBlockRule(database.getQuerries(GraphQLKeywordEnum.EVENT_BLOCKING_RULE.keyword))) }
                val locationJob =
                    async { result.addAll(testLocation(database.getQuerries(GraphQLKeywordEnum.LOCATION.keyword))) }
                val connectorJob =
                    async { result.addAll(testCloudConnector(database.getQuerries(GraphQLKeywordEnum.CLOUD_CONNECTOR.keyword))) }
                joinAll(userJob, notifJob, blockingJob, locationJob, connectorJob)
            } catch (e: Exception) {
                _logger.debug { e }
            }
        }

        result.add(
            DomainDataWebCallResult(
                elapsed = result.sumOf { it.elapsed }, query = DomainDataWebQuery(
                    keyword = "", operations = listOf("all")
                )
            )
        )
        return result
    }



    /**
     * Update access token for both environments
     *
     */
    final fun updateToken() {
        runBlocking {

            val tokenProd =
                APIClientFactory().getInstanceNoToken(urlSecrets.tokenProd).create(IAPIAppAuthToken::class.java)
                    .getToken(clientSecret = urlSecrets.secretProd, clientId = urlSecrets.id).execute().body()
            if (tokenProd != null) {
                _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "received App-Prod token $tokenProd" }
                _tokenProd = tokenProd
            }

            val tokenTest =
                APIClientFactory().getInstanceNoToken(urlSecrets.tokenTest).create(IAPIAppAuthToken::class.java)
                    .getToken(clientSecret = urlSecrets.secretTest, clientId = urlSecrets.id).execute().body()
            if (tokenTest != null) {
                _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "received App-Test token $tokenTest" }
                _tokenTest = tokenTest
            }
        }
    }

    //---------------------------------------------
    // testing functions
    //---------------------------------------------

    /**
     * Load Testing users in website
     * will add specified amount of users, update them, delete them afterwards
     *
     * @param queries List<RepoGraphQlQuery>, containing all queries to be executed
     * @return List<DomainDataWebCallResult>, with measured times
     */
    private fun testUsers(queries: List<RepoGraphQlQuery>): List<DomainDataWebCallResult> {
        val result = mutableListOf<DomainDataWebCallResult>()
        val get = queries.first { it.operation == GraphQLOperationEnum.GET.operation }.query
        val add = queries.first { it.operation == GraphQLOperationEnum.ADD.operation }.query
        val update = queries.first { it.operation == GraphQLOperationEnum.UPDATE.operation }.query
        val misc = queries.first { it.operation == GraphQLOperationEnum.MISC.operation }.query
        val delete = queries.first { it.operation == GraphQLOperationEnum.DELETE.operation }.query
        // getting data
        val prodRes = callApi(AGQLJsonBuilder.getUsers(get), true)
        val testRes = callApi(AGQLJsonBuilder.getUsers(get), false)
        val generateAmount = prodRes?.data?.users?.totalCount!! - testRes?.data?.users?.totalCount!! + webLoad.load
        generate(GraphQLKeywordEnum.USERS.keyword, generateAmount)
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "adding ${_genUsers.size} users" }
        // add data
        result.add(measure({
            for (user in _genUsers) {
                val savedUser = callApi(
                    AGQLJsonBuilder.createUser(
                        user.email, user.firstName, user.lastName, add
                    ), false
                )
                user.id = savedUser?.data?.createUser?.id.toString()
            }
        }, DomainDataWebQuery(GraphQLKeywordEnum.USERS.keyword, mutableListOf(add))))
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "Created $webLoad Users......." }

        // running updates etc
        runBlocking {
            try {
                val updatingJob = async {
                    result.add(measure({
                        for (user in _genUsers) {
                            callApi(
                                AGQLJsonBuilder.updateUser(
                                    user.id,
                                    "updated-${user.email}",
                                    "updated-${user.firstName}",
                                    "updated-${user.lastName}",
                                    update
                                ), false
                            )
                        }
                    }, DomainDataWebQuery(GraphQLKeywordEnum.USERS.keyword, mutableListOf(update))))
                }
                val welcomingJob = async {
                    result.add(measure({
                        for (user in _genUsers) {

                            callApi(
                                AGQLJsonBuilder.resendWelcomeEmail(
                                    user.id, misc
                                ), false
                            )
                        }
                    }, DomainDataWebQuery(GraphQLKeywordEnum.USERS.keyword, mutableListOf(misc))))
                }
                updatingJob.await()
                welcomingJob.await()
            } catch (e: Exception) {
                _logger.warn { e }
            }
        }
        Thread.sleep(Duration.ofMinutes(1))

        // delete data
        result.add(measure({
            for (user in _genUsers) {
                callApi(
                    AGQLJsonBuilder.deleteUser(
                        user.id, delete
                    ), false
                )
                _genUsers.minus(user)
            }
        }, DomainDataWebQuery(GraphQLKeywordEnum.USERS.keyword, mutableListOf(delete))))
        Thread.sleep(Duration.ofMinutes(1))

        return result
    }

    /**
     * Load Testing notification rules in website
     * will add specified amount, update them, delete them afterwards
     *
     * @param queries List<RepoGraphQlQuery>, containing all queries to be executed
     * @return List<DomainDataWebCallResult>, with measured times
     */
    private fun testNotifRule(
        queries: List<RepoGraphQlQuery>,
        userQueryAdd: String,
        userQueryDelete: String,
        locationQueryAdd: String,
        locationQueryDelete: String
    ): List<DomainDataWebCallResult> {
        val result = mutableListOf<DomainDataWebCallResult>()
        val get = queries.first { it.operation == GraphQLOperationEnum.GET.operation }.query
        val add = queries.first { it.operation == GraphQLOperationEnum.ADD.operation }.query
        val update = queries.first { it.operation == GraphQLOperationEnum.UPDATE.operation }.query
        val delete = queries.first { it.operation == GraphQLOperationEnum.DELETE.operation }.query
        // getting data
        val prodRes = callApi(AGQLJsonBuilder.getEventNotificationRules(1000, 100, get), true)
        val testRes = callApi(AGQLJsonBuilder.getEventNotificationRules(1000, 100, get), false)
        val generateAmount =
            (testRes?.data?.eventNotificationRules?.totalCount?.let {
                prodRes?.data?.eventNotificationRules?.totalCount?.minus(
                    it
                )
            }
                ?: 0) + webLoad.load
        generate(GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword, generateAmount)
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "adding ${_genNotifRule.size} event notification rules" }
        // add data
        result.add(measure({
            for (event in _genNotifRule) {
                val savedEvent = callApi(
                    AGQLJsonBuilder.createEventNotificationRule(
                        event.name, event.receiverUserId, event.locationIds, add
                    ), false
                )
                event.ruleId = savedEvent?.data?.createEventNotificationRule?.id.toString()
            }
        }, DomainDataWebQuery(GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword, mutableListOf(add))))
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "Created ${_genNotifRule.size} event notification rules......." }
        var testUser: AppGraphQLResponse?
        var testLocation: AppGraphQLResponse?
        // running updates etc
        runBlocking {
            testLocation = callApi(AGQLJsonBuilder.createLocation("$_name-notif", locationQueryAdd), false)
            testUser =
                callApi(AGQLJsonBuilder.createUser("$_name-notif@bacholors.com", _name, "notif", userQueryAdd), false)
            result.add(measure({
                for (rule in _genNotifRule) {
                    callApi(
                        AGQLJsonBuilder.updateEventNotificationRule(
                            "updated-${rule.name}",
                            testUser?.data?.createUser?.id.toString(),
                            listOf(testLocation?.data?.createLocation?.id!!),
                            rule.ruleId,
                            update
                        ), false
                    )
                }
            }, DomainDataWebQuery(GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword, mutableListOf(update))))
        }
        Thread.sleep(Duration.ofMinutes(1))

        // delete data
        result.add(measure({
            for (rule in _genNotifRule) {
                callApi(
                    AGQLJsonBuilder.deleteEventNotificationRule(
                        rule.ruleId, delete
                    ), false
                )
                _genNotifRule.minus(rule)
            }
        }, DomainDataWebQuery(GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword, mutableListOf(delete))))
        callApi(AGQLJsonBuilder.deleteUser(testUser?.data?.createUser?.id!!, userQueryDelete), false)
        callApi(AGQLJsonBuilder.deleteLocation(testLocation?.data?.createLocation?.id!!, locationQueryDelete), false)
        Thread.sleep(Duration.ofMinutes(1))
        return result
    }

    /**
     * Load Testing blocking rules in website
     * will add specified amount, update them, delete them afterwards
     *
     * @param queries List<RepoGraphQlQuery>, containing all queries to be executed
     * @return List<DomainDataWebCallResult>, with measured times
     */
    private fun testBlockRule(queries: List<RepoGraphQlQuery>): List<DomainDataWebCallResult> {
        val result = mutableListOf<DomainDataWebCallResult>()
        val get = queries.first { it.operation == GraphQLOperationEnum.GET.operation }.query
        val add = queries.first { it.operation == GraphQLOperationEnum.ADD.operation }.query
        val update = queries.first { it.operation == GraphQLOperationEnum.UPDATE.operation }.query
        val delete = queries.first { it.operation == GraphQLOperationEnum.DELETE.operation }.query
        // getting data
        val prodRes = callApi(AGQLJsonBuilder.getEventBlockingEntries(get), true)
        val testRes = callApi(AGQLJsonBuilder.getEventBlockingEntries(get), false)
        val generateAmount =
            prodRes?.data?.eventBlockingEntries?.size!! - testRes?.data?.eventBlockingEntries?.size!! + webLoad.load

        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "adding ${generateAmount} !!!!!!!!!!!!" }
        generate(GraphQLKeywordEnum.EVENT_BLOCKING_RULE.keyword, generateAmount)
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "adding ${_genBlockingRule.size} event blocking rules" }
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "adding $_genBlockingRule " }
        // add data
        result.add(measure({
            for (event in _genBlockingRule) {
                val savedEvent = callApi(
                    AGQLJsonBuilder.createEventBlockingRule(
                        event.description, add
                    ), false
                )
                event.ruleId = savedEvent?.data?.createEventBlockingEntry?.id!!
            }
        }, DomainDataWebQuery(GraphQLKeywordEnum.EVENT_BLOCKING_RULE.keyword, mutableListOf(add))))
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "Created ${_genBlockingRule.size} event blocking rules......." }

        // running updates etc
        runBlocking {
            try {
                val updatingJob = async {
                    result.add(measure({
                        for (rule in _genBlockingRule) {
                            callApi(
                                AGQLJsonBuilder.updateEventBlockingRule(
                                    rule.ruleId, "updated-${rule.description}", update
                                ), false
                            )
                            rule.ruleId += _genBlockingRule.size
                        }
                    }, DomainDataWebQuery(GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword, mutableListOf(update))))
                }
                updatingJob.await()
            } catch (e: Exception) {
                _logger.warn { e }
            }
        }
        Thread.sleep(Duration.ofMinutes(1))

        // delete data
        result.add(measure({
            for (rule in _genBlockingRule) {
                callApi(
                    AGQLJsonBuilder.deleteEventBlockingRule(
                        rule.ruleId, delete
                    ), false
                )
                _genNotifRule.minus(rule)
            }
        }, DomainDataWebQuery(GraphQLKeywordEnum.EVENT_BLOCKING_RULE.keyword, mutableListOf(delete))))
        Thread.sleep(Duration.ofMinutes(1))
        return result
    }

    /**
     * Load Testing locations in website
     * will add specified amount, update them, delete them afterwards
     *
     * @param queries List<RepoGraphQlQuery>, containing all queries to be executed
     * @return List<DomainDataWebCallResult>, with measured times
     */
    private fun testLocation(queries: List<RepoGraphQlQuery>): List<DomainDataWebCallResult> {
        val result = mutableListOf<DomainDataWebCallResult>()
        val get = queries.first { it.operation == GraphQLOperationEnum.GET.operation }.query
        val add = queries.first { it.operation == GraphQLOperationEnum.ADD.operation }.query
        val update = queries.first { it.operation == GraphQLOperationEnum.UPDATE.operation }.query
        val delete = queries.first { it.operation == GraphQLOperationEnum.DELETE.operation }.query
        // getting data
        val prodRes = callApi(AGQLJsonBuilder.getLocationsForTree(get), true)
        val testRes = callApi(AGQLJsonBuilder.getLocationsForTree(get), false)
        val generateAmount = prodRes?.data?.locations?.size!! - testRes?.data?.locations?.size!! + webLoad.load
        generate(GraphQLKeywordEnum.LOCATION.keyword, generateAmount)
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "adding ${_genLocation.size} locations" }
        // add data
        result.add(measure({
            for (location in _genLocation) {
                val savedLocation = callApi(
                    AGQLJsonBuilder.createLocation(
                        "$_name location", add
                    ), false
                )
                location.locationId = savedLocation?.data?.createLocation?.id ?: 0
                _logger.info { "created location ${location.locationId}" }
                for (child in _genLocationChild) {
                    callApi(
                        AGQLJsonBuilder.createLocationWithParent(
                            "$_name location", location.locationId, add
                        ), false
                    )
                }
            }
        }, DomainDataWebQuery(GraphQLKeywordEnum.LOCATION.keyword, mutableListOf(add))))
        _logger.debug { LoggerEnum.APP_FACTORY.logPrefix + "Created ${_genLocation.size} locations with each ${_genLocationChild.size} children......." }

        // running updates etc
        runBlocking {
            try {
                val updatingJob = async {
                    result.add(measure({
                        for (location in _genLocation) {
                            callApi(
                                AGQLJsonBuilder.renameLocation(
                                    location.locationId, "updated-${location.name}", update
                                ), false
                            )
                        }
                    }, DomainDataWebQuery(GraphQLKeywordEnum.LOCATION.keyword, mutableListOf(update))))
                }
                updatingJob.await()
            } catch (e: Exception) {
                _logger.warn { e }
            }
        }
        Thread.sleep(Duration.ofMinutes(1))

        // delete data
        result.add(measure({
            for (location in _genLocation) {
                callApi(
                    AGQLJsonBuilder.deleteLocation(
                        location.locationId, delete
                    ), false
                )
                _genNotifRule.minus(location)
            }
        }, DomainDataWebQuery(GraphQLKeywordEnum.LOCATION.keyword, mutableListOf(delete))))
        Thread.sleep(Duration.ofMinutes(1))
        return result
    }

    /**
     * Load Testing cloud connectors in website
     * will add up to a specified amount, update them
     *
     * @param queries List<RepoGraphQlQuery>, containing all queries to be executed
     * @return List<DomainDataWebCallResult>, with measured times
     */
    private fun testCloudConnector(queries: List<RepoGraphQlQuery>): List<DomainDataWebCallResult> {
        val result = mutableListOf<DomainDataWebCallResult>()
        _logger.warn { "!!!!!!!!!! $queries" }
        val get = queries.first { it.operation == GraphQLOperationEnum.GET.operation }.query
        val add = queries.first { it.operation == GraphQLOperationEnum.ADD.operation }.query
        val update = queries.first { it.operation == GraphQLOperationEnum.UPDATE.operation }.query
        val misc = queries.first { it.operation == GraphQLOperationEnum.MISC.operation }.query
        // getting data
        var testRes = callApi(
            AGQLJsonBuilder.getCloudConnectors(get), false
        )?.data?.cloudConnectors?.filter { it!!.deviceId!!.contains("pse") }
        // add data
        if (testRes?.size!! > 2) {
            callApi(AGQLJsonBuilder.symmetricKeyEnrollment("test-pse-${testRes.size}", "2.3.4.5", true, add), false)
            testRes = callApi(
                AGQLJsonBuilder.getCloudConnectors(get), false
            )?.data?.cloudConnectors?.filter { it!!.deviceId!!.contains("pse") }
        }
        // running updates etc
        runBlocking {
            try {
                val updatingJob = async {
                    result.add(measure({
                        if (testRes != null) {
                            for (connector in testRes) {
                                for (i in 0..webLoad.load) {
                                    callApi(
                                        AGQLJsonBuilder.updateCloudConnector(
                                            "${connector?.deviceId}-updated${i}",
                                            "2.3.4.$i",
                                            false,
                                            connector?.registrationId!!.toString(),
                                            update
                                        ), false
                                    )
                                }
                            }
                        }
                    }, DomainDataWebQuery(GraphQLKeywordEnum.CLOUD_CONNECTOR.keyword, mutableListOf(update))))
                }
                val regeneratingKey = async {
                    result.add(measure({
                        if (testRes != null) {
                            for (connector in testRes) {
                                for (i in 0..webLoad.load) {
                                    callApi(
                                        AGQLJsonBuilder.regenerateSymmetricKey(
                                            connector?.registrationId!!.toString(), misc
                                        ), false
                                    )
                                }
                            }
                        }
                    }, DomainDataWebQuery(GraphQLKeywordEnum.CLOUD_CONNECTOR.keyword, mutableListOf(update))))
                }
                updatingJob.await()
                regeneratingKey.await()
            } catch (e: Exception) {
                _logger.warn { e }
            }
        }
        Thread.sleep(Duration.ofMinutes(1))
        runBlocking {
            result.add(measure({
                if (testRes != null) {
                    for (connector in testRes) {
                        callApi(
                            AGQLJsonBuilder.updateCloudConnector(
                                "${connector?.registrationId}",
                                "2.3.4.5",
                                true,
                                connector?.registrationId!!.toString(),
                                update
                            ), false
                        )
                    }
                }
            }, DomainDataWebQuery(GraphQLKeywordEnum.CLOUD_CONNECTOR.keyword, mutableListOf(update))))
        }
        return result
    }

    //---------------------------------------------
    // helper functions
    //---------------------------------------------
    /**
     * Generate load-objects
     *
     * @param keyword String, deciding which object should be pre-generated
     * @param load Int, amount of generated objects
     */
    private fun generate(keyword: String, load: Int) {
        when (keyword) {
            GraphQLKeywordEnum.USERS.keyword -> {
                for (i in 0..load) {
                    _genUsers.add(DomainDataWebUser("$_name$i", "$_name$i@bachelors.com", "test", "test"))
                }
            }

            GraphQLKeywordEnum.EVENT_NOTIFICATION_RULE.keyword -> {
                for (i in 0..load) {
                    _genNotifRule.add((DomainDataWebEventNotificationRule("", "$_name$i", listOf(), listOf())))
                }
            }

            GraphQLKeywordEnum.EVENT_BLOCKING_RULE.keyword -> {
                for (i in 0..load) {
                    _genBlockingRule.add(DomainDataWebEventBlockingRule("$_name test $i", 0))
                }
            }

            GraphQLKeywordEnum.LOCATION.keyword -> {
                for (i in 0..load) {
                    _genLocation.add(DomainDataWebLocation("$_name$i", null, 0))
                    _genLocationChild.add(DomainDataWebLocation("$_name-child$i", null, 0))
                }
            }

            else -> _logger.warn { LoggerEnum.APP_FACTORY.logPrefix + "GQL query contained invalid operation: $keyword" }
        }
    }

    /**
     * Get client to connect to web instance
     *
     * @param isProd Boolean, deciding if production is queried or testing
     * @return IAPIAppGraphQl
     */
    private fun getClient(isProd: Boolean): IAPIAppGraphQl {
        return if (isProd) {
            APIClientFactory().getInstance(urlProperties.baseProd, _tokenProd.accessToken)
                .create(IAPIAppGraphQl::class.java)
        } else {
            APIClientFactory().getInstance(urlProperties.baseTest, _tokenTest.accessToken)
                .create(IAPIAppGraphQl::class.java)
        }
    }


    /**
     * Call api of web application
     *
     * @param body String, GraphQL query body
     * @param isProd Boolean, deciding if production is queried or testing
     * @return AppGraphQLResponse
     */
    private fun callApi(body: String, isProd: Boolean): AppGraphQLResponse? {
        Thread.sleep(2)
        _logger.warn { "!!!!!!!!!!!!!!!!!!! $body" }
        _logger.warn { "!!!!!!!!!!!!!!! ${Gson().fromJson(body, JsonObject::class.java)}" }
        var result: Response<AppGraphQLResponse?> = Response.error(500,okhttp3.ResponseBody.create(null,"hhh"))
        try {
            runBlocking {
                result = if (isProd) getClient(true).postGraphQLQuery(
                    query = Gson().fromJson(body, JsonObject::class.java)
                ).execute()
                else getClient(false).postGraphQLQuery(
                    query = Gson().fromJson(body, JsonObject::class.java)
                ).execute()
            }
        }catch (t:SocketTimeoutException){
            _logger.warn { t }

        }

        return result.body()
    }

    /**
     * Measure elapsed time of a function in ms
     *
     * @param function () -> Unit, to be meassured
     * @param webQuery DomainDataWebQuery, of the run query in function
     * @return DomainDataWebCallResult
     */
    private fun measure(function: () -> Unit, webQuery: DomainDataWebQuery): DomainDataWebCallResult {
        val elapsed = measureTimeMillis { function() }
        return DomainDataWebCallResult(
            elapsed = elapsed, query = webQuery
        )
    }

    /**
     * Timer updater
     *
     * @property updateToken WebAPIDataFactory,that is connecting to the web application
     */
    private class TimerUpdater(
        private val updateToken: WebAPIDataFactory
    ) : TimerTask() {
        override fun run() {
            updateToken.updateToken()
        }
    }
}