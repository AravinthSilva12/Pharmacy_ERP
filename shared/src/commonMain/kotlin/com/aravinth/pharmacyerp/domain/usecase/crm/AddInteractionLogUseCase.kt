package com.aravinth.pharmacyerp.domain.usecase.crm

import com.aravinth.pharmacyerp.domain.model.crm.InteractionLog
import com.aravinth.pharmacyerp.domain.repository.crm.CrmRepository

class AddInteractionLogUseCase(private val crmRepository: CrmRepository) {

    suspend operator fun invoke(log: InteractionLog): Result<Long> {
           if(log.customerId <= 0L) {
               return Result.failure(IllegalArgumentException("Customer Id cannot be zero or negative"))
           }

           if(log.message.isBlank()) {
               return Result.failure(IllegalArgumentException("Message cannot be empty"))
           }

          if(crmRepository.getCustomerById(log.customerId) == null) {
              return Result.failure(IllegalArgumentException("Customer does not exist"))
          }

        val sanitizedInteractionLog = log.copy(
                message = log.message.trim()
        )

        return runCatching {
            crmRepository.addInteractionLog(sanitizedInteractionLog)
        }
    }
}