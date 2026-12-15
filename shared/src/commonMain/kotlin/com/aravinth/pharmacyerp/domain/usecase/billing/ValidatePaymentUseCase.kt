package com.aravinth.pharmacyerp.domain.usecase.billing

import com.aravinth.pharmacyerp.domain.model.billing.PaymentMode
import com.aravinth.pharmacyerp.domain.model.billing.PaymentSplit
import com.aravinth.pharmacyerp.domain.model.billing.PaymentValidationResult

class ValidatePaymentUseCase {
    operator fun invoke(
        billTotal: Double,
        payments: List<PaymentSplit>,
        hasLinkedCustomer: Boolean = false,
        customerCurrentDue: Double = 0.0,
        customerCreditLimit: Double = 0.0,
        isPinOverrideVerified: Boolean = false
        ): Result<PaymentValidationResult> {

        val roundedBillTotal = billTotal.roundToPaise()

        if(roundedBillTotal <= 0.0) {
            return Result.failure(IllegalArgumentException("Bill total cannot be less than zero"))
        }

        if(payments.isEmpty()) {
            return Result.failure(IllegalArgumentException("At least one payment entry is required"))
        }

        for ((mode, amount, referenceId) in payments) {
            if(amount <= 0.0) {
                return Result.failure(IllegalArgumentException("The amount cannot be zero or negative"))
            }
            if((mode == PaymentMode.UPI || mode == PaymentMode.CARD) && referenceId.isNullOrBlank()) {
                    return Result.failure(IllegalArgumentException("Reference Id is must for UPI & Card payment mode"))
            }
        }

        //Khata (credit) checks:
        val khataAmount = payments.filter { it.mode == PaymentMode.KHATA }.sumOf { it.amount }.roundToPaise()
        if(khataAmount > 0.0) {
            if(!hasLinkedCustomer) {
                return Result.failure(IllegalArgumentException("The customer is not linked yet, so credit sale cannot be done"))
            }
            if(((customerCurrentDue + khataAmount).roundToPaise() > customerCreditLimit) && !isPinOverrideVerified) {
                return Result.failure(IllegalArgumentException("Customer credit limit exceeded. Manager/Owner PIN required"))
            }
        }

        val nonCashPaid = payments.filter { it.mode != PaymentMode.CASH}
            .sumOf { it.amount }.roundToPaise()
        if(nonCashPaid > roundedBillTotal) {
            return Result.failure(IllegalArgumentException("Non-cash payment cannot exceed bill total"))
        }

        val amountTendered = payments.sumOf { it.amount }.roundToPaise()
        if(amountTendered < roundedBillTotal) {
            return Result.failure(IllegalArgumentException("Paid amount is less than the bill total"))
        }

        val changeDue = (amountTendered - roundedBillTotal).coerceAtLeast(0.0).roundToPaise()
        val totalPaid = minOf(amountTendered, roundedBillTotal)


        return Result.success(
            PaymentValidationResult(
                totalPaid = totalPaid,
                changeDue = changeDue,
                amountTendered = amountTendered,
                khataAmount = khataAmount
            )
        )
    }
}

private fun Double.roundToPaise(): Double = kotlin.math.round(this * 100.0) / 100.0