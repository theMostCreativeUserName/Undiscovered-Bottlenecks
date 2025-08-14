package edu.hm.severin.thesis.model.domain

enum class DataMetricTypeEnum(val value: String) {
    METRIC("metric"),
    LOG("log"),
    FAILURE("failure"),
    ALERT("alert"),
    IOT("iothub"),
    KAFKA("kafka")
}