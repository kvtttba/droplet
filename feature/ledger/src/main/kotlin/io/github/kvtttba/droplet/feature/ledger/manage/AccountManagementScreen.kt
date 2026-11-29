package io.github.kvtttba.droplet.feature.ledger.manage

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.kvtttba.droplet.core.model.AccountSubType
import io.github.kvtttba.droplet.core.model.AccountType
import io.github.kvtttba.droplet.core.ui.account.AccountCreationAction
import io.github.kvtttba.droplet.core.ui.account.AccountFormBottomSheet
import io.github.kvtttba.droplet.core.ui.account.AccountFormSubmission
import io.github.kvtttba.droplet.core.ui.account.AccountPresetTemplate
import io.github.kvtttba.droplet.core.ui.account.AccountTemplatePickerSheet
import io.github.kvtttba.droplet.core.ui.account.DropletColorAndIconPicker
import io.github.kvtttba.droplet.core.ui.component.DropletCard
import io.github.kvtttba.droplet.core.ui.component.DropletPillBadge
import io.github.kvtttba.droplet.core.ui.component.DropletSectionHeader
import io.github.kvtttba.droplet.core.ui.component.PrivacyAmountText
import io.github.kvtttba.droplet.core.ui.icon.DropletIconRegistry
import io.github.kvtttba.droplet.core.ui.theme.DropletTheme

@Composable
fun AccountManagementRoute(
    onNavigateBack: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AccountManagementViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            onShowMessage(msg)
            viewModel.clearUserMessage()
        }
    }

    AccountManagementScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onToggleShowArchived = viewModel::toggleShowArchived,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSaveAccountForm = viewModel::saveAccountForm,
        onSetArchived = viewModel::setArchived,
        onDeleteAccount = viewModel::deleteAccountIfUnused,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountManagementScreen(
    uiState: AccountManagementUiState,
    onNavigateBack: () -> Unit = {},
    onToggleShowArchived: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onSaveAccountForm: (AccountFormSubmission, (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onSetArchived: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteAccount: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var editingItem by remember { mutableStateOf<AccountWithBalance?>(null) }
    var showTemplatePicker by remember { mutableStateOf(false) }
    var pendingCreateTemplate by remember { mutableStateOf<AccountPresetTemplate?>(null) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_account_management"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                title = {
                    Column {
                        Text("账户管理", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "活跃账户 ${uiState.totalActiveCount} 个 · 支持多卡新建与余额校准",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    FilterChip(
                        selected = uiState.showArchived,
                        onClick = onToggleShowArchived,
                        label = {
                            Text(
                                text = "已归档 (${uiState.archivedAccounts.size})",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("account_toggle_archived"),
                    )
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showTemplatePicker = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("account_add_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "新建账户")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "account_search_bar") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("搜索账户名称、卡别或币种…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "清除搜索")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_search_input"),
                )
            }

            if (uiState.activeGroups.isEmpty()) {
                item(key = "empty_accounts") {
                    DropletCard {
                        Text(
                            text = if (uiState.searchQuery.isNotBlank()) {
                                "没有匹配「${uiState.searchQuery}」的活跃账户"
                            } else {
                                "暂无活跃账户，点击右下角 + 自由新建银行卡、信用卡或钱包"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            uiState.activeGroups.forEach { group ->
                item(key = "section_${group.title}") {
                    DropletSectionHeader(
                        title = group.title,
                        trailing = "${group.accounts.size} 个",
                    )
                }
                item(key = "card_${group.title}") {
                    DropletCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)) {
                        group.accounts.forEachIndexed { index, item ->
                            AccountManageRow(
                                item = item,
                                onClick = { editingItem = item },
                            )
                            if (index != group.accounts.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 52.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.showArchived && uiState.archivedAccounts.isNotEmpty()) {
                item(key = "section_archived") {
                    DropletSectionHeader(
                        title = "已归档账户",
                        trailing = "点击可恢复",
                    )
                }
                item(key = "card_archived") {
                    DropletCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    ) {
                        uiState.archivedAccounts.forEachIndexed { index, item ->
                            AccountManageRow(
                                item = item,
                                onClick = { editingItem = item },
                            )
                            if (index != uiState.archivedAccounts.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 52.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTemplatePicker) {
        AccountTemplatePickerSheet(
            includeSpecializedFlows = false,
            onDismiss = { showTemplatePicker = false },
            onSelectAction = { action ->
                showTemplatePicker = false
                if (action is AccountCreationAction.StandardAccount) {
                    pendingCreateTemplate = action.template
                }
            },
        )
    }

    pendingCreateTemplate?.let { template ->
        AccountFormBottomSheet(
            existing = null,
            presetTemplate = template,
            currentBalance = null,
            isSubmitting = uiState.isSaving,
            onDismiss = { pendingCreateTemplate = null },
            onSubmit = onSaveAccountForm,
        )
    }

    editingItem?.let { item ->
        AccountFormBottomSheet(
            existing = item.account,
            presetTemplate = null,
            currentBalance = item.balance,
            isSubmitting = uiState.isSaving,
            onDismiss = { editingItem = null },
            onSubmit = onSaveAccountForm,
            onSetArchived = onSetArchived,
            onDelete = onDeleteAccount,
        )
    }
}

@Composable
private fun AccountManageRow(
    item: AccountWithBalance,
    onClick: () -> Unit,
) {
    val account = item.account
    val semantic = DropletTheme.semanticColors
    val tintColor = DropletIconRegistry.parseColor(account.color, MaterialTheme.colorScheme.primary)
    val subtitleParts = buildList {
        add(AccountManagementViewModel.subTypeLabel(account.subType))
        add(account.currency.code)
        if (!account.includeInNetWorth) add("不计入总资产")
        if (account.subType == AccountSubType.CREDIT_CARD) {
            if (account.billingDay != null && account.dueDay != null) {
                add("账单${account.billingDay}日/还款${account.dueDay}日")
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
            .testTag("account_row_${account.name}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tintColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = DropletIconRegistry.resolve(account.icon),
                contentDescription = null,
                tint = tintColor,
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
                    text = account.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (account.isArchived) {
                    DropletPillBadge(
                        text = "已归档",
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitleParts.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            PrivacyAmountText(
                money = item.balance,
                style = MaterialTheme.typography.titleSmall,
                color = when {
                    account.type == AccountType.LIABILITY && item.balance.isNegative -> semantic.expense
                    item.balance.isPositive -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            account.creditLimit?.let { limit ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "额度",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PrivacyAmountText(
                        money = limit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ColorAndIconPicker(
    selectedColorHex: String,
    selectedIconKey: String,
    onColorSelect: (String) -> Unit,
    onIconSelect: (String) -> Unit,
) {
    DropletColorAndIconPicker(
        selectedColorHex = selectedColorHex,
        selectedIconKey = selectedIconKey,
        onColorSelect = onColorSelect,
        onIconSelect = onIconSelect,
    )
}
