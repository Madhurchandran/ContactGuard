package com.example.contactguard

import android.net.Uri
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.TelecomManager

class CallBlockerService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        // Extract raw phone number string
        val handle = callDetails.handle
        val rawNumber = handle?.schemeSpecificPart ?: ""

        if (rawNumber.isNotEmpty() && !isNumberInContacts(rawNumber)) {
            // Kill the call instantly before the device rings
            val response = CallResponse.Builder()
                .setDisallowCall(true)   // Disallow routing to the standard phone app
                .setRejectCall(true)     // Hang up on the caller
                .setSkipCallLog(false)   // Keep it visible in the missed call history
                .build()
            
            respondToCall(callDetails, response)
        } else {
            // Let saved contacts ring normally
            val response = CallResponse.Builder().build()
            respondToCall(callDetails, response)
        }
    }

    // Search the Android Contacts database for the incoming phone number
    private fun isNumberInContacts(phoneNumber: String): Boolean {
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI, 
            Uri.encode(phoneNumber)
        )
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
        
        contentResolver.query(uri, projection, null, null, null).use { cursor ->
            if (cursor != null && cursor.count > 0) {
                return true // Number matches a saved contact name
            }
        }
        return false // Number is unknown
    }
}
