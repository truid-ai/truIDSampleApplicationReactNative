package com.truidsampleapplication

import com.facebook.react.ReactActivity
import com.facebook.react.ReactActivityDelegate
import com.facebook.react.defaults.DefaultNewArchitectureEntryPoint.fabricEnabled
import com.facebook.react.defaults.DefaultReactActivityDelegate
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.truid.android.TruID
import org.json.JSONObject
import android.util.Log
import com.truid.android.AuthenticateWithTruID
import com.truid.android.vision.FingerprintOptions
import com.truid.android.vision.FingersToScan

class MainActivity : ReactActivity() {

    /**
     * Returns the name of the main component registered from JavaScript. This is used to schedule
     * rendering of the component.
     */
    override fun getMainComponentName(): String = "truIDSampleApplication"


    private fun generateToken(
        apiKey: String,
        onSuccess: ((token: String) -> Unit),
        onError: ((error: String) -> Unit)
    ) {
        val defaultErrorMessage = "Error while generating token."

        AndroidNetworking.post("https://staging-api.truid.ai/generate-token/")
            .addHeaders("Authorization", "Api-Key $apiKey")
            .setTag("get-token")
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    val token = response?.getString("token")

                    if (token == null) onError(defaultErrorMessage)
                    else {
                        Log.i(TruID.LOG_TAG, "API Token: $token")
                        onSuccess(token)
                    }
                }

                override fun onError(anError: ANError?) {
                    onError(anError?.errorBody ?: defaultErrorMessage)
                }
            })
    }


    

    fun runTruID(cb: (AuthenticateWithTruID.Output) -> Unit) {

       val authenticateUser = registerForActivityResult(AuthenticateWithTruID()) { result ->

        //result.errror is a String that contains error messages if any error occurs while the SDK is running. some of the error messages are:
        //'Error while creating session'
        //'Configuration not found while creating session'
        //'Api not initialized'
        //getting verification data here

        cb(result)
    }

        generateToken( //calling the function created in the previous step
            apiKey = "<API Key goes here>",
            onSuccess = { token ->
                //setting theme color here
                TruID.setThemeColor(96, 22, 235)
                TruID.setPassedColor(21, 255, 161)
                TruID.setFailedColor(249, 78, 78)
                TruID.setAPILink("https://staging-api.truid.ai")  // or use URL of on premise server
                //passing token and configuring what steps to run here
                authenticateUser.launch(
                    AuthenticateWithTruID.Input(
                        token = token,
                        enableFaceLiveness = false,
                        enableOnDeviceLiveness = false,
                        enableDocumentCapture = false,
                        enableExtractData = false,
                        enableDocumentAuthenticity = false,
                        enableDocumentBacksideCapture = false,
                        enableIDtoSelfieMatching = false,
                        enableVerisysVerification = false,
                        enableFingerSelection = false,
                        enableFingerprintCapture = true,
                        enablePersonalInformationVerification = false,
                        enableMobileNumberVerification = false,
                        enableUndertaking = false,
                        enableAccountOptions = false,
                        enableAgentVerification = false,
                        displayHelpScreens = true,
                        fingerprintOptions = FingerprintOptions(
                            fingersToScan = FingersToScan.LEFT_4_Right_4,
                            minimumNIST = 40,
                            displayFingerprintResults = false
                        ),
                        enableReportScreen = true,
                        disableLocationCapture = false,
                    )
                )

            },
            onError = { _ ->
            }
        )
    }

    /**
     * Returns the instance of the [ReactActivityDelegate]. We use [DefaultReactActivityDelegate]
     * which allows you to enable New Architecture with a single boolean flags [fabricEnabled]
     */
    override fun createReactActivityDelegate(): ReactActivityDelegate =
        DefaultReactActivityDelegate(this, mainComponentName, fabricEnabled)
}
