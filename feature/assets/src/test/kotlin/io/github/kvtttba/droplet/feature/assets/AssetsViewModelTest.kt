package io.github.kvtttba.droplet.feature.assets

import io.github.kvtttba.droplet.core.database.dao.AccountCurrencyBalanceRow
import io.github.kvtttba.droplet.core.database.dao.PeriodSummaryRow
import io.github.kvtttba.droplet.core.database.dao.TransactionFilter
import io.github.kvtttba.droplet.core.database.repository.AutoPostDueInstallmentsReport
import io.github.kvtttba.droplet.core.database.repository.BatchSettleReimbursementsRequest
import io.github.kvtttba.droplet.core.database.repository.BatchSettleReimbursementsResult
import io.github.kvtttba.droplet.core.database.repository.CreateDebtProfileRequest
import io.github.kvtttba.droplet.core.database.repository.CreateInvestmentAssetRequest
import io.github.kvtttba.droplet.core.database.repository.CreateLoanPlanRequest
import io.github.kvtttba.droplet.core.database.repository.CreditCardDetailSnapshot
import io.github.kvtttba.droplet.core.database.repository.CreditCardRepaymentRequest
import io.github.kvtttba.droplet.core.database.repository.CreditCardRepository
import io.github.kvtttba.droplet.core.database.repository.DebtBadDebtWriteOffRequest
import io.github.kvtttba.droplet.core.database.repository.DebtBorrowRequest
import io.github.kvtttba.droplet.core.database.repository.DebtCollectRequest
import io.github.kvtttba.droplet.core.database.repository.DebtDetailSnapshot
import io.github.kvtttba.droplet.core.database.repository.DebtLendRequest
import io.github.kvtttba.droplet.core.database.repository.DebtProfileCreatedResult
import io.github.kvtttba.droplet.core.database.repository.DebtRepayRequest
import io.github.kvtttba.droplet.core.database.repository.DebtRepository
import io.github.kvtttba.droplet.core.database.repository.EarlyPayoffLoanRequest
import io.github.kvtttba.droplet.core.database.repository.EarlyPayoffLoanResult
import io.github.kvtttba.droplet.core.database.repository.FixedDepositInterestPayoutRequest
import io.github.kvtttba.droplet.core.database.repository.FixedDepositOpenResult
import io.github.kvtttba.droplet.core.database.repository.FixedDepositSettlementRequest
import io.github.kvtttba.droplet.core.database.repository.FxRefreshSummary
import io.github.kvtttba.droplet.core.database.repository.InvestmentBuyRequest
import io.github.kvtttba.droplet.core.database.repository.InvestmentDividendRequest
import io.github.kvtttba.droplet.core.database.repository.InvestmentRepository
import io.github.kvtttba.droplet.core.database.repository.InvestmentSellRequest
import io.github.kvtttba.droplet.core.database.repository.InvestmentSellResult
import io.github.kvtttba.droplet.core.database.repository.LedgerRepository
import io.github.kvtttba.droplet.core.database.repository.LedgerTransactionRecord
import io.github.kvtttba.droplet.core.database.repository.LoanDetailSnapshot
import io.github.kvtttba.droplet.core.database.repository.LoanPlanCreatedResult
import io.github.kvtttba.droplet.core.database.repository.LoanRepository
import io.github.kvtttba.droplet.core.database.repository.MarketDataRepository
import io.github.kvtttba.droplet.core.database.repository.MarketSyncReport
import io.github.kvtttba.droplet.core.database.repository.MarketSyncStatus
import io.github.kvtttba.droplet.core.database.repository.OpenFixedDepositRequest
import io.github.kvtttba.droplet.core.database.repository.QuoteRefreshSummary
import io.github.kvtttba.droplet.core.database.repository.RecordRefundRequest
import io.github.kvtttba.droplet.core.database.repository.RecordRefundResult
import io.github.kvtttba.droplet.core.database.repository.ReimbursementAndRefundRepository
import io.github.kvtttba.droplet.core.database.repository.RepayInstallmentRequest
import io.github.kvtttba.droplet.core.database.repository.SettleReimbursementRequest
import io.github.kvtttba.droplet.core.database.repository.SettleReimbursementResult
import io.github.kvtttba.droplet.core.database.repository.UpdateCreditCardParametersRequest
import io.github.kvtttba.droplet.core.database.repository.UpdateDebtProfileRequest
import io.github.kvtttba.droplet.core.database.repository.UpdateLoanPlanParametersRequest
import io.github.kvtttba.droplet.core.database.seed.SeedResult
import io.github.kvtttba.droplet.core.domain.credit.CreditCardStatementCalculator
import io.github.kvtttba.droplet.core.domain.credit.CreditCardStatementSummary
import io.github.kvtttba.droplet.core.domain.debt.DebtProfileSummary
import io.github.kvtttba.droplet.core.domain.debt.DebtSummaryCalculator
import io.github.kvtttba.droplet.core.domain.debt.ExpenseRefundSummary
import io.github.kvtttba.droplet.core.domain.debt.ReimbursementItemSummary
import io.github.kvtttba.droplet.core.domain.debt.ReimbursementOverviewSummary
import io.github.kvtttba.droplet.core.domain.investment.BankWealthManualValuationResult
import io.github.kvtttba.droplet.core.domain.investment.PortfolioPositionValuation
import io.github.kvtttba.droplet.core.domain.investment.PortfolioSummary
import io.github.kvtttba.droplet.core.domain.investment.SellCostBasisPreview
import io.github.kvtttba.droplet.core.domain.ledger.ExchangeRateTable
import io.github.kvtttba.droplet.core.domain.loan.LoanPlanSummary
import io.github.kvtttba.droplet.core.domain.loan.LoanScheduleCalculator
import io.github.kvtttba.droplet.core.model.Account
import io.github.kvtttba.droplet.core.model.AccountSubType
import io.github.kvtttba.droplet.core.model.AccountType
import io.github.kvtttba.droplet.core.model.AssetClass
import io.github.kvtttba.droplet.core.model.CachedExchangeRate
import io.github.kvtttba.droplet.core.model.Currency
import io.github.kvtttba.droplet.core.model.DebtProfile
import io.github.kvtttba.droplet.core.model.DepositInterestMode
import io.github.kvtttba.droplet.core.model.ExchangeRateSnapshot
import io.github.kvtttba.droplet.core.model.InvestmentAsset
import io.github.kvtttba.droplet.core.model.LoanMethod
import io.github.kvtttba.droplet.core.model.LoanPlan
import io.github.kvtttba.droplet.core.model.MarketQuote
import io.github.kvtttba.droplet.core.model.Money
import io.github.kvtttba.droplet.core.model.Quantity
import io.github.kvtttba.droplet.core.model.Tag
import io.github.kvtttba.droplet.core.model.Transaction
import io.github.kvtttba.droplet.core.model.TransactionDisplayType
import io.github.kvtttba.droplet.core.model.TransactionStatus
import io.github.kvtttba.droplet.core.model.UnitPrice
import io.github.kvtttba.droplet.core.network.NetworkClock
import io.github.kvtttba.droplet.core.network.quote.QuoteItemOutcome
import io.github.kvtttba.droplet.core.security.CreditCardReminderPreferences
import io.github.kvtttba.droplet.core.security.CreditCardReminderPreferencesRepository
import io.github.kvtttba.droplet.core.security.DebtReminderPreferences
import io.github.kvtttba.droplet.core.security.DebtReminderPreferencesRepository
import io.github.kvtttba.droplet.core.ui.account.AccountFormSubmission
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AssetsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeInvestmentRepository : InvestmentRepository {
        val observedCurrencies = mutableListOf<Currency>()
        var createdAssetRequest: CreateInvestmentAssetRequest? = null
        var openedFixedDepositRequest: OpenFixedDepositRequest? = null

        override fun observeInvestmentAssets(includeArchived: Boolean): Flow<List<InvestmentAsset>> =
            MutableStateFlow(emptyList())

        override suspend fun getInvestmentAsset(assetId: String): InvestmentAsset? = null

        override suspend fun createInvestmentAsset(request: CreateInvestmentAssetRequest): InvestmentAsset {
            createdAssetRequest = request
            return InvestmentAsset(
                id = request.id,
                accountId = request.existingHoldingAccountId ?: "holding:${request.id}",
                assetClass = request.assetClass,
                symbol = request.symbol,
                name = request.name,
                currency = request.currency,
                depositRateAnnualDecimal = request.depositRateAnnualDecimal,
                depositStartAt = request.depositStartAt,
                depositMaturityAt = request.depositMaturityAt,
                depositInterestMode = request.depositInterestMode,
            )
        }

        override suspend fun updateInvestmentAsset(asset: InvestmentAsset, nowEpochMs: Long?): InvestmentAsset = asset
        override suspend fun setInvestmentAssetArchived(assetId: String, archived: Boolean, nowEpochMs: Long?) = Unit
        override suspend fun deleteInvestmentAssetIfUnused(assetId: String): Result<Unit> = Result.success(Unit)
        override suspend fun recordBuy(request: InvestmentBuyRequest): Transaction = error("unused")
        override suspend fun previewSell(
            assetId: String,
            quantity: Quantity,
            unitPrice: UnitPrice,
            grossProceeds: Money?,
            asOfEpochMs: Long?,
        ): SellCostBasisPreview = error("unused")

        override suspend fun recordSell(request: InvestmentSellRequest): InvestmentSellResult = error("unused")
        override suspend fun recordDividend(request: InvestmentDividendRequest): Transaction = error("unused")

        override suspend fun openFixedDeposit(request: OpenFixedDepositRequest): FixedDepositOpenResult {
            openedFixedDepositRequest = request
            val asset = createInvestmentAsset(request.assetRequest)
            val tx = Transaction(
                id = "tx-fd-1",
                occurredAt = request.occurredAt ?: 0L,
                displayType = TransactionDisplayType.INVEST,
                postings = emptyList(),
            )
            return FixedDepositOpenResult(asset = asset, transaction = tx)
        }

        override suspend fun recordFixedDepositSettlement(request: FixedDepositSettlementRequest): Transaction =
            error("unused")

        override suspend fun recordFixedDepositInterestPayout(request: FixedDepositInterestPayoutRequest): Transaction =
            error("unused")

        override suspend fun updateBankWealthByUnitPrice(
            assetId: String,
            manualUnitPrice: UnitPrice,
            prevCloseOverride: UnitPrice?,
            updatedAtEpochMs: Long?,
        ): BankWealthManualValuationResult = error("unused")

        override suspend fun updateBankWealthByProfitAmount(
            assetId: String,
            latestProfitAmount: Money,
            prevCloseOverride: UnitPrice?,
            updatedAtEpochMs: Long?,
        ): BankWealthManualValuationResult = error("unused")

        override suspend fun updateBankWealthByTotalValue(
            assetId: String,
            currentTotalValue: Money,
            prevCloseOverride: UnitPrice?,
            updatedAtEpochMs: Long?,
        ): BankWealthManualValuationResult = error("unused")

        override fun observeAssetTransactions(assetId: String): Flow<List<Transaction>> = MutableStateFlow(emptyList())
        override fun observePortfolioPositions(
            baseCurrency: Currency,
            includeZeroPositions: Boolean,
            includeArchived: Boolean,
            asOfEpochMs: Long?,
        ): Flow<List<PortfolioPositionValuation>> = MutableStateFlow(emptyList())

        override fun observePosition(
            assetId: String,
            baseCurrency: Currency,
            asOfEpochMs: Long?,
        ): Flow<PortfolioPositionValuation?> = MutableStateFlow(null)

        override fun observePortfolioSummary(
            baseCurrency: Currency,
            asOfEpochMs: Long?,
        ): Flow<PortfolioSummary> {
            observedCurrencies += baseCurrency
            return MutableStateFlow(
                AssetsUiState.emptyPortfolioSummary(baseCurrency).copy(
                    netWorthBase = Money.fromDecimalString(
                        when (baseCurrency) {
                            Currency.CNY -> "10000.00"
                            Currency.USD -> "1388.89"
                            Currency.HKD -> "10869.57"
                        },
                        baseCurrency,
                    ),
                ),
            )
        }
    }

    private class FakeMarketDataRepository : MarketDataRepository {
        val ratesFlow = MutableStateFlow(
            listOf(CachedExchangeRate(Currency.USD, Currency.CNY, "7.2", "eastmoney", 1_764_216_000_000L)),
        )
        val quotesFlow = MutableStateFlow(emptyList<MarketQuote>())
        val refreshCalls = mutableListOf<Boolean>()
        var nextReport = MarketSyncReport(
            fxSummary = FxRefreshSummary(status = MarketSyncStatus.THROTTLED),
            quoteSummary = QuoteRefreshSummary(status = MarketSyncStatus.THROTTLED, completedAt = 1_764_216_000_000L),
        )

        override fun observeExchangeRates(): Flow<List<CachedExchangeRate>> = ratesFlow
        override fun observeExchangeRateTable(): Flow<ExchangeRateTable> = MutableStateFlow(ExchangeRateTable.empty())
        override suspend fun getExchangeRateTable(): ExchangeRateTable = ExchangeRateTable.empty()
        override suspend fun saveManualExchangeRate(rate: CachedExchangeRate) = Unit
        override suspend fun refreshExchangeRates(forceRefresh: Boolean): FxRefreshSummary = nextReport.fxSummary
        override fun observeInvestmentAssets(): Flow<List<InvestmentAsset>> = MutableStateFlow(emptyList())
        override fun observeMarketQuotes(): Flow<List<MarketQuote>> = quotesFlow
        override fun observeMarketQuote(assetId: String): Flow<MarketQuote?> = MutableStateFlow(null)
        override suspend fun getMarketQuote(assetId: String): MarketQuote? = null
        override suspend fun refreshMarketQuotes(
            assetIds: Set<String>?,
            forceRefresh: Boolean,
            overwriteManualOverrides: Boolean,
        ): QuoteRefreshSummary = nextReport.quoteSummary

        override suspend fun manualOverrideQuote(
            assetId: String,
            priceDecimal: String,
            currency: Currency?,
            prevCloseDecimal: String?,
            nowEpochMs: Long?,
        ): MarketQuote = error("unused")

        override suspend fun clearManualOverride(assetId: String, refreshImmediately: Boolean): QuoteItemOutcome? = null

        override suspend fun refreshAll(
            forceRefresh: Boolean,
            overwriteManualOverrides: Boolean,
        ): MarketSyncReport {
            refreshCalls += forceRefresh
            return nextReport
        }
    }

    private class FakeLedgerRepository : LedgerRepository {
        val operationalAccountsFlow = MutableStateFlow(
            listOf(
                Account(
                    id = "acct:debit",
                    name = "储蓄卡",
                    type = AccountType.ASSET,
                    subType = AccountSubType.DEBIT_CARD,
                    currency = Currency.CNY,
                ),
            ),
        )

        override suspend fun ensureSeeded(nowEpochMs: Long): SeedResult = SeedResult(0, 0)
        override fun observeAllAccounts(includeArchived: Boolean, includeSystem: Boolean): Flow<List<Account>> =
            operationalAccountsFlow

        override fun observeOperationalAccounts(includeArchived: Boolean): Flow<List<Account>> =
            operationalAccountsFlow

        override fun observeCategories(type: AccountType, includeArchived: Boolean): Flow<List<Account>> =
            MutableStateFlow(emptyList())

        override fun observeAccountBalances(status: TransactionStatus): Flow<List<AccountCurrencyBalanceRow>> =
            MutableStateFlow(emptyList())

        val savedAccounts = mutableListOf<Pair<Account, Money?>>()
        val reconciledBalances = mutableListOf<Pair<String, Money>>()

        override suspend fun getAccountById(accountId: String): Account? =
            operationalAccountsFlow.value.firstOrNull { it.id == accountId }

        override suspend fun saveAccount(
            account: Account,
            openingBalance: Money?,
            openingExchangeRateOverride: ExchangeRateSnapshot?,
            nowEpochMs: Long,
        ) {
            savedAccounts += account to openingBalance
            operationalAccountsFlow.value = operationalAccountsFlow.value
                .filterNot { it.id == account.id } + account
        }

        override suspend fun reconcileAccountBalance(
            accountId: String,
            targetBalance: Money,
            exchangeRateOverride: ExchangeRateSnapshot?,
            note: String?,
            nowEpochMs: Long,
        ): Transaction? {
            reconciledBalances += accountId to targetBalance
            return Transaction(
                id = "tx-adj-$accountId",
                occurredAt = nowEpochMs,
                displayType = TransactionDisplayType.SPLIT,
                postings = emptyList(),
            )
        }

        override suspend fun setAccountArchived(accountId: String, archived: Boolean, nowEpochMs: Long) = Unit
        override suspend fun deleteAccountIfUnused(accountId: String): Result<Unit> = Result.success(Unit)
        override fun observeTags(includeArchived: Boolean): Flow<List<Tag>> = MutableStateFlow(emptyList())
        override suspend fun saveTag(tag: Tag): Result<Unit> = Result.success(Unit)
        override suspend fun setTagArchived(tagId: String, archived: Boolean, nowEpochMs: Long) = Unit
        override suspend fun deleteTag(tagId: String) = Unit
        override fun observeFilteredTransactions(filter: TransactionFilter): Flow<List<LedgerTransactionRecord>> =
            MutableStateFlow(emptyList())

        override fun observeFilteredPeriodSummary(baseCurrency: Currency, filter: TransactionFilter): Flow<PeriodSummaryRow> =
            MutableStateFlow(PeriodSummaryRow(0L, 0L, 0))

        override fun observePeriodSummary(
            baseCurrency: Currency,
            startInclusive: Long?,
            endExclusive: Long?,
            status: TransactionStatus,
        ): Flow<PeriodSummaryRow> = MutableStateFlow(PeriodSummaryRow(0L, 0L, 0))

        override suspend fun getTransactionById(transactionId: String): Transaction? = null
        override suspend fun saveTransaction(transaction: Transaction, allowArchivedAccounts: Boolean) = Unit
        override suspend fun voidTransaction(transactionId: String, nowEpochMs: Long) = Unit
        override suspend fun restoreTransaction(transactionId: String, nowEpochMs: Long) = Unit
        override suspend fun deleteTransaction(transactionId: String) = Unit
        override fun observeExchangeRateTable(): Flow<ExchangeRateTable> = MutableStateFlow(ExchangeRateTable.empty())
        override suspend fun getExchangeRateTable(): ExchangeRateTable = ExchangeRateTable.empty()
        override suspend fun upsertExchangeRate(rate: CachedExchangeRate) = Unit
    }

    private class FakeCreditCardRepository : CreditCardRepository {
        val sampleCard = Account(
            id = "acct:cc",
            name = "招行信用卡",
            type = AccountType.LIABILITY,
            subType = AccountSubType.CREDIT_CARD,
            currency = Currency.CNY,
            creditLimitMinor = Money.fromDecimalString("50000.00", Currency.CNY).amountMinor,
            billingDay = 5,
            dueDay = 25,
            remindDaysBefore = 3,
        )
        val summariesFlow = MutableStateFlow(
            listOf(
                CreditCardStatementCalculator.calculate(
                    account = sampleCard,
                    transactions = emptyList(),
                    asOfDate = LocalDate.of(2026, 11, 23),
                ),
            ),
        )

        override fun observeCreditCardSummaries(
            includeArchived: Boolean,
            defaultRemindDaysBefore: Int,
            asOfEpochMs: Long?,
        ): Flow<List<CreditCardStatementSummary>> = summariesFlow

        override fun observeCreditCardDetail(
            accountId: String,
            defaultRemindDaysBefore: Int,
            asOfEpochMs: Long?,
        ): Flow<CreditCardDetailSnapshot?> = MutableStateFlow(null)

        override fun observeAccountTransactions(
            accountId: String,
            status: TransactionStatus,
        ): Flow<List<LedgerTransactionRecord>> = MutableStateFlow(emptyList())

        override suspend fun getCreditCardSummariesSnapshot(
            includeArchived: Boolean,
            defaultRemindDaysBefore: Int,
            asOfEpochMs: Long?,
        ): List<CreditCardStatementSummary> = summariesFlow.value

        override suspend fun recordRepayment(request: CreditCardRepaymentRequest): Transaction = error("unused")
        override suspend fun updateCreditCardParameters(request: UpdateCreditCardParametersRequest): Account = error("unused")
    }

    private class FakeReminderPrefsRepository : CreditCardReminderPreferencesRepository {
        private val flow = MutableStateFlow(CreditCardReminderPreferences())
        override val preferences: Flow<CreditCardReminderPreferences> = flow
        override suspend fun currentPreferences(): CreditCardReminderPreferences = flow.value
        override suspend fun setRemindersEnabled(enabled: Boolean) {
            flow.value = flow.value.copy(remindersEnabled = enabled)
        }

        override suspend fun setDefaultRemindDaysBefore(days: Int) {
            flow.value = flow.value.copy(defaultRemindDaysBefore = days)
        }

        override suspend fun markNotifiedOnDate(accountIds: Collection<String>, localDateIso: String) = Unit
        override suspend fun clearNotificationHistory(accountId: String?) = Unit
    }

    private class FakeLoanRepository : LoanRepository {
        val samplePlan = LoanPlan(
            id = "loan:sample",
            name = "数码分期",
            method = LoanMethod.FIXED_FEE,
            currency = Currency.CNY,
            totalPrincipalMinor = Money.fromDecimalString("6000.00", Currency.CNY).amountMinor,
            totalPeriods = 6,
            fixedFeePerPeriodMinor = Money.fromDecimalString("30.00", Currency.CNY).amountMinor,
            firstDueAt = LocalDate.of(2026, 12, 15).atStartOfDay(LoanScheduleCalculator.DEFAULT_ZONE_ID).toInstant().toEpochMilli(),
            monthlyRepayDay = 15,
            loanAccountId = "loan:acct:sample",
            paymentAccountId = "acct:debit",
            interestExpenseAccountId = "cat:interest",
            autoPost = true,
            remindDaysBefore = 3,
        )
        val summariesFlow = MutableStateFlow(
            listOf(
                LoanScheduleCalculator.summarize(
                    plan = samplePlan,
                    installments = LoanScheduleCalculator.generateSchedule(samplePlan),
                    asOfDate = LocalDate.of(2026, 11, 27),
                ),
            ),
        )
        var createdLoanRequest: CreateLoanPlanRequest? = null

        override fun observeLoanSummaries(includeArchived: Boolean, asOfEpochMs: Long?): Flow<List<LoanPlanSummary>> =
            summariesFlow

        override fun observeLoanDetail(planId: String, asOfEpochMs: Long?): Flow<LoanDetailSnapshot?> =
            MutableStateFlow(null)

        override suspend fun getLoanSummariesSnapshot(includeArchived: Boolean, asOfEpochMs: Long?): List<LoanPlanSummary> =
            summariesFlow.value

        override suspend fun createLoanPlan(request: CreateLoanPlanRequest): LoanPlanCreatedResult {
            createdLoanRequest = request
            val loanAccount = Account(
                id = "loan:${request.id}",
                name = request.name,
                type = AccountType.LIABILITY,
                subType = AccountSubType.LOAN,
                currency = request.currency,
            )
            val plan = LoanPlan(
                id = request.id,
                name = request.name,
                method = request.method,
                currency = request.currency,
                totalPrincipalMinor = request.totalPrincipalMinor,
                totalPeriods = request.totalPeriods,
                annualRateDecimal = request.annualRateDecimal,
                fixedFeePerPeriodMinor = request.fixedFeePerPeriodMinor,
                fixedFeeRateDecimal = request.fixedFeeRateDecimal,
                firstDueAt = request.firstDueAt,
                monthlyRepayDay = request.monthlyRepayDay,
                loanAccountId = loanAccount.id,
                paymentAccountId = request.paymentAccountId,
                interestExpenseAccountId = request.interestExpenseAccountId,
                autoPost = request.autoPost,
                remindDaysBefore = request.remindDaysBefore,
            )
            val installments = LoanScheduleCalculator.generateSchedule(plan)
            return LoanPlanCreatedResult(plan, loanAccount, installments, null)
        }

        override suspend fun updateLoanPlanParameters(request: UpdateLoanPlanParametersRequest): LoanPlan = error("unused")
        override suspend fun repayInstallment(request: RepayInstallmentRequest): Transaction = error("unused")
        override suspend fun autoPostDueInstallments(asOfEpochMs: Long?): AutoPostDueInstallmentsReport =
            AutoPostDueInstallmentsReport(0, emptyList(), 0, emptyList())
        override suspend fun earlyPayoffLoan(request: EarlyPayoffLoanRequest): EarlyPayoffLoanResult = error("unused")
        override suspend fun setLoanPlanArchived(planId: String, archived: Boolean, nowEpochMs: Long?) = Unit
        override suspend fun deleteLoanPlanIfUnused(planId: String): Result<Unit> = Result.success(Unit)
    }

    private class FakeDebtRepository : DebtRepository {
        val sampleProfile = DebtProfile(
            id = "debt:zhang",
            name = "张三",
            receivableAccountId = "debt:recv:zhang",
            payableAccountId = "debt:pay:zhang",
        )
        val summariesFlow = MutableStateFlow(
            listOf(
                DebtSummaryCalculator.summarize(
                    profile = sampleProfile,
                    asOfDate = LocalDate.of(2026, 11, 28),
                ),
            ),
        )
        var createdDebtRequest: CreateDebtProfileRequest? = null

        override fun observeDebtSummaries(remindDaysBefore: Int, asOfEpochMs: Long?): Flow<List<DebtProfileSummary>> =
            summariesFlow

        override fun observeDebtDetail(profileId: String, remindDaysBefore: Int, asOfEpochMs: Long?): Flow<DebtDetailSnapshot?> =
            MutableStateFlow(null)

        override suspend fun getDebtSummariesSnapshot(remindDaysBefore: Int, asOfEpochMs: Long?): List<DebtProfileSummary> =
            summariesFlow.value

        override suspend fun createDebtProfile(request: CreateDebtProfileRequest): DebtProfileCreatedResult {
            createdDebtRequest = request
            val recv = Account(
                id = "debt:recv:${request.id}",
                name = "${request.name} · 应收",
                type = AccountType.ASSET,
                subType = AccountSubType.RECEIVABLE,
                currency = request.currency,
            )
            val pay = Account(
                id = "debt:pay:${request.id}",
                name = "${request.name} · 应付",
                type = AccountType.LIABILITY,
                subType = AccountSubType.PAYABLE,
                currency = request.currency,
            )
            val profile = DebtProfile(
                id = request.id,
                name = request.name,
                receivableAccountId = recv.id,
                payableAccountId = pay.id,
                defaultDueAt = request.defaultDueAt,
                annualInterestRateDecimal = request.annualInterestRateDecimal,
                note = request.note,
            )
            return DebtProfileCreatedResult(profile, recv, pay)
        }

        override suspend fun updateDebtProfile(request: UpdateDebtProfileRequest): DebtProfile = error("unused")
        override suspend fun recordLend(request: DebtLendRequest): Transaction = error("unused")
        override suspend fun recordBorrow(request: DebtBorrowRequest): Transaction = error("unused")
        override suspend fun recordCollect(request: DebtCollectRequest): Transaction = error("unused")
        override suspend fun recordRepay(request: DebtRepayRequest): Transaction = error("unused")
        override suspend fun recordBadDebtWriteOff(request: DebtBadDebtWriteOffRequest): Transaction = error("unused")
        override suspend fun deleteDebtProfileIfUnused(profileId: String): Result<Unit> = Result.success(Unit)
    }

    private class FakeDebtReminderPrefsRepository : DebtReminderPreferencesRepository {
        private val flow = MutableStateFlow(DebtReminderPreferences())
        override val preferences: Flow<DebtReminderPreferences> = flow
        override suspend fun currentPreferences(): DebtReminderPreferences = flow.value
        override suspend fun setRemindersEnabled(enabled: Boolean) {
            flow.value = flow.value.copy(remindersEnabled = enabled)
        }
        override suspend fun setDefaultRemindDaysBefore(days: Int) {
            flow.value = flow.value.copy(defaultRemindDaysBefore = days)
        }
        override suspend fun markNotifiedOnDate(profileIds: Collection<String>, localDateIso: String) = Unit
        override suspend fun clearNotificationHistory(profileId: String?) = Unit
    }

    private class FakeReimbursementAndRefundRepository : ReimbursementAndRefundRepository {
        val overviewFlow = MutableStateFlow(ReimbursementOverviewSummary.empty())
        override fun observeReimbursementOverview(): Flow<ReimbursementOverviewSummary> = overviewFlow
        override fun observeReimbursementItem(advanceTransactionId: String): Flow<ReimbursementItemSummary?> =
            MutableStateFlow(null)
        override suspend fun settleReimbursement(request: SettleReimbursementRequest): SettleReimbursementResult = error("unused")
        override suspend fun batchSettleReimbursements(request: BatchSettleReimbursementsRequest): BatchSettleReimbursementsResult = error("unused")
        override fun observeExpenseRefundSummary(expenseTransactionId: String): Flow<ExpenseRefundSummary?> = MutableStateFlow(null)
        override fun observeRefundSummariesForExpenses(expenseTransactions: List<Transaction>): Flow<Map<String, ExpenseRefundSummary>> =
            MutableStateFlow(emptyMap())
        override suspend fun recordRefund(request: RecordRefundRequest): RecordRefundResult = error("unused")
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun switchesDisplayCurrencyAndHandlesThrottledVsForcedRefresh() = runTest(testDispatcher) {
        val investRepo = FakeInvestmentRepository()
        val creditRepo = FakeCreditCardRepository()
        val reminderPrefs = FakeReminderPrefsRepository()
        val loanRepo = FakeLoanRepository()
        val debtRepo = FakeDebtRepository()
        val debtReminderPrefs = FakeDebtReminderPrefsRepository()
        val reimburseRepo = FakeReimbursementAndRefundRepository()
        val marketRepo = FakeMarketDataRepository()
        val ledgerRepo = FakeLedgerRepository()
        val vm = AssetsViewModel(
            investmentRepository = investRepo,
            creditCardRepository = creditRepo,
            creditCardReminderPreferencesRepository = reminderPrefs,
            loanRepository = loanRepo,
            debtRepository = debtRepo,
            debtReminderPreferencesRepository = debtReminderPrefs,
            reimbursementAndRefundRepository = reimburseRepo,
            marketDataRepository = marketRepo,
            ledgerRepository = ledgerRepo,
            clock = NetworkClock { 1_764_216_000_000L },
        )

        val collector = backgroundScope.launch { vm.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(Currency.CNY, vm.uiState.value.displayCurrency)
        assertEquals(Money.fromDecimalString("10000.00", Currency.CNY), vm.uiState.value.summary.netWorthBase)
        assertEquals(1_764_216_000_000L, vm.uiState.value.lastUpdatedAtEpochMs)
        assertTrue("acct:cc" in vm.uiState.value.creditCardSummariesById)
        assertEquals(1, vm.uiState.value.loanSummaries.size)
        assertEquals("数码分期", vm.uiState.value.loanSummaries.single().plan.name)

        // Entry refresh uses throttled mode (forceRefresh = false) and stays quiet when throttled
        vm.onScreenEntered()
        advanceUntilIdle()
        assertEquals(listOf(false), marketRepo.refreshCalls)
        assertNull(vm.uiState.value.refreshNotice)

        // Switch to USD triggers portfolio summary re-observation
        vm.selectDisplayCurrency(Currency.USD)
        advanceUntilIdle()
        assertEquals(Currency.USD, vm.uiState.value.displayCurrency)
        assertEquals(Money.fromDecimalString("1388.89", Currency.USD), vm.uiState.value.summary.netWorthBase)

        // Forced manual refresh with failure surfaces cache-retained warning notice
        marketRepo.nextReport = MarketSyncReport(
            fxSummary = FxRefreshSummary(status = MarketSyncStatus.UPDATED, updatedCount = 6),
            quoteSummary = QuoteRefreshSummary(
                status = MarketSyncStatus.FAILED_CACHE_RETAINED,
                completedAt = 1_764_216_500_000L,
            ),
        )
        vm.refreshNow()
        advanceUntilIdle()
        assertEquals(listOf(false, true), marketRepo.refreshCalls)
        assertEquals(AssetsNoticeTone.WARNING, vm.uiState.value.refreshNotice?.tone)
        assertNotNull(vm.uiState.value.userMessage)

        collector.cancel()
    }

    @Test
    fun createsStandardAssetAndOpensFixedDepositWithCanonicalDecimalRate() = runTest(testDispatcher) {
        val investRepo = FakeInvestmentRepository()
        val creditRepo = FakeCreditCardRepository()
        val reminderPrefs = FakeReminderPrefsRepository()
        val loanRepo = FakeLoanRepository()
        val debtRepo = FakeDebtRepository()
        val debtReminderPrefs = FakeDebtReminderPrefsRepository()
        val reimburseRepo = FakeReimbursementAndRefundRepository()
        val marketRepo = FakeMarketDataRepository()
        val ledgerRepo = FakeLedgerRepository()
        val vm = AssetsViewModel(
            investmentRepository = investRepo,
            creditCardRepository = creditRepo,
            creditCardReminderPreferencesRepository = reminderPrefs,
            loanRepository = loanRepo,
            debtRepository = debtRepo,
            debtReminderPreferencesRepository = debtReminderPrefs,
            reimbursementAndRefundRepository = reimburseRepo,
            marketDataRepository = marketRepo,
            ledgerRepository = ledgerRepo,
            clock = NetworkClock { 1_764_216_000_000L },
        )

        val collector = backgroundScope.launch { vm.uiState.collect {} }
        advanceUntilIdle()

        var createdId: String? = null
        vm.createInvestmentAsset(
            CreateInvestmentAssetFormInput(
                assetClass = AssetClass.CRYPTO,
                name = "Bitcoin",
                symbol = "BTC",
                currency = Currency.USD,
                includeInNetWorth = true,
            ),
        ) { result ->
            createdId = result.getOrNull()
        }
        advanceUntilIdle()
        assertNotNull(createdId)
        assertEquals(AssetClass.CRYPTO, investRepo.createdAssetRequest?.assetClass)
        assertEquals("BTC", investRepo.createdAssetRequest?.symbol)

        var fdId: String? = null
        vm.createInvestmentAsset(
            CreateInvestmentAssetFormInput(
                assetClass = AssetClass.FIXED_DEPOSIT,
                name = "一年定期",
                symbol = "",
                currency = Currency.CNY,
                depositRatePercentText = "2.45",
                depositStartDateIso = "2026-01-01",
                depositMaturityDateIso = "2027-01-01",
                depositInterestMode = DepositInterestMode.SIMPLE_AT_MATURITY,
                depositPrincipalText = "50000",
                depositCashAccountId = "acct:debit",
            ),
        ) { result ->
            fdId = result.getOrNull()
        }
        advanceUntilIdle()
        assertNotNull(fdId)
        assertNotNull(investRepo.openedFixedDepositRequest)
        assertEquals("0.0245", investRepo.openedFixedDepositRequest!!.assetRequest.depositRateAnnualDecimal)
        assertEquals(Money.fromDecimalString("50000", Currency.CNY), investRepo.openedFixedDepositRequest!!.principal)

        // Create installment loan plan with canonical annual rate
        var createdLoanId: String? = null
        vm.createLoanPlan(
            CreateLoanPlanFormInput(
                name = "测试消费贷",
                method = LoanMethod.EQUAL_INSTALLMENT,
                currency = Currency.CNY,
                principalText = "24000",
                totalPeriodsText = "12",
                annualRatePercentText = "4.8",
                firstDueDateIso = "2026-12-20",
                monthlyRepayDayText = "20",
                paymentAccountId = "acct:debit",
                autoPost = true,
                remindDaysBeforeText = "3",
            ),
        ) { result ->
            createdLoanId = result.getOrNull()
        }
        advanceUntilIdle()
        assertNotNull(createdLoanId)
        assertEquals("0.048", loanRepo.createdLoanRequest?.annualRateDecimal)
        assertEquals(Money.fromDecimalString("24000", Currency.CNY).amountMinor, loanRepo.createdLoanRequest?.totalPrincipalMinor)
        assertTrue(loanRepo.createdLoanRequest?.autoPost == true)

        // Create debt profile with canonical rate & due date
        var createdDebtId: String? = null
        vm.createDebtProfile(
            CreateDebtProfileFormInput(
                name = "测试李四",
                currency = Currency.CNY,
                dueDateIso = "2026-12-31",
                annualInterestRatePercentText = "3.6",
                includeInNetWorth = true,
                note = "短期周转",
            ),
        ) { result ->
            createdDebtId = result.getOrNull()
        }
        advanceUntilIdle()
        assertNotNull(createdDebtId)
        assertEquals("测试李四", debtRepo.createdDebtRequest?.name)
        assertEquals("0.036", debtRepo.createdDebtRequest?.annualInterestRateDecimal)

        // Toggle excluded foldout
        assertFalse(vm.uiState.value.excludedExpanded)
        vm.toggleExcludedExpanded()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.excludedExpanded)

        // Create multiple debit & credit accounts and reconcile balance directly from AssetsViewModel
        var secondDebitId: String? = null
        vm.saveAccount(
            AccountFormSubmission(
                name = "招行储蓄卡",
                subType = AccountSubType.DEBIT_CARD,
                currency = Currency.CNY,
                icon = "account_balance",
                color = "#1565C0",
                includeInNetWorth = true,
                openingBalanceText = "12000",
            ),
        ) { result ->
            secondDebitId = result.getOrNull()
        }
        advanceUntilIdle()
        assertNotNull(secondDebitId)

        var creditId: String? = null
        vm.saveAccount(
            AccountFormSubmission(
                name = "建行信用卡",
                subType = AccountSubType.CREDIT_CARD,
                currency = Currency.CNY,
                icon = "credit_card",
                color = "#C62828",
                includeInNetWorth = true,
                creditLimitText = "30000",
                billingDayText = "10",
                dueDayText = "28",
                remindDaysBeforeText = "3",
            ),
        ) { result ->
            creditId = result.getOrNull()
        }
        advanceUntilIdle()
        assertNotNull(creditId)

        // Edit & reconcile existing debit account balance to ¥15,000
        val createdDebit = ledgerRepo.savedAccounts.first { it.first.id == secondDebitId }.first
        var reconcileErr: String? = "unset"
        vm.saveAccount(
            AccountFormSubmission(
                existingAccount = createdDebit,
                name = "招行工资卡",
                subType = AccountSubType.DEBIT_CARD,
                currency = Currency.CNY,
                icon = "account_balance",
                color = "#1565C0",
                includeInNetWorth = true,
                targetBalanceText = "15000",
            ),
        ) { result ->
            reconcileErr = result.exceptionOrNull()?.message
        }
        advanceUntilIdle()
        assertNull(reconcileErr)
        assertEquals(
            secondDebitId to Money.fromDecimalString("15000.00", Currency.CNY),
            ledgerRepo.reconciledBalances.single(),
        )

        collector.cancel()
    }
}
