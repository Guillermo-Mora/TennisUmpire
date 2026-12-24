package com.guimor.tennisumpire.data.local.surface

/**
 * The surfaces a fresh install starts with. Names are stored as literal text values, like rule
 * names, rather than localized resources.
 */
object DefaultSurfaces {
    val all: List<Surface> = listOf(
        Surface(name = "Cemento"),
        Surface(name = "Hierba"),
        Surface(name = "Tierra batida"),
        Surface(name = "Moqueta"),
    )
}
