package com.guimor.tennisumpire.data.file

import android.net.Uri
import com.guimor.tennisumpire.domain.model.StoredIn
import com.guimor.tennisumpire.domain.operationresult.OperationResult

/**
 * Production [PhotoStore] backed by [AppFileManager].
 */
class AppPhotoStore(
    private val appFileManager: AppFileManager
) : PhotoStore {
    override fun persistPhoto(tempFileUri: Uri): OperationResult<Uri> =
        appFileManager.persistFileAndGetUri(
            storedIn = StoredIn.PLAYER_PHOTOS,
            tempFileUri = tempFileUri,
        )

    override fun deletePhoto(uri: Uri) {
        appFileManager.deleteFileIfExists(uri)
    }
}
