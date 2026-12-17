package com.example.firebaseapp

import org.valiktor.validate
import org.valiktor.functions.hasSize
import org.valiktor.functions.isEmail
import org.valiktor.functions.isBetween
import org.valiktor.functions.hasDigits

data class EmployeeModel(
    val empID: String? = null,
    val empName: String? = null,
    val empEmail: String? = null,
    val empAge: Int? = null,
    val empSalary: Long? = null
) {
    init {
        validate(this) {
            validate(EmployeeModel::empName)
                .hasSize(min = 3, max = 30)

            validate(EmployeeModel::empEmail)
                .isEmail()

            validate(EmployeeModel::empAge)
                .isBetween(start = 17, end = 55)

            validate(EmployeeModel::empSalary)
                .hasDigits(min = 6, max = 10)
        }
    }
}