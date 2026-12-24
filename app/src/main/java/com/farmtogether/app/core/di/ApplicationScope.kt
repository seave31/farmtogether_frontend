package com.farmtogether.app.core.di

import javax.inject.Qualifier

/** CoroutineScope that lives as long as the app process. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
