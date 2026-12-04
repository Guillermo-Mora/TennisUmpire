package com.guimor.tennisumpire.data.file

import android.net.Uri
import com.guimor.tennisumpire.domain.operationresult.OperationResult

/**
 * Persists and deletes player photos. Keeps [AppFileManager] and Android storage details out
 * of the ViewModel so the photo path can be tested with a fake.
 */
interface PhotoStore {
    fun persistPhoto(tempFileUri: Uri): OperationResult<Uri>
    fun deletePhoto(uri: Uri)
}
