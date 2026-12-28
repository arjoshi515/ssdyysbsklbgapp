package com.shreeramarchakaru.ssdyysbsklbgapp.japa.di

/**
 * Entry point for host app wiring (no Hilt in this project — use [JapaModuleRegistry.install]).
 */
object JapaModule {
    fun install(dataSource: JapaFlowDataSource) = JapaModuleRegistry.install(dataSource)
}