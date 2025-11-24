package com.chiking.storgasoft.jgriofe.presentation.ui.view

import android.annotation.SuppressLint
import android.widget.FrameLayout
import androidx.lifecycle.ViewModel

class ChickenStorageDataStore : ViewModel(){
    val chickenStorageViList: MutableList<ChickenStorageVi> = mutableListOf()
    var chickenStorageIsFirstCreate = true
    @SuppressLint("StaticFieldLeak")
    lateinit var chickenStorageContainerView: FrameLayout
    @SuppressLint("StaticFieldLeak")
    lateinit var chickenStorageView: ChickenStorageVi

}