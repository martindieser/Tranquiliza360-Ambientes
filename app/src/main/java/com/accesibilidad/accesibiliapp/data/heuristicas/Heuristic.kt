package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.models.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.models.Scene
import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable

@Polymorphic
@Serializable
sealed interface Heuristic {
    val id: String
    val name: String

    fun calcular(scene: Scene): List<AccessibilityIssue>
}
