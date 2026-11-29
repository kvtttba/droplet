package io.github.kvtttba.droplet.core.ui.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.kvtttba.droplet.core.model.Account
import io.github.kvtttba.droplet.core.model.AccountSubType
import io.github.kvtttba.droplet.core.model.AccountType
import io.github.kvtttba.droplet.core.model.Currency
import io.github.kvtttba.droplet.core.model.Money
import io.github.kvtttba.droplet.core.ui.component.DropletCard
import io.github.kvtttba.droplet.core.ui.component.PrivacyAmountText
import io.github.kvtttba.droplet.core.ui.icon.DropletIconRegistry
import io.github.kvtttba.droplet.core.ui.icon.DropletIcons

/**
 * Unified create / edit / balance-reconciliation submission payload shared by
 * AssetsViewModel and AccountManagementViewModel.
 */
data class AccountFormSubmission(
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

/**
 * Shared Material 3 account create / edit bottom sheet supporting:
 * - Pre-filled Yimu-style templates & 1-tap common bank names (招商/工行/建行/农行...)
 * - Multi-currency selection (CNY / USD / HKD) with opening balance FX rate
 * - Existing account balance reconciliation (auto-posts balanced Equity:OpeningBalance adjustment)
 * - Compatible subtype reclassification (e.g. moving Alipay/WeChat between Debit Card and Online Wallet)
 * - Credit card parameters (limit / billing day / due day / advance reminder days)
 * - Archive / restore & safe delete
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AccountFormBottomSheet(
    existing: Account?,
    presetTemplate: AccountPresetTemplate? = null,
    currentBalance: Money? = null,
    isSubmitting: Boolean = false,
    onDismiss: () -> Unit,
    onSubmit: (AccountFormSubmission, (String?) -> Unit) -> Unit,
    onSetArchived: ((String, Boolean) -> Unit)? = null,
    onDelete: ((String) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val formKey = existing?.id ?: presetTemplate?.id ?: "new_account"

    var name by remember(formKey) {
        mutableStateOf(existing?.name ?: presetTemplate?.defaultName.orEmpty())
    }
    var subType by remember(formKey) {
        mutableStateOf(existing?.subType ?: presetTemplate?.subType ?: AccountSubType.DEBIT_CARD)
    }
    var currency by remember(formKey) {
        mutableStateOf(existing?.currency ?: Currency.CNY)
    }
    var iconKey by remember(formKey) {
        mutableStateOf(existing?.icon ?: presetTemplate?.iconKey ?: "account_balance")
    }
    var colorHex by remember(formKey) {
        mutableStateOf(existing?.color ?: presetTemplate?.colorHex ?: "#1565C0")
    }
    var includeInNetWorth by remember(formKey) {
        mutableStateOf(existing?.includeInNetWorth ?: presetTemplate?.defaultIncludeInNetWorth ?: true)
    }
    var openingBalanceText by remember(formKey) { mutableStateOf("") }
    var targetBalanceText by remember(formKey) { mutableStateOf("") }
    var balanceRateText by remember(formKey, currency) {
        mutableStateOf(
            if (currency == Currency.DEFAULT) {
                ""
            } else {
                AccountTemplateCatalog.fallbackReferenceRateDecimal(currency)
            },
        )
    }
    var creditLimitText by remember(formKey) {
        mutableStateOf(
            existing?.creditLimit?.toBigDecimal()?.stripTrailingZeros()?.toPlainString().orEmpty(),
        )
    }
    var billingDayText by remember(formKey) { mutableStateOf(existing?.billingDay?.toString().orEmpty()) }
    var dueDayText by remember(formKey) { mutableStateOf(existing?.dueDay?.toString().orEmpty()) }
    var remindDaysText by remember(formKey) { mutableStateOf(existing?.remindDaysBefore?.toString().orEmpty()) }
    var errorMessage by remember(formKey) { mutableStateOf<String?>(null) }

    val isLiability = AccountTemplateCatalog.accountTypeForSubType(subType) == AccountType.LIABILITY
    val showBankQuickPicks = existing == null && (
        presetTemplate?.showBankQuickPicks == true ||
            (presetTemplate == null && (subType == AccountSubType.DEBIT_CARD || subType == AccountSubType.CREDIT_CARD))
        )
    val subTypeOptions = remember(existing, presetTemplate) {
        if (existing != null) {
            AccountTemplateCatalog.compatibleEditableSubTypes(existing.subType)
        } else {
            AccountTemplateCatalog.creatableSubTypes
        }
    }
    val canReconcileBalance = existing != null &&
        existing.subType != AccountSubType.INVEST_HOLDING &&
        existing.subType != AccountSubType.LOAN

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp)
                .testTag("account_editor_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val previewTint = DropletIconRegistry.parseColor(colorHex, MaterialTheme.colorScheme.primary)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(previewTint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = DropletIconRegistry.resolve(iconKey),
                        contentDescription = null,
                        tint = previewTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            existing != null -> "编辑账户"
                            presetTemplate != null -> "新建${presetTemplate.label}"
                            else -> "新建账户"
                        },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${AccountTemplateCatalog.groupTitleForSubType(subType)} · ${AccountTemplateCatalog.subTypeLabel(subType)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null
                },
                label = { Text("账户名称") },
                placeholder = {
                    Text(presetTemplate?.namePlaceholder ?: "如 招行储蓄卡 / 建行信用卡")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_name_input"),
            )

            if (showBankQuickPicks) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "常用银行快捷填入（可继续补卡尾号/别名）",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AccountTemplateCatalog.commonBanks) { bank ->
                            SuggestionChip(
                                onClick = {
                                    name = AccountTemplateCatalog.bankSuggestedName(bank, subType)
                                    errorMessage = null
                                },
                                label = { Text(bank, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("account_bank_chip_$bank"),
                            )
                        }
                    }
                }
            }

            // Account SubType selector
            if (subTypeOptions.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (existing == null) "账户类型" else "账户归类（同为资产账户可自由调整分组）",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        subTypeOptions.forEach { (typeOption, label) ->
                            FilterChip(
                                selected = subType == typeOption,
                                onClick = { subType = typeOption },
                                label = { Text(label) },
                                modifier = Modifier.testTag("account_subtype_${typeOption.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Currency selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (existing == null) "账户币种" else "账户币种（建账后锁定以保证复式一致）",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Currency.entries.forEach { ccy ->
                        FilterChip(
                            selected = currency == ccy,
                            onClick = {
                                currency = ccy
                                if (ccy != Currency.DEFAULT) {
                                    balanceRateText = AccountTemplateCatalog.fallbackReferenceRateDecimal(ccy)
                                }
                            },
                            label = { Text("${ccy.code} ${ccy.displayName}") },
                            enabled = existing == null,
                            modifier = Modifier.testTag("account_currency_${ccy.code.lowercase()}"),
                        )
                    }
                }
            }

            // Opening balance on creation OR Balance reconciliation on edit
            if (existing == null) {
                OutlinedTextField(
                    value = openingBalanceText,
                    onValueChange = {
                        openingBalanceText = AccountTemplateCatalog.sanitizeDecimalInput(it)
                        errorMessage = null
                    },
                    label = {
                        Text(
                            if (isLiability) {
                                "初始待还欠款（可选，自动平入期初权益）"
                            } else {
                                "初始余额（可选，自动平入期初权益）"
                            },
                        )
                    },
                    prefix = { Text("${currency.symbol} ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_opening_balance_input"),
                )

                if (currency != Currency.DEFAULT && openingBalanceText.isNotBlank()) {
                    OutlinedTextField(
                        value = balanceRateText,
                        onValueChange = {
                            balanceRateText = AccountTemplateCatalog.sanitizeDecimalInput(it, maxDecimals = 8)
                        },
                        label = { Text("期初折算汇率：1 ${currency.code} = ? ${Currency.DEFAULT.code}") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else if (canReconcileBalance) {
                DropletCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isLiability) "当前账面余额（负数为待还）" else "当前账面余额",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        PrivacyAmountText(
                            money = currentBalance ?: Money.zero(existing.currency),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = targetBalanceText,
                        onValueChange = {
                            targetBalanceText = AccountTemplateCatalog.sanitizeDecimalInput(
                                raw = it,
                                maxDecimals = 2,
                                allowNegative = !isLiability,
                            )
                            errorMessage = null
                        },
                        label = {
                            Text(
                                if (isLiability) {
                                    "校准当前待还欠款（留空不改，无欠款填 0）"
                                } else {
                                    "校准目标余额（留空不改，自动生成复式平账分录）"
                                },
                            )
                        },
                        prefix = { Text("${existing.currency.symbol} ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("account_reconcile_balance_input"),
                    )
                    if (existing.currency != Currency.DEFAULT && targetBalanceText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = balanceRateText,
                            onValueChange = {
                                balanceRateText = AccountTemplateCatalog.sanitizeDecimalInput(it, maxDecimals = 8)
                            },
                            label = { Text("校准折算汇率：1 ${existing.currency.code} = ? ${Currency.DEFAULT.code}") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Credit Card specific parameters
            if (subType == AccountSubType.CREDIT_CARD) {
                DropletCard(contentPadding = PaddingValues(12.dp)) {
                    Text(
                        text = "信用账户参数（可选）",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = creditLimitText,
                        onValueChange = {
                            creditLimitText = AccountTemplateCatalog.sanitizeDecimalInput(it)
                            errorMessage = null
                        },
                        label = { Text("信用额度 (${currency.code})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("account_credit_limit_input"),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = billingDayText,
                            onValueChange = { billingDayText = it.filter(Char::isDigit).take(2) },
                            label = { Text("账单日") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("account_billing_day_input"),
                        )
                        OutlinedTextField(
                            value = dueDayText,
                            onValueChange = { dueDayText = it.filter(Char::isDigit).take(2) },
                            label = { Text("还款日") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("account_due_day_input"),
                        )
                        OutlinedTextField(
                            value = remindDaysText,
                            onValueChange = { remindDaysText = it.filter(Char::isDigit).take(2) },
                            label = { Text("提前提醒") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("account_remind_days_input"),
                        )
                    }
                }
            }

            // Include in net worth toggle
            DropletCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("计入总资产", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "关闭后不计入可支配净资产（如公积金/医保卡/房产）",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = includeInNetWorth,
                        onCheckedChange = { includeInNetWorth = it },
                        modifier = Modifier.testTag("account_net_worth_switch"),
                    )
                }
            }

            // Color & Icon pickers
            DropletColorAndIconPicker(
                selectedColorHex = colorHex,
                selectedIconKey = iconKey,
                onColorSelect = { colorHex = it },
                onIconSelect = { iconKey = it },
            )

            // Save button
            Button(
                onClick = {
                    onSubmit(
                        AccountFormSubmission(
                            existingAccount = existing,
                            name = name,
                            subType = subType,
                            currency = currency,
                            icon = iconKey,
                            color = colorHex,
                            includeInNetWorth = includeInNetWorth,
                            openingBalanceText = openingBalanceText,
                            targetBalanceText = targetBalanceText,
                            balanceRateText = balanceRateText,
                            creditLimitText = creditLimitText,
                            billingDayText = billingDayText,
                            dueDayText = dueDayText,
                            remindDaysBeforeText = remindDaysText,
                        ),
                    ) { error ->
                        if (error == null) {
                            onDismiss()
                        } else {
                            errorMessage = error
                        }
                    }
                },
                enabled = !isSubmitting && name.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("account_save_button"),
            ) {
                Text(
                    when {
                        isSubmitting -> "保存中..."
                        existing == null -> "创建账户"
                        else -> "保存修改"
                    },
                )
            }

            if (existing != null && (onSetArchived != null || onDelete != null)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (onSetArchived != null) {
                        FilledTonalButton(
                            onClick = {
                                onSetArchived(existing.id, !existing.isArchived)
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("account_archive_button"),
                        ) {
                            Icon(DropletIcons.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (existing.isArchived) "恢复账户" else "归档隐藏")
                        }
                    }
                    if (onDelete != null) {
                        OutlinedButton(
                            onClick = {
                                onDelete(existing.id)
                                onDismiss()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                            modifier = Modifier.testTag("account_delete_button"),
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "删除", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DropletColorAndIconPicker(
    selectedColorHex: String,
    selectedIconKey: String,
    onColorSelect: (String) -> Unit,
    onIconSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "主题配色",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(DropletIconRegistry.colorPalette) { hex ->
                val color = DropletIconRegistry.parseColor(hex, Color(0xFF006970))
                val selected = hex.equals(selectedColorHex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(color)
                        .clickable { onColorSelect(hex) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "已选颜色",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Text(
            text = "图标",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(DropletIconRegistry.allOptions) { option ->
                val selected = option.key == selectedIconKey
                val tint = DropletIconRegistry.parseColor(selectedColorHex, MaterialTheme.colorScheme.primary)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) tint.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = if (selected) BorderStroke(1.5.dp, tint) else null,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onIconSelect(option.key) },
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = option.vector,
                            contentDescription = option.label,
                            tint = if (selected) tint else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
