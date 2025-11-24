package com.chiking.storgasoft.jgriofe.presentation.ui.view

import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication
import com.chiking.storgasoft.jgriofe.presentation.ui.load.ChickenStorageLoadFragment
import org.koin.android.ext.android.inject

class ChickenStorageV : Fragment(){

    private lateinit var chickenStoragePhoto: Uri
    private var chickenStorageFilePathFromChrome: ValueCallback<Array<Uri>>? = null

    private val chickenStorageTakeFile: ActivityResultLauncher<PickVisualMediaRequest> = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        chickenStorageFilePathFromChrome?.onReceiveValue(arrayOf(it ?: Uri.EMPTY))
        chickenStorageFilePathFromChrome = null
    }

    private val chickenStorageTakePhoto: ActivityResultLauncher<Uri> = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        if (it) {
            chickenStorageFilePathFromChrome?.onReceiveValue(arrayOf(chickenStoragePhoto))
            chickenStorageFilePathFromChrome = null
        } else {
            chickenStorageFilePathFromChrome?.onReceiveValue(null)
            chickenStorageFilePathFromChrome = null
        }
    }

    private val chickenStorageDataStore by activityViewModels<ChickenStorageDataStore>()


    private val chickenStorageViFun by inject<ChickenStorageViFun>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Fragment onCreate")
        CookieManager.getInstance().setAcceptCookie(true)
        requireActivity().onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (chickenStorageDataStore.chickenStorageView.canGoBack()) {
                        chickenStorageDataStore.chickenStorageView.goBack()
                        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "WebView can go back")
                    } else if (chickenStorageDataStore.chickenStorageViList.size > 1) {
                        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "WebView can`t go back")
                        chickenStorageDataStore.chickenStorageViList.removeAt(chickenStorageDataStore.chickenStorageViList.lastIndex)
                        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "WebView list size ${chickenStorageDataStore.chickenStorageViList.size}")
                        chickenStorageDataStore.chickenStorageView.destroy()
                        val previousWebView = chickenStorageDataStore.chickenStorageViList.last()
                        chickenStorageAttachWebViewToContainer(previousWebView)
                        chickenStorageDataStore.chickenStorageView = previousWebView
                    }
                }

            })
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (chickenStorageDataStore.chickenStorageIsFirstCreate) {
            chickenStorageDataStore.chickenStorageIsFirstCreate = false
            chickenStorageDataStore.chickenStorageContainerView = FrameLayout(requireContext()).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                id = View.generateViewId()
            }
            return chickenStorageDataStore.chickenStorageContainerView
        } else {
            return chickenStorageDataStore.chickenStorageContainerView
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "onViewCreated")
        if (chickenStorageDataStore.chickenStorageViList.isEmpty()) {
            chickenStorageDataStore.chickenStorageView = ChickenStorageVi(requireContext(), object :
                ChickenStorageCallBack {
                override fun chickenStorageHandleCreateWebWindowRequest(chickenStorageVi: ChickenStorageVi) {
                    chickenStorageDataStore.chickenStorageViList.add(chickenStorageVi)
                    Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "WebView list size = ${chickenStorageDataStore.chickenStorageViList.size}")
                    Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "CreateWebWindowRequest")
                    chickenStorageDataStore.chickenStorageView = chickenStorageVi
                    chickenStorageVi.chickenStorageSetFileChooserHandler { callback ->
                        chickenStorageHandleFileChooser(callback)
                    }
                    chickenStorageAttachWebViewToContainer(chickenStorageVi)
                }

            }, chickenStorageWindow = requireActivity().window).apply {
                chickenStorageSetFileChooserHandler { callback ->
                    chickenStorageHandleFileChooser(callback)
                }
            }
            chickenStorageDataStore.chickenStorageView.chickenStorageFLoad(arguments?.getString(
                ChickenStorageLoadFragment.CHICKEN_STORAGE_D) ?: "")
//            ejvview.fLoad("www.google.com")
            chickenStorageDataStore.chickenStorageViList.add(chickenStorageDataStore.chickenStorageView)
            chickenStorageAttachWebViewToContainer(chickenStorageDataStore.chickenStorageView)
        } else {
            chickenStorageDataStore.chickenStorageViList.forEach { webView ->
                webView.chickenStorageSetFileChooserHandler { callback ->
                    chickenStorageHandleFileChooser(callback)
                }
            }
            chickenStorageDataStore.chickenStorageView = chickenStorageDataStore.chickenStorageViList.last()

            chickenStorageAttachWebViewToContainer(chickenStorageDataStore.chickenStorageView)
        }
        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "WebView list size = ${chickenStorageDataStore.chickenStorageViList.size}")
    }

    private fun chickenStorageHandleFileChooser(callback: ValueCallback<Array<Uri>>?) {
        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "handleFileChooser called, callback: ${callback != null}")

        chickenStorageFilePathFromChrome = callback

        val listItems: Array<out String> = arrayOf("Select from file", "To make a photo")
        val listener = DialogInterface.OnClickListener { _, which ->
            when (which) {
                0 -> {
                    Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Launching file picker")
                    chickenStorageTakeFile.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                1 -> {
                    Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Launching camera")
                    chickenStoragePhoto = chickenStorageViFun.chickenStorageSavePhoto()
                    chickenStorageTakePhoto.launch(chickenStoragePhoto)
                }
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Choose a method")
            .setItems(listItems, listener)
            .setCancelable(true)
            .setOnCancelListener {
                Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "File chooser canceled")
                callback?.onReceiveValue(null)
                chickenStorageFilePathFromChrome = null
            }
            .create()
            .show()
    }

    private fun chickenStorageAttachWebViewToContainer(w: ChickenStorageVi) {
        chickenStorageDataStore.chickenStorageContainerView.post {
            (w.parent as? ViewGroup)?.removeView(w)
            chickenStorageDataStore.chickenStorageContainerView.removeAllViews()
            chickenStorageDataStore.chickenStorageContainerView.addView(w)
        }
    }


}