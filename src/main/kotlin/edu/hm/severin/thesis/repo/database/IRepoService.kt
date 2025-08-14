package edu.hm.severin.thesis.repo.database

import java.nio.file.Files
import java.nio.file.Paths
import kotlin.io.path.pathString

interface IRepoService {
    fun shutdown()
    fun getAllFilesInResources(resourcePath:String): MutableList<String> =
        Files.walk(Paths.get(Paths.get("").toAbsolutePath().toString(), resourcePath))
            .filter { Files.isRegularFile(it) }
            .filter { it.toString().endsWith(".json") }
            .map { it.pathString.toString() }
            .toList()
}