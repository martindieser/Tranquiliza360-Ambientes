package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.Scene
import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable

@Polymorphic
@Serializable
sealed interface Heuristic {
    val id: String
    val name: String
    val desc: String
    val targets: List<String>

    fun calcular(scene: Scene): List<AccessibilityIssue>
}
