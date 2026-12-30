package io.github.space4414.tsuki.core

import javax.inject.Qualifier

@Qualifier
@Target(
	AnnotationTarget.FUNCTION,
	AnnotationTarget.PROPERTY_GETTER,
	AnnotationTarget.PROPERTY_SETTER,
	AnnotationTarget.VALUE_PARAMETER,
	AnnotationTarget.FIELD,
)
annotation class LocalizedAppContext
