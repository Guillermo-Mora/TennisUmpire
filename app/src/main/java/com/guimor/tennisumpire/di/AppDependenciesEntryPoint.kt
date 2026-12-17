package com.guimor.tennisumpire.di

import com.guimor.tennisumpire.data.file.AppFileManager
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UndoDeleteHandler
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppDependenciesEntryPoint {
    fun appFileManager(): AppFileManager
    fun uiMessageManager(): UiMessageManager
    fun undoDeleteHandler(): UndoDeleteHandler
}
