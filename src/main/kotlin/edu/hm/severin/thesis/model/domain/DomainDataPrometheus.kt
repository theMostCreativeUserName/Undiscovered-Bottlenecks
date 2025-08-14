package edu.hm.severin.thesis.model.domain

import jakarta.persistence.*
import org.hibernate.annotations.Cascade
import org.jetbrains.annotations.NotNull

@Entity
data class DomainDataPrometheus(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val type: String = "",
    val metricName: String? = null,
    val container: String? = null,
    @get: NotNull
    @ElementCollection
    val values: Set<Pair<Long, Float>> = setOf(),
    @ManyToOne(cascade = [CascadeType.ALL], optional = true, fetch = FetchType.LAZY)
    val alert: DomainDataPrometheusAlert? = null,
    @ManyToOne(cascade = [CascadeType.ALL], optional = true, fetch = FetchType.LAZY)
    val failure: DomainDataPrometheusFailure? = null,
    @ManyToOne(cascade = [CascadeType.ALL], optional = true, fetch = FetchType.LAZY)
    val iot: DomainDataPrometheusIot? = null,
    @ManyToOne(cascade = [CascadeType.ALL], optional = true, fetch = FetchType.LAZY)
    val metric: DomainDataPrometheusMetric? = null,
    @ManyToOne(cascade = [CascadeType.ALL], optional = true, fetch = FetchType.LAZY)
    val kafka: DomainDataPrometheusKafka? = null
) {
    override fun equals(other: Any?): Boolean {
        if (other === this) return true
        if (other !is DomainDataPrometheus) return false
        if (other.type != this.type) return false
        if (other.metricName != this.metricName) return false
        if (other.container != this.container) return false
        if (other.alert != this.alert) return false
        if (other.failure != this.failure) return false
        if (other.iot != this.iot) return false
        if (other.metric != this.metric) return false
        if (other.kafka != this.kafka) return false
        if (other.values.size != this.values.size) return false
        return true
    }

    override fun hashCode(): Int {
        var result = type.hashCode()
        result = 31 * result + metricName.hashCode()
        result = 31 * result + container.hashCode()
        result = 31 * result + alert.hashCode()
        result = 31 * result + failure.hashCode()
        result = 31 * result + iot.hashCode()
        result = 31 * result + metric.hashCode()
        result = 31 * result + kafka.hashCode()
        return result
    }
}

@Entity
data class DomainDataPrometheusAlert(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val alertName: String = "",
    val alertState: String? = null,
    @get: NotNull
    val severity: String = "",
)

@Entity
data class DomainDataPrometheusFailure(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val endpoint: String = "",
    @get: NotNull
    val job: String = "",
    @get: NotNull
    val failureType: String = "",
    @get: NotNull
    val pod: String = "", // distinguishing val
    @get: NotNull
    val scope: String = ""
) {
    override fun equals(other: Any?): Boolean {
        if (other === this) return true
        if (other !is DomainDataPrometheusFailure) return false
        if (other.failureType != this.failureType) return false
        if (other.scope != this.scope) return false
        if (other.endpoint != this.endpoint) return false
        if (other.job != this.job) return false
        return true
    }

    override fun hashCode(): Int {
        var result = failureType.hashCode()
        result = 31 * result + scope.hashCode()
        result = 31 * result + endpoint.hashCode()
        result = 31 * result + job.hashCode()
        return result
    }
}

@Entity
data class DomainDataPrometheusIot(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val dataset: String? = null,
    @get: NotNull
    val application: String = "",
    @get: NotNull
    val endpoint: String = "",
    val error: String? = null,
    val exception: String? = null,
    @get: NotNull
    val edgeDevice: String = "", // distinguishing val
)

@Entity
data class DomainDataPrometheusMetric(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val application: String? = null,
    val endpoint: String? = null,
    val job: String? = null,
    val pod: String? = null// distinguishing val
) {
    override fun equals(other: Any?): Boolean {
        if (other === this) return true
        if (other !is DomainDataPrometheusMetric) return false
        if (other.application != this.application) return false
        if (other.endpoint != this.endpoint) return false
        return true
    }

    override fun hashCode(): Int {
        var result = application.hashCode()
        result = 31 * result + endpoint.hashCode()
        return result
    }
}

@Entity
data class DomainDataPrometheusKafka(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val application: String = "",
    @get: NotNull
    val endpoint: String = "",
    @get: NotNull
    val clientId: String = "", // distinguishing val
    @get: NotNull
    val topic: String = "",
    @get: NotNull
    val job: String = ""
) {
    override fun equals(other: Any?): Boolean {
        if (other === this) return true
        if (other !is DomainDataPrometheusKafka) return false
        if (other.topic != this.topic) return false
        if (other.application != this.application) return false
        if (other.endpoint != this.endpoint) return false
        return true
    }

    override fun hashCode(): Int {
        var result = application.hashCode()
        result = 31 * result + endpoint.hashCode()
        result = 31 * result + topic.hashCode()
        return result
    }
}