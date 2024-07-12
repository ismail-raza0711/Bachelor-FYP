package com.example.dermaadvisor.activity

import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.CaseRXRepository.getPrescription
import com.example.dermaadvisor.adapters.PrescriptionAdapter
import com.example.dermaadvisor.databinding.ActivityPrescriptionBinding

class PrescriptionActivity : AppCompatActivity() {
    private val binding by lazy { ActivityPrescriptionBinding.inflate(layoutInflater) }


    private var medicineList: ArrayList<String> = ArrayList()
    private var prescriptionAdapter: PrescriptionAdapter? = null


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        val caseID = intent.getIntExtra("caseID", -1)

        binding.apply {

            getPrescription(caseID) { prescription ->
                //val rxID = prescription["id"]
                //val isReviewed = prescription["is_reviewed"]

                tvDName.text = prescription["disease_name"].toString()
                tvObv.text = prescription["observation"].toString()

                /*val nextAppointmentDate = prescription["next_appointment"].toString()
                val dateFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss z")
                val parsedDate =
                    ZonedDateTime.parse(nextAppointmentDate, dateFormatter).toLocalDate()

                if (parsedDate.isEqual(LocalDate.now()) || parsedDate.isAfter(LocalDate.now())) {
                    btnReviewRX.visibility = View.VISIBLE
                }
                btnReviewRX.setOnClickListener {

                }

                tvNextAppointment.text =
                    "Next Appointment: ${nextAppointmentDate.replace(" 00:00:00 GMT", "")}"
                */
                medicineList = ArrayList()
                if (prescription["drugs"].toString().contains(":")) {
                    val drugList = prescription["drugs"].toString().split(":")
                    medicineList = drugList as ArrayList<String>
                    prescriptionAdapter = PrescriptionAdapter(medicineList, true) {}
                    rvMedicine.adapter = prescriptionAdapter
                } else {
                    val drugList: ArrayList<String> = ArrayList()
                    drugList.add(prescription["drugs"].toString())
                    medicineList = drugList as ArrayList<String>
                    prescriptionAdapter = PrescriptionAdapter(medicineList, true) {}
                    rvMedicine.adapter = prescriptionAdapter
                }
            }


        }
    }
}