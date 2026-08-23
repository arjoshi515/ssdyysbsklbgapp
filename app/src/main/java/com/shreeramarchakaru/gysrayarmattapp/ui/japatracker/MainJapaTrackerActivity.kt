package com.shreeramarchakaru.gysrayarmattapp.ui.japatracker

import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.json.JSONObject
import androidx.core.net.toUri
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import com.google.android.material.textfield.MaterialAutoCompleteTextView

class MainJapaTrackerActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecordAdapter
    private lateinit var searchEditText: EditText
    private lateinit var tvTotalJapaCount: TextView
    private lateinit var tvTotalRecords: TextView
    private var progressDialog: AlertDialog? = null
    private lateinit var tvEmpty: TextView

    // Master copy of everything loaded from the sheet, used for local search.
    private val allRecords = mutableListOf<Record>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_japa_tracker_main)
        com.shreeramarchakaru.gysrayarmattapp.utils.AnalyticsHelper.logScreen(
            this, "JapaTracker", this::class.java.name
        )

        recyclerView = findViewById(R.id.recyclerView)
        searchEditText = findViewById(R.id.etSearch)
        tvTotalJapaCount = findViewById(R.id.tvTotalJapaCount)
        tvTotalRecords = findViewById(R.id.tvTotalRecords)
        tvEmpty = findViewById(R.id.tvEmpty)
        val btnFilter = findViewById<ImageButton>(R.id.btnFilter)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)

        adapter = RecordAdapter(
            mutableListOf(),
            { record -> showRecordDialog(record) },
            { phoneNo, name -> launchDialPadWA(phoneNo, name) },
            { phoneNo -> launchDialPad(phoneNo) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadAllRecords()

        btnFilter.setOnClickListener { showFilterMenu(btnFilter) }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                performSearch(s.toString())
            }
        })

        fabAdd.setOnClickListener { showRecordDialog(null) }
    }

    private fun updateStatusCard(records: List<Record>) {
        val totalJapa = records.sumOf { it.japaCount }
        tvTotalJapaCount.text = "$totalJapa"
        tvTotalRecords.text = "${records.size}"
    }

    private fun showProgressDialog() {
        if (progressDialog == null) {
            val view = LayoutInflater.from(this).inflate(R.layout.dialog_progress, null)
            progressDialog = AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .create().apply {
                    // Remove default dialog window background to keep rounded corners clean
                    window?.setBackgroundDrawableResource(android.R.color.transparent)
                }
        }
// Ensure activity is active before showing to prevent window leak crashes
        if (!isFinishing && !isDestroyed && progressDialog?.isShowing != true) {
            progressDialog?.show()
        }
    }

    private fun hideProgressDialog() {

        if (progressDialog?.isShowing == true) {
            progressDialog?.dismiss()
        }
    }

    /** Call after data is set on the adapter to toggle the "No data found" state. */
    private fun renderList(list: List<Record>) {
        adapter.updateData(list)
        updateStatusCard(list)
        if (list.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
        }
    }

    /** Popup with quick filter/sort options based on Japa Count, applied over all loaded records. */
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
        ApiClient.getAll(object : ApiClient.Callback {
            override fun onResult(success: Boolean, data: JSONObject?, error: String?) {
                runOnUiThread {
                    hideProgressDialog()
                    if (success && data != null) {
                        val list = ApiClient.parseRecords(data)
                        allRecords.clear()
                        allRecords.addAll(list)
                        renderList(allRecords)
                    } else {
                        renderList(emptyList())
                        Toast.makeText(
                            this@MainJapaTrackerActivity,
                            "Failed to load: $error",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        })
    }

    /** Local search first (slotNumber / name / phone). Falls back to the API if nothing matches. */
    private fun performSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            renderList(allRecords)
            return
        }

        val localMatches = allRecords.filter {
            it.slotNumber.contains(trimmed, ignoreCase = true) ||
                    it.name.contains(trimmed, ignoreCase = true) ||
                    it.phone.contains(trimmed, ignoreCase = true)
        }

        if (localMatches.isNotEmpty()) {
            renderList(localMatches)
        } else {
            showProgressDialog()
            ApiClient.search(trimmed, object : ApiClient.Callback {
                override fun onResult(success: Boolean, data: JSONObject?, error: String?) {
                    runOnUiThread {
                        hideProgressDialog()
                        val list =
                            if (success && data != null) ApiClient.parseRecords(data) else emptyList()
                        renderList(list)
                    }
                }
            })
        }
    }

    /** Shared dialog used for both adding a new record and editing an existing one. */
    private fun showRecordDialog(record: Record?) {
        val isEdit = record != null
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_record, null)

        val etSlotNumber = dialogView.findViewById<EditText>(R.id.etSlotNumber)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etPhone = dialogView.findViewById<EditText>(R.id.etPhone)
        val etAge = dialogView.findViewById<EditText>(R.id.etAge)
        val actvSlotTime = dialogView.findViewById<MaterialAutoCompleteTextView>(R.id.actvSlotTime)
        val etJapaCount = dialogView.findViewById<EditText>(R.id.etJapaCount)
        val timeSlots = resources.getStringArray(R.array.time_slots)

        // Create adapter for the dropdown
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            timeSlots
        )

        // Attach adapter to the MaterialAutoCompleteTextView
        actvSlotTime.setAdapter(adapter)

        // Get selected value when needed
        val selectedSlot = actvSlotTime.text.toString()
        // Mobile number is never editable.


        if (isEdit) {
            etSlotNumber.setText(record!!.slotNumber)
            etSlotNumber.isEnabled = false
            etName.setText(record.name)
            etPhone.setText(record.phone)
            etPhone.isEnabled = false
            etAge.setText(record.age)
            actvSlotTime.setText(record.slotTime)
            etJapaCount.setText(record.japaCount.toString())
        } else {
            etSlotNumber.visibility = View.GONE
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (isEdit) "Edit Record" else "Add Record")
            .setView(dialogView)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .create()

        // Overriding the positive button click so the dialog doesn't auto-dismiss on error.
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val json = JSONObject()
//                json.put("Date", etDate.text.toString())
                json.put("Name", etName.text.toString())
                json.put("Phone number", etPhone.text.toString())
                json.put("Age", etAge.text.toString())
                json.put("Slot Time", actvSlotTime.text.toString())
                json.put("JapaCount", etJapaCount.text.toString().toIntOrNull() ?: 0)

                if (isEdit) {
                    json.put("action", "update")
                    json.put("rowNumber", record!!.rowNumber)
                    json.put("Slot Number", record.slotNumber)

                    showProgressDialog()
                    ApiClient.update(json, object : ApiClient.Callback {
                        override fun onResult(success: Boolean, data: JSONObject?, error: String?) {
                            runOnUiThread {
                                hideProgressDialog()
                                if (success) {
                                    Toast.makeText(
                                        this@MainJapaTrackerActivity,
                                        "Record updated",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    dialog.dismiss()
                                    loadAllRecords()
                                } else {
                                    Toast.makeText(
                                        this@MainJapaTrackerActivity,
                                        "Update failed: $error",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    })
                } else {
                    showProgressDialog()
                    ApiClient.insert(json, object : ApiClient.Callback {
                        override fun onResult(success: Boolean, data: JSONObject?, error: String?) {
                            runOnUiThread {
                                hideProgressDialog()
                                if (success && data != null) {
                                    dialog.dismiss()
                                    showSuccessDialog(data.optString("slotNumber", ""))
                                    loadAllRecords()
                                } else {
                                    Toast.makeText(
                                        this@MainJapaTrackerActivity,
                                        "Insert failed: $error",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    })
                }
            }
        }

        dialog.show()
    }

    private fun showSuccessDialog(slotNumber: String) {
        AlertDialog.Builder(this)
            .setTitle("Success")
            .setMessage("Record added successfully.\nSlot Number: $slotNumber")
            .setPositiveButton("OK") { d, _ -> d.dismiss() }
            .show()
    }

    fun launchDialPad(phoneNo: String?) {
        try {
            LogUtils.logE("", "phoneNo : $phoneNo")
            startActivity(Intent(Intent.ACTION_DIAL, ("tel:$phoneNo").toUri()))
        } catch (e: ActivityNotFoundException) {
            LogUtils.logException(e)
        }
    }

    fun launchDialPadWA(phoneNo: String?,name: String?) {
        try {


            val phoneNumber = "91$phoneNo"
            val message = "Hello! $name \n We’re excited to announce the launch of the Gayatri Japa app. Please install it and start using it.\nThank you! \n Shri Gayatri Yuva Sangh \nRaghavendra Swami Matha , Jewargi Colony, Kalaburagi\n \n https://drive.google.com/file/d/1vEvmyxz3r5-roPr0lYHQPXhBTjx5B3rL/view?usp=sharing \n\n In play Store Coming soon\n\n https://play.google.com/store/apps/details?id=com.shreeramarchakaru.gysrayarmattapp \n\n For guidance on how to use the app, please check the document \n\n https://drive.google.com/file/d/17q6bqnIm3df3H5WfxYjB0xYObm9dVv21/view?usp=sharing"

            val url = "https://wa.me/$phoneNumber?text=${Uri.encode(message)}"

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(
                    this,
                    "WhatsApp is not installed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: ActivityNotFoundException) {
            LogUtils.logException(e)
        }
    }

    override fun onDestroy() {
        progressDialog?.dismiss()
        progressDialog = null
        super.onDestroy()
    }
}