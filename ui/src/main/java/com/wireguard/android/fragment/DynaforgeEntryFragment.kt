/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.zxing.qrcode.QRCodeReader
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.wireguard.android.Application
import com.wireguard.android.R
import com.wireguard.android.activity.TunnelCreatorActivity
import com.wireguard.android.util.ErrorMessages
import com.wireguard.android.util.QrCodeFromFileScanner
import com.wireguard.android.util.TunnelImporter
import kotlinx.coroutines.launch

class DynaforgeEntryFragment : Fragment(R.layout.fragment_dynaforge_entry) {
    private val tunnelFileImportResultLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { data ->
        if (data == null) return@registerForActivityResult
        val activity = activity ?: return@registerForActivityResult
        val contentResolver = activity.contentResolver ?: return@registerForActivityResult
        activity.lifecycleScope.launch {
            if (QrCodeFromFileScanner.validContentType(contentResolver, data)) {
                try {
                    val qrCodeFromFileScanner = QrCodeFromFileScanner(contentResolver, QRCodeReader())
                    val result = qrCodeFromFileScanner.scan(data)
                    TunnelImporter.importTunnel(parentFragmentManager, result.text) { showToast(it) }
                } catch (e: Exception) {
                    val error = ErrorMessages[e]
                    val message = Application.get().resources.getString(R.string.import_error, error)
                    Log.e(TAG, message, e)
                    showToast(message)
                }
            } else {
                TunnelImporter.importTunnel(contentResolver, data) { showToast(it) }
            }
        }
    }

    private val qrImportResultLauncher = registerForActivityResult(ScanContract()) { result ->
        val qrCode = result.contents
        val activity = activity
        if (qrCode != null && activity != null) {
            activity.lifecycleScope.launch {
                TunnelImporter.importTunnel(parentFragmentManager, qrCode) { showToast(it) }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.action_dynaforge_start).setOnClickListener {
            // Server selection is an explicit step for enterprise multi-environment governance.
            parentFragmentManager.commit {
                replace(R.id.dynaforge_fragment_container, DynaforgeServerConfigFragment())
                addToBackStack(null)
            }
        }
        view.findViewById<FloatingActionButton>(R.id.quick_qr_fab).setOnClickListener {
            openOriginalAddActions()
        }

        val bottomActions = view.findViewById<View>(R.id.entry_bottom_actions)
        val baseBottomPadding = bottomActions.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(bottomActions) { actionBar, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            actionBar.updatePadding(bottom = baseBottomPadding + bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(bottomActions)

        val quickQrFab = view.findViewById<FloatingActionButton>(R.id.quick_qr_fab)
        val baseFabBottomMargin = (quickQrFab.layoutParams as? ViewGroup.MarginLayoutParams)?.bottomMargin ?: 0
        ViewCompat.setOnApplyWindowInsetsListener(quickQrFab) { fab, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            fab.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = baseFabBottomMargin + bars.bottom
            }
            insets
        }
        ViewCompat.requestApplyInsets(quickQrFab)
    }

    private fun openOriginalAddActions() {
        if (childFragmentManager.findFragmentByTag(BOTTOM_SHEET_TAG) != null) {
            return
        }
        childFragmentManager.setFragmentResultListener(AddTunnelsSheet.REQUEST_KEY_NEW_TUNNEL, viewLifecycleOwner) { _, bundle ->
            when (bundle.getString(AddTunnelsSheet.REQUEST_METHOD)) {
                AddTunnelsSheet.REQUEST_CREATE -> {
                    startActivity(Intent(requireActivity(), TunnelCreatorActivity::class.java))
                }

                AddTunnelsSheet.REQUEST_IMPORT -> {
                    tunnelFileImportResultLauncher.launch("*/*")
                }

                AddTunnelsSheet.REQUEST_SCAN -> {
                    qrImportResultLauncher.launch(
                        ScanOptions()
                            .setOrientationLocked(false)
                            .setBeepEnabled(false)
                            .setPrompt(getString(R.string.qr_code_hint))
                    )
                }
            }
        }
        AddTunnelsSheet().showNow(childFragmentManager, BOTTOM_SHEET_TAG)
    }

    private fun showToast(message: CharSequence) {
        val activity = activity ?: return
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val BOTTOM_SHEET_TAG = "BOTTOM_SHEET"
        private const val TAG = "WireGuard/DynaforgeEntry"
    }
}
