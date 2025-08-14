package edu.hm.severin.thesis.model.domain

enum class LoggerEnum(val logPrefix: String) {
    GRAFANA_FACTORY("GRAFANA-FACTORY: "),
    LOKI("LOKI: "),
    PROM("PROMETHEUS: "),
    AZURE("AZURE-MONITOR: "),
    APP_FACTORY("APP-FACTORY: ")
}