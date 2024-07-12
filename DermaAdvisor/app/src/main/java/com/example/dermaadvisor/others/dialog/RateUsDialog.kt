package com.example.dermaadvisor.others.dialog

import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.animation.AnimationUtils
import androidx.fragment.app.DialogFragment
import com.example.dermaadvisor.R
import com.example.dermaadvisor.databinding.RateUsDialogBinding

class RateUsDialog:DialogFragment() {
    private var binding:RateUsDialogBinding?=null


    companion object{
        private var titleTxt: String? = null
        private var msgTxt: String? = null
        private var callback: ((Int,Boolean) -> Unit?)? =null
        @JvmStatic
        fun getInstance(
            titleTxt:String="",
            msgTxt:String="",
            callback: (Int,Boolean) -> Unit
        ):RateUsDialog{
            this.titleTxt=titleTxt
            this.msgTxt=msgTxt
            this.callback=callback
            return RateUsDialog()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = RateUsDialogBinding.inflate(LayoutInflater.from(context),container,false)
        //isCancelable=false
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.run {
            tvDialogLabel.text=titleTxt
            tvDialogText.text=msgTxt

            iv1Star.setOnClickListener {
                val jumpAnim=AnimationUtils.loadAnimation(context, R.anim.jump)
                iv1Star.startAnimation(jumpAnim)
                iv1Star.setImageResource(R.drawable.ic_filled_star)
                Handler().postDelayed({
                    callback?.invoke(1,true)
                    dismiss()
                }, 1000)
            }
            iv2Star.setOnClickListener {
                val jumpAnim=AnimationUtils.loadAnimation(context, R.anim.jump)
                iv2Star.startAnimation(jumpAnim)
                iv1Star.setImageResource(R.drawable.ic_filled_star)
                iv2Star.setImageResource(R.drawable.ic_filled_star)
                Handler().postDelayed({
                    callback?.invoke(2,true)
                    dismiss()
                }, 1000)
            }
            iv3Star.setOnClickListener {
                val jumpAnim=AnimationUtils.loadAnimation(context, R.anim.jump)
                iv3Star.startAnimation(jumpAnim)
                iv1Star.setImageResource(R.drawable.ic_filled_star)
                iv2Star.setImageResource(R.drawable.ic_filled_star)
                iv3Star.setImageResource(R.drawable.ic_filled_star)
                Handler().postDelayed({
                    callback?.invoke(3,true)
                    dismiss()
                }, 1000)
            }
            iv4Star.setOnClickListener {
                val jumpAnim=AnimationUtils.loadAnimation(context, R.anim.jump)
                iv4Star.startAnimation(jumpAnim)
                iv1Star.setImageResource(R.drawable.ic_filled_star)
                iv2Star.setImageResource(R.drawable.ic_filled_star)
                iv3Star.setImageResource(R.drawable.ic_filled_star)
                iv4Star.setImageResource(R.drawable.ic_filled_star)
                Handler().postDelayed({
                    callback?.invoke(4,true)
                    dismiss()
                }, 1000)
            }
            iv5Star.setOnClickListener {
                val jumpAnim=AnimationUtils.loadAnimation(context, R.anim.jump)
                iv5Star.startAnimation(jumpAnim)
                iv1Star.setImageResource(R.drawable.ic_filled_star)
                iv2Star.setImageResource(R.drawable.ic_filled_star)
                iv3Star.setImageResource(R.drawable.ic_filled_star)
                iv4Star.setImageResource(R.drawable.ic_filled_star)
                iv5Star.setImageResource(R.drawable.ic_filled_star)
                Handler().postDelayed({
                    callback?.invoke(5,true)
                    dismiss()
                }, 1000)
            }
            btnCancel.setOnClickListener {
                callback?.invoke(0,false)
                dismiss()
            }
        }
    }
}