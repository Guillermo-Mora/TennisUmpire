package com.guimor.tennisumpire.ui.designsystem

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.di.AppDependenciesEntryPoint
import com.guimor.tennisumpire.domain.operationresult.OperationResult
import com.guimor.tennisumpire.domain.model.StoredIn
import com.guimor.tennisumpire.ui.icons.add_a_photoIcon
import com.guimor.tennisumpire.ui.icons.add_photo_alternateIcon
import com.guimor.tennisumpire.ui.icons.cancelIcon
import com.guimor.tennisumpire.ui.message.OperationMessages
import dagger.hilt.android.EntryPointAccessors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPhotoAlertDialog(
    selectedPhoto: Uri?,
    setPhoto: (Uri?) -> Unit,
    buttonContent: @Composable (onOpenDialog: () -> Unit) -> Unit
) {
    var openDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val appDependencies = remember(context) {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppDependenciesEntryPoint::class.java
        )
    }
    val appFileManager = appDependencies.appFileManager()
    val uiMessageManager = appDependencies.uiMessageManager()
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            appFileManager.createTempFileAndGetUri(
                storedIn = StoredIn.CAMERA_CACHE,
                originalFileUri = uri
            ).also { result ->
                when (result) {
                    is OperationResult.Failure -> uiMessageManager.show(
                        OperationMessages.fileError(result.error)
                    )

                    is OperationResult.Success -> setPhoto(result.value)
                }
            }
        }
    }
    var cameraPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success -> if (success) cameraPhotoUri?.let { setPhoto(cameraPhotoUri) } }
    buttonContent { openDialog = true }
    if (openDialog) {
        BasicAlertDialog(
            onDismissRequest = { openDialog = false },
        ) {
            Surface(
                modifier = Modifier
                    .wrapContentWidth()
                    .wrapContentHeight(),
                shape = MaterialTheme.shapes.large,
                tonalElevation = AlertDialogDefaults.TonalElevation,
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(
                        space = 16.dp,
                        alignment = Alignment.CenterVertically
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            space = 8.dp,
                            alignment = Alignment.CenterVertically
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = add_photo_alternateIcon,
                            contentDescription = null,
                            modifier = Modifier
                                .size(26.dp)
                        )
                        Text(
                            text = stringResource(R.string.add_photo_title),
                            fontSize = 22.sp
                        )
                    }
                    Column {
                        TextButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    input = PickVisualMediaRequest(
                                        mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                                openDialog = false
                            }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = add_photo_alternateIcon,
                                    contentDescription = null
                                )
                                Text(stringResource(R.string.select_from_gallery))
                            }
                        }
                        TextButton(
                            onClick = {
                                if (!appFileManager.deviceHasCamera())
                                    return@TextButton
                                cameraPhotoUri =
                                    appFileManager.createTempFileAndGetUri(
                                        storedIn = StoredIn.CAMERA_CACHE,
                                    ).let {
                                        when (it) {
                                            is OperationResult.Failure -> {
                                                uiMessageManager.show(
                                                    OperationMessages.fileError(it.error)
                                                )
                                                return@TextButton
                                            }

                                            is OperationResult.Success -> it.value
                                        }
                                    }
                                cameraPhotoUri?.let { cameraLauncher.launch(input = it) }
                                openDialog = false
                            },
                            enabled = appFileManager.deviceHasCamera()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = add_a_photoIcon,
                                    contentDescription = null
                                )
                                Text(stringResource(R.string.take_a_photo))
                            }
                        }
                        TextButton(
                            onClick = {
                                setPhoto(null)
                                openDialog = false
                            },
                            enabled = selectedPhoto != null
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = cancelIcon,
                                    contentDescription = null
                                )
                                Text(stringResource(R.string.remove_current_photo))
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = { openDialog = false }
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                }
            }
        }
    }
}