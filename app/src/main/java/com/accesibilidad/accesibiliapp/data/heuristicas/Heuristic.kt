package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.ContextProject
import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable

@Polymorphic
@Serializable
sealed interface Heuristic {
    val id: String
    val name: String
    val desc: String
    val targets: List<String>

    fun calcular(context: ContextProject): List<AccessibilityIssue>
}
