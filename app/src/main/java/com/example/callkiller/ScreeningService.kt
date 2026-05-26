package com.example.callkiller

import android.net.Uri
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log

class ScreeningService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        val rawNumber = callDetails.handle?.schemeSpecificPart ?: ""
        val phoneNumber = rawNumber.replace(Regex("[^0-9]"), "")
        
        Log.d("ContactGuardDebug", "Screening call from: $phoneNumber")

        if (phoneNumber.isEmpty()) {
            blockCall(callDetails)
            return
        }

        if (isNumberInContacts(phoneNumber)) {
            Log.d("ContactGuardDebug", "Known contact, allowing call.")
            respondToCall(callDetails, CallResponse.Builder().setDisallowCall(false).build())
        } else {
            Log.d("ContactGuardDebug", "Unknown number, blocking.")
            blockCall(callDetails)
        }
    }

    private fun blockCall(callDetails: Call.Details) {
        Log.d("ContactGuardDebug", "Blocking call and silencing ringer.")
        respondToCall(callDetails, CallResponse.Builder()
            .setDisallowCall(true)
            .setRejectCall(true)
            .setSilenceCall(true) // Silences ringtone/vibration
            .setSkipCallLog(true)
            .build())
    }

    private fun isNumberInContacts(phoneNumber: String): Boolean {
        val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
        
        return try {
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                cursor.moveToFirst()
            } ?: false
        } catch (e: Exception) {
            Log.e("ContactGuardDebug", "Permission or DB error: ${e.message}")
            false
        }
    }
}