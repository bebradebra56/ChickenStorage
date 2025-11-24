package com.chiking.storgasoft

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.chiking.storgasoft.jgriofe.ChickenStorageGlobalLayoutUtil
import com.chiking.storgasoft.jgriofe.chickenStorageSetupSystemBars
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication
import com.chiking.storgasoft.jgriofe.presentation.pushhandler.ChickenStoragePushHandler
import org.koin.android.ext.android.inject

class ChikenStorageActivity : AppCompatActivity() {

    private val chickenStoragePushHandler by inject<ChickenStoragePushHandler>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        chickenStorageSetupSystemBars()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_chiken_storage)

        val chickenStorageRootView = findViewById<View>(android.R.id.content)
        ChickenStorageGlobalLayoutUtil().chickenStorageAssistActivity(this)
        ViewCompat.setOnApplyWindowInsetsListener(chickenStorageRootView) { chickenStorageView, chickenStorageInsets ->
            val chickenStorageSystemBars = chickenStorageInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val chickenStorageDisplayCutout = chickenStorageInsets.getInsets(WindowInsetsCompat.Type.displayCutout())
            val chickenStorageIme = chickenStorageInsets.getInsets(WindowInsetsCompat.Type.ime())


            val chickenStorageTopPadding = maxOf(chickenStorageSystemBars.top, chickenStorageDisplayCutout.top)
            val chickenStorageLeftPadding = maxOf(chickenStorageSystemBars.left, chickenStorageDisplayCutout.left)
            val chickenStorageRightPadding = maxOf(chickenStorageSystemBars.right, chickenStorageDisplayCutout.right)
            window.setSoftInputMode(ChickenStorageApplication.chickenStorageInputMode)

            if (window.attributes.softInputMode == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN) {
                Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "ADJUST PUN")
                val chickenStorageBottomInset = maxOf(chickenStorageSystemBars.bottom, chickenStorageDisplayCutout.bottom)

                chickenStorageView.setPadding(chickenStorageLeftPadding, chickenStorageTopPadding, chickenStorageRightPadding, 0)

                chickenStorageView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = chickenStorageBottomInset
                }
            } else {
                Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "ADJUST RESIZE")

                val chickenStorageBottomInset = maxOf(chickenStorageSystemBars.bottom, chickenStorageDisplayCutout.bottom, chickenStorageIme.bottom)

                chickenStorageView.setPadding(chickenStorageLeftPadding, chickenStorageTopPadding, chickenStorageRightPadding, 0)

                chickenStorageView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = chickenStorageBottomInset
                }
            }



            WindowInsetsCompat.CONSUMED
        }
        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Activity onCreate()")
        chickenStoragePushHandler.chickenStorageHandlePush(intent.extras)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            chickenStorageSetupSystemBars()
        }
    }

    override fun onResume() {
        super.onResume()
        chickenStorageSetupSystemBars()
    }
}