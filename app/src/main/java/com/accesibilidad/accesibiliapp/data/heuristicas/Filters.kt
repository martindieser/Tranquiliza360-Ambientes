package com.accesibilidad.accesibiliapp.data.heuristicas

import android.util.Log
import com.accesibilidad.accesibiliapp.data.models.Room
import com.accesibilidad.accesibiliapp.data.models.SpatialElement
import kotlin.math.sqrt

fun interface Specification<T> {
    fun isSatisfiedBy(candidate: T): Boolean
}

class And<T>(
    val left: Specification<T>,
    val right: Specification<T>
) : Specification<T> {
    override fun isSatisfiedBy(candidate: T): Boolean {
        return left.isSatisfiedBy(candidate) && right.isSatisfiedBy(candidate)
    }
}

class Or<T>(
    val left: Specification<T>,
    val right: Specification<T>
) : Specification<T> {
    override fun isSatisfiedBy(candidate: T): Boolean {
        return left.isSatisfiedBy(candidate) || right.isSatisfiedBy(candidate)
    }
}

class Not<T>(
    val spec: Specification<T>
) : Specification<T> {
    override fun isSatisfiedBy(candidate: T): Boolean {
        return !spec.isSatisfiedBy(candidate)
    }
}

infix fun <T> Specification<T>.and(other: Specification<T>): Specification<T> {
    return And(this, other)
}

infix fun <T> Specification<T>.or(other: Specification<T>): Specification<T> {
    return Or(this, other)
}

operator fun <T> Specification<T>.not(): Specification<T> {
    return Not(this)
}

// Specifications for queries

class CatalogId(val catalogId: String) : Specification<SpatialElement> {
    override fun isSatisfiedBy(candidate: SpatialElement): Boolean {
        return candidate.catalogId.equals(catalogId, ignoreCase = true)
    }
}

interface DistanceCalculator {
    fun calculate(a: SpatialElement, b: SpatialElement): Double
}

class Centroid3DDistance : DistanceCalculator {
    override fun calculate(a: SpatialElement, b: SpatialElement): Double {
        val ca = a.centroid()
        val cb = b.centroid()
        val dx = ca.x - cb.x
        val dy = ca.y - cb.y
        val dz = ca.z - cb.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }
}

class Centroid2DDistance : DistanceCalculator {
    override fun calculate(a: SpatialElement, b: SpatialElement): Double {
        val ca = a.centroid()
        val cb = b.centroid()
        val dx = ca.x - cb.x
        val dy = ca.y - cb.y
        return sqrt(dx * dx + dy * dy)
    }
}

class WithinRadius(
    val anchor: SpatialElement,
    val radius: Double,
    val calculator: DistanceCalculator = Centroid3DDistance()
) : Specification<SpatialElement> {
    // Dada una lista de objetos ancla, devuelva los objetos ancla + los objetos que están dentro del radio
    // Calculando el radio según la estrategia especificada
    fun distanceBetween(a: SpatialElement, b: SpatialElement): Double {
        val distance = calculator.calculate(a, b)
        val ca = a.centroid()
        val cb = b.centroid()
        Log.d(
            "WithinRadius",
            "distanceBetween (calculator=${calculator.javaClass.simpleName}): a=${a.id}(${a.catalogId}) en centroid=(${ca.x}, ${ca.y}, ${ca.z}), b=${b.id}(${b.catalogId}) en centroid=(${cb.x}, ${cb.y}, ${cb.z}), distancia=$distance, radio_limite=$radius"
        )
        return distance
    }

    override fun isSatisfiedBy(candidate: SpatialElement): Boolean {
        return candidate.id != anchor.id && distanceBetween(anchor, candidate) <= radius
    }

}

class RoomContaining(val elementId: String) : Specification<Room> {
    override fun isSatisfiedBy(candidate: Room): Boolean {
        return candidate.elements.any { it.id == elementId }
    }
}
