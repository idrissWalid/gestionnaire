package com.example.smslistener.network

import com.example.smslistener.data.PaymentRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("/api/payments")
    suspend fun sendPayment(@Body paymentRequest: PaymentRequest): Response<Unit>
}
