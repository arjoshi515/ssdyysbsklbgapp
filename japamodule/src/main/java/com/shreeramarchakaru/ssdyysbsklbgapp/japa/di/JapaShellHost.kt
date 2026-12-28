package com.shreeramarchakaru.ssdyysbsklbgapp.japa.di

interface JapaShellHost {
    fun onJapaHeaderTitleCount(title: String)
    fun onJapaHeaderBackTitle(title: String)
    fun showJapaIncrementPicker(onSelected: (Int) -> Unit) {}
    fun maybeShowForceStartSubmitAfterJapa(
        japaCount: Int,
        isTrackedJapa: Boolean,
        onContinue: () -> Unit
    ) {
        onContinue()
    }
}