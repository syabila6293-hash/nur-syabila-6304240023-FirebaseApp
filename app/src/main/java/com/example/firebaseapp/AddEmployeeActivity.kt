package com.example.firebaseapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.firebaseapp.databinding.ActivityAddEmployeeBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import org.valiktor.ConstraintViolationException
import org.valiktor.functions.hasSize
import org.valiktor.functions.isBetween
import org.valiktor.functions.isEmail
import org.valiktor.functions.isNotBlank
import org.valiktor.i18n.mapToMessage
import org.valiktor.validate
import java.util.Locale

data class EmployeeInput(
    val empName: String,
    val empEmail: String,
    val empAge: Int,
    val empSalary: Long
)

class AddEmployeeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEmployeeBinding
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddEmployeeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbRef = FirebaseDatabase.getInstance(
            "https://androidfirebaseapp-69e7b-default-rtdb.firebaseio.com/"
        ).getReference("Employees")

        binding.btnSave.setOnClickListener {
            saveEmployeeData()
        }
    }

    private fun saveEmployeeData() {
        val empName = binding.etName.text.toString().trim()
        val empEmail = binding.etEmail.text.toString().trim()
        val empAge = binding.etAge.text.toString().trim()
        val empSalary = binding.etSalary.text.toString().trim()

        // Menghapus pesan error sebelumnya
        binding.etName.error = null
        binding.etEmail.error = null
        binding.etAge.error = null
        binding.etSalary.error = null

        // Memeriksa input kosong
        if (empName.isEmpty()) {
            binding.etName.error = "Nama tidak boleh kosong!"
            return
        }

        if (empEmail.isEmpty()) {
            binding.etEmail.error = "Email tidak boleh kosong!"
            return
        }

        if (empAge.isEmpty()) {
            binding.etAge.error = "Umur tidak boleh kosong!"
            return
        }

        if (empSalary.isEmpty()) {
            binding.etSalary.error = "Pendapatan tidak boleh kosong!"
            return
        }

        // Mengubah input angka
        val intAge = empAge.toIntOrNull()
        val longSalary = empSalary.toLongOrNull()

        if (intAge == null) {
            binding.etAge.error = "Umur harus berupa angka!"
            return
        }

        if (longSalary == null) {
            binding.etSalary.error = "Pendapatan harus berupa angka!"
            return
        }

        val input = EmployeeInput(
            empName,
            empEmail,
            intAge,
            longSalary
        )

        // Validasi menggunakan Valiktor
        try {
            validate(input) {
                validate(EmployeeInput::empName)
                    .isNotBlank()
                    .hasSize(min = 3, max = 30)

                validate(EmployeeInput::empEmail)
                    .isNotBlank()
                    .isEmail()

                validate(EmployeeInput::empAge)
                    .isBetween(17, 55)

                validate(EmployeeInput::empSalary)
                    .isBetween(100000L, 9999999999L)
            }

        } catch (exception: ConstraintViolationException) {

            // Mengubah pesan validasi menjadi Bahasa Indonesia
            val messages = exception.constraintViolations.mapToMessage(
                baseName = "messages",
                locale = Locale("id")
            )

            for (message in messages) {
                when (message.property) {
                    "empName" -> binding.etName.error = message.message
                    "empEmail" -> binding.etEmail.error = message.message
                    "empAge" -> binding.etAge.error = message.message
                    "empSalary" -> binding.etSalary.error = message.message
                }
            }

            return
        }

        // Menyimpan data ke Firebase
        val empID = dbRef.push().key ?: return

        val employee = EmployeeModel(
            empID,
            empName,
            empEmail,
            intAge,
            longSalary
        )

        dbRef.child(empID).setValue(employee)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Data berhasil disimpan!",
                    Toast.LENGTH_SHORT
                ).show()

                binding.etName.text.clear()
                binding.etEmail.text.clear()
                binding.etAge.text.clear()
                binding.etSalary.text.clear()

                finish()
            }
            .addOnFailureListener { err ->
                Toast.makeText(
                    this,
                    "Gagal menyimpan data: ${err.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
