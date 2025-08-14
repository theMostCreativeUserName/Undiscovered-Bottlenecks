package edu.hm.severin.thesis.model.external.web

import org.hibernate.cfg.beanvalidation.GroupsPerOperation.Operation

enum class GraphQLKeywordEnum(val keyword: String) {
    CLOUD_CONNECTOR("cloud-connector"),
    USERS("user"),
    EVENT_NOTIFICATION_RULE("event-notification-rule"),
    LOCATION("location"),
    EVENT_BLOCKING_RULE("event-blocking-rule")
}

enum class GraphQLOperationEnum (val operation: Int){
    ADD(0), DELETE(1),UPDATE(2),GET(3), MISC(4)
}

