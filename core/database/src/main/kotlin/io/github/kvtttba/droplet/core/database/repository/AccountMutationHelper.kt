package io.github.kvtttba.droplet.core.database.repository

import io.github.kvtttba.droplet.core.model.Account
import io.github.kvtttba.droplet.core.model.AccountSubType
import io.github.kvtttba.droplet.core.model.AccountType
import io.github.kvtttba.droplet.core.model.Currency
import io.github.kvtttba.droplet.core.model.ExchangeRateSnapshot
import io.github.kvtttba.droplet.core.model.ExchangeRateSource
import io.github.kvtttba.droplet.core.model.Money
import java.util.UUID

data class SaveOrUpdateAccountInput(
    val existingAccount: Account? = null,
    val name: String,
    val subType: AccountSubType,
    val currency: Currency,
    val icon: String,
    val color: String,
    val includeInNetWorth: Boolean,
    val openingBalanceText: String = "",
    val targetBalanceText: String = "",
    val balanceRateText: String = "",
    val creditLimitText: String = "",
    val billingDayText: String = "",
    val dueDayText: String = "",
    val remindDaysBeforeText: String = "",
)

data class SaveOrUpdateAccountResult(
    val account: Account,
    val created: Boolean,
    val postedOpeningBalance: Boolean,
    val reconciledBalance: Boolean,
)

/**
 * Shared validation, persistence, opening-balance creation, and balance-reconciliation
 * workflow invoked by both AssetsViewModel and AccountManagementViewModel.
 */
object AccountMutationHelper {

    fun accountTypeForSubType(subType: AccountSubType): AccountType = when (subType) {
        AccountSubType.CREDIT_CARD,
        AccountSubType.LOAN,
        AccountSubType.PAYABLE,
        -> AccountType.LIABILITY
        else -> AccountType.ASSET
    }

    suspend fun saveOrUpdate(
        repository: LedgerRepository,
        input: SaveOrUpdateAccountInput,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): SaveOrUpdateAccountResult {
        val trimmedName = input.name.trim()
        require(trimmedName.isNotEmpty()) { "账户名称不能为空" }

        val existing = input.existingAccount
        val resolvedSubType = input.subType
        val accountType = accountTypeForSubType(resolvedSubType)
        if (existing != null) {
            require(accountType == existing.type) {
                "已有账户不可跨资产/负债大类切换类型"
            }
        }
        val effectiveCurrency = existing?.currency ?: input.currency

        val isCredit = resolvedSubType == AccountSubType.CREDIT_CARD
        val creditLimitMinor = if (isCredit && input.creditLimitText.isNotBlank()) {
            val parsed = parsePositiveMoneyOrNull(input.creditLimitText, effectiveCurrency)
                ?: error("信用额度格式无效")
            parsed.amountMinor
        } else {
            null
        }
        val billingDay = if (isCredit && input.billingDayText.isNotBlank()) {
            val d = input.billingDayText.trim().toIntOrNull()
                ?: error("账单日必须为 1–31 的整数")
            require(d in 1..31) { "账单日必须在 1–31 之间" }
            d
        } else {
            null
        }
        val dueDay = if (isCredit && input.dueDayText.isNotBlank()) {
            val d = input.dueDayText.trim().toIntOrNull()
                ?: error("还款日必须为 1–31 的整数")
            require(d in 1..31) { "还款日必须在 1–31 之间" }
            d
        } else {
            null
        }
        val remindDays = if (isCredit && input.remindDaysBeforeText.isNotBlank()) {
            val d = input.remindDaysBeforeText.trim().toIntOrNull()
                ?: error("提前提醒天数必须为 0–31 的整数")
            require(d in 0..31) { "提前提醒天数必须在 0–31 之间" }
            d
        } else {
            null
        }

        val openingBalance = if (existing == null && input.openingBalanceText.isNotBlank()) {
            parsePositiveMoneyOrNull(input.openingBalanceText, effectiveCurrency)
                ?: error("期初余额必须为大于 0 的有效金额")
        } else {
            null
        }

        val targetBalance = if (existing != null && input.targetBalanceText.isNotBlank()) {
            val parsed = parseMoneyOrNull(input.targetBalanceText, effectiveCurrency)
                ?: error("校准余额格式无效")
            if (accountType == AccountType.LIABILITY) {
                require(!parsed.isNegative) { "待还欠款请填写大于或等于 0 的金额" }
                if (parsed.isPositive) -parsed else Money.zero(effectiveCurrency)
            } else {
                parsed
            }
        } else {
            null
        }

        val rateOverride = if (
            (openingBalance != null || targetBalance != null) &&
            effectiveCurrency != Currency.DEFAULT &&
            input.balanceRateText.isNotBlank()
        ) {
            ExchangeRateSnapshot.of(
                fromCurrency = effectiveCurrency,
                toCurrency = Currency.DEFAULT,
                rateDecimal = input.balanceRateText.trim(),
                source = ExchangeRateSource.USER_OVERRIDE,
                capturedAt = nowEpochMs,
            )
        } else {
            null
        }

        val account = Account(
            id = existing?.id ?: "acct:${UUID.randomUUID()}",
            name = trimmedName,
            type = accountType,
            subType = resolvedSubType,
            currency = effectiveCurrency,
            icon = input.icon,
            color = input.color,
            includeInNetWorth = input.includeInNetWorth,
            isArchived = existing?.isArchived ?: false,
            isSystem = existing?.isSystem ?: false,
            creditLimitMinor = creditLimitMinor,
            billingDay = billingDay,
            dueDay = dueDay,
            remindDaysBefore = remindDays,
            sortOrder = existing?.sortOrder ?: 100,
            createdAt = existing?.createdAt ?: nowEpochMs,
            updatedAt = nowEpochMs,
        )

        repository.saveAccount(
            account = account,
            openingBalance = openingBalance,
            openingExchangeRateOverride = if (openingBalance != null) rateOverride else null,
            nowEpochMs = nowEpochMs,
        )

        val adjustmentTx = if (targetBalance != null) {
            repository.reconcileAccountBalance(
                accountId = account.id,
                targetBalance = targetBalance,
                exchangeRateOverride = rateOverride,
                nowEpochMs = nowEpochMs,
            )
        } else {
            null
        }

        return SaveOrUpdateAccountResult(
            account = account,
            created = existing == null,
            postedOpeningBalance = openingBalance != null,
            reconciledBalance = adjustmentTx != null,
        )
    }

    private fun parseMoneyOrNull(raw: String, currency: Currency): Money? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty() || cleaned == "-" || cleaned == ".") return null
        return runCatching { Money.fromDecimalString(cleaned, currency) }.getOrNull()
    }

    private fun parsePositiveMoneyOrNull(raw: String, currency: Currency): Money? =
        parseMoneyOrNull(raw, currency)?.takeIf { it.isPositive }
}
