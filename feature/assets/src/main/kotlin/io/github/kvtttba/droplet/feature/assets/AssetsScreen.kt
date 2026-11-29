package io.github.kvtttba.droplet.feature.assets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.kvtttba.droplet.core.domain.credit.CreditCardStatementStatus
import io.github.kvtttba.droplet.core.domain.credit.CreditCardStatementSummary
import io.github.kvtttba.droplet.core.domain.debt.DebtProfileStatus
import io.github.kvtttba.droplet.core.domain.debt.DebtProfileSummary
import io.github.kvtttba.droplet.core.domain.debt.DebtSummaryCalculator
import io.github.kvtttba.droplet.core.domain.investment.AccountValuation
import io.github.kvtttba.droplet.core.domain.investment.AssetOverviewGroup
import io.github.kvtttba.droplet.core.domain.investment.CurrencyDistribution
import io.github.kvtttba.droplet.core.domain.investment.PortfolioPositionValuation
import io.github.kvtttba.droplet.core.domain.investment.PositionValuationSource
import io.github.kvtttba.droplet.core.domain.loan.LoanPlanStatus
import io.github.kvtttba.droplet.core.domain.loan.LoanPlanSummary
import io.github.kvtttba.droplet.core.model.AccountSubType
import io.github.kvtttba.droplet.core.model.AssetClass
import io.github.kvtttba.droplet.core.model.Currency
import io.github.kvtttba.droplet.core.model.Money
import io.github.kvtttba.droplet.core.model.ReimburseState
import io.github.kvtttba.droplet.core.ui.account.AccountCreationAction
import io.github.kvtttba.droplet.core.ui.account.AccountFormBottomSheet
import io.github.kvtttba.droplet.core.ui.account.AccountFormSubmission
import io.github.kvtttba.droplet.core.ui.account.AccountPresetTemplate
import io.github.kvtttba.droplet.core.ui.account.AccountTemplateCatalog
import io.github.kvtttba.droplet.core.ui.account.AccountTemplatePickerSheet
import io.github.kvtttba.droplet.core.ui.component.DropletCard
import io.github.kvtttba.droplet.core.ui.component.DropletHeroCard
import io.github.kvtttba.droplet.core.ui.component.DropletPillBadge
import io.github.kvtttba.droplet.core.ui.component.LocalAmountsHidden
import io.github.kvtttba.droplet.core.ui.component.PrivacyAmountText
import io.github.kvtttba.droplet.core.ui.component.PrivacyToggleIconButton
import io.github.kvtttba.droplet.core.ui.icon.DropletIconRegistry
import io.github.kvtttba.droplet.core.ui.icon.DropletIcons
import io.github.kvtttba.droplet.core.ui.theme.DropletTheme
import io.github.kvtttba.droplet.core.ui.theme.tabularNums
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.launch

private const val AUTO_COLLAPSE_THRESHOLD = 6

