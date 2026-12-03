package com.guimor.tennisumpire.domain.operation_result

sealed interface OperationError {
    data object AlreadyExists : OperationError
    data object NotFound : OperationError
    data object FileNotFound : OperationError
    data object CannotCreateDirectory : OperationError
    data class Unexpected(val cause: Throwable? = null) : OperationError
}
