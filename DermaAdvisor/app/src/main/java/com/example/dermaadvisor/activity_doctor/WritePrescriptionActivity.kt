package com.example.dermaadvisor.activity_doctor

import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.CaseRepository.prescribeCase
import com.example.dermaadvisor.adapters.PrescriptionAdapter
import com.example.dermaadvisor.databinding.ActivityWritePrescriptionBinding
import com.example.dermaadvisor.showDatePickerDialog
import com.example.dermaadvisor.showToast
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class WritePrescriptionActivity : AppCompatActivity() {
    private val binding by lazy { ActivityWritePrescriptionBinding.inflate(layoutInflater) }
    private var medicineList: ArrayList<String> = ArrayList()
    private var nextAppointment:String=""
    private var prescriptionAdapter: PrescriptionAdapter? = null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.apply {
            btnActivityBack.setOnClickListener { onBackPressed() }

            val cid = intent.getIntExtra("caseID", -1)

            medicineList = ArrayList()
            prescriptionAdapter = PrescriptionAdapter(medicineList) { position ->
                medicineList.removeAt(position)
                prescriptionAdapter!!.notifyItemRemoved(position)
                prescriptionAdapter!!.notifyItemRangeChanged(position, medicineList.size)

            }
            rvMedicine.adapter = prescriptionAdapter


            btnAdd.setOnClickListener {
                val medicine = etMedicineField.text.toString()
                val strength = etStrengthField.text.toString()
                val dosage = etDosageField.text.toString()
                val timePeriod = etTimePeriodField.text.toString()
                if (medicine.isNotBlank() || strength.isNotBlank() || dosage.isNotBlank() || timePeriod.isNotBlank()) {
                    if ("$medicine,$strength,$dosage,$timePeriod" !in medicineList) {
                        medicineList.add("$medicine,$strength,$dosage,$timePeriod")
                        prescriptionAdapter!!.notifyItemInserted(medicineList.size - 1)
                        showToast("Added")
                    } else {
                        showToast("Medicine Already exists in the list")
                    }
                } else {
                    showToast("Medicine can not be empty $medicine $strength")
                }
            }

            btnNextPrescription.setOnClickListener {
                showDatePickerDialog {
                    val dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd")
                    val parsedDate = LocalDate.parse(it, dateFormatter)

                    if(LocalDate.now().isBefore(parsedDate)){
                        btnNextPrescription.text = it
                        nextAppointment=it
                    }else{
                        showToast("Select Any Day After Today")
                    }
                }
            }

            btnPrescribe.setOnClickListener {
                val observation = etObvField.text.toString()
                if (observation.isNotBlank()) {
                    prescribeCase(cid,nextAppointment, observation, medicineList)
                } else {
                    showToast("Observation must not be empty")
                }
            }


        }
    }
}