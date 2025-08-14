package edu.hm.severin.thesis.controller

import com.google.gson.GsonBuilder
import edu.hm.severin.thesis.client.evaluation.IEvaluationService
import edu.hm.severin.thesis.client.grafana.DataLoader
import edu.hm.severin.thesis.network.web.WebAPIDataFactory
import edu.hm.severin.thesis.network.grafana.GrafanaApiDataFactory
import edu.hm.severin.thesis.repo.database.impl.UtilsCSVConverter
import mu.KotlinLogging
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.io.File
import java.time.Duration
import java.time.LocalDateTime

@RestController
@RequestMapping("api")
class TestController {
    @Autowired
    private lateinit var grafaData: GrafanaApiDataFactory

    @Autowired
    private lateinit var dataloader: DataLoader

    @Autowired
    private lateinit var webAPIDataFactory: WebAPIDataFactory

    @Autowired
    private lateinit var evaluationService: IEvaluationService

    @Autowired
    private lateinit var csvConverter: UtilsCSVConverter

    @GetMapping("/test")
    fun getConnections(): String {
        // get grafana data comp1, loadtest, save resp, grafana comp2
        val start = LocalDateTime.now()
        val before = evaluationService.compareByTime(start.minusHours(2),start)
        File("target/compBefore.json").writeText(
            GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                .toJson(before)
        )
        KotlinLogging.logger {}.info { "waiting 1 min" }
        Thread.sleep(Duration.ofMinutes(1))
        val load = webAPIDataFactory.testApp()
        File("target/loadData.json").writeText(
            GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                .toJson(load)
        )
        KotlinLogging.logger {}.info { "waiting 10 min" }
        Thread.sleep(Duration.ofMinutes(10))
        val end = LocalDateTime.now()
        val after = evaluationService.compareByTime(end.minusHours(2),end)
        val afterT = dataloader.getTestingData(end.minusHours(2),end)
        val afterP = dataloader.getProdData(end.minusHours(2),end)
        File("target/compAfter.json").writeText(
            GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                .toJson(after)
        )
        File("target/compT.json").writeText(
            GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                .toJson(afterT)
        )
        File("target/compP.json").writeText(
            GsonBuilder().serializeNulls().serializeSpecialFloatingPointValues().setLenient().create()
                .toJson(afterP)
        )
        return Duration.between(start, end).toString()
    }

    @GetMapping("/csv/comp")
    fun writeCsv():String{
        csvConverter.compToCsv()
        return "done"
    }
    @GetMapping("/csv/test")
    fun writeCsvTest():String{
        csvConverter.testingToCSV()
        return "done"
    }

}