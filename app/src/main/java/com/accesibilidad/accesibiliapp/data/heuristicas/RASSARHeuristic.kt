package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.CatalogId
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement
import com.accesibilidad.accesibiliapp.data.entity.Specification
import com.accesibilidad.accesibiliapp.data.entity.WithinRadius
import com.accesibilidad.accesibiliapp.data.entity.and
import com.accesibilidad.accesibiliapp.data.entity.or

abstract class RASSARHeuristic : Heuristic {

    protected fun createDependencySpec(
        anchor: SpatialElement,
        maxDistance: Double,
        dependencies: List<String>
    ): Specification<SpatialElement> {
        val radiusSpec = WithinRadius(anchor, maxDistance)
        val catalogSpecs: List<Specification<SpatialElement>> = dependencies.map { CatalogId(it) }
        val anyCatalogSpec = catalogSpecs.reduce { acc, spec -> acc or spec }
        return radiusSpec and anyCatalogSpec
    }

    protected fun isWithinBounds(
        value: Double,
        comparison: String,
        referenceValuesCm: List<Double>,
        logTag: String = "RASSARHeuristic"
    ): Boolean {
        if (referenceValuesCm.isEmpty()) return true
        
        return when (comparison.lowercase()) {
            "between" -> {
                val min = referenceValuesCm[0]
                val max = if (referenceValuesCm.size >= 2) referenceValuesCm[1] else min
                val inBounds = value in min..max
                android.util.Log.d(logTag, "      > Comprobando: %.2f en rango [%.2f, %.2f] -> $inBounds".format(value, min, max))
                inBounds
            }
            "lessthan" -> {
                val limit = referenceValuesCm[0]
                val inBounds = value <= limit
                android.util.Log.d(logTag, "      > Comprobando: %.2f <= %.2f -> $inBounds".format(value, limit))
                inBounds
            }
            "greaterthan" -> {
                val limit = referenceValuesCm[0]
                val inBounds = value >= limit
                android.util.Log.d(logTag, "      > Comprobando: %.2f >= %.2f -> $inBounds".format(value, limit))
                inBounds
            }
            else -> true
        }
    }
}
