package com.guimor.tennisumpire.di

import javax.inject.Qualifier

/**
 * Application-lifetime [kotlinx.coroutines.CoroutineScope] for work that must outlive screens,
 * such as the single preferences collection consumed by the whole app.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