@Composable
fun AssetsRoute(
    onToggleAmountsHidden: () -> Unit,
    onOpenInvestmentDetail: (String) -> Unit,
    onOpenCreditCardDetail: (String) -> Unit = {},
    onOpenLoanDetail: (String) -> Unit = {},
    onOpenDebtDetail: (String) -> Unit = {},
    onOpenReimbursementList: () -> Unit = {},
    onOpenMarketSyncSettings: () -> Unit = {},
    onOpenAccountManagement: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    openAccountTemplateRequest: Boolean = false,
    onConsumeOpenAccountTemplateRequest: () -> Unit = {},
    showFloatingActionButton: Boolean = true,
    modifier: Modifier = Modifier,
    viewModel: AssetsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenEntered()
    }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            onShowMessage(msg)
            viewModel.clearUserMessage()
        }
    }

    AssetsScreen(
        uiState = uiState,
        onToggleAmountsHidden = onToggleAmountsHidden,
        onSelectDisplayCurrency = viewModel::selectDisplayCurrency,
        onManualRefresh = viewModel::refreshNow,
        onOpenInvestmentDetail = onOpenInvestmentDetail,
        onOpenCreditCardDetail = onOpenCreditCardDetail,
        onOpenLoanDetail = onOpenLoanDetail,
        onOpenDebtDetail = onOpenDebtDetail,
        onOpenReimbursementList = onOpenReimbursementList,
        onOpenMarketSyncSettings = onOpenMarketSyncSettings,
        onOpenAccountManagement = onOpenAccountManagement,
        onToggleExcludedExpanded = viewModel::toggleExcludedExpanded,
        onDismissRefreshNotice = viewModel::dismissRefreshNotice,
        onSaveAccount = { submission, callback ->
            viewModel.saveAccount(submission) { result ->
                callback(result.exceptionOrNull()?.message)
            }
        },
        onSetAccountArchived = viewModel::setAccountArchived,
        onDeleteAccount = viewModel::deleteAccountIfUnused,
        onCreateAsset = { form, callback ->
            viewModel.createInvestmentAsset(form) { result ->
                callback(result.exceptionOrNull()?.message)
            }
        },
        onCreateLoan = { form, callback ->
            viewModel.createLoanPlan(form) { result ->
                callback(result.exceptionOrNull()?.message)
            }
        },
        onCreateDebtProfile = { form, callback ->
            viewModel.createDebtProfile(form) { result ->
                callback(result.exceptionOrNull()?.message)
            }
        },
        openAccountTemplateRequest = openAccountTemplateRequest,
        onConsumeOpenAccountTemplateRequest = onConsumeOpenAccountTemplateRequest,
        showFloatingActionButton = showFloatingActionButton,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetsScreen(
    uiState: AssetsUiState,
    onToggleAmountsHidden: () -> Unit,
    onSelectDisplayCurrency: (Currency) -> Unit = {},
    onManualRefresh: () -> Unit = {},
    onOpenInvestmentDetail: (String) -> Unit = {},
    onOpenCreditCardDetail: (String) -> Unit = {},
    onOpenLoanDetail: (String) -> Unit = {},
    onOpenDebtDetail: (String) -> Unit = {},
    onOpenReimbursementList: () -> Unit = {},
    onOpenMarketSyncSettings: () -> Unit = {},
    onOpenAccountManagement: () -> Unit = {},
    onToggleExcludedExpanded: () -> Unit = {},
    onDismissRefreshNotice: () -> Unit = {},
    onSaveAccount: (AccountFormSubmission, (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onSetAccountArchived: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteAccount: (String) -> Unit = {},
    onCreateAsset: (CreateInvestmentAssetFormInput, (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onCreateLoan: (CreateLoanPlanFormInput, (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onCreateDebtProfile: (CreateDebtProfileFormInput, (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    openAccountTemplateRequest: Boolean = false,
    onConsumeOpenAccountTemplateRequest: () -> Unit = {},
    showFloatingActionButton: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val amountsHidden = LocalAmountsHidden.current
    val semantic = DropletTheme.semanticColors
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var showTemplatePicker by remember { mutableStateOf(false) }
    var pendingCreateTemplate by remember { mutableStateOf<AccountPresetTemplate?>(null) }
    var editingValuation by remember { mutableStateOf<AccountValuation?>(null) }
    var showCreateAssetSheet by remember { mutableStateOf(false) }
    var initialAssetClassForSheet by remember { mutableStateOf<AssetClass?>(null) }
    var showCreateLoanSheet by remember { mutableStateOf(false) }
    var showCreateDebtSheet by remember { mutableStateOf(false) }

    LaunchedEffect(openAccountTemplateRequest) {
        if (openAccountTemplateRequest) {
            showTemplatePicker = true
            onConsumeOpenAccountTemplateRequest()
        }
    }

    // Per-group expand/collapse overrides; groups with > AUTO_COLLAPSE_THRESHOLD items auto-collapse
    var groupExpandedOverrides by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    fun isGroupExpanded(key: String, count: Int): Boolean =
        groupExpandedOverrides[key] ?: (count <= AUTO_COLLAPSE_THRESHOLD)
    fun toggleGroupExpanded(key: String, count: Int) {
        val current = isGroupExpanded(key, count)
        groupExpandedOverrides = groupExpandedOverrides + (key to !current)
    }

    val summary = uiState.summary
    val dailyAccounts = remember(summary.accountValuations) {
        summary.accountValuations.filter { it.group == AssetOverviewGroup.DAILY_CASH }
    }
    val onlineWalletAccounts = remember(summary.accountValuations) {
        summary.accountValuations.filter { it.group == AssetOverviewGroup.ONLINE_WALLET }
    }
    val storedValueAccounts = remember(summary.accountValuations) {
        summary.accountValuations.filter { it.group == AssetOverviewGroup.STORED_VALUE }
    }
    val creditAccounts = remember(summary.accountValuations) {
        summary.accountValuations.filter { it.group == AssetOverviewGroup.CREDIT }
    }
    val investCashAccounts = remember(summary.accountValuations) {
        summary.accountValuations.filter { it.account.subType == AccountSubType.INVEST_CASH }
    }
    val loanAccounts = remember(summary.accountValuations) {
        summary.accountValuations.filter { it.group == AssetOverviewGroup.LOAN }
    }
    val fixedAssetAccounts = remember(summary.accountValuations) {
        summary.accountValuations.filter { it.group == AssetOverviewGroup.FIXED_ASSET }
    }
    val debtReimburseAccounts = remember(summary.accountValuations) {
        summary.accountValuations.filter { it.group == AssetOverviewGroup.DEBT_AND_REIMBURSEMENT }
    }
    val sortedIncludedPositions = remember(summary.includedPositions) {
        summary.includedPositions.sortedWith(
            compareByDescending<PortfolioPositionValuation> { it.hasHolding }
                .thenByDescending { it.marketValueBase.amountMinor }
                .thenBy { it.asset.name },
        )
    }
    val excludedPositionsByAccountId = remember(summary.positions) {
        summary.positions.groupBy { it.asset.accountId }
    }

    val debtTotalsByCurrency = remember(uiState.debtSummaries) {
        DebtSummaryCalculator.aggregatePortfolioTotals(uiState.debtSummaries)
    }
    val primaryDebtTotals = debtTotalsByCurrency[uiState.displayCurrency]
        ?: debtTotalsByCurrency.values.firstOrNull()
    val investGroupNet = summary.groupSummaries
        .firstOrNull { it.group == AssetOverviewGroup.INVESTMENT }
        ?.netBase ?: summary.investmentTotals.marketValueBase

    Box(modifier = modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onManualRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("screen_assets"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "assets_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "资产总览",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "上次更新：${AssetsFormatters.formatShortTimestamp(uiState.lastUpdatedAtEpochMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("assets_last_updated"),
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenAccountManagement,
                                modifier = Modifier.testTag("assets_manage_accounts_button"),
                            ) {
                                Icon(
                                    imageVector = DropletIcons.AccountBalanceWallet,
                                    contentDescription = "管理全部与已归档账户",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = onManualRefresh,
                                enabled = !uiState.isRefreshing,
                                modifier = Modifier.testTag("assets_refresh_button"),
                            ) {
                                if (uiState.isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "手动刷新行情",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            IconButton(
                                onClick = onOpenMarketSyncSettings,
                                modifier = Modifier.testTag("assets_sync_settings_button"),
                            ) {
                                Icon(
                                    imageVector = DropletIcons.Tune,
                                    contentDescription = "行情同步与代理设置",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            PrivacyToggleIconButton(
                                amountsHidden = amountsHidden,
                                onToggle = onToggleAmountsHidden,
                            )
                        }
                    }
                }

                item(key = "assets_hero_card") {
                    DropletHeroCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "总净资产 (${uiState.displayCurrency.code})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Currency.entries.forEach { currency ->
                                    FilterChip(
                                        selected = uiState.displayCurrency == currency,
                                        onClick = { onSelectDisplayCurrency(currency) },
                                        label = { Text(currency.code, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier.testTag("assets_currency_${currency.code}"),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        PrivacyAmountText(
                            money = summary.netWorthBase,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.testTag("assets_net_worth"),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "总资产",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                PrivacyAmountText(
                                    money = summary.totalAssetsBase,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.testTag("assets_total_assets"),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "总负债",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                PrivacyAmountText(
                                    money = summary.totalLiabilitiesBase,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = semantic.expense,
                                    modifier = Modifier.testTag("assets_total_liabilities"),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        CurrencyDistributionBar(
                            distributions = summary.currencyDistributions,
                            totalAssetsBase = summary.totalAssetsBase,
                        )
                    }
                }

                // Yimu-style 3-column summary tiles: 报销 / 债务 / 理财
                item(key = "assets_quick_summary_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assets_quick_summary_row"),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickSummaryTile(
                            title = "报销",
                            line1Label = "可报",
                            line1Money = uiState.reimbursementOverview.primaryPendingTotal,
                            line1Color = if (uiState.reimbursementOverview.primaryPendingTotal.isPositive) {
                                semantic.warning
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            line2Text = "已结 ${uiState.reimbursementOverview.settledCount} 笔",
                            onClick = onOpenReimbursementList,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("assets_summary_tile_reimburse"),
                        )
                        QuickSummaryTile(
                            title = "债务",
                            line1Label = "应付",
                            line1Money = primaryDebtTotals?.totalPayable ?: Money.zero(uiState.displayCurrency),
                            line1Color = if (primaryDebtTotals?.totalPayable?.isPositive == true) {
                                semantic.expense
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            line2Label = "应收",
                            line2Money = primaryDebtTotals?.totalReceivable ?: Money.zero(uiState.displayCurrency),
                            line2Color = if (primaryDebtTotals?.totalReceivable?.isPositive == true) {
                                semantic.income
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            onClick = {
                                coroutineScope.launch {
                                    val idx = listState.layoutInfo.totalItemsCount - 2
                                    if (idx >= 0) listState.animateScrollToItem(idx)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("assets_summary_tile_debt"),
                        )
                        QuickSummaryTile(
                            title = "理财",
                            line1Label = "总额",
                            line1Money = investGroupNet,
                            line1Color = MaterialTheme.colorScheme.onSurface,
                            line2Label = "浮盈",
                            line2Money = summary.investmentTotals.unrealizedPnLBase,
                            line2Color = when {
                                summary.investmentTotals.unrealizedPnLBase.isPositive -> semantic.income
                                summary.investmentTotals.unrealizedPnLBase.isNegative -> semantic.expense
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            line2Signed = true,
                            onClick = {
                                coroutineScope.launch {
                                    // Scroll toward investments card
                                    val targetIdx = listState.layoutInfo.visibleItemsInfo
                                        .firstOrNull { it.key == "investments_card" }?.index ?: 5
                                    listState.animateScrollToItem(targetIdx.coerceAtLeast(0))
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("assets_summary_tile_invest"),
                        )
                    }
                }

                if (uiState.refreshNotice != null) {
                    item(key = "assets_refresh_notice") {
                        val container = when (uiState.refreshNotice.tone) {
                            AssetsNoticeTone.INFO -> MaterialTheme.colorScheme.secondaryContainer
                            AssetsNoticeTone.WARNING -> semantic.warningContainer
                            AssetsNoticeTone.ERROR -> MaterialTheme.colorScheme.errorContainer
                        }
                        val content = when (uiState.refreshNotice.tone) {
                            AssetsNoticeTone.INFO -> MaterialTheme.colorScheme.onSecondaryContainer
                            AssetsNoticeTone.WARNING -> semantic.warning
                            AssetsNoticeTone.ERROR -> MaterialTheme.colorScheme.onErrorContainer
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assets_refresh_notice"),
                            shape = RoundedCornerShape(14.dp),
                            color = container,
                            contentColor = content,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = uiState.refreshNotice.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = onDismissRefreshNotice) {
                                    Text("知道了", color = content)
                                }
                            }
                        }
                    }
                }

                // 1. 资金账户 (Cash & Bank Debit Cards — collapsible for 10+ cards)
                if (dailyAccounts.isNotEmpty()) {
                    item(key = "section_daily_cash") {
                        val dailyGroup = summary.groupSummaries
                            .firstOrNull { it.group == AssetOverviewGroup.DAILY_CASH }
                        val expanded = isGroupExpanded("daily_cash", dailyAccounts.size)
                        CollapsibleAccountGroupCard(
                            icon = DropletIcons.AccountBalance,
                            title = "资金账户 (${dailyAccounts.size})",
                            subtitle = if (expanded) "点击账户编辑或校准余额" else "点击展开查看 ${dailyAccounts.size} 个银行卡与现金账户",
                            amount = dailyGroup?.netBase ?: Money.zero(uiState.displayCurrency),
                            expanded = expanded,
                            onToggleExpanded = { toggleGroupExpanded("daily_cash", dailyAccounts.size) },
                            headerTestTag = "assets_group_header_daily_cash",
                        ) {
                            dailyAccounts.forEachIndexed { index, valuation ->
                                AccountValuationRow(
                                    valuation = valuation,
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { editingValuation = valuation },
                                )
                                if (index != dailyAccounts.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 48.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. 信贷账户 (Credit Cards, Huabei, Baitiao — collapsible for 10+ cards)
                if (creditAccounts.isNotEmpty()) {
                    item(key = "section_credit") {
                        val creditGroup = summary.groupSummaries
                            .firstOrNull { it.group == AssetOverviewGroup.CREDIT }
                        val expanded = isGroupExpanded("credit", creditAccounts.size)
                        CollapsibleAccountGroupCard(
                            icon = DropletIcons.CreditCard,
                            title = "信贷账户 (${creditAccounts.size})",
                            subtitle = if (expanded) "点击查看账单、额度与一键还款" else "点击展开查看 ${creditAccounts.size} 个信用账户",
                            amount = creditGroup?.netBase ?: Money.zero(uiState.displayCurrency),
                            amountColor = if ((creditGroup?.netBase?.isNegative) == true) {
                                semantic.expense
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            expanded = expanded,
                            onToggleExpanded = { toggleGroupExpanded("credit", creditAccounts.size) },
                            headerTestTag = "assets_group_header_credit",
                        ) {
                            creditAccounts.forEachIndexed { index, valuation ->
                                CreditAccountRow(
                                    valuation = valuation,
                                    statementSummary = uiState.creditCardSummariesById[valuation.account.id],
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { onOpenCreditCardDetail(valuation.account.id) },
                                )
                                if (index != creditAccounts.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. 网络钱包 (Alipay, WeChat, QQ Wallet, JD Finance — collapsible)
                if (onlineWalletAccounts.isNotEmpty()) {
                    item(key = "section_online_wallet") {
                        val walletGroup = summary.groupSummaries
                            .firstOrNull { it.group == AssetOverviewGroup.ONLINE_WALLET }
                        val expanded = isGroupExpanded("online_wallet", onlineWalletAccounts.size)
                        CollapsibleAccountGroupCard(
                            icon = DropletIcons.AccountBalanceWallet,
                            title = "网络钱包 (${onlineWalletAccounts.size})",
                            subtitle = if (expanded) "支付宝 / 微信 / QQ钱包等 · 点击编辑" else "点击展开查看 ${onlineWalletAccounts.size} 个网络钱包",
                            amount = walletGroup?.netBase ?: Money.zero(uiState.displayCurrency),
                            expanded = expanded,
                            onToggleExpanded = { toggleGroupExpanded("online_wallet", onlineWalletAccounts.size) },
                            headerTestTag = "assets_group_header_online_wallet",
                        ) {
                            onlineWalletAccounts.forEachIndexed { index, valuation ->
                                AccountValuationRow(
                                    valuation = valuation,
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { editingValuation = valuation },
                                )
                                if (index != onlineWalletAccounts.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 48.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. 充值账户 (Membership Cards, Transit, Meal Card, Deposits — collapsible)
                if (storedValueAccounts.isNotEmpty()) {
                    item(key = "section_stored_value") {
                        val storedGroup = summary.groupSummaries
                            .firstOrNull { it.group == AssetOverviewGroup.STORED_VALUE }
                        val expanded = isGroupExpanded("stored_value", storedValueAccounts.size)
                        CollapsibleAccountGroupCard(
                            icon = DropletIcons.CardMembership,
                            title = "充值账户 (${storedValueAccounts.size})",
                            subtitle = if (expanded) "会员卡 / 公交卡 / 饭卡 / 押金 · 点击编辑" else "点击展开查看 ${storedValueAccounts.size} 个充值账户",
                            amount = storedGroup?.netBase ?: Money.zero(uiState.displayCurrency),
                            expanded = expanded,
                            onToggleExpanded = { toggleGroupExpanded("stored_value", storedValueAccounts.size) },
                            headerTestTag = "assets_group_header_stored_value",
                        ) {
                            storedValueAccounts.forEachIndexed { index, valuation ->
                                AccountValuationRow(
                                    valuation = valuation,
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { editingValuation = valuation },
                                )
                                if (index != storedValueAccounts.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 48.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. 投资理财 (Holdings + Invest Cash)
                item(key = "section_investments_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "投资理财",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilledTonalButton(
                            onClick = {
                                initialAssetClassForSheet = null
                                showCreateAssetSheet = true
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("assets_add_investment_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "新建标的",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                item(key = "investments_card") {
                    val investTotals = summary.investmentTotals
                    val investItemCount = sortedIncludedPositions.size + investCashAccounts.size
                    val expanded = isGroupExpanded("investments", investItemCount)
                    CollapsibleAccountGroupCard(
                        icon = DropletIcons.CandlestickChart,
                        title = "投资理财 ($investItemCount)",
                        subtitle = "${investTotals.activePositionCount} 项持仓 · ${investCashAccounts.size} 个资金户",
                        amount = investGroupNet,
                        expanded = expanded,
                        onToggleExpanded = { toggleGroupExpanded("investments", investItemCount) },
                        headerTestTag = "assets_group_header_investments",
                    ) {
                        if (sortedIncludedPositions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val unrealizedColor = if (investTotals.unrealizedPnLBase.isNegative) {
                                    semantic.expense
                                } else {
                                    semantic.income
                                }
                                val unrealizedBg = if (investTotals.unrealizedPnLBase.isNegative) {
                                    semantic.expenseContainer
                                } else {
                                    semantic.incomeContainer
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = unrealizedBg,
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Text(
                                            text = "累计浮盈 ${AssetsFormatters.formatPercentSigned(investTotals.unrealizedReturnPctDecimal, "")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = unrealizedColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        PrivacyAmountText(
                                            money = investTotals.unrealizedPnLBase,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = unrealizedColor,
                                            showPositiveSign = true,
                                            modifier = Modifier.testTag("assets_investment_unrealized_pnl"),
                                        )
                                    }
                                }
                                val dailyChange = investTotals.dailyChangeBase
                                val dailyColor = when {
                                    dailyChange == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                    dailyChange.isNegative -> semantic.expense
                                    else -> semantic.income
                                }
                                val dailyBg = when {
                                    dailyChange == null -> MaterialTheme.colorScheme.surfaceContainerLow
                                    dailyChange.isNegative -> semantic.expenseContainer
                                    else -> semantic.incomeContainer
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = dailyBg,
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Text(
                                            text = "当日涨跌 ${AssetsFormatters.formatPercentSigned(investTotals.dailyChangePctDecimal, "")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = dailyColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (dailyChange != null) {
                                            PrivacyAmountText(
                                                money = dailyChange,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = dailyColor,
                                                showPositiveSign = true,
                                            )
                                        } else {
                                            Text(
                                                text = "--",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = dailyColor,
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                            sortedIncludedPositions.forEachIndexed { index, position ->
                                InvestmentPositionRow(
                                    position = position,
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { onOpenInvestmentDetail(position.asset.id) },
                                )
                                if (index != sortedIncludedPositions.lastIndex || investCashAccounts.isNotEmpty()) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        } else if (investCashAccounts.isEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "尚未添加投资标的",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "支持 A股、基金、ETF、港美股、黄金、加密货币（8 位小数）、定期存款与银行理财。",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        if (investCashAccounts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "投资资金户 / 保险",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                            )
                            investCashAccounts.forEachIndexed { idx, acctVal ->
                                AccountValuationRow(
                                    valuation = acctVal,
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { editingValuation = acctVal },
                                )
                                if (idx != investCashAccounts.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 48.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. 分期贷款 (Installment Loans)
                item(key = "section_loans_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "分期贷款",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilledTonalButton(
                            onClick = { showCreateLoanSheet = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("assets_add_loan_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "新建贷款",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                item(key = "section_loans") {
                    val loanSummaries = uiState.loanSummaries
                    val linkedLoanAccountIds = remember(loanSummaries) {
                        loanSummaries.map { it.plan.loanAccountId }.toSet()
                    }
                    val standaloneLoanAccounts = remember(loanAccounts, linkedLoanAccountIds) {
                        loanAccounts.filter { it.account.id !in linkedLoanAccountIds }
                    }
                    val loanGroupNet = summary.groupSummaries
                        .firstOrNull { it.group == AssetOverviewGroup.LOAN }
                        ?.netBase ?: Money.zero(uiState.displayCurrency)
                    val activeLoanCount = loanSummaries.count { !it.isPaidOff }
                    val loanTotalCount = loanSummaries.size + standaloneLoanAccounts.size
                    val expanded = isGroupExpanded("loans", loanTotalCount)

                    CollapsibleAccountGroupCard(
                        icon = DropletIcons.ReceiptLong,
                        title = "分期贷款 ($loanTotalCount)",
                        subtitle = if (loanSummaries.isNotEmpty()) {
                            "$activeLoanCount 笔进行中 · 点击查看计划与还款"
                        } else {
                            "等额本息 / 等额本金 / 固定手续费分期"
                        },
                        amount = loanGroupNet,
                        amountColor = if (loanGroupNet.isNegative) {
                            semantic.expense
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        expanded = expanded,
                        onToggleExpanded = { toggleGroupExpanded("loans", loanTotalCount) },
                        headerTestTag = "assets_group_header_loans",
                    ) {
                        if (loanSummaries.isNotEmpty()) {
                            loanSummaries.forEachIndexed { index, loanSummary ->
                                LoanPlanOverviewRow(
                                    summary = loanSummary,
                                    onClick = { onOpenLoanDetail(loanSummary.plan.id) },
                                )
                                if (index != loanSummaries.lastIndex || standaloneLoanAccounts.isNotEmpty()) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        } else if (standaloneLoanAccounts.isEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "尚未添加分期贷款",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "支持房贷、车贷、消费贷与信用卡分期，自动拆算逐期本息、到期自动入账与提前提醒。",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        if (standaloneLoanAccounts.isNotEmpty()) {
                            standaloneLoanAccounts.forEachIndexed { index, valuation ->
                                AccountValuationRow(
                                    valuation = valuation,
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { editingValuation = valuation },
                                )
                                if (index != standaloneLoanAccounts.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 48.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 7. 实物资产 / 二手货物 (House, Car, Custom Fixed Assets)
                if (fixedAssetAccounts.isNotEmpty()) {
                    item(key = "section_fixed_assets") {
                        val fixedGroup = summary.groupSummaries
                            .firstOrNull { it.group == AssetOverviewGroup.FIXED_ASSET }
                        val expanded = isGroupExpanded("fixed_assets", fixedAssetAccounts.size)
                        CollapsibleAccountGroupCard(
                            icon = DropletIcons.DirectionsCar,
                            title = "实物资产 (${fixedAssetAccounts.size})",
                            subtitle = if (expanded) "房产 / 车辆 / 大件实物 · 点击编辑或估值校准" else "点击展开查看 ${fixedAssetAccounts.size} 项实物资产",
                            amount = fixedGroup?.netBase ?: Money.zero(uiState.displayCurrency),
                            expanded = expanded,
                            onToggleExpanded = { toggleGroupExpanded("fixed_assets", fixedAssetAccounts.size) },
                            headerTestTag = "assets_group_header_fixed_assets",
                        ) {
                            fixedAssetAccounts.forEachIndexed { index, valuation ->
                                AccountValuationRow(
                                    valuation = valuation,
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { editingValuation = valuation },
                                )
                                if (index != fixedAssetAccounts.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 48.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 8. 往来借贷 (Counterparty Debts)
                item(key = "section_debts_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "往来借贷",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilledTonalButton(
                            onClick = { showCreateDebtSheet = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("assets_add_debt_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "新建往来人",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                item(key = "section_debts") {
                    val debtSummaries = uiState.debtSummaries
                    val linkedDebtAccountIds = remember(debtSummaries) {
                        buildSet {
                            debtSummaries.forEach { ds ->
                                ds.profile.receivableAccountId?.let(::add)
                                ds.profile.payableAccountId?.let(::add)
                            }
                        }
                    }
                    val standaloneDebtAccounts = remember(debtReimburseAccounts, linkedDebtAccountIds) {
                        debtReimburseAccounts.filter {
                            it.account.subType != AccountSubType.REIMBURSEMENT &&
                                it.account.id !in linkedDebtAccountIds
                        }
                    }
                    val debtOnlyValuations = remember(debtReimburseAccounts) {
                        debtReimburseAccounts.filter { it.account.subType != AccountSubType.REIMBURSEMENT }
                    }
                    val debtGroupNetMinor = debtOnlyValuations
                        .fold(0L) { acc, item -> Math.addExact(acc, item.baseBalance.amountMinor) }
                    val debtGroupNet = Money(debtGroupNetMinor, uiState.displayCurrency)
                    val activeDebtCount = debtSummaries.count { it.hasOutstandingBalance }
                    val debtTotalCount = debtSummaries.size + standaloneDebtAccounts.size
                    val expanded = isGroupExpanded("debts", debtTotalCount)

                    CollapsibleAccountGroupCard(
                        icon = DropletIcons.CardGiftcard,
                        title = "往来借贷 ($debtTotalCount)",
                        subtitle = if (debtSummaries.isNotEmpty()) {
                            "$activeDebtCount 位未结清 · 应收 / 应付按对象聚合"
                        } else {
                            "借出、借入、分次收还含息与坏账核销"
                        },
                        amount = debtGroupNet,
                        amountColor = when {
                            debtGroupNet.isNegative -> semantic.expense
                            debtGroupNet.isPositive -> semantic.income
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        expanded = expanded,
                        onToggleExpanded = { toggleGroupExpanded("debts", debtTotalCount) },
                        headerTestTag = "assets_group_header_debts",
                    ) {
                        if (primaryDebtTotals != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = semantic.incomeContainer.copy(alpha = 0.72f),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Text(
                                            text = "别人欠我 (${primaryDebtTotals.currency.code})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = semantic.income,
                                        )
                                        PrivacyAmountText(
                                            money = primaryDebtTotals.totalReceivable,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = semantic.income,
                                            modifier = Modifier.testTag("assets_debt_total_receivable"),
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = semantic.expenseContainer.copy(alpha = 0.72f),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Text(
                                            text = "我欠别人 (${primaryDebtTotals.currency.code})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = semantic.expense,
                                        )
                                        PrivacyAmountText(
                                            money = primaryDebtTotals.totalPayable,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = semantic.expense,
                                            modifier = Modifier.testTag("assets_debt_total_payable"),
                                        )
                                    }
                                }
                            }
                        }

                        if (debtSummaries.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            debtSummaries.forEachIndexed { index, debtSummary ->
                                DebtProfileOverviewRow(
                                    summary = debtSummary,
                                    onClick = { onOpenDebtDetail(debtSummary.profile.id) },
                                )
                                if (index != debtSummaries.lastIndex || standaloneDebtAccounts.isNotEmpty()) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        } else if (standaloneDebtAccounts.isEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "尚未添加往来借贷对象",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "按往来人统一管理应收与应付余额，支持分次还本付息、约定还款提醒与坏账核销。",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        if (standaloneDebtAccounts.isNotEmpty()) {
                            standaloneDebtAccounts.forEachIndexed { index, valuation ->
                                AccountValuationRow(
                                    valuation = valuation,
                                    displayCurrency = uiState.displayCurrency,
                                    onClick = { editingValuation = valuation },
                                )
                                if (index != standaloneDebtAccounts.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 48.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 9. 待报销 (Pending Reimbursement)
                item(key = "section_reimbursements") {
                    val reimburseOverview = uiState.reimbursementOverview
                    DropletCard(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onOpenReimbursementList)
                            .testTag("assets_reimbursement_entry"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(semantic.warningContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = DropletIcons.ReceiptLong,
                                    contentDescription = null,
                                    tint = semantic.warning,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "待报销",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    DropletPillBadge(
                                        text = if (reimburseOverview.pendingCount > 0) {
                                            "${reimburseOverview.pendingCount} 笔待报销"
                                        } else {
                                            "已全部结清"
                                        },
                                        containerColor = if (reimburseOverview.pendingCount > 0) {
                                            semantic.warningContainer
                                        } else {
                                            semantic.incomeContainer
                                        },
                                        contentColor = if (reimburseOverview.pendingCount > 0) {
                                            semantic.warning
                                        } else {
                                            semantic.income
                                        },
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "已结清 ${reimburseOverview.settledCount} 笔 · 点击批量确认到账或差额转支出",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                PrivacyAmountText(
                                    money = reimburseOverview.primaryPendingTotal,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (reimburseOverview.primaryPendingTotal.isPositive) {
                                        semantic.warning
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.testTag("assets_reimbursement_pending_total"),
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "进入待报销管理",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        if (reimburseOverview.pendingItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            reimburseOverview.pendingItems.take(3).forEachIndexed { idx, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = item.advanceTransaction.payee?.takeIf { it.isNotBlank() }
                                                ?: "待报销垫付",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (item.derivedState == ReimburseState.PARTIAL) {
                                            DropletPillBadge(
                                                text = "部分报销",
                                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    PrivacyAmountText(
                                        money = item.remainingPendingAmount,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = semantic.warning,
                                    )
                                }
                                if (idx != reimburseOverview.pendingItems.take(3).lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                    )
                                }
                            }
                        }
                    }
                }

                // 10. 不计入总资产 (Excluded from Net Worth — Collapsible)
                if (summary.excludedAccountValuations.isNotEmpty()) {
                    item(key = "section_excluded_accounts") {
                        DropletCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onToggleExcludedExpanded)
                                    .padding(vertical = 4.dp)
                                    .testTag("assets_excluded_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = DropletIcons.Archive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "不计入总资产 (${summary.excludedAccountValuations.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = if (uiState.excludedExpanded) "点击收起" else "点击展开查看明细",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                PrivacyAmountText(
                                    money = summary.excludedNetWorthBase,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (uiState.excludedExpanded) {
                                        Icons.Rounded.KeyboardArrowUp
                                    } else {
                                        Icons.Rounded.KeyboardArrowDown
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            if (uiState.excludedExpanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                summary.excludedAccountValuations.forEachIndexed { index, valuation ->
                                    val linkedPositions = excludedPositionsByAccountId[valuation.account.id].orEmpty()
                                    val primaryLinkedAssetId = linkedPositions.firstOrNull()?.asset?.id
                                    val linkedLoanPlanId = uiState.loanSummaries
                                        .firstOrNull { it.plan.loanAccountId == valuation.account.id }
                                        ?.plan?.id
                                    val linkedDebtProfileId = uiState.debtSummaries
                                        .firstOrNull {
                                            it.profile.receivableAccountId == valuation.account.id ||
                                                it.profile.payableAccountId == valuation.account.id
                                        }
                                        ?.profile?.id
                                    val excludedClick: () -> Unit = when {
                                        valuation.account.subType == AccountSubType.CREDIT_CARD -> {
                                            { onOpenCreditCardDetail(valuation.account.id) }
                                        }
                                        linkedLoanPlanId != null -> {
                                            { onOpenLoanDetail(linkedLoanPlanId) }
                                        }
                                        linkedDebtProfileId != null -> {
                                            { onOpenDebtDetail(linkedDebtProfileId) }
                                        }
                                        primaryLinkedAssetId != null -> {
                                            { onOpenInvestmentDetail(primaryLinkedAssetId) }
                                        }
                                        else -> {
                                            { editingValuation = valuation }
                                        }
                                    }
                                    AccountValuationRow(
                                        valuation = valuation,
                                        displayCurrency = uiState.displayCurrency,
                                        onClick = excludedClick,
                                    )
                                    if (index != summary.excludedAccountValuations.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 48.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Yimu-style bottom-right "+" FAB dedicated to creating any account type
        // (Hosted by outer Scaffold in DropletApp so Snackbars automatically sit above the FAB.)
        if (showFloatingActionButton) {
            FloatingActionButton(
                onClick = { showTemplatePicker = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("assets_add_account_fab"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "新建账户",
                )
            }
        }
    }

    if (showTemplatePicker) {
        AccountTemplatePickerSheet(
            includeSpecializedFlows = true,
            onDismiss = { showTemplatePicker = false },
            onSelectAction = { action ->
                showTemplatePicker = false
                when (action) {
                    is AccountCreationAction.StandardAccount -> {
                        pendingCreateTemplate = action.template
                    }
                    is AccountCreationAction.InvestmentAsset -> {
                        initialAssetClassForSheet = action.initialAssetClass
                        showCreateAssetSheet = true
                    }
                    AccountCreationAction.InstallmentLoan -> {
                        showCreateLoanSheet = true
                    }
                    is AccountCreationAction.CounterpartyDebt -> {
                        showCreateDebtSheet = true
                    }
                    AccountCreationAction.Reimbursement -> {
                        onOpenReimbursementList()
                    }
                }
            },
        )
    }

    pendingCreateTemplate?.let { template ->
        AccountFormBottomSheet(
            existing = null,
            presetTemplate = template,
            currentBalance = null,
            isSubmitting = uiState.isSavingAccount,
            onDismiss = { pendingCreateTemplate = null },
            onSubmit = onSaveAccount,
        )
    }

    editingValuation?.let { valuation ->
        AccountFormBottomSheet(
            existing = valuation.account,
            presetTemplate = null,
            currentBalance = valuation.originalBalance,
            isSubmitting = uiState.isSavingAccount,
            onDismiss = { editingValuation = null },
            onSubmit = onSaveAccount,
            onSetArchived = onSetAccountArchived,
            onDelete = onDeleteAccount,
        )
    }

    if (showCreateAssetSheet) {
        CreateInvestmentAssetSheet(
            availableCashAccounts = uiState.availableCashAccounts,
            availableHoldingAccounts = uiState.availableHoldingAccounts,
            isSubmitting = uiState.isCreatingAsset,
            initialAssetClass = initialAssetClassForSheet,
            onDismiss = {
                showCreateAssetSheet = false
                initialAssetClassForSheet = null
            },
            onSubmit = onCreateAsset,
        )
    }

    if (showCreateLoanSheet) {
        CreateLoanPlanSheet(
            availablePaymentAccounts = uiState.availableLoanPaymentAccounts.ifEmpty { uiState.availableCashAccounts },
            availableExpenseCategories = uiState.availableExpenseCategories,
            isSubmitting = uiState.isCreatingLoan,
            onDismiss = { showCreateLoanSheet = false },
            onSubmit = onCreateLoan,
        )
    }

    if (showCreateDebtSheet) {
        CreateDebtProfileSheet(
            isSubmitting = uiState.isCreatingDebtProfile,
            onDismiss = { showCreateDebtSheet = false },
            onSubmit = onCreateDebtProfile,
        )
    }
}

@Composable
private fun QuickSummaryTile(
    title: String,
    line1Label: String,
    line1Money: Money,
    line1Color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    line2Label: String? = null,
    line2Money: Money? = null,
    line2Color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    line2Signed: Boolean = false,
    line2Text: String? = null,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "$line1Label:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PrivacyAmountText(
                    money = line1Money,
                    style = MaterialTheme.typography.labelSmall,
                    color = line1Color,
                )
            }
            if (line2Label != null && line2Money != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "$line2Label:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrivacyAmountText(
                        money = line2Money,
                        style = MaterialTheme.typography.labelSmall,
                        color = line2Color,
                        showPositiveSign = line2Signed,
                    )
                }
            } else if (line2Text != null) {
                Text(
                    text = line2Text,
                    style = MaterialTheme.typography.labelSmall,
                    color = line2Color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CollapsibleAccountGroupCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    amount: Money,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    headerTestTag: String,
    amountColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    DropletCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onToggleExpanded)
                .padding(vertical = 2.dp)
                .testTag(headerTestTag),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            PrivacyAmountText(
                money = amount,
                style = MaterialTheme.typography.titleMedium,
                color = amountColor,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (expanded) {
                    Icons.Rounded.KeyboardArrowUp
                } else {
                    Icons.Rounded.KeyboardArrowDown
                },
                contentDescription = if (expanded) "收起分组" else "展开分组",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            content()
        }
    }
}

@Composable
private fun DebtProfileOverviewRow(
    summary: DebtProfileSummary,
    onClick: () -> Unit,
) {
    val semantic = DropletTheme.semanticColors
    val profile = summary.profile
    val accent = when {
        summary.netBalance.isPositive -> semantic.income
        summary.netBalance.isNegative -> semantic.expense
        else -> MaterialTheme.colorScheme.primary
    }

    val (statusLabel, statusBg, statusFg) = when (summary.status) {
        DebtProfileStatus.SETTLED -> Triple("已结清", semantic.incomeContainer, semantic.income)
        DebtProfileStatus.OVERDUE -> Triple(
            "逾期 ${summary.overdueDays} 天",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
        DebtProfileStatus.DUE_SOON -> Triple(
            if (summary.isDueToday) "今日到期" else "${summary.daysUntilDue}天后到期",
            semantic.warningContainer,
            semantic.warning,
        )
        DebtProfileStatus.ACTIVE -> Triple(
            summary.daysUntilDue?.let { "剩 ${it} 天" } ?: "进行中",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag("assets_debt_${profile.name}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = profile.name.take(1),
                style = MaterialTheme.typography.titleSmall,
                color = accent,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                DropletPillBadge(
                    text = statusLabel,
                    containerColor = statusBg,
                    contentColor = statusFg,
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            val detailParts = buildList {
                add(summary.currency.code)
                summary.dueDate?.let { add("约定 ${AssetsFormatters.formatLocalDateIso(it)}") }
                if (summary.transactionCount > 0) add("${summary.transactionCount} 笔往来")
            }
            Text(
                text = detailParts.joinToString(" · "),
                style = MaterialTheme.typography.labelSmall.tabularNums(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = when {
                    summary.netBalance.isPositive -> "对方净欠我"
                    summary.netBalance.isNegative -> "我净欠对方"
                    else -> "净余额"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrivacyAmountText(
                money = summary.netBalance.abs(),
                style = MaterialTheme.typography.titleSmall,
                color = accent,
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "查看往来借贷详情",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun LoanPlanOverviewRow(
    summary: LoanPlanSummary,
    onClick: () -> Unit,
) {
    val semantic = DropletTheme.semanticColors
    val plan = summary.plan
    val accent = DropletIconRegistry.parseColor("#AD1457", MaterialTheme.colorScheme.primary)

    val (statusLabel, statusBg, statusFg) = when (summary.status) {
        LoanPlanStatus.PAID_OFF -> Triple("已结清", semantic.incomeContainer, semantic.income)
        LoanPlanStatus.OVERDUE -> Triple(
            "逾期 ${summary.overdueDays} 天",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
        LoanPlanStatus.DUE_SOON -> Triple(
            if (summary.isNextDueToday) "今日到期" else "${summary.daysUntilNextDue}天后到期",
            semantic.warningContainer,
            semantic.warning,
        )
        LoanPlanStatus.ACTIVE -> Triple(
            if (plan.autoPost) "自动入账" else "剩 ${summary.remainingPeriods} 期",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }

    val progress = if (summary.totalPrincipal.isPositive) {
        BigDecimal.valueOf(summary.paidPrincipal.amountMinor)
            .divide(BigDecimal.valueOf(summary.totalPrincipal.amountMinor), 4, RoundingMode.HALF_UP)
            .toFloat()
            .coerceIn(0f, 1f)
    } else {
        1f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag("assets_loan_${plan.name}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DropletIcons.ReceiptLong,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = plan.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    DropletPillBadge(
                        text = statusLabel,
                        containerColor = statusBg,
                        contentColor = statusFg,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${AssetsFormatters.loanMethodLabel(plan.method)} · 剩 ${summary.remainingPeriods}/${summary.totalPeriods} 期 · 每月 ${plan.monthlyRepayDay} 日",
                    style = MaterialTheme.typography.labelSmall.tabularNums(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "待还本金",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PrivacyAmountText(
                    money = summary.remainingPrincipal,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (summary.remainingPrincipal.isPositive) semantic.expense else semantic.income,
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "查看分期贷款详情",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = if (summary.isPaidOff) semantic.income else accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
        )

        summary.nextPendingInstallment?.let { next ->
            Spacer(modifier = Modifier.height(8.dp))
            val dueDateText = summary.nextDueDate?.let { AssetsFormatters.formatLocalDateIso(it) }
                ?: AssetsFormatters.formatIsoDate(next.dueAt, summary.zoneId)
            val bannerBg = when (summary.status) {
                LoanPlanStatus.OVERDUE -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                LoanPlanStatus.DUE_SOON -> semantic.warningContainer.copy(alpha = 0.75f)
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            }
            val bannerFg = when (summary.status) {
                LoanPlanStatus.OVERDUE -> MaterialTheme.colorScheme.onErrorContainer
                LoanPlanStatus.DUE_SOON -> semantic.warning
                else -> MaterialTheme.colorScheme.onSurface
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = bannerBg,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "下期第 ${next.periodNumber} 期 · $dueDateText",
                        style = MaterialTheme.typography.labelMedium.tabularNums(),
                        color = bannerFg,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "应还",
                            style = MaterialTheme.typography.labelSmall,
                            color = bannerFg,
                        )
                        PrivacyAmountText(
                            money = Money(next.totalDueMinor, plan.currency),
                            style = MaterialTheme.typography.titleSmall,
                            color = bannerFg,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvestmentPositionRow(
    position: PortfolioPositionValuation,
    displayCurrency: Currency,
    onClick: () -> Unit,
) {
    val amountsHidden = LocalAmountsHidden.current
    val semantic = DropletTheme.semanticColors
    val asset = position.asset
    val accentColor = DropletIconRegistry.parseColor(
        AssetsFormatters.assetClassColorHex(asset.assetClass),
        MaterialTheme.colorScheme.primary,
    )
    val pnlColor = when {
        position.unrealizedPnLOriginal.isPositive -> semantic.income
        position.unrealizedPnLOriginal.isNegative -> semantic.expense
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag("assets_position_${asset.symbol}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when (asset.assetClass) {
                        AssetClass.FIXED_DEPOSIT -> DropletIcons.Savings
                        AssetClass.BANK_WEALTH -> DropletIcons.AccountBalance
                        AssetClass.GOLD -> DropletIcons.Payments
                        else -> DropletIcons.TrendingUp
                    },
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = asset.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    DropletPillBadge(
                        text = AssetsFormatters.assetClassLabel(asset.assetClass),
                        containerColor = accentColor.copy(alpha = 0.12f),
                        contentColor = accentColor,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                val depositVal = position.fixedDepositValuation
                if (asset.assetClass == AssetClass.FIXED_DEPOSIT && depositVal != null) {
                    Text(
                        text = "年化 ${AssetsFormatters.formatAnnualRatePercent(depositVal.annualRateDecimal)} · " +
                            "${AssetsFormatters.fixedDepositStatusLabel(depositVal.status)} " +
                            "${depositVal.elapsedDays}/${depositVal.totalTermDays}天",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    val priceText = AssetsFormatters.formatUnitPrice(
                        price = position.effectiveUnitPrice,
                        currency = asset.currency,
                        hidden = false,
                    )
                    val qtyText = AssetsFormatters.formatQuantityWithUnit(
                        quantity = position.holdingQuantity,
                        assetClass = asset.assetClass,
                        symbol = asset.symbol,
                        hidden = amountsHidden,
                    )
                    Text(
                        text = "${asset.symbol} · $priceText · $qtyText",
                        style = MaterialTheme.typography.bodySmall.tabularNums(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (position.valuationSource == PositionValuationSource.MANUAL_OVERRIDE ||
                        position.valuationSource == PositionValuationSource.COST_BASIS_FALLBACK
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))
                        DropletPillBadge(
                            text = AssetsFormatters.valuationSourceBadge(
                                position.valuationSource,
                                position.bankWealthValuationMode,
                            ),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                PrivacyAmountText(
                    money = position.marketValueOriginal,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (asset.currency != displayCurrency) {
                    PrivacyAmountText(
                        money = position.marketValueBase,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PrivacyAmountText(
                        money = position.unrealizedPnLOriginal,
                        style = MaterialTheme.typography.labelSmall,
                        color = pnlColor,
                        showPositiveSign = true,
                    )
                    val pct = AssetsFormatters.formatPercentSigned(position.unrealizedReturnPctDecimal, "")
                    if (pct.isNotEmpty()) {
                        Text(
                            text = pct,
                            style = MaterialTheme.typography.labelSmall.tabularNums(),
                            color = pnlColor,
                        )
                    }
                }
            }
        }

        val depositVal = position.fixedDepositValuation
        if (asset.assetClass == AssetClass.FIXED_DEPOSIT && depositVal != null && depositVal.totalTermDays > 0L) {
            Spacer(modifier = Modifier.height(8.dp))
            val progress = BigDecimal.valueOf(depositVal.elapsedDays)
                .divide(BigDecimal.valueOf(depositVal.totalTermDays), 4, RoundingMode.HALF_UP)
                .toFloat()
                .coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun AccountValuationRow(
    valuation: AccountValuation,
    displayCurrency: Currency,
    onClick: (() -> Unit)? = null,
) {
    val semantic = DropletTheme.semanticColors
    val account = valuation.account
    val accent = DropletIconRegistry.parseColor(account.color, MaterialTheme.colorScheme.primary)
    val amountColor = if (valuation.originalBalance.isNegative) {
        semantic.expense
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 10.dp)
            .testTag("assets_account_${account.name}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = DropletIconRegistry.resolve(account.icon),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${AccountTemplateCatalog.subTypeLabel(account.subType)} · ${account.currency.code}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            PrivacyAmountText(
                money = valuation.originalBalance,
                style = MaterialTheme.typography.titleSmall,
                color = amountColor,
            )
            if (account.currency != displayCurrency) {
                PrivacyAmountText(
                    money = valuation.baseBalance,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (onClick != null) {
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "编辑账户",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun CreditAccountRow(
    valuation: AccountValuation,
    statementSummary: CreditCardStatementSummary?,
    displayCurrency: Currency,
    onClick: () -> Unit,
) {
    val semantic = DropletTheme.semanticColors
    val account = valuation.account
    val accent = DropletIconRegistry.parseColor(account.color, MaterialTheme.colorScheme.primary)
    val usedMoney = statementSummary?.usedLimit ?: Money(
        if (valuation.originalBalance.amountMinor < 0L) Math.negateExact(valuation.originalBalance.amountMinor) else 0L,
        account.currency,
    )
    val overpayment = statementSummary?.overpayment ?: Money(
        if (valuation.originalBalance.amountMinor > 0L) valuation.originalBalance.amountMinor else 0L,
        account.currency,
    )
    val limitMoney = statementSummary?.creditLimit ?: account.creditLimit
    val availableMoney = statementSummary?.availableCredit ?: limitMoney?.let { limit ->
        Money(Math.addExact(limit.amountMinor, valuation.originalBalance.amountMinor).coerceAtLeast(0L), account.currency)
    }

    val (statusLabel, statusContainer, statusContent) = when (statementSummary?.status) {
        CreditCardStatementStatus.OVERDUE -> Triple(
            "已逾期 ${statementSummary.overdueDays} 天",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
        CreditCardStatementStatus.DUE_SOON -> Triple(
            if (statementSummary.isDueToday) "今日还款" else "${statementSummary.daysUntilCurrentDue}天后还款",
            semantic.warningContainer,
            semantic.warning,
        )
        CreditCardStatementStatus.PENDING -> Triple(
            statementSummary.daysUntilCurrentDue?.let { "${it}天后还款" } ?: "待还款",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
        CreditCardStatementStatus.PAID_OFF -> Triple(
            "本期已还清",
            semantic.incomeContainer,
            semantic.income,
        )
        CreditCardStatementStatus.UNCONFIGURED, null -> Triple(
            "点此设账单日",
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    val countdownMeta = buildList {
        if (statementSummary != null && statementSummary.lastStatementDate != null) {
            val billPart = when {
                statementSummary.isBillingDayToday -> "今日出账"
                statementSummary.daysUntilNextBilling != null -> "${statementSummary.daysUntilNextBilling}天后出账"
                else -> account.billingDay?.let { "账单日 ${it}日" }.orEmpty()
            }
            if (billPart.isNotEmpty()) add(billPart)
        } else {
            account.billingDay?.let { add("账单日 ${it}日") }
        }

        if (statementSummary != null && statementSummary.currentStatementDueDate != null) {
            val duePart = when {
                statementSummary.status == CreditCardStatementStatus.OVERDUE ->
                    "还款日 ${account.dueDay}日 · 已逾期${statementSummary.overdueDays}天"
                statementSummary.isDueToday ->
                    "今日到期还款"
                statementSummary.daysUntilDisplayDue != null ->
                    "还款日 ${account.dueDay}日 · ${statementSummary.daysUntilDisplayDue}天后"
                else -> "还款日 ${account.dueDay}日"
            }
            add(duePart)
        } else {
            account.dueDay?.let { add("还款日 ${it}日") }
        }
    }.joinToString(" · ")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag("assets_credit_card_${account.name}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DropletIconRegistry.resolve(account.icon),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = account.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    DropletPillBadge(
                        text = statusLabel,
                        containerColor = statusContainer,
                        contentColor = statusContent,
                    )
                }
                if (countdownMeta.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = countdownMeta,
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                PrivacyAmountText(
                    money = valuation.originalBalance,
                    style = MaterialTheme.typography.titleSmall,
                    color = when {
                        valuation.originalBalance.isNegative -> semantic.expense
                        valuation.originalBalance.isPositive -> semantic.income
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                )
                if (account.currency != displayCurrency) {
                    PrivacyAmountText(
                        money = valuation.baseBalance,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "查看信用卡账单",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }

        if (statementSummary != null && statementSummary.remainingStatementDue.isPositive) {
            Spacer(modifier = Modifier.height(8.dp))
            val dueBg = when (statementSummary.status) {
                CreditCardStatementStatus.OVERDUE -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                CreditCardStatementStatus.DUE_SOON -> semantic.warningContainer.copy(alpha = 0.75f)
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            }
            val dueTextColor = when (statementSummary.status) {
                CreditCardStatementStatus.OVERDUE -> MaterialTheme.colorScheme.onErrorContainer
                CreditCardStatementStatus.DUE_SOON -> semantic.warning
                else -> MaterialTheme.colorScheme.onSurface
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = dueBg,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (statementSummary.status == CreditCardStatementStatus.OVERDUE) {
                            "本期账单剩余应还（已逾期）"
                        } else {
                            "本期账单剩余应还"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = dueTextColor,
                    )
                    PrivacyAmountText(
                        money = statementSummary.remainingStatementDue,
                        style = MaterialTheme.typography.titleSmall,
                        color = dueTextColor,
                    )
                }
            }
        } else if (overpayment.isPositive) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "含溢缴款",
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.income,
                )
                PrivacyAmountText(
                    money = overpayment,
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.income,
                    showPositiveSign = true,
                )
            }
        }

        if (limitMoney != null && limitMoney.isPositive && availableMoney != null) {
            val usedRatio = BigDecimal.valueOf(usedMoney.amountMinor)
                .divide(BigDecimal.valueOf(limitMoney.amountMinor), 4, RoundingMode.HALF_UP)
            val progress = usedRatio.toFloat().coerceIn(0f, 1f)
            val usedPctLabel = statementSummary?.utilizationPctDecimal?.let { "$it%" }
                ?: "${usedRatio.multiply(BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).toPlainString()}%"

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = when {
                    progress >= 0.8f -> semantic.expense
                    progress >= 0.6f -> semantic.warning
                    else -> MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "已用",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrivacyAmountText(
                        money = usedMoney,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "($usedPctLabel)",
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "可用",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrivacyAmountText(
                        money = availableMoney,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyDistributionBar(
    distributions: List<CurrencyDistribution>,
    totalAssetsBase: Money,
) {
    val semantic = DropletTheme.semanticColors
    val byCurrency = distributions.associateBy { it.currency }
    val cnyDist = byCurrency[Currency.CNY]
    val usdDist = byCurrency[Currency.USD]
    val hkdDist = byCurrency[Currency.HKD]

    val cnyWeight = cnyDist?.let { AssetsFormatters.computeBarWeight(it.assetSharePctDecimal) } ?: 0f
    val usdWeight = usdDist?.let { AssetsFormatters.computeBarWeight(it.assetSharePctDecimal) } ?: 0f
    val hkdWeight = hkdDist?.let { AssetsFormatters.computeBarWeight(it.assetSharePctDecimal) } ?: 0f
    val hasPositiveAssets = totalAssetsBase.isPositive && (cnyWeight + usdWeight + hkdWeight > 0f)

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("assets_currency_distribution"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (hasPositiveAssets) {
                if (cnyWeight > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(cnyWeight)
                            .height(8.dp)
                            .background(semantic.cnyBar),
                    )
                }
                if (usdWeight > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(usdWeight)
                            .height(8.dp)
                            .background(semantic.usdBar),
                    )
                }
                if (hkdWeight > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(hkdWeight)
                            .height(8.dp)
                            .background(semantic.hkdBar),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CurrencyLegendDot(
                color = semantic.cnyBar,
                label = "CNY ${AssetsFormatters.formatSharePercent(cnyDist?.assetSharePctDecimal ?: "0")}",
            )
            CurrencyLegendDot(
                color = semantic.usdBar,
                label = "USD ${AssetsFormatters.formatSharePercent(usdDist?.assetSharePctDecimal ?: "0")}",
            )
            CurrencyLegendDot(
                color = semantic.hkdBar,
                label = "HKD ${AssetsFormatters.formatSharePercent(hkdDist?.assetSharePctDecimal ?: "0")}",
            )
        }
    }
}

@Composable
private fun CurrencyLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.tabularNums(),
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
        )
    }
}
