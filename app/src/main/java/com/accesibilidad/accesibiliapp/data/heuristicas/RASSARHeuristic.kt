package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.Scene
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement

abstract class RASSARHeuristic : Heuristic {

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
