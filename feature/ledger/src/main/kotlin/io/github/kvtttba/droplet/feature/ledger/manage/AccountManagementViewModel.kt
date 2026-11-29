package io.github.kvtttba.droplet.feature.ledger.manage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.kvtttba.droplet.core.database.repository.AccountMutationHelper
import io.github.kvtttba.droplet.core.database.repository.LedgerRepository
import io.github.kvtttba.droplet.core.database.repository.SaveOrUpdateAccountInput
import io.github.kvtttba.droplet.core.model.Account
import io.github.kvtttba.droplet.core.model.AccountSubType
import io.github.kvtttba.droplet.core.model.AccountType
import io.github.kvtttba.droplet.core.model.Currency
import io.github.kvtttba.droplet.core.model.Money
import io.github.kvtttba.droplet.core.ui.account.AccountFormSubmission
import io.github.kvtttba.droplet.core.ui.account.AccountTemplateCatalog
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountWithBalance(
    val account: Account,
    val balance: Money,
    val transactionCount: Int,
)

data class AccountSectionGroup(
    val title: String,
    val accounts: List<AccountWithBalance>,
)

data class AccountManagementUiState(
    val activeGroups: List<AccountSectionGroup> = emptyList(),
    val archivedAccounts: List<AccountWithBalance> = emptyList(),
    val showArchived: Boolean = false,
    val searchQuery: String = "",
    val totalActiveCount: Int = 0,
    val isSaving: Boolean = false,
    val userMessage: String? = null,
)

data class AccountSaveRequest(
    val existingAccount: Account? = null,
    val name: String,
    val subType: AccountSubType,
    val currency: Currency,
    val icon: String,
    val color: String,
    val includeInNetWorth: Boolean,
    val openingBalanceText: String = "",
    val openingRateText: String = "",
    val targetBalanceText: String = "",
    val creditLimitText: String = "",
    val billingDayText: String = "",
    val dueDayText: String = "",
    val remindDaysBeforeText: String = "",
)

