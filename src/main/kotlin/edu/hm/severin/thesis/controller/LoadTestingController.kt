package edu.hm.severin.thesis.controller

import edu.hm.severin.thesis.controller.LoadTestingController.Companion.LOAD_BASE_URL
import edu.hm.severin.thesis.model.domain.DomainDataWebCallResult
import edu.hm.severin.thesis.model.domain.RepoComparisonInstanceData
import edu.hm.severin.thesis.model.external.web.AppTokenResponse
import edu.hm.severin.thesis.network.web.WebAPIDataFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(LOAD_BASE_URL)
class LoadTestingController(
    webAPIDataFactory: WebAPIDataFactory
) {
    companion object {
        const val LOAD_BASE_URL = "api/load"
        const val TOKEN_PATH = "/token"
    }

    private final val _dataFactory = webAPIDataFactory

    @GetMapping()
    fun fullLoadTesting(): ResponseEntity<List<DomainDataWebCallResult>> {
        return ResponseEntity(
            _dataFactory.testApp(), HttpStatus.OK
        )
    }

    @GetMapping(TOKEN_PATH)
    fun getToken(): ResponseEntity<List<AppTokenResponse>> {
        return ResponseEntity(
            listOf(_dataFactory.getTokenProd(), _dataFactory.getTokenProd()), HttpStatus.OK
        )
    }

}