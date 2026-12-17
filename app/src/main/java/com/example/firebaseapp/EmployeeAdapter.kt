package com.example.firebaseapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.firebaseapp.databinding.EmployeeItemBinding

class EmployeeAdapter(
    private val employeeList: ArrayList<EmployeeModel>,
    private val onItemClick: (EmployeeModel) -> Unit
) : RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder>() {

    class EmployeeViewHolder(
        val binding: EmployeeItemBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): EmployeeViewHolder {
        val binding = EmployeeItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return EmployeeViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: EmployeeViewHolder,
        position: Int
    ) {
        val employee = employeeList[position]

        holder.binding.tvName.text = employee.empName ?: "-"
        holder.binding.tvEmail.text = employee.empEmail ?: "-"

        holder.binding.imgLogo.setImageResource(R.drawable.photo)

        holder.itemView.setOnClickListener {
            onItemClick(employee)
        }
    }

    override fun getItemCount(): Int {
        return employeeList.size
    }

    fun updateData(newList: ArrayList<EmployeeModel>) {
        if (newList !== employeeList) {
            employeeList.clear()
            employeeList.addAll(newList)
        }

        notifyDataSetChanged()
    }
}
