
package com.example.bankchellengemobileapp.data.demo

import com.example.bankchellengemobileapp.data.enums.CardStatus
import com.example.bankchellengemobileapp.data.enums.KeyType
import com.example.bankchellengemobileapp.data.enums.TransactionMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.util.UUID
import kotlin.random.Random

data class DemoClient(
    val id: String,
    val fullName: String,
    val email: String,
    val memberSince: LocalDate
) {
    val firstName: String
        get() = fullName.trim().substringBefore(" ")
}

data class DemoAccount(
    val agency: String,
    val accountNumber: String,
    val balance: BigDecimal
)

data class DemoCard(
    val id: String,
    val cardNumber: String,
    val holderName: String,
    val expirationDate: YearMonth,
    val status: CardStatus,
    val createdAt: LocalDateTime
)

data class DemoPixKey(
    val id: String,
    val keyType: KeyType,
    val keyValue: String
)

data class DemoTransaction(
    val id: String,
    val description: String,
    val recipient: String,
    val amount: BigDecimal,
    val method: TransactionMethod,
    val dateTime: LocalDateTime,
    val incoming: Boolean
)

data class DemoBankState(
    val client: DemoClient,
    val account: DemoAccount,
    val cards: List<DemoCard>,
    val pixKeys: List<DemoPixKey>,
    val transactions: List<DemoTransaction>
)

enum class DemoOperationResult {
    SUCCESS,
    INVALID_AMOUNT,
    INSUFFICIENT_BALANCE,
    INVALID_DATA,
    ALREADY_EXISTS,
    NOT_FOUND,
    CARD_UNAVAILABLE
}

object DemoBankRepository {

    private val initialState = DemoBankState(
        client = DemoClient(
            id = "demo-client-001",
            fullName = "Luis Gustavo",
            email = "luis.demo@email.com",
            memberSince = LocalDate.now().minusYears(2)
        ),
        account = DemoAccount(
            agency = "0001",
            accountNumber = "00000-0",
            balance = BigDecimal("4280.50")
        ),
        cards = listOf(
            DemoCard(
                id = "demo-card-001",
                cardNumber = "4532123456784821",
                holderName = "LUIS GUSTAVO",
                expirationDate = YearMonth.now().plusYears(3),
                status = CardStatus.ACTIVE,
                createdAt = LocalDateTime.now().minusMonths(2)
            )
        ),
        pixKeys = listOf(
            DemoPixKey(
                id = "demo-pix-001",
                keyType = KeyType.EMAIL,
                keyValue = "luis.demo@email.com"
            ),
            DemoPixKey(
                id = "demo-pix-002",
                keyType = KeyType.PHONE_NUMBER,
                keyValue = "+5562999990000"
            )
        ),
        transactions = listOf(
            DemoTransaction(
                id = "demo-tx-001",
                description = "Mercado",
                recipient = "Mercado Central",
                amount = BigDecimal("89.90"),
                method = TransactionMethod.PIX,
                dateTime = LocalDateTime.now().minusHours(2),
                incoming = false
            ),
            DemoTransaction(
                id = "demo-tx-002",
                description = "Transferência recebida",
                recipient = "João Silva",
                amount = BigDecimal("350.00"),
                method = TransactionMethod.PIX,
                dateTime = LocalDateTime.now().minusDays(1),
                incoming = true
            ),
            DemoTransaction(
                id = "demo-tx-003",
                description = "Farmácia",
                recipient = "Farmácia Saúde",
                amount = BigDecimal("42.50"),
                method = TransactionMethod.CARD,
                dateTime = LocalDateTime.now().minusDays(2),
                incoming = false
            ),
            DemoTransaction(
                id = "demo-tx-004",
                description = "Restaurante",
                recipient = "Restaurante Sabor",
                amount = BigDecimal("76.00"),
                method = TransactionMethod.CARD,
                dateTime = LocalDateTime.now().minusDays(3),
                incoming = false
            ),
            DemoTransaction(
                id = "demo-tx-005",
                description = "Salário",
                recipient = "Empresa Exemplo",
                amount = BigDecimal("2500.00"),
                method = TransactionMethod.PIX,
                dateTime = LocalDateTime.now().minusDays(5),
                incoming = true
            )
        )
    )

