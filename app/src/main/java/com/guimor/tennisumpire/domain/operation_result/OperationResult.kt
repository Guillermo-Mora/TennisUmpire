package com.guimor.tennisumpire.domain.operation_result

sealed interface OperationResult<out T> {
    data class Success<T>(val value: T) : OperationResult<T>
    data class Failure(val error: OperationError) : OperationResult<Nothing>
}

typealias MutationResult = OperationResult<Unit>
