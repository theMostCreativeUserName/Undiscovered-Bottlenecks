package edu.hm.severin.thesis.model.external.web

import com.google.gson.annotations.SerializedName

data class AppGraphQLResponse(

    @field:SerializedName("data")
    val data: GraphQLData? = null
)

data class GraphQLData(

    @field:SerializedName("cloudConnectors")
    val cloudConnectors: List<CloudConnectorsItem?>? = null,
    @field:SerializedName("createSymmetricKeyCloudConnectorEnrollment")
    val symmetricKeyEnrollment: List<CloudConnectorsItem?>? = null,
    @field:SerializedName("amAssets")
    val amAssets: AmAssets? = null,
    @field:SerializedName("users")
    val users: Users? = null,
    @field:SerializedName("createUser")
    val createUser: CreateUser? = null,
    @field:SerializedName("eventNotificationRules")
    val eventNotificationRules: EventNotificationRules? = null,
    @field:SerializedName("createEventNotificationRule")
    val createEventNotificationRule: CreateEventNotificationRule? = null,
    @field:SerializedName("deleteEventNotificationRule")
    val deleteEventNotificationRule: Any? = null,
    @field:SerializedName("deleteLocation")
    val deleteLocation: Any? = null,
    @field:SerializedName("createLocation")
    val createLocation: CreateLocation? = null,
    @field:SerializedName("eventBlockingEntries")
    val eventBlockingEntries: List<EventBlockingEntriesItem?>? = null,
    @field:SerializedName("createEventBlockingEntry")
    val createEventBlockingEntry: CreateEventBlockingEntry? = null,
    @field:SerializedName("updateEventBlockingEntry")
    val updateEventBlockingEntry: UpdateEventBlockingEntry? = null,
    @field:SerializedName("deleteEventBlockingEntry")
    val deleteEventBlockingEntry: Any? = null,
    @field:SerializedName("locations")
    val locations: List<LocationsItem?>? = null

)
data class UpdateEventBlockingEntry(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("id")
    val id: Int? = null
)

data class CreateEventBlockingEntry(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("id")
    val id: Int? = null
)
data class CloudConnectorsItem(

    @field:SerializedName("notOnboardedAssets")
    val notOnboardedAssets: Int? = null,

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("registrationId")
    val registrationId: Any? = null,

    @field:SerializedName("ipAddress")
    val ipAddress: String? = null,

    @field:SerializedName("onboardedAssets")
    val onboardedAssets: Int? = null,

    @field:SerializedName("online")
    val online: Boolean? = null,

    @field:SerializedName("attestationMethod")
    val attestationMethod: String? = null,

    @field:SerializedName("deviceId")
    val deviceId: String? = null,

    @field:SerializedName("enabled")
    val enabled: Boolean? = null,

    @field:SerializedName("assignedAssets")
    val assignedAssets: Int? = null
)

data class SymmetricKeyEnrollment(
    @field:SerializedName("key")
    val key: Int? = null,
    @field:SerializedName("registrationId")
    val registrationId: Int? = null,
    @field:SerializedName("__typename")
    val __typename: Int? = null,
)

data class Robot(

    @field:SerializedName("serialNumber")
    val serialNumber: String? = null,

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("type")
    val type: String? = null,

    @field:SerializedName("firstOnlineAt")
    val firstOnlineAt: String? = null,

    @field:SerializedName("status")
    val status: String? = null
)

data class AmAssets(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("totalCount")
    val totalCount: Int? = null,

    @field:SerializedName("items")
    val items: List<ItemsItem?>? = null
)

data class Krc(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("pcName")
    val pcName: Any? = null
)

data class ItemsItem(

    @field:SerializedName("robot")
    val robot: Robot? = null,

    @field:SerializedName("cloudConnectorDeviceId")
    val cloudConnectorDeviceId: String? = null,

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("krc")
    val krc: Krc? = null
)

data class Users(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("totalCount")
    val totalCount: Int? = null,

    @field:SerializedName("users")
    val users: List<UsersItem?>? = null
)

data class UsersItem(

    @field:SerializedName("firstName")
    val firstName: String? = null,

    @field:SerializedName("lastName")
    val lastName: String? = null,

    @field:SerializedName("lastLogin")
    val lastLogin: String? = null,

    @field:SerializedName("roles")
    val roles: List<Any?>? = null,

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("locale")
    val locale: Any? = null,

    @field:SerializedName("enabled")
    val enabled: Boolean? = null,

    @field:SerializedName("email")
    val email: String? = null,

    @field:SerializedName("username")
    val username: String? = null
)

data class RolesItem(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("id")
    val id: String? = null
)

data class CreateUser(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("id")
    val id: String? = null
)

data class EventNotificationRules(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("eventNotificationRules")
    val eventNotificationRules: List<EventNotificationRulesItem?>? = null,

    @field:SerializedName("totalCount")
    val totalCount: Int? = null
)

data class EventNotificationRulesItem(

    @field:SerializedName("lastModifiedAt")
    val lastModifiedAt: String? = null,

    @field:SerializedName("messageNumber")
    val messageNumber: Any? = null,

    @field:SerializedName("module")
    val module: String? = null,

    @field:SerializedName("lastModifiedBy")
    val lastModifiedBy: String? = null,

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("locations")
    val locations: List<Any?>? = null,

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("category")
    val category: String? = null,

    @field:SerializedName("locale")
    val locale: String? = null,

    @field:SerializedName("emailReceivers")
    val emailReceivers: List<Any?>? = null
)
data class PathItem(

    @field:SerializedName("hierarchyLevel")
    val hierarchyLevel: Int? = null,

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("id")
    val id: Int? = null
)
data class LocationsItem(

    @field:SerializedName("path")
    val path: List<PathItem?>? = null,

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("hasChildren")
    val hasChildren: Boolean? = null,

    @field:SerializedName("hierarchyLevel")
    val hierarchyLevel: Int? = null,


    @field:SerializedName("name")
    val name: String? = null,


    @field:SerializedName("assignedAssets")
    val assignedAssets: Int? = null
)
data class CreateEventNotificationRule(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("id")
    val id: Int? = null
)
data class CreateLocation(

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("id")
    val id: Int? = null
)
data class EventBlockingEntriesItem(

    @field:SerializedName("lastModifiedAt")
    val lastModifiedAt: String? = null,

    @field:SerializedName("messageNumber")
    val messageNumber: Int? = null,

    @field:SerializedName("lastModifiedBy")
    val lastModifiedBy: String? = null,

    @field:SerializedName("module")
    val module: String? = null,

    @field:SerializedName("__typename")
    val typename: String? = null,

    @field:SerializedName("description")
    val description: String? = null,

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("category")
    val category: Any? = null
)