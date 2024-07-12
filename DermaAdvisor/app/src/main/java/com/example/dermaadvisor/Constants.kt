package com.example.dermaadvisor

import androidx.appcompat.app.AppCompatActivity

class Constants() : AppCompatActivity() {

    companion object {
        //----API URL --//
        val BASE_URL: String = "http://192.168.100.4:5000"

        //dev:192.168.0.25
        //library: 192.168.1.154
        //home: 192.168.100.4
        //student s1: 192.168.0.185

        //---- SPEECH TO TEXT RECOGNITION ID ----////
        const val RQ_SPEECH_REC = 102;

        ////----- CAPTURE IMAGE -----/////
        val REQUEST_IMAGE_CAPTURE = 1888
        val REQUEST_IMAGE_PICK = 1889
        val IMAGE_CROP = 101
        val REQUEST_CODE = 1
    }
}