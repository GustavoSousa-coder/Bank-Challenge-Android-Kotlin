
package com.example.bankchellengemobileapp.ui.common

import androidx.lifecycle.ViewModel
import com.example.bankchellengemobileapp.data.demo.DemoBankRepository
import com.example.bankchellengemobileapp.data.demo.DemoOperationResult
import com.example.bankchellengemobileapp.data.enums.CardStatus
import com.example.bankchellengemobileapp.data.enums.KeyType
import com.example.bankchellengemobileapp.data.enums.TransactionMethod
import kotlinx.coroutines.flow.StateFlow
import java.math.BigDecimal

class DemoBankViewModel : ViewModel() {

    val uiState = DemoBankRepository.state

    fun makePayment(
        amount: BigDecimal,
        recipientKey: String,
        method: TransactionMethod,
        cardId: String? = null
    ): DemoOperationResult {
        return DemoBankRepository.makePayment(
            amount = amount,
            recipientKey = recipientKey,
            method = method,
            cardId = cardId
        )
    }

    fun addPixKey(
        keyType: KeyType,
        keyValue: String
    ): DemoOperationResult {
        return DemoBankRepository.addPixKey(keyType, keyValue)
    }

    fun removePixKey(keyId: String): DemoOperationResult {
        return DemoBankRepository.removePixKey(keyId)
    }

    fun createCard(): DemoOperationResult {
        return DemoBankRepository.createCard()
    }

    fun removeCard(cardId: String): DemoOperationResult {
        return DemoBankRepository.removeCard(cardId)
    }

    fun changeCardStatus(
        cardId: String,
        status: CardStatus
    ): DemoOperationResult {
        return DemoBankRepository.changeCardStatus(cardId, status)
    }
}
