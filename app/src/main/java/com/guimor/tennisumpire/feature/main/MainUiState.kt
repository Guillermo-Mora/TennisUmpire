package com.guimor.tennisumpire.feature.main

import com.guimor.tennisumpire.feature.main.navigation.NavRoutesMain

data class MainUiState(
    val mainScreenData: MainScreenData = NavRoutesMain.Matches.getCurrentScreenData()
)