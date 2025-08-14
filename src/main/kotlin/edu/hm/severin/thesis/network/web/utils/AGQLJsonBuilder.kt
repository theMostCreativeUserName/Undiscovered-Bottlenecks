package edu.hm.severin.thesis.network.web.utils


/**
 * Builds the String Body for wach graphQl call
 * since every call uses different variables
 */
class AGQLJsonBuilder {
    companion object {
        val symmetricKeyEnrollment = fun(deviceId: String, ipAddress: String, enabled: Boolean, query: String) =
            """{"operationName": "createSymmetricKeyCloudConnectorEnrollment",
	             "variables": {
		              "deviceId": $deviceId,
		              "ipAddress": $ipAddress,
		              "enabled": $enabled
	             },
	             "query": $query}""".trimIndent()
        val updateCloudConnector =
            fun(deviceId: String, ipAddress: String, enabled: Boolean, registrationId: String, query: String) =
                """{"operationName": "updateCloudConnector",
	             "variables": {
		              "deviceId": "$deviceId",
		              "ipAddress": "$ipAddress",
		              "enabled": $enabled,
                      "registrationId":"$registrationId"
	             },
	             "query": $query}""".trimIndent()
        val regenerateSymmetricKey = fun(registrationId: String, query: String) =
            """{"operationName": "regenerateSymmetricKey",
	             "variables": {
                      "registrationId":"$registrationId"
	             },
	             "query": $query}""".trimIndent()
        val getCloudConnectors = fun(query: String) =
            """{"operationName": "getCloudConnectors",
	             "variables": {},
	             "query": $query}""".trimIndent()
        val createUser = fun(email: String, firstName: String, lastName: String, query: String) =
            """{"operationName": "createUser",
	             "variables": {"user":{"enabled":true,"email":$email,"firstName":$firstName,"lastName":$lastName,"locale":"en-GB","roleIds":["a1718ba8-8398-4374-b729-778604561963"]}},
	             "query": $query}""".trimIndent()
        val resendWelcomeEmail = fun(userId: String, query: String) =
            """{"operationName": "resendWelcomeEmail",
	             "variables": {
		              "userId": $userId,
                      "locale":"en-GB"
	             },
	             "query": $query}""".trimIndent()
        val deleteUser = fun(userId: String, query: String) =
            """{"operationName": "deleteUser",
	             "variables": {
		              "id": $userId
	             },
	             "query": $query}""".trimIndent()
        val updateUser = fun(userId: String, email: String, firstName: String, lastName: String, query: String) =
            """{"operationName": "updateUser",
	             "variables": {
		              "id": $userId,
		              "user": {
			                "enabled": true,
			                "email": $email,
			                "firstName": $firstName,
			                "lastName": $lastName,
			                "locale": "en-GB",
			                "roleIds": [
				                "20b49276-62f6-4e21-a702-8b5bd4ee067d"
			                            ]
		                        }
	                            },
	             "query": $query}""".trimIndent()
        val getUsers = fun(query: String) =
            """{"operationName": "getUsers","variables": {"offset": 0,"limit": 100000,"sort": {"direction": "ASC","sortBy": "LAST_NAME"},"filter": ""},
	             "query": $query}""".trimIndent()
        val createEventNotificationRule =
            fun(name: String, receiverUserId: List<String>, locationId: List<Int>, query: String) =
                """{"operationName":"createEventNotificationRule",
                "variables":{
                "rule":{
                "name":"$name",
                "emailReceivers":$receiverUserId,
                "locationIds":$locationId,
                "locale":"en-GB"
                ,"category":null}},
	             "query": $query}""".trimIndent()
        val updateEventNotificationRule =
            fun(name: String, receiverUserId: String, locationId: List<Int>, ruleId: String, query: String) =
                """{"operationName":"updateEventNotificationRule",
                "variables":{
                "rule":{
                "name":"$name",
                "emailReceivers":["$receiverUserId"],
                "locationIds":$locationId,
                "locale":"en-GB",
                "category":null},
                "id":$ruleId},
	             "query": $query}""".trimIndent()
        val deleteEventNotificationRule = fun(ruleId: String, query: String) =
            """{"operationName": "deleteEventNotificationRule",
	             "variables": {
		              "id": $ruleId
	             },
	             "query": $query}""".trimIndent()
        val getEventNotificationRules = fun(limit: Int, offset: Int, query: String) =
            """{
	             "operationName": "getEventNotificationRules",
	             "variables": {
	             	"limit": $limit,
	             	"offset": $offset
	             },
	             "query": $query}""".trimIndent()
        val createLocation = fun(locationName: String, query: String) =
            """{"operationName": "createLocation",
	             "variables": {
		              "name": "$locationName"
	             },
	             "query": $query}""".trimIndent()
        val createLocationWithParent = fun(locationName: String, parentId: Int, query: String) =
            """{"operationName": "createLocation",
	             "variables": {
		              "name": "$locationName",
                       "parentId":$parentId
	             },
	             "query": $query}""".trimIndent()
        val renameLocation = fun(locationId: Int, locationName: String, query: String) =
            """{"operationName": "renameLocation",
	             "variables": {
		              "id": $locationId,
		              "name": "$locationName"
	             },
	             "query": $query}""".trimIndent()
        val deleteLocation = fun(locationId: Int, query: String) =
            """{"operationName": "deleteLocation",
	             "variables": {
		              "id": $locationId
	             },
	             "query": $query}""".trimIndent()
        val getLocationsForTree = fun(query: String) =
            """{"operationName": "getLocationsForTree",
	             "variables": {},
	             "query": $query}""".trimIndent()
        val getAssets = fun(offset: Int, limit: Int, query: String) =
            """{"operationName": "getAssets",
	            	"variables": {
	                	"offset": $offset,
	                	"limit": $limit,
	                	"sort": {
	                		"sortBy": "firstOnlineAt",
	                		"direction": "ASC"
	                	},
	                	"filter": {
	                		"robotStatus": []
	                	}
	                },
	             "query": $query}""".trimIndent()
        val getAggregatedData = fun(query: String) =
            """{"operationName": "getAggregatedData",
	             	"variables": {
	             		"field": "robot.type",
	             		"filter": {
	             			"locationIds": [],
	             			"properties": []
	             		},
	             		"bucketCount": 100
	             	},
	             "query": $query}""".trimIndent()
        val createEventBlockingRule = fun(description: String, query: String) =
            """{"operationName": "createEventBlockingRule",
	             "variables":{"category":null,"description":"$description","module":""},
	             "query": $query}""".trimIndent()
        val getEventBlockingEntries = fun(query: String) =
            """{"operationName": "getEventBlockingEntries",
	             "variables": {},
	             "query": $query}""".trimIndent()
        val updateEventBlockingRule = fun(ruleId: Int, description: String, query: String) =
            """{"operationName": "updateEventBlockingRule",
	             "variables":{"id":$ruleId,"category":null,"description":"$description","module":""},
	             "query": $query}""".trimIndent()
        val deleteEventBlockingRule = fun(ruleId: Int, query: String) =
            """{"operationName": "deleteEventBlockingRule",
	             "variables": {
		              "id": $ruleId
	             },
	             "query": $query}""".trimIndent()
    }
}