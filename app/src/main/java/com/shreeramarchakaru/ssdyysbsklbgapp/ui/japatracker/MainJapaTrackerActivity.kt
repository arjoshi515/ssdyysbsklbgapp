package com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker

import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.JapaTrackerConfigRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.JapaTrackerWhatsAppConfig
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaCloudWriteAccess
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaFirebaseRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaWeeks
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

class MainJapaTrackerActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecordAdapter
    private lateinit var listOnlyAdapter: ListOnlyRecordAdapter
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var searchEditText: android.widget.EditText
    private lateinit var tvTotalJapaCount: TextView
    private lateinit var tvTotalRecords: TextView
    private var progressDialog: AlertDialog? = null
    private lateinit var tvEmpty: TextView
    /** Super Admin and Admin keep edit, add, phone, call, and WhatsApp. */
    private var canManageRecords = false

    private val repository by lazy { KotiJapaFirebaseRepository.getInstance(this) }
    private val trackerConfigRepository by lazy { JapaTrackerConfigRepository(this) }
    private val allRecords = mutableListOf<Record>()

    private data class WeekFieldUi(
        val weekIndex: Int,
        val editText: TextInputEditText
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_japa_tracker_main)
        com.shreeramarchakaru.ssdyysbsklbgapp.utils.AnalyticsHelper.logScreen(
            this, "JapaTracker", this::class.java.name
        )

        recyclerView = findViewById(R.id.recyclerView)
        searchEditText = findViewById(R.id.etSearch)
        tvTotalJapaCount = findViewById(R.id.tvTotalJapaCount)
        tvTotalRecords = findViewById(R.id.tvTotalRecords)
        tvEmpty = findViewById(R.id.tvEmpty)
        val btnFilter = findViewById<android.widget.ImageButton>(R.id.btnFilter)
        fabAdd = findViewById(R.id.fabAdd)
        fabAdd.visibility = View.GONE

        adapter = RecordAdapter(
            mutableListOf(),
            { record -> showRecordDialog(record) },
            { record -> launchDialPadWA(record) },
            { phoneNo -> launchDialPad(phoneNo) }
        )
        listOnlyAdapter = ListOnlyRecordAdapter { record -> showReadOnlyRecordDialog(record) }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = listOnlyAdapter

        applyTrackerRoleUi()
        loadAllRecords()

        btnFilter.setOnClickListener { showFilterMenu(btnFilter) }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                performSearch(s.toString())
            }
        })

        fabAdd.setOnClickListener {
            if (canManageRecords) showRecordDialog(null)
        }
    }

    private fun applyTrackerRoleUi() {
        lifecycleScope.launch {
            val canManage = runCatching {
                AuthRepository(this@MainJapaTrackerActivity)
                    .getCurrentAppUser()
                    .role
                    .canManageJapaTracker()
            }.getOrDefault(false)
            if (isDestroyed) return@launch
            canManageRecords = canManage
            fabAdd.visibility = if (canManage) View.VISIBLE else View.GONE
            recyclerView.adapter = if (canManage) adapter else listOnlyAdapter
            val query = searchEditText.text?.toString().orEmpty()
            if (query.isNotBlank()) performSearch(query)
        }
    }

    private fun updateStatusCard(records: List<Record>) {
        val totalJapa = records.sumOf { it.japaCount }
        tvTotalJapaCount.text = totalJapa.toString()
        tvTotalRecords.text = records.size.toString()
    }

    private fun showProgressDialog() {
        if (progressDialog == null) {
            val view = LayoutInflater.from(this).inflate(R.layout.dialog_progress, null)
            progressDialog = AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .create().apply {
                    window?.setBackgroundDrawableResource(android.R.color.transparent)
                }
        }
        if (!isFinishing && !isDestroyed && progressDialog?.isShowing != true) {
            progressDialog?.show()
        }
    }

    private fun hideProgressDialog() {
        if (progressDialog?.isShowing == true) {
            progressDialog?.dismiss()
        }
    }

    private fun renderList(list: List<Record>) {
        adapter.updateData(list)
        listOnlyAdapter.updateData(list)
        updateStatusCard(list)
        if (list.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
        }
    }

    private fun showFilterMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(0, 1, 0, "Empty Japa Count")
        popup.menu.add(0, 2, 1, "Japa Count Only")
        popup.menu.add(0, 3, 2, "Sort Ascending")
        popup.menu.add(0, 4, 3, "Sort Descending")
        popup.menu.add(0, 5, 4, "Clear Filter")

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> {
                    renderList(allRecords.filter { it.japaCount == 0 }); true
                }
                2 -> {
                    renderList(allRecords.filter { it.japaCount > 0 }); true
                }
                3 -> {
                    renderList(allRecords.sortedBy { it.japaCount }); true
                }
                4 -> {
                    renderList(allRecords.sortedByDescending { it.japaCount }); true
                }
                5 -> {
                    renderList(allRecords); true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun loadAllRecords() {
        showProgressDialog()
        lifecycleScope.launch {
            try {
                val list = repository.getAllParticipants().map { Record.fromEntity(it) }
                allRecords.clear()
                allRecords.addAll(list)
                renderList(allRecords)
            } catch (e: Exception) {
                LogUtils.logException(e)
                renderList(emptyList())
                Toast.makeText(
                    this@MainJapaTrackerActivity,
                    "Failed to load: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                hideProgressDialog()
            }
        }
    }

    private fun performSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            renderList(allRecords)
            return
        }
        val localMatches = allRecords.filter {
            it.regNo.contains(trimmed, ignoreCase = true) ||
                it.name.contains(trimmed, ignoreCase = true) ||
                it.nameEn.contains(trimmed, ignoreCase = true) ||
                (canManageRecords && it.phone.contains(trimmed, ignoreCase = true)) ||
                it.area?.contains(trimmed, ignoreCase = true) == true
        }
        renderList(localMatches)
    }

    private fun showRecordDialog(record: Record?) {
        val isEdit = record != null
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_record, null)

        val etRegNo = dialogView.findViewById<TextInputEditText>(R.id.etRegNo)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etName)
        val etNameEn = dialogView.findViewById<TextInputEditText>(R.id.etNameEn)
        val etArea = dialogView.findViewById<TextInputEditText>(R.id.etArea)
        val actvGender = dialogView.findViewById<MaterialAutoCompleteTextView>(R.id.actvGender)
        val etAge = dialogView.findViewById<TextInputEditText>(R.id.etAge)
        val etPhone = dialogView.findViewById<TextInputEditText>(R.id.etPhone)
        val llWeekFields = dialogView.findViewById<LinearLayout>(R.id.llWeekFields)
        val tvDialogTotal = dialogView.findViewById<TextView>(R.id.tvDialogTotal)

        actvGender.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, listOf("M", "F"))
        )

        val visibleWeekIndices = KotiJapaWeeks.trackerVisibleWeekIndices()
        val currentWeekIndex = KotiJapaWeeks.currentWeekIndex()
        val weekFields = mutableListOf<WeekFieldUi>()
        val inflater = LayoutInflater.from(this)
        val baseCounts = record?.weeklyCounts() ?: List(16) { 0 }

        fun mergedWeeklyCounts(): List<Int> {
            val merged = baseCounts.toMutableList()
            weekFields.forEach { ui ->
                merged[ui.weekIndex] = ui.editText.text?.toString()?.toIntOrNull() ?: 0
            }
            return merged
        }

        fun refreshTotalDisplay() {
            tvDialogTotal.text = mergedWeeklyCounts().sum().toString()
        }

        for (index in visibleWeekIndices) {
            val row = inflater.inflate(R.layout.item_week_japa_field, llWeekFields, false)
            val til = row.findViewById<TextInputLayout>(R.id.tilWeekCount)
            val et = row.findViewById<TextInputEditText>(R.id.etWeekCount)
            val btnPencil = row.findViewById<ImageButton>(R.id.btnUnlockWeek)
            til.hint = KotiJapaWeeks.labelForIndex(index)
            et.setText(baseCounts[index].toString())
            if (index == currentWeekIndex) {
                et.isEnabled = true
                btnPencil.visibility = View.GONE
            } else {
                et.isEnabled = false
                btnPencil.visibility = View.VISIBLE
                btnPencil.setOnClickListener {
                    et.isEnabled = true
                    btnPencil.visibility = View.GONE
                    et.requestFocus()
                    et.setSelection(et.text?.length ?: 0)
                }
            }
            et.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    refreshTotalDisplay()
                }
            })
            llWeekFields.addView(row)
            weekFields.add(WeekFieldUi(index, et))
        }
        refreshTotalDisplay()

        if (isEdit) {
            etRegNo.setText(record!!.regNo)
            etName.setText(record.name)
            etNameEn.setText(record.nameEn)
            etArea.setText(record.area.orEmpty())
            actvGender.setText(record.gender.orEmpty(), false)
            etAge.setText(record.age?.toString().orEmpty())
            etPhone.setText(record.phone)
        } else {
            lifecycleScope.launch {
                runCatching {
                    etRegNo.setText(repository.suggestNextRegNo())
                }
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (isEdit) R.string.edit_record else R.string.add_record)
            .setView(dialogView)
            .setPositiveButton(R.string.save, null)
            .setNegativeButton(android.R.string.cancel) { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            weekFields.firstOrNull { it.weekIndex == currentWeekIndex }?.editText?.let { currentEt ->
                currentEt.post {
                    currentEt.requestFocus()
                    currentEt.setSelection(currentEt.text?.length ?: 0)
                }
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val regNo = etRegNo.text?.toString()?.trim().orEmpty()
                if (regNo.isEmpty()) {
                    Toast.makeText(this, R.string.hint_reg_no, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val savedRecord = Record(
                    regNo = regNo,
                    name = etName.text?.toString()?.trim().orEmpty(),
                    nameEn = etNameEn.text?.toString()?.trim().orEmpty(),
                    area = etArea.text?.toString()?.trim().takeIf { !it.isNullOrBlank() },
                    gender = actvGender.text?.toString()?.trim().takeIf { it in listOf("M", "F") },
                    age = etAge.text?.toString()?.trim()?.toIntOrNull(),
                    phoneNuEmber = etPhone.text?.toString()?.trim().takeIf { !it.isNullOrBlank() }
                ).withWeeklyCounts(mergedWeeklyCounts())
                val entity = savedRecord.toEntity()

                lifecycleScope.launch {
                    val blockRes = KotiJapaCloudWriteAccess.blockReasonRes(this@MainJapaTrackerActivity)
                    if (blockRes != null) {
                        Toast.makeText(this@MainJapaTrackerActivity, blockRes, Toast.LENGTH_LONG).show()
                        return@launch
                    }
                    showProgressDialog()
                    try {
                        repository.saveParticipant(entity)
                        hideProgressDialog()
                        dialog.dismiss()
                        loadAllRecords()
                        handlePostSaveSuccess(savedRecord, isEdit)
                    } catch (e: Exception) {
                        hideProgressDialog()
                        LogUtils.logException(e)
                        val msgRes = KotiJapaCloudWriteAccess.messageResForThrowable(e)
                        Toast.makeText(
                            this@MainJapaTrackerActivity,
                            getString(msgRes),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        dialog.show()
    }

    /** User and Guest (including signed-out): same fields as edit, without phone or saving. */
    private fun showReadOnlyRecordDialog(record: Record) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_record, null)
        val etRegNo = dialogView.findViewById<TextInputEditText>(R.id.etRegNo)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etName)
        val etNameEn = dialogView.findViewById<TextInputEditText>(R.id.etNameEn)
        val etArea = dialogView.findViewById<TextInputEditText>(R.id.etArea)
        val actvGender = dialogView.findViewById<MaterialAutoCompleteTextView>(R.id.actvGender)
        val etAge = dialogView.findViewById<TextInputEditText>(R.id.etAge)
        val llWeekFields = dialogView.findViewById<LinearLayout>(R.id.llWeekFields)
        val tvDialogTotal = dialogView.findViewById<TextView>(R.id.tvDialogTotal)

        dialogView.findViewById<View>(R.id.tilPhone).visibility = View.GONE

        etRegNo.setText(record.regNo)
        etName.setText(record.name)
        etNameEn.setText(record.nameEn)
        etArea.setText(record.area.orEmpty())
        actvGender.setText(record.gender.orEmpty(), false)
        etAge.setText(record.age?.toString().orEmpty())

        fun lockField(field: TextView) {
            field.isEnabled = false
            field.isFocusable = false
            field.isClickable = false
            field.keyListener = null
        }
        lockField(etRegNo)
        lockField(etName)
        lockField(etNameEn)
        lockField(etArea)
        lockField(actvGender)
        lockField(etAge)
        dialogView.findViewById<View>(R.id.tilGender).isEnabled = false

        val inflater = LayoutInflater.from(this)
        val baseCounts = record.weeklyCounts()
        for (index in KotiJapaWeeks.trackerVisibleWeekIndices()) {
            val row = inflater.inflate(R.layout.item_week_japa_field, llWeekFields, false)
            val til = row.findViewById<TextInputLayout>(R.id.tilWeekCount)
            val et = row.findViewById<TextInputEditText>(R.id.etWeekCount)
            val btnPencil = row.findViewById<ImageButton>(R.id.btnUnlockWeek)
            til.hint = KotiJapaWeeks.labelForIndex(index)
            et.setText(baseCounts[index].toString())
            et.isEnabled = false
            et.isFocusable = false
            btnPencil.visibility = View.GONE
            llWeekFields.addView(row)
        }
        tvDialogTotal.text = baseCounts.sum().toString()

        AlertDialog.Builder(this)
            .setTitle(record.name.ifBlank { record.regNo })
            .setView(dialogView)
            .setPositiveButton(android.R.string.ok) { d, _ -> d.dismiss() }
            .show()
    }

    private fun handlePostSaveSuccess(record: Record, isEdit: Boolean) {
        lifecycleScope.launch {
            val cfg = trackerConfigRepository.loadWhatsAppConfig()
            if (cfg.autoRedirectAfterSave && record.phone.isNotBlank()) {
                openWhatsAppForRecord(record, cfg, useListTemplate = false)
                return@launch
            }
            showSaveSuccessDialog(record, isEdit)
        }
    }

    private fun showSaveSuccessDialog(record: Record, isEdit: Boolean) {
        val message = if (isEdit) {
            getString(R.string.record_updated)
        } else {
            getString(R.string.record_added_success, record.regNo)
        }
        val builder = AlertDialog.Builder(this)
            .setTitle(R.string.success_title)
            .setMessage(message)
            .setPositiveButton(R.string.ok) { d, _ -> d.dismiss() }
        if (record.phone.isNotBlank()) {
            builder.setNeutralButton(R.string.share_on_whatsapp) { _, _ ->
                shareOnWhatsAppAfterSave(record)
            }
        }
        builder.show()
    }

    fun launchDialPad(phoneNo: String?) {
        try {
            startActivity(Intent(Intent.ACTION_DIAL, ("tel:$phoneNo").toUri()))
        } catch (e: ActivityNotFoundException) {
            LogUtils.logException(e)
        }
    }

    /** List row WhatsApp button — uses `message_template_list`. */
    fun launchDialPadWA(record: Record) {
        lifecycleScope.launch {
            val cfg = trackerConfigRepository.loadWhatsAppConfig()
            openWhatsAppForRecord(record, cfg, useListTemplate = true)
        }
    }

    private fun shareOnWhatsAppAfterSave(record: Record) {
        lifecycleScope.launch {
            val cfg = trackerConfigRepository.loadWhatsAppConfig()
            openWhatsAppForRecord(record, cfg, useListTemplate = false)
        }
    }

    private fun openWhatsAppForRecord(
        record: Record,
        cfg: JapaTrackerWhatsAppConfig,
        useListTemplate: Boolean
    ) {
        val digits = record.phone.filter { it.isDigit() }
        if (digits.isEmpty()) {
            Toast.makeText(this, R.string.whatsapp_phone_missing, Toast.LENGTH_SHORT).show()
            return
        }
        val phoneNumber = when {
            digits.length == 10 -> "91$digits"
            digits.startsWith("91") && digits.length >= 12 -> digits
            else -> digits
        }
        val template = if (useListTemplate) cfg.listMessageTemplate else cfg.messageTemplate
        val message = JapaTrackerWhatsAppConfig.formatMessage(template, record)
        try {
            val url = "https://wa.me/$phoneNumber?text=${Uri.encode(message)}"
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.whatsapp_not_installed, Toast.LENGTH_SHORT).show()
            LogUtils.logException(e)
        }
    }

    /**
     * User and Guest list: name, registration, and japa counts only.
     * A tap opens read-only details. Phone, call, and WhatsApp stay hidden.
     */
    private class ListOnlyRecordAdapter(
        private val onItemClick: (Record) -> Unit
    ) : RecyclerView.Adapter<ListOnlyRecordAdapter.ViewHolder>() {
        private var records: List<Record> = emptyList()

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvSlotNumber: TextView = view.findViewById(R.id.tvSlotNumber)
            val tvName: TextView = view.findViewById(R.id.tvName)
            val tvPhone: TextView = view.findViewById(R.id.tvPhone)
            val tvJapaCount: TextView = view.findViewById(R.id.tvJapaCount)
            val btnCallCard: View = view.findViewById(R.id.btnCallCard)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_record, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val record = records[position]
            holder.tvSlotNumber.text = record.slotNumber
            holder.tvName.text = record.name
            holder.tvPhone.text = ""
            holder.tvPhone.visibility = View.GONE
            holder.btnCallCard.visibility = View.GONE
            holder.tvJapaCount.text = holder.itemView.context.getString(
                R.string.japa_total_and_week,
                record.japaCount,
                record.currentWeekJapa
            )
            holder.itemView.setOnClickListener { onItemClick(record) }
        }

        override fun getItemCount(): Int = records.size

        fun updateData(newRecords: List<Record>) {
            records = newRecords
            notifyDataSetChanged()
        }
    }

    override fun onDestroy() {
        progressDialog?.dismiss()
        progressDialog = null
        super.onDestroy()
    }
}