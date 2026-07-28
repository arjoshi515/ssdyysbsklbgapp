package com.shreeramarchakaru.gysrayarmattapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.shreeramarchakaru.gysrayarmattapp.BaseFragment
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.AuthRepository
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.AppUser
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.UserRole
import com.shreeramarchakaru.gysrayarmattapp.databinding.FragmentAdminUsersBinding
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.launch

class AdminUsersFragment : BaseFragment() {

    private var _binding: FragmentAdminUsersBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: AuthRepository
    private val adapter = UsersAdapter { showRoleDialog(it) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminUsersBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.manage_users), "")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = AuthRepository.getInstance(requireContext())
        binding.rvUsers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUsers.adapter = adapter
        binding.btnCreateUser.setOnClickListener { showCreateUserDialog() }
        reload()
    }

    private fun reload() {
        viewLifecycleOwner.lifecycleScope.launch {
            adapter.submit(auth.listUsers())
        }
    }

    private fun showRoleDialog(user: AppUser) {
        val roles = arrayOf(UserRole.USER, UserRole.ADMIN, UserRole.SUPERADMIN)
        val labels = roles.map { it.claimValue }.toTypedArray()
        var selected = roles.indexOf(user.role).coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.assign_role) + " — ${user.email}")
            .setSingleChoiceItems(labels, selected) { _, which -> selected = which }
            .setPositiveButton(R.string.save_changes) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        auth.updateUserRole(user.uid, roles[selected])
                        Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT).show()
                        reload()
                    } catch (e: Exception) {
                        LogUtils.logException(e)
                        Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showCreateUserDialog() {
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etName = EditText(requireContext()).apply { hint = getString(R.string.full_name) }
        val etEmail = EditText(requireContext()).apply { hint = getString(R.string.email) }
        val etPass = EditText(requireContext()).apply {
            hint = getString(R.string.password)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val spinner = Spinner(requireContext())
        val roles = listOf(UserRole.USER, UserRole.ADMIN, UserRole.SUPERADMIN)
        spinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            roles.map { it.claimValue }
        )
        box.addView(etName)
        box.addView(etEmail)
        box.addView(etPass)
        box.addView(spinner)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.create_user)
            .setView(box)
            .setPositiveButton(R.string.save_changes) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        auth.createUserAsAdmin(
                            email = etEmail.text.toString().trim(),
                            password = etPass.text.toString(),
                            displayName = etName.text.toString().trim(),
                            role = roles[spinner.selectedItemPosition]
                        )
                        Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT).show()
                        reload()
                    } catch (e: Exception) {
                        LogUtils.logException(e)
                        Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class UsersAdapter(
        private val onClick: (AppUser) -> Unit
    ) : RecyclerView.Adapter<UsersAdapter.VH>() {
        private val items = mutableListOf<AppUser>()
        fun submit(list: List<AppUser>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val tv = TextView(parent.context).apply {
                setPadding(32, 36, 32, 36)
                textSize = 15f
            }
            return VH(tv)
        }

        override fun getItemCount() = items.size
        override fun onBindViewHolder(holder: VH, position: Int) {
            val u = items[position]
            (holder.itemView as TextView).text =
                "${u.displayName.ifBlank { "-" }}\n${u.email}\nrole=${u.role.claimValue}  uid=${u.uid}"
            holder.itemView.setOnClickListener { onClick(u) }
        }

        class VH(v: View) : RecyclerView.ViewHolder(v)
    }
}
