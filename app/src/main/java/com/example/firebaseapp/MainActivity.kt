package com.example.firebaseapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.firebaseapp.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var employeeAdapter: EmployeeAdapter
    private val employeeList = ArrayList<EmployeeModel>()

    private val databaseReference =
        FirebaseDatabase.getInstance(
            "https://androidfirebaseapp-69e7b-default-rtdb.firebaseio.com/"
        ).getReference("Employees")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        employeeAdapter = EmployeeAdapter(employeeList) { employee ->
            showEmployeeDetail(employee)
        }

        binding.rvEmployee.layoutManager = LinearLayoutManager(this)
        binding.rvEmployee.adapter = employeeAdapter

        binding.btnAddUser.setOnClickListener {
            val intent = Intent(this, AddEmployeeActivity::class.java)
            startActivity(intent)
        }

        binding.swipeRefresh.setOnRefreshListener {
            loadEmployees()
        }
    }

    override fun onResume() {
        super.onResume()
        loadEmployees()
    }

    private fun loadEmployees() {
        binding.progressBar.visibility = View.VISIBLE

        databaseReference.addListenerForSingleValueEvent(
            object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    employeeList.clear()

                    for (data in snapshot.children) {
                        val employee =
                            data.getValue(EmployeeModel::class.java)

                        if (employee != null) {
                            employeeList.add(employee)
                        }
                    }

                    employeeAdapter.updateData(employeeList)

                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                }

                override fun onCancelled(error: DatabaseError) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false

                    Toast.makeText(
                        this@MainActivity,
                        "Gagal mengambil data: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    private fun showEmployeeDetail(employee: EmployeeModel) {
        AlertDialog.Builder(this)
            .setTitle("Detail Data Pegawai")
            .setMessage(
                "ID Pegawai: ${employee.empID}\n\n" +
                        "Nama: ${employee.empName}\n\n" +
                        "Email: ${employee.empEmail}\n\n" +
                        "Umur: ${employee.empAge} tahun\n\n" +
                        "Pendapatan: Rp ${employee.empSalary}"
            )
            .setPositiveButton("Edit") { _, _ ->
                showEditDialog(employee)
            }
            .setNegativeButton("Tutup", null)
            .setNeutralButton("Hapus") { _, _ ->
                confirmDeleteEmployee(employee)
            }
            .show()
    }

    private fun confirmDeleteEmployee(employee: EmployeeModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data Pegawai")
            .setMessage(
                "Apakah kamu yakin ingin menghapus data ${employee.empName}?"
            )
            .setPositiveButton("Ya, Hapus") { _, _ ->
                deleteEmployee(employee)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteEmployee(employee: EmployeeModel) {
        val empID = employee.empID

        if (empID.isNullOrEmpty()) {
            Toast.makeText(
                this,
                "ID pegawai tidak ditemukan!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        databaseReference.child(empID)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Data pegawai berhasil dihapus!",
                    Toast.LENGTH_SHORT
                ).show()

                loadEmployees()
            }
            .addOnFailureListener { error ->
                Toast.makeText(
                    this,
                    "Gagal menghapus data: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun showEditDialog(employee: EmployeeModel) {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
        }

        val etName = EditText(this).apply {
            hint = "Nama pegawai"
            setText(employee.empName)
        }

        val etEmail = EditText(this).apply {
            hint = "Email pegawai"
            setText(employee.empEmail)
            inputType =
                android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }

        val etAge = EditText(this).apply {
            hint = "Umur"
            setText(employee.empAge?.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }

        val etSalary = EditText(this).apply {
            hint = "Pendapatan"
            setText(employee.empSalary?.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }

        layout.addView(etName)
        layout.addView(etEmail)
        layout.addView(etAge)
        layout.addView(etSalary)

        AlertDialog.Builder(this)
            .setTitle("Edit Data Pegawai")
            .setView(layout)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()
            .apply {
                setOnShowListener {
                    getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {

                            val name = etName.text.toString().trim()
                            val email = etEmail.text.toString().trim()
                            val age = etAge.text.toString().trim()
                            val salary = etSalary.text.toString().trim()

                            if (name.isEmpty() || email.isEmpty() ||
                                age.isEmpty() || salary.isEmpty()) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Semua data harus diisi!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@setOnClickListener
                            }

                            if (!android.util.Patterns.EMAIL_ADDRESS
                                    .matcher(email).matches()) {
                                etEmail.error = "Email tidak valid!"
                                return@setOnClickListener
                            }

                            val intAge = age.toIntOrNull()
                            val longSalary = salary.toLongOrNull()

                            if (intAge == null || longSalary == null ||
                                intAge <= 0 || longSalary < 0) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Umur atau pendapatan tidak valid!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@setOnClickListener
                            }

                            val empID = employee.empID

                            if (empID.isNullOrEmpty()) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "ID pegawai tidak ditemukan!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@setOnClickListener
                            }

                            val updatedEmployee = EmployeeModel(
                                empID,
                                name,
                                email,
                                intAge,
                                longSalary
                            )

                            databaseReference.child(empID)
                                .setValue(updatedEmployee)
                                .addOnSuccessListener {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Data berhasil diperbarui!",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    dismiss()
                                    loadEmployees()
                                }
                                .addOnFailureListener { error ->
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Gagal memperbarui data: ${error.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                }
            }
            .show()
    }
}
