package com.chiking.storgasoft.jgriofe.presentation.ui.load

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.chiking.storgasoft.MainActivity
import com.chiking.storgasoft.R
import com.chiking.storgasoft.databinding.FragmentLoadChickenStorageBinding
import com.chiking.storgasoft.jgriofe.data.shar.ChickenStorageSharedPreference
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel


class ChickenStorageLoadFragment : Fragment(R.layout.fragment_load_chicken_storage) {
    private lateinit var chickenStorageLoadBinding: FragmentLoadChickenStorageBinding

    private val chickenStorageLoadViewModel by viewModel<ChickenStorageLoadViewModel>()

    private val chickenStorageSharedPreference by inject<ChickenStorageSharedPreference>()

    private var chickenStorageUrl = ""

    private val chickenStorageRequestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            chickenStorageNavigateToSuccess(chickenStorageUrl)
        } else {
            if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                chickenStorageSharedPreference.chickenStorageNotificationRequest =
                    (System.currentTimeMillis() / 1000) + 259200
                chickenStorageNavigateToSuccess(chickenStorageUrl)
            } else {
                chickenStorageNavigateToSuccess(chickenStorageUrl)
            }
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        chickenStorageLoadBinding = FragmentLoadChickenStorageBinding.bind(view)

        chickenStorageLoadBinding.chickenStorageGrandButton.setOnClickListener {
            val chickenStoragePermission = Manifest.permission.POST_NOTIFICATIONS
            chickenStorageRequestNotificationPermission.launch(chickenStoragePermission)
            chickenStorageSharedPreference.chickenStorageNotificationRequestedBefore = true
        }

        chickenStorageLoadBinding.chickenStorageSkipButton.setOnClickListener {
            chickenStorageSharedPreference.chickenStorageNotificationRequest =
                (System.currentTimeMillis() / 1000) + 259200
            chickenStorageNavigateToSuccess(chickenStorageUrl)
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                chickenStorageLoadViewModel.chickenStorageHomeScreenState.collect {
                    when (it) {
                        is ChickenStorageLoadViewModel.ChickenStorageHomeScreenState.ChickenStorageLoading -> {

                        }

                        is ChickenStorageLoadViewModel.ChickenStorageHomeScreenState.ChickenStorageError -> {
                            requireActivity().startActivity(
                                Intent(
                                    requireContext(),
                                    MainActivity::class.java
                                )
                            )
                            requireActivity().finish()
                        }

                        is ChickenStorageLoadViewModel.ChickenStorageHomeScreenState.ChickenStorageSuccess -> {
                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.S_V2) {
                                val chickenStoragePermission = Manifest.permission.POST_NOTIFICATIONS
                                val chickenStoragePermissionRequestedBefore = chickenStorageSharedPreference.chickenStorageNotificationRequestedBefore

                                if (ContextCompat.checkSelfPermission(requireContext(), chickenStoragePermission) == PackageManager.PERMISSION_GRANTED) {
                                    chickenStorageNavigateToSuccess(it.data)
                                } else if (!chickenStoragePermissionRequestedBefore && (System.currentTimeMillis() / 1000 > chickenStorageSharedPreference.chickenStorageNotificationRequest)) {
                                    // первый раз — показываем UI для запроса
                                    chickenStorageLoadBinding.chickenStorageNotiGroup.visibility = View.VISIBLE
                                    chickenStorageLoadBinding.chickenStorageLoadingGroup.visibility = View.GONE
                                    chickenStorageUrl = it.data
                                } else if (shouldShowRequestPermissionRationale(chickenStoragePermission)) {
                                    // временный отказ — через 3 дня можно показать
                                    if (System.currentTimeMillis() / 1000 > chickenStorageSharedPreference.chickenStorageNotificationRequest) {
                                        chickenStorageLoadBinding.chickenStorageNotiGroup.visibility = View.VISIBLE
                                        chickenStorageLoadBinding.chickenStorageLoadingGroup.visibility = View.GONE
                                        chickenStorageUrl = it.data
                                    } else {
                                        chickenStorageNavigateToSuccess(it.data)
                                    }
                                } else {
                                    // навсегда отклонено — просто пропускаем
                                    chickenStorageNavigateToSuccess(it.data)
                                }
                            } else {
                                chickenStorageNavigateToSuccess(it.data)
                            }
                        }

                        ChickenStorageLoadViewModel.ChickenStorageHomeScreenState.ChickenStorageNotInternet -> {
                            chickenStorageLoadBinding.chickenStorageStateGroup.visibility = View.VISIBLE
                            chickenStorageLoadBinding.chickenStorageLoadingGroup.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }


    private fun chickenStorageNavigateToSuccess(data: String) {
        findNavController().navigate(
            R.id.action_chickenStorageLoadFragment_to_chickenStorageV,
            bundleOf(CHICKEN_STORAGE_D to data)
        )
    }

    companion object {
        const val CHICKEN_STORAGE_D = "chickenStorageData"
    }
}