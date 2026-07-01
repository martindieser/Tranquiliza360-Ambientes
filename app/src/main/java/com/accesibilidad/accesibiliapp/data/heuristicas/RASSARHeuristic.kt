package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.Scene
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement
import com.accesibilidad.accesibiliapp.data.entity.DistanceCalculator

abstract class RASSARHeuristic : Heuristic {
    
    /**
     * Filtra los objetos objetivo que están activos para la regla basándose en la proximidad a sus dependencias.
     * Si la lista de dependencias está vacía o contiene únicamente "floor", se consideran todos activos.
     * Si contiene otras dependencias, solo se conservan los que tienen una dependencia a <= maxDistanceCm.
     */
    protected fun <T : SpatialElement> filterActiveTargets(
        targets: List<T>,
        scene: Scene,
        dependencies: List<String>,
        maxDistanceCm: Double
    ): List<T> {
        val nonFloorDeps = dependencies.filter { it.lowercase() != "floor" }
        if (nonFloorDeps.isEmpty()) return targets

        val allElements = scene.allElements
        return targets.filter { target ->
            val depElement = allElements
                .filter { it.id != target.id && it.catalogId.lowercase() in nonFloorDeps.map { dep -> dep.lowercase() } }
                .minByOrNull { DistanceCalculator.distanceBetween(target, it) }

            depElement != null && DistanceCalculator.distanceBetween(target, depElement) <= maxDistanceCm
        }
    }
}