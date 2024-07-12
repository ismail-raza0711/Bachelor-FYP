package com.example.dermaadvisor.utils

import android.content.Context
import android.content.SharedPreferences

//Initialising shared preferences
private var  AppSettings: SharedPreferences?=null
// Setting PrefrenceName
private const val APP_SETTINGS="app_settings"
///////////
const val USER_ID="user_id"
//////////
const val USER_ROLE="user_role"
////////
const val IS_ONLINE="is_online"

fun Context.initAppSettings(){
    if(AppSettings==null){
        AppSettings=getSharedPreferences(APP_SETTINGS, Context.MODE_PRIVATE)
    }
}
private fun getEditor(): SharedPreferences.Editor?{
    return AppSettings?.edit()
}
//STRING
fun setAppSettings(key:String,value:String){
    getEditor()?.putString(key,value)?.apply()
}
fun getAppSettings(key:String,defaultValue:String=""): String {
    return AppSettings?.getString(key,defaultValue)?:defaultValue
}
//INTEGER
fun setAppSettings(key:String,value:Int){
    getEditor()?.putInt(key,value)?.apply()
}
fun getAppSettings(key:String,defaultValue:Int=-1): Int {
    return AppSettings?.getInt(key,defaultValue)?:defaultValue
}
//BOOLEAN
fun setAppSettings(key:String,value:Boolean){
    getEditor()?.putBoolean(key,value)?.apply()
}
fun getAppSettings(key: String,defaultValue: Boolean):Boolean{
    return AppSettings?.getBoolean(key,defaultValue)?:defaultValue
}