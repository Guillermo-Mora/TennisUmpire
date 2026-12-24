package com.guimor.tennisumpire.testing.builders

import com.guimor.tennisumpire.data.local.surface.Surface

/**
 * Configurable test surface with realistic defaults.
 */
class SurfaceBuilder {
    private var uid: Int = 1
    private var name: String = "Cemento"

    fun withUid(value: Int) = apply { uid = value }
    fun withName(value: String) = apply { name = value }

    fun build(): Surface = Surface(
        uid = uid,
        name = name,
    )
}
