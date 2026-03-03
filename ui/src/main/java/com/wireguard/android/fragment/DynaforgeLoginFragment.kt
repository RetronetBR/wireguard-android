/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.google.android.material.textfield.TextInputLayout
import com.wireguard.android.R
import com.wireguard.android.activity.MainActivity

class DynaforgeLoginFragment : Fragment(R.layout.fragment_dynaforge_login) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val selectedServer = requireArguments().getString(ARG_SERVER).orEmpty()
        view.findViewById<TextView>(R.id.server_value).text = selectedServer

        val userLayout = view.findViewById<TextInputLayout>(R.id.username_layout)
        val passwordLayout = view.findViewById<TextInputLayout>(R.id.password_layout)
        val userInput = view.findViewById<EditText>(R.id.username_input)
        val passwordInput = view.findViewById<EditText>(R.id.password_input)

        view.findViewById<Button>(R.id.import_tunnel_button).setOnClickListener {
            // Explicit fallback required by UX: always allow the original manual path.
            startActivity(Intent(requireContext(), MainActivity::class.java))
        }

        view.findViewById<Button>(R.id.connect_button).setOnClickListener {
            userLayout.error = null
            passwordLayout.error = null

            val username = userInput.text.toString().trim()
            val password = passwordInput.text.toString()

            var hasError = false
            if (username.isEmpty()) {
                userLayout.error = getString(R.string.dynaforge_error_user_required)
                hasError = true
            }
            if (password.isEmpty()) {
                passwordLayout.error = getString(R.string.dynaforge_error_password_required)
                hasError = true
            }
            if (hasError) {
                return@setOnClickListener
            }

            // UI-only step: this moves forward with local mock data, no network/auth yet.
            parentFragmentManager.commit {
                replace(
                    R.id.dynaforge_fragment_container,
                    DynaforgeTunnelListFragment.newInstance(serverUrl = selectedServer, username = username)
                )
                addToBackStack(null)
            }
        }

        val bottomActions = view.findViewById<View>(R.id.login_bottom_actions)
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

        fun newInstance(serverUrl: String): DynaforgeLoginFragment {
            return DynaforgeLoginFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_SERVER, serverUrl)
                }
            }
        }
    }
}
