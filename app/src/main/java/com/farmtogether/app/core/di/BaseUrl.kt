package com.farmtogether.app.core.di

import javax.inject.Qualifier

/** Backend root ending in "/", e.g. `http://10.0.2.2:3000/api/v1/`. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseUrl
