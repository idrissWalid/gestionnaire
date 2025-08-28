package com.example.smslistener.data

data class PaymentRequest(
    val phone: String,
    val votes: Int = 1
)
