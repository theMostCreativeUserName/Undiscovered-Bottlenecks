package edu.hm.severin.thesis.model.domain

import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import org.jetbrains.annotations.NotNull

@Entity
data class DomainDataAzureMonitor(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    var type: String = "",
    @get: NotNull
    val metricNameSpace: String = "",
    @get: NotNull
    val metricName: String = "",
    @get: NotNull
    val valueFrame: String = "",
    @get: NotNull
    var link: String = "",
    @get: NotNull
    @ElementCollection
    val values: List<Pair<Long?, Long?>> = listOf()
){
    override fun equals(other: Any?): Boolean {
        if (other === this) return true
        if(other !is DomainDataAzureMonitor) return false
        if(this.metricName != other.metricName) return false
        if(this.metricNameSpace!= other.metricNameSpace) return false
       return true
    }
    override fun hashCode(): Int {
        var result = metricName.hashCode()
        result = 31 * result + metricNameSpace.hashCode()
        return result
    }
}
