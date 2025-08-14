package edu.hm.severin.thesis.controller

import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseBody
import java.io.File

@Controller
@RequestMapping("api")
class APIController {
    @GetMapping(produces = [MediaType.TEXT_HTML_VALUE])
    @ResponseBody
    fun getApiDocument(): String {
        return File("target/generated-docs/api-doc.html").readText()
    }
}