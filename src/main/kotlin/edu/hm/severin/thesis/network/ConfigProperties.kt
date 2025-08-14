package edu.hm.severin.thesis.network

import org.springframework.boot.context.properties.ConfigurationProperties


/**
 * Config url properties, containing all URLs for Grafana overview
 *
 * @property baseTest base URL for testing Grafana instance
 * @property baseProd base URL for production Grafana instance
 * @property lokiExt URL extension for Loki resource
 * @property prometheusExt URL extension for Prometheus resource
 * @property azureMonitorExt URL extension for Azure Monitor resource
 * @constructor Create empty Config url properties
 */
@ConfigurationProperties("grafana.url")
data class ConfigGrafanaUrlProperties(
    val baseTest: String,
    val baseProd: String,
    val lokiExt: String,
    val prometheusExt: String,
    val azureMonitorExt: String
)

/**
 * Config secret properties for Grafana overview
 *
 * @property subscription for Azure Monitor instance
 * @property testApiKey Api Key for Grafana testing instance
 * @property prodApiKey Api Key for Grafana production instance
 * @constructor Create empty Config secret properties
 */
@ConfigurationProperties("grafana.secret")
data class ConfigSecretProperties(
    val testSubscription: String,
    val prodSubscription: String,
    val testApiKey: String,
    val prodApiKey: String
)

/**
 * Config web url properties, containing all URLs for the Web-application
 *
 * @property baseTest base URL for testing environment
 * @property baseProd base URL for production environment
 * @property graphQlExt extension for middleware-api call
 * @constructor Create empty Config web url properties
 */
@ConfigurationProperties("web.url")
data class ConfigWebUrlProperties(
    val baseTest: String,
    val baseProd: String,
    val graphQlExt: String
)

/**
 * Config secret properties for web-application
 *
 * @property id ID of the keycloak client granting access
 * @property secretTest secret of the client for testing environment
 * @property tokenTest token-URL of the client for testing environment
 * @property secretProd secret of the client for production environment
 * @property tokenProd token-URL of the client for production environment
 * @constructor Create empty Config web secrets
 */
@ConfigurationProperties("web.client")
data class ConfigWebSecrets(
    val id: String,
    val secretTest: String,
    val tokenTest: String,
    val secretProd: String,
    val tokenProd: String
)

/**
 * Config for load testing
 *
 * @property load Load over production count
 * @constructor Create empty Config web load
 */
@ConfigurationProperties("web")
data class ConfigWebLoad(
    val load: Int
)


/**
 * Url builder, including datasource proxy
 *
 * @param base base URL
 * @param ext extension for API call
 * @param proxy Proxy index of the data source
 * @return complete Url
 */
fun urlBuilder(base: String, ext: String, proxy: Int): String {
    return base + String.format(ext, proxy)
}

/**
 * Url builder
 *
 * @param base base URL
 * @param ext extension for API call
 * @return complete Url
 */
fun urlBuilder(base: String, ext: String): String {
    return base + ext
}
