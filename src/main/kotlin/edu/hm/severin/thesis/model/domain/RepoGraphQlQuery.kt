package edu.hm.severin.thesis.model.domain

import jakarta.persistence.*
import org.jetbrains.annotations.NotNull

@Entity
data class RepoGraphQlQuery (
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @get: NotNull
    val keyword: String = "",
    @get: NotNull
    @Column(columnDefinition="TEXT", length = 3000)
    val query: String = "",
    @get: NotNull
    val usedInProd: Boolean = false,
    @get: NotNull
    val operation:Int = 3,
    @get: NotNull
    val operationName:String = ""
)