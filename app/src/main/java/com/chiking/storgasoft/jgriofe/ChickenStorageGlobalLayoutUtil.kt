package com.chiking.storgasoft.jgriofe

import android.app.Activity
import android.graphics.Rect
import android.view.View
import android.widget.FrameLayout
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication

class ChickenStorageGlobalLayoutUtil {

    private var chickenStorageMChildOfContent: View? = null
    private var chickenStorageUsableHeightPrevious = 0

    fun chickenStorageAssistActivity(activity: Activity) {
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        chickenStorageMChildOfContent = content.getChildAt(0)

        chickenStorageMChildOfContent?.viewTreeObserver?.addOnGlobalLayoutListener {
            possiblyResizeChildOfContent(activity)
        }
    }

    private fun possiblyResizeChildOfContent(activity: Activity) {
        val chickenStorageUsableHeightNow = chickenStorageComputeUsableHeight()
        if (chickenStorageUsableHeightNow != chickenStorageUsableHeightPrevious) {
            val chickenStorageUsableHeightSansKeyboard = chickenStorageMChildOfContent?.rootView?.height ?: 0
            val chickenStorageHeightDifference = chickenStorageUsableHeightSansKeyboard - chickenStorageUsableHeightNow

            if (chickenStorageHeightDifference > (chickenStorageUsableHeightSansKeyboard / 4)) {
                activity.window.setSoftInputMode(ChickenStorageApplication.chickenStorageInputMode)
            } else {
                activity.window.setSoftInputMode(ChickenStorageApplication.chickenStorageInputMode)
            }
//            mChildOfContent?.requestLayout()
            chickenStorageUsableHeightPrevious = chickenStorageUsableHeightNow
        }
    }

    private fun chickenStorageComputeUsableHeight(): Int {
        val r = Rect()
        chickenStorageMChildOfContent?.getWindowVisibleDisplayFrame(r)
        return r.bottom - r.top  // Visible height без status bar
    }
}