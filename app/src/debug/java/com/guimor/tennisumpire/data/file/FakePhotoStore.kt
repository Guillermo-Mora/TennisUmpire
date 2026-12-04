package com.guimor.tennisumpire.data.file

import android.net.Uri
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.operationresult.OperationResult

/**
 * In-memory [PhotoStore] for tests and previews. By default every persisted photo succeeds
 * and returns the same URI; enqueue a failure to exercise persistence errors.
 */
class FakePhotoStore : PhotoStore {
    private val persistResults = ArrayDeque<OperationResult<Uri>>()
    private val _persistedPhotos = mutableListOf<Uri>()
    private val _deletedPhotos = mutableListOf<Uri>()

    val persistedPhotos: List<Uri> get() = _persistedPhotos.toList()
    val deletedPhotos: List<Uri> get() = _deletedPhotos.toList()

    fun enqueuePersistResult(result: OperationResult<Uri>) {
        persistResults.addLast(result)
    }

    fun failNextPersist(error: OperationError = OperationError.FileNotFound) {
        enqueuePersistResult(OperationResult.Failure(error))
    }

    override fun persistPhoto(tempFileUri: Uri): OperationResult<Uri> {
        val result = persistResults.removeFirstOrNull() ?: OperationResult.Success(tempFileUri)
        if (result is OperationResult.Success) {
            _persistedPhotos += result.value
        }
        return result
    }

    override fun deletePhoto(uri: Uri) {
        _deletedPhotos += uri
    }
}
