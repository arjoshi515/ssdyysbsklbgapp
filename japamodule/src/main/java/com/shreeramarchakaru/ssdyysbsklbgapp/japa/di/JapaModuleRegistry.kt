package com.shreeramarchakaru.ssdyysbsklbgapp.japa.di

object JapaModuleRegistry {
    @Volatile
    var dataSource: JapaFlowDataSource? = null
        private set

    fun install(source: JapaFlowDataSource) {
        dataSource = source
    }

    fun requireDataSource(): JapaFlowDataSource =
        checkNotNull(dataSource) { "JapaModuleRegistry.install() must be called from Application.onCreate" }
}