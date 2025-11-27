package com.nativetruidsdk

import android.content.Context
import android.content.SharedPreferences
import com.nativetruidsdk.NativeTruidSDKSpec
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.WritableMap
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.truidsampleapplication.MainActivity
import android.util.Log



class NativeTruidSDKModule(reactContext: ReactApplicationContext) :
    NativeTruidSDKSpec(reactContext) {

      private val currentActivity = reactContext.currentActivity
    
    
    override fun getName() = NAME

    override fun launchTruID(promise: Promise){
      Log.d("truidNativeSDK", "launching truid sdk")
        if(currentActivity == null){
          Log.d("truidNativeSDK", "no current activity")
          promise.reject("no current activity", "no current activity")
        }
        else{
          
            (currentActivity as MainActivity).runTruID { result ->

              val res = Arguments.createMap()
              res.putString("sessionID", result.sessionID)
              res.putBoolean("status", result.verificationStatus)
              res.putString("error", result.error)
              promise.resolve(res)
              
             }
          
          
        }
        
    }

    companion object {
        const val NAME = "NativeTruidSDK"
    }
}