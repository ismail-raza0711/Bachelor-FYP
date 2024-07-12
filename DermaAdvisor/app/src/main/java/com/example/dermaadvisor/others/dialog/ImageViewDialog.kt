package com.example.dermaadvisor.others.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.DialogFragment
import com.example.dermaadvisor.databinding.DialogImageViewBinding
import com.squareup.picasso.Picasso


class ImageViewDialog : DialogFragment() {

    private var binding: DialogImageViewBinding? = null

    companion object {
        private var imgUrl: String? = null
        private var callback: ((Boolean) -> Unit)? = null


        @JvmStatic
        fun getInstance(
            imgUrl: String,
            callback: (Boolean) -> Unit
        ): ImageViewDialog {
            this.imgUrl = imgUrl
            this.callback = callback
            return ImageViewDialog()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DialogImageViewBinding.inflate(LayoutInflater.from(context), container, false)
        //isCancelable=false
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.run {
            Picasso.get()
                .load(imgUrl)
                .into(binding!!.imageView)


            btnCancel.setOnClickListener {
                dismiss()
            }
        }
    }
}