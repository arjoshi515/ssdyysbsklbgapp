package com.shreeramarchakaru.gysrayarmattapp.ui.admin

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.shreeramarchakaru.gysrayarmattapp.BaseFragment
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.AdminContentRepository
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.AuthRepository
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.AppUser
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Super Admin push queue form.
 * Target users are loaded from RTDB `users/` ([AuthRepository.listUsers]) — keys are Firebase Auth UIDs.
 */
class AdminPushFragment : BaseFragment() {

    private val repo by lazy { AdminContentRepository(context = requireContext().applicationContext) }
    private val users = mutableListOf<AppUser>()
    private var scheduledAtMillis: Long? = null

    private lateinit var userSpinner: Spinner
    private lateinit var scheduleGroup: RadioGroup
    private lateinit var radioSendNow: RadioButton
    private lateinit var radioSchedule: RadioButton
    private lateinit var btnPickSchedule: MaterialButton
    private lateinit var tvScheduleValue: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mListener?.onFragmentInteraction(HeaderTypes.ARROWTITLE, getString(R.string.manage_push), "")

        val form = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        fun field(hintRes: Int, default: String = ""): EditText =
            EditText(requireContext()).apply {
                hint = getString(hintRes)
                if (default.isNotEmpty()) setText(default)
            }

        val lblUsers = TextView(requireContext()).apply {
            text = getString(R.string.push_select_user)
            setPadding(0, 0, 0, 8)
        }
        userSpinner = Spinner(requireContext())

        val etTitle = field(R.string.push_title)
        val etMsg = field(R.string.push_message)
        val etLink = field(R.string.link_url, "ALL##REDIRECT##JAPA")
        val etLinkType = field(R.string.link_type, "1")
        val etImg = field(R.string.push_imagepath)
        val etNotifyType = field(R.string.push_notifytype, "update")
        val etNotifyId = field(R.string.push_notifyid)
        val etCode = field(R.string.push_code, "adminconfig")
        val etType = field(R.string.push_type, "image")

        val lblWhen = TextView(requireContext()).apply {
            text = getString(R.string.push_when)
            setPadding(0, 32, 0, 8)
        }
        radioSendNow = RadioButton(requireContext()).apply {
            id = View.generateViewId()
            text = getString(R.string.push_send_now)
            isChecked = true
        }
        radioSchedule = RadioButton(requireContext()).apply {
            id = View.generateViewId()
            text = getString(R.string.push_schedule_later)
        }
        scheduleGroup = RadioGroup(requireContext()).apply {
            orientation = RadioGroup.VERTICAL
            addView(radioSendNow)
            addView(radioSchedule)
        }
        tvScheduleValue = TextView(requireContext()).apply {
            text = getString(R.string.push_schedule_not_set)
            visibility = View.GONE
            setPadding(0, 8, 0, 0)
        }
        btnPickSchedule = MaterialButton(requireContext()).apply {
            text = getString(R.string.push_pick_datetime)
            visibility = View.GONE
        }
        scheduleGroup.setOnCheckedChangeListener { _, checkedId ->
            val scheduled = checkedId == radioSchedule.id
            btnPickSchedule.visibility = if (scheduled) View.VISIBLE else View.GONE
            tvScheduleValue.visibility = if (scheduled) View.VISIBLE else View.GONE
        }
        btnPickSchedule.setOnClickListener { pickDateTime() }

        val btnSend = MaterialButton(requireContext()).apply {
            text = getString(R.string.push_enqueue)
        }
        val hint = TextView(requireContext()).apply {
            text = getString(R.string.push_queued)
            setPadding(0, 24, 0, 0)
        }

        listOf(
            lblUsers, userSpinner,
            etTitle, etMsg, etLink, etLinkType, etImg,
            etNotifyType, etNotifyId, etCode, etType,
            lblWhen, scheduleGroup, btnPickSchedule, tvScheduleValue,
            btnSend, hint
        ).forEach { form.addView(it) }