    private val _state = MutableStateFlow(initialState)

    val state: StateFlow<DemoBankState> = _state.asStateFlow()

    fun currentState(): DemoBankState = _state.value

    fun makePayment(
        amount: BigDecimal,
        recipientKey: String,
        method: TransactionMethod,
        cardId: String? = null
    ): DemoOperationResult {
        if (amount <= BigDecimal.ZERO) {
            return DemoOperationResult.INVALID_AMOUNT
        }

        if (recipientKey.isBlank()) {
            return DemoOperationResult.INVALID_DATA
        }

        val current = _state.value

        if (amount > current.account.balance) {
            return DemoOperationResult.INSUFFICIENT_BALANCE
        }

        if (method == TransactionMethod.CARD) {
            val selectedCard = current.cards.firstOrNull { it.id == cardId }

            if (selectedCard == null || selectedCard.status != CardStatus.ACTIVE) {
                return DemoOperationResult.CARD_UNAVAILABLE
            }
        }

        val transaction = DemoTransaction(
            id = UUID.randomUUID().toString(),
            description = if (method == TransactionMethod.PIX) {
                "Pagamento Pix"
            } else {
                "Compra com cartão"
            },
            recipient = recipientKey,
            amount = amount,
            method = method,
            dateTime = LocalDateTime.now(),
            incoming = false
        )

        _state.update { state ->
            state.copy(
                account = state.account.copy(
                    balance = state.account.balance.subtract(amount)
                ),
                transactions = listOf(transaction) + state.transactions
            )
        }

        return DemoOperationResult.SUCCESS
    }

    fun addPixKey(
        keyType: KeyType,
        keyValue: String
    ): DemoOperationResult {
        val value = keyValue.trim()

        if (value.isBlank()) {
            return DemoOperationResult.INVALID_DATA
        }

        if (_state.value.pixKeys.any {
                it.keyType == keyType && it.keyValue.equals(value, ignoreCase = true)
            }
        ) {
            return DemoOperationResult.ALREADY_EXISTS
        }

        val key = DemoPixKey(
            id = UUID.randomUUID().toString(),
            keyType = keyType,
            keyValue = value
        )

        _state.update { current ->
            current.copy(pixKeys = current.pixKeys + key)
        }

        return DemoOperationResult.SUCCESS
    }

    fun removePixKey(keyId: String): DemoOperationResult {
        val current = _state.value
        val updated = current.pixKeys.filterNot { it.id == keyId }

        if (updated.size == current.pixKeys.size) {
            return DemoOperationResult.NOT_FOUND
        }

        _state.update { it.copy(pixKeys = updated) }

        return DemoOperationResult.SUCCESS
    }

    fun createCard(): DemoOperationResult {
        if (_state.value.cards.isNotEmpty()) {
            return DemoOperationResult.ALREADY_EXISTS
        }

        val number = buildString {
            repeat(16) {
                append(Random.nextInt(0, 10))
            }
        }

        val card = DemoCard(
            id = UUID.randomUUID().toString(),
            cardNumber = number,
            holderName = _state.value.client.fullName.uppercase(),
            expirationDate = YearMonth.now().plusYears(3),
            status = CardStatus.ACTIVE,
            createdAt = LocalDateTime.now()
        )

        _state.update { current ->
            current.copy(cards = current.cards + card)
        }

        return DemoOperationResult.SUCCESS
    }

    fun removeCard(cardId: String): DemoOperationResult {
        val current = _state.value
        val updated = current.cards.filterNot { it.id == cardId }

        if (updated.size == current.cards.size) {
            return DemoOperationResult.NOT_FOUND
        }

        _state.update { it.copy(cards = updated) }

        return DemoOperationResult.SUCCESS
    }

    fun changeCardStatus(
        cardId: String,
        status: CardStatus
    ): DemoOperationResult {
        val current = _state.value
        val cardExists = current.cards.any { it.id == cardId }

        if (!cardExists) {
            return DemoOperationResult.NOT_FOUND
        }

        _state.update { state ->
            state.copy(
                cards = state.cards.map { card ->
                    if (card.id == cardId) card.copy(status = status) else card
                }
            )
        }

        return DemoOperationResult.SUCCESS
    }
}
