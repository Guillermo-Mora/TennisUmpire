package com.guimor.tennisumpire.ui.screen.main

import com.guimor.tennisumpire.ui.screen.main.navigation.NavRoutesMain

data class MainUiState(
    val mainScreenData: MainScreenData = NavRoutesMain.Matches.getCurrentScreenData()
)