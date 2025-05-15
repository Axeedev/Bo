package di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AiHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BasicHttpClient


