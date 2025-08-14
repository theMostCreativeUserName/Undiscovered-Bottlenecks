package edu.hm.severin.thesis.controller

import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.restdocs.RestDocumentationExtension
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.test.context.junit.jupiter.SpringExtension
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.jvm.jvmErasure

/**
 * Base documentation to map Kotlin variables correctly
 */
@ExtendWith(SpringExtension::class, RestDocumentationExtension::class)
abstract class BaseDocumentation : GeneralBaseDocumentation() {
    override val urlContext = "http://localhost:8080/"
    override val projectName = "Undiscovered-bottlenecks"


    private fun KType.toFieldType() = when {
        isSubtypeOf(Float::class) || isSubtypeOf(Double::class) || isSubtypeOf(Int::class) || isSubtypeOf(Long::class) -> {
            JsonFieldType.NUMBER
        }

        isSubtypeOf(Map::class) -> {
            JsonFieldType.OBJECT
        }

        isSubtypeOf(List::class) || isSubtypeOf(Array<out Any?>::class) || isSubtypeOf(Set::class) -> {
            JsonFieldType.ARRAY
        }

        isSubtypeOf(String::class) -> {
            JsonFieldType.STRING
        }

        isSubtypeOf(Boolean::class) -> {
            JsonFieldType.BOOLEAN
        }

        else -> {
            jvmErasure.simpleName as Any
        }
    }

    private fun <T : Any> KType.isSubtypeOf(kClass: KClass<T>) = kClass.javaObjectType.isAssignableFrom(jvmErasure.java)
}
