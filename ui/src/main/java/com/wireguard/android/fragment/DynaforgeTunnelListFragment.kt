/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.wireguard.android.R

class DynaforgeTunnelListFragment : Fragment(R.layout.fragment_dynaforge_tunnel_list) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val server = requireArguments().getString(ARG_SERVER).orEmpty()
        val username = requireArguments().getString(ARG_USERNAME).orEmpty()
        view.findViewById<TextView>(R.id.session_summary).text =
            getString(R.string.dynaforge_tunnel_list_summary, username, server)

        val tunnelContainer = view.findViewById<LinearLayout>(R.id.dynaforge_tunnel_container)
        val mockTunnels = listOf("Dynaforge-Corp", "Dynaforge-Engineering", "Dynaforge-Field")
        val inflater = LayoutInflater.from(requireContext())

        mockTunnels.forEach { tunnelName ->
            val itemView = inflater.inflate(R.layout.item_dynaforge_tunnel, tunnelContainer, false)
            itemView.findViewById<TextView>(R.id.tunnel_name).text = tunnelName
            itemView.findViewById<TextView>(R.id.tunnel_status).setText(R.string.dynaforge_tunnel_status_disconnected)
            itemView.findViewById<Button>(R.id.sync_button).setOnClickListener {
                Toast.makeText(requireContext(), getString(R.string.dynaforge_mock_action, tunnelName), Toast.LENGTH_SHORT).show()
            }
            tunnelContainer.addView(itemView)
        }

        view.findViewById<Button>(R.id.sync_all_button).setOnClickListener {
            Toast.makeText(requireContext(), getString(R.string.dynaforge_mock_action_sync_all), Toast.LENGTH_SHORT).show()
        }

        val bottomActions = view.findViewById<View>(R.id.tunnel_bottom_actions)
        val baseBottomPadding = bottomActions.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(bottomActions) { actionBar, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            actionBar.updatePadding(bottom = baseBottomPadding + bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(bottomActions)
    }

    companion object {
        private const val ARG_SERVER = "arg_server"
        private const val ARG_USERNAME = "arg_username"

        fun newInstance(serverUrl: String, username: String): DynaforgeTunnelListFragment {
            return DynaforgeTunnelListFragment().apply {
                arguments = bundleOf(
                    ARG_SERVER to serverUrl,
                    ARG_USERNAME to username
                )
            }
        }
    }
}
