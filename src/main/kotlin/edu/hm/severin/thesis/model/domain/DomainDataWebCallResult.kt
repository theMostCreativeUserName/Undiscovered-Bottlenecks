package edu.hm.severin.thesis.model.domain

data class DomainDataWebCallResult (
    val elapsed: Long,
    val query: DomainDataWebQuery
)

data class DomainDataWebQuery(
    val keyword: String,
    val operations: List<String>
)

data class DomainDataWebCloudConnector(
    val deviceId: String,
    val ipAddress: String,
    val attestationMethod: String,
    val key: String,
    val enabled: Boolean,
    val registrationId: String
    )
data class DomainDataWebUser(
    var id: String,
    val email: String,
    val firstName: String,
    val lastName: String
)
data class DomainDataWebEventNotificationRule(
    var ruleId: String,
    val name: String,
    val receiverUserId: List<String>,
    val locationIds: List<Int>
)
data class DomainDataWebLocation(
    val name: String,
    val parentId: Int?,
    var locationId: Int
)
data class DomainDataWebEventBlockingRule(
    val description: String,
    var ruleId: Int
)
