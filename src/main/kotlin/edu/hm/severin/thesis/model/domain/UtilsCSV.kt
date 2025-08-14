package edu.hm.severin.thesis.model.domain


data class UtilsCSV (
    val type:String,
    val valueBase:Number?= null,
    val loadBase:Number?= null,
    val load50:Number?= null,
    val load100:Number?= null,
    val load200:Number?= null,
    val metricName: String,
    val metricNamespace: String?= null,
    val container:String?= null,
    val alertName:String?= null,
    val alertSeverity:String?= null,
    val failureType: String?= null,
    val iotError:String?= null,
    val iotException: String?= null
){
    override fun equals(other: Any?): Boolean {
        if(other === this) return true
        if(other !is UtilsCSV) return false
        if (other.type != this.type) return false
        if (other.metricName != this.metricName) return false
        return true
    }

    override fun hashCode(): Int {
        var result = type.hashCode()
        result = 31 * result + metricName.hashCode()
        return result
    }
}

data class UtilsLokiCSV(
    val application: String = "",
    val job: String = "",
    val filename: String = "",
    val log: String = "",
    val type:String = ""
)