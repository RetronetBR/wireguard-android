/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.wireguard.android.R

class DynaforgeServerConfigFragment : Fragment(R.layout.fragment_dynaforge_server_config) {
    private val servers = mutableListOf<String>()
    private var selectedIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val restored = savedInstanceState?.getStringArrayList(STATE_SERVERS)
        if (restored != null) {
            servers.addAll(restored)
            selectedIndex = savedInstanceState.getInt(STATE_SELECTED_INDEX, 0).coerceAtLeast(0)
        } else {
            servers.add(DEFAULT_SERVER)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val urlInput = view.findViewById<EditText>(R.id.server_url_input)
        val serverContainer = view.findViewById<LinearLayout>(R.id.server_list_container)

        fun renderServers() {
            serverContainer.removeAllViews()
            val inflater = LayoutInflater.from(requireContext())
            servers.forEachIndexed { index, serverUrl ->
                val itemView = inflater.inflate(R.layout.item_dynaforge_server, serverContainer, false)
                val radioButton = itemView.findViewById<RadioButton>(R.id.server_radio)
                val urlText = itemView.findViewById<TextView>(R.id.server_url_text)
                val removeButton = itemView.findViewById<Button>(R.id.remove_server_button)

                radioButton.isChecked = index == selectedIndex
                urlText.text = serverUrl
                itemView.setOnClickListener {
                    selectedIndex = index
                    renderServers()
                }
                radioButton.setOnClickListener {
                    selectedIndex = index
                    renderServers()
                }
                removeButton.setOnClickListener {
                    if (servers.size == 1) {
                        Toast.makeText(requireContext(), getString(R.string.dynaforge_server_minimum_one), Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    servers.removeAt(index)
                    if (selectedIndex >= servers.size) {
                        selectedIndex = servers.lastIndex
                    }
                    renderServers()
                }
                serverContainer.addView(itemView)
            }
        }

        renderServers()

        view.findViewById<Button>(R.id.add_server_button).setOnClickListener {
            val newServer = urlInput.text.toString().trim()
            if (newServer.isEmpty()) {
                urlInput.error = getString(R.string.dynaforge_error_server_required)
                return@setOnClickListener
            }
            servers.add(newServer)
            selectedIndex = servers.lastIndex
            urlInput.setText("")
            renderServers()
        }

        view.findViewById<Button>(R.id.continue_button).setOnClickListener {
            val selectedServer = servers.getOrNull(selectedIndex)
            if (selectedServer.isNullOrEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.dynaforge_error_server_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            parentFragmentManager.commit {
                replace(R.id.dynaforge_fragment_container, DynaforgeLoginFragment.newInstance(selectedServer))
                addToBackStack(null)
            }
        }

        val bottomActions = view.findViewById<View>(R.id.server_bottom_actions)
        val baseBottomPadding = bottomActions.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(bottomActions) { actionBar, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            actionBar.updatePadding(bottom = baseBottomPadding + bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(bottomActions)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putStringArrayList(STATE_SERVERS, ArrayList(servers))
        outState.putInt(STATE_SELECTED_INDEX, selectedIndex)
        super.onSaveInstanceState(outState)
    }

    companion object {
        private const val DEFAULT_SERVER = "https://dynaforge.example"
        private const val STATE_SERVERS = "state_servers"
        private const val STATE_SELECTED_INDEX = "state_selected_index"
    }
}