@HiltViewModel
class AccountManagementViewModel @Inject constructor(
    private val repository: LedgerRepository,
) : ViewModel() {

    private val showArchivedFlow = MutableStateFlow(false)
    private val searchQueryFlow = MutableStateFlow("")
    private val isSavingFlow = MutableStateFlow(false)
    private val userMessageFlow = MutableStateFlow<String?>(null)

    private val filtersFlow = combine(
        showArchivedFlow,
        searchQueryFlow,
        isSavingFlow,
        userMessageFlow,
    ) { showArchived, query, isSaving, message ->
        FilterAndRuntime(showArchived, query, isSaving, message)
    }

    val uiState: StateFlow<AccountManagementUiState> = combine(
        repository.observeOperationalAccounts(includeArchived = true),
        repository.observeAccountBalances(),
        filtersFlow,
    ) { accounts, balances, runtime ->
        val balanceByAccount = balances.associateBy { it.accountId }
        val enriched = accounts.map { account ->
            val row = balanceByAccount[account.id]
            val money = if (row != null && row.currency == account.currency) {
                Money(row.balanceMinor, account.currency)
            } else {
                Money.zero(account.currency)
            }
            AccountWithBalance(
                account = account,
                balance = money,
                transactionCount = row?.transactionCount ?: 0,
            )
        }
        val activeAll = enriched.filterNot { it.account.isArchived }
        val archivedAll = enriched.filter { it.account.isArchived }

        val keyword = runtime.searchQuery.trim()
        fun matchesQuery(item: AccountWithBalance): Boolean {
            if (keyword.isEmpty()) return true
            val acct = item.account
            return acct.name.contains(keyword, ignoreCase = true) ||
                acct.currency.code.contains(keyword, ignoreCase = true) ||
                subTypeLabel(acct.subType).contains(keyword, ignoreCase = true) ||
                AccountTemplateCatalog.groupTitleForSubType(acct.subType).contains(keyword, ignoreCase = true)
        }

        val activeFiltered = activeAll.filter(::matchesQuery)
        val archivedFiltered = archivedAll.filter(::matchesQuery)

        val groups = activeFiltered
            .groupBy { AccountTemplateCatalog.groupTitleForSubType(it.account.subType) }
            .entries
            .sortedBy { entry ->
                entry.value.minOfOrNull { AccountTemplateCatalog.groupOrderForSubType(it.account.subType) }
                    ?: Int.MAX_VALUE
            }
            .map { (title, list) ->
                AccountSectionGroup(
                    title = title,
                    accounts = list.sortedWith(compareBy({ it.account.sortOrder }, { it.account.name })),
                )
            }

        AccountManagementUiState(
            activeGroups = groups,
            archivedAccounts = archivedFiltered,
            showArchived = runtime.showArchived,
            searchQuery = runtime.searchQuery,
            totalActiveCount = activeAll.size,
            isSaving = runtime.isSaving,
            userMessage = runtime.userMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountManagementUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun toggleShowArchived() {
        showArchivedFlow.update { !it }
    }

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
    }

    fun saveAccountForm(
        submission: AccountFormSubmission,
        onComplete: (String?) -> Unit = {},
    ) {
        saveAccountInternal(
            input = SaveOrUpdateAccountInput(
                existingAccount = submission.existingAccount,
                name = submission.name,
                subType = submission.subType,
                currency = submission.currency,
                icon = submission.icon,
                color = submission.color,
                includeInNetWorth = submission.includeInNetWorth,
                openingBalanceText = submission.openingBalanceText,
                targetBalanceText = submission.targetBalanceText,
                balanceRateText = submission.balanceRateText,
                creditLimitText = submission.creditLimitText,
                billingDayText = submission.billingDayText,
                dueDayText = submission.dueDayText,
                remindDaysBeforeText = submission.remindDaysBeforeText,
            ),
            onComplete = onComplete,
        )
    }

    fun saveAccount(
        request: AccountSaveRequest,
        onComplete: (Boolean) -> Unit = {},
    ) {
        saveAccountInternal(
            input = SaveOrUpdateAccountInput(
                existingAccount = request.existingAccount,
                name = request.name,
                subType = request.subType,
                currency = request.currency,
                icon = request.icon,
                color = request.color,
                includeInNetWorth = request.includeInNetWorth,
                openingBalanceText = request.openingBalanceText,
                targetBalanceText = request.targetBalanceText,
                balanceRateText = request.openingRateText,
                creditLimitText = request.creditLimitText,
                billingDayText = request.billingDayText,
                dueDayText = request.dueDayText,
                remindDaysBeforeText = request.remindDaysBeforeText,
            ),
            onComplete = { error -> onComplete(error == null) },
        )
    }

    private fun saveAccountInternal(
        input: SaveOrUpdateAccountInput,
        onComplete: (String?) -> Unit,
    ) {
        viewModelScope.launch {
            isSavingFlow.value = true
            val result = runCatching {
                AccountMutationHelper.saveOrUpdate(
                    repository = repository,
                    input = input,
                    nowEpochMs = System.currentTimeMillis(),
                )
            }
            isSavingFlow.value = false

            result.onSuccess { saved ->
                userMessageFlow.value = when {
                    saved.created && saved.postedOpeningBalance ->
                        "账户「${saved.account.name}」已创建并自动生成期初余额复式分录"
                    saved.created ->
                        "账户「${saved.account.name}」已创建"
                    saved.reconciledBalance ->
                        "账户「${saved.account.name}」已更新并完成余额校准"
                    else ->
                        "账户「${saved.account.name}」已更新"
                }
                onComplete(null)
            }.onFailure { err ->
                val msg = err.message ?: "保存账户失败"
                userMessageFlow.value = msg
                onComplete(msg)
            }
        }
    }

    fun setArchived(accountId: String, archived: Boolean) {
        viewModelScope.launch {
            runCatching {
                repository.setAccountArchived(accountId, archived)
            }.onSuccess {
                userMessageFlow.value = if (archived) "账户已归档" else "账户已恢复"
            }.onFailure { err ->
                userMessageFlow.value = err.message ?: "操作失败"
            }
        }
    }

    fun deleteAccountIfUnused(accountId: String) {
        viewModelScope.launch {
            repository.deleteAccountIfUnused(accountId)
                .onSuccess { userMessageFlow.value = "账户已删除" }
                .onFailure { err -> userMessageFlow.value = err.message ?: "删除失败" }
        }
    }

    fun clearUserMessage() {
        userMessageFlow.value = null
    }

    private data class FilterAndRuntime(
        val showArchived: Boolean,
        val searchQuery: String,
        val isSaving: Boolean,
        val userMessage: String?,
    )

    companion object {
        val creatableSubTypes: List<Pair<AccountSubType, String>>
            get() = AccountTemplateCatalog.creatableSubTypes

        fun subTypeLabel(subType: AccountSubType): String =
            AccountTemplateCatalog.subTypeLabel(subType)

        fun accountTypeForSubType(subType: AccountSubType): AccountType =
            AccountTemplateCatalog.accountTypeForSubType(subType)
    }
}