        btnSend.setOnClickListener {
            submit(
                title = etTitle.text.toString().trim(),
                message = etMsg.text.toString().trim(),
                linkurl = etLink.text.toString().trim(),
                linktype = etLinkType.text.toString().trim(),
                imagepath = etImg.text.toString().trim(),
                notifytype = etNotifyType.text.toString().trim(),
                notifyid = etNotifyId.text.toString().trim(),
                code = etCode.text.toString().trim(),
                type = etType.text.toString().trim()
            )
        }

        return android.widget.ScrollView(requireContext()).apply {
            isFillViewport = true
            addView(
                form,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadUsers()
    }

    private fun loadUsers() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val list = AuthRepository.getInstance(requireContext()).listUsers()
                    .filter { it.uid.isNotBlank() }
                    .sortedBy { it.displayName.ifBlank { it.email }.lowercase(Locale.getDefault()) }
                users.clear()
                users.addAll(list)
                val labels = mutableListOf(getString(R.string.push_select_user_hint))
                labels.addAll(
                    list.map { u ->
                        val name = u.displayName.ifBlank { "-" }
                        val email = u.email.ifBlank { "-" }
                        "$name · $email · ${u.uid}"
                    }
                )
                userSpinner.adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_dropdown_item,
                    labels
                )
                if (list.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.push_no_users, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun selectedUserId(): String {
        val index = userSpinner.selectedItemPosition - 1
        if (index !in users.indices) return ""
        return users[index].uid
    }

    private fun pickDateTime() {
        val now = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                TimePickerDialog(
                    requireContext(),
                    { _, hour, minute ->
                        val cal = Calendar.getInstance().apply {
                            set(year, month, day, hour, minute, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        if (cal.timeInMillis <= System.currentTimeMillis()) {
                            Toast.makeText(
                                requireContext(),
                                R.string.push_schedule_future,
                                Toast.LENGTH_SHORT
                            ).show()
                            return@TimePickerDialog
                        }
                        scheduledAtMillis = cal.timeInMillis
                        tvScheduleValue.text = getString(
                            R.string.push_schedule_at,
                            DISPLAY_FORMAT.format(cal.time)
                        )
                    },
                    now.get(Calendar.HOUR_OF_DAY),
                    now.get(Calendar.MINUTE),
                    false
                ).show()
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000L
        }.show()
    }

    private fun submit(
        title: String,
        message: String,
        linkurl: String,
        linktype: String,
        imagepath: String,
        notifytype: String,
        notifyid: String,
        code: String,
        type: String
    ) {
        if (title.isEmpty() || message.isEmpty()) {
            Toast.makeText(requireContext(), R.string.push_required_fields, Toast.LENGTH_SHORT).show()
            return
        }
        val uid = selectedUserId()
        if (uid.isBlank()) {
            Toast.makeText(requireContext(), R.string.push_select_user_required, Toast.LENGTH_SHORT).show()
            return
        }
        val sendNow = scheduleGroup.checkedRadioButtonId == radioSendNow.id
        val whenMillis = scheduledAtMillis
        if (!sendNow && (whenMillis == null || whenMillis <= System.currentTimeMillis())) {
            Toast.makeText(requireContext(), R.string.push_schedule_required, Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repo.enqueuePush(
                    targetUserId = uid,
                    title = title,
                    message = message,
                    linkurl = linkurl,
                    linktype = linktype,
                    imagepath = imagepath,
                    notifytype = notifytype,
                    notifyid = notifyid,
                    code = code,
                    type = type,
                    sendNow = sendNow,
                    scheduledAtMillis = if (sendNow) null else whenMillis
                )
                val msg = if (sendNow) {
                    getString(R.string.push_queued_now)
                } else {
                    getString(
                        R.string.push_queued_scheduled,
                        DISPLAY_FORMAT.format(whenMillis!!)
                    )
                }
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        private val DISPLAY_FORMAT =
            SimpleDateFormat("M/d/yyyy h:mm a", Locale.getDefault())
    }
}
