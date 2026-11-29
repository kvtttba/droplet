package io.github.kvtttba.droplet.core.ui.account

import io.github.kvtttba.droplet.core.model.AccountSubType
import io.github.kvtttba.droplet.core.model.AccountType
import io.github.kvtttba.droplet.core.model.AssetClass
import io.github.kvtttba.droplet.core.model.Currency

/**
 * Target flow invoked when the user taps an item inside the Yimu-style account creation sheet.
 */
sealed interface AccountCreationAction {
    data class StandardAccount(val template: AccountPresetTemplate) : AccountCreationAction
    data class InvestmentAsset(val initialAssetClass: AssetClass? = null) : AccountCreationAction
    data object InstallmentLoan : AccountCreationAction
    data class CounterpartyDebt(val preferPayable: Boolean) : AccountCreationAction
    data object Reimbursement : AccountCreationAction
}

data class AccountPresetTemplate(
    val id: String,
    val label: String,
    val subType: AccountSubType,
    val iconKey: String,
    val colorHex: String,
    val defaultName: String = "",
    val namePlaceholder: String = "如 招行储蓄卡 / 工行工资卡",
    val showBankQuickPicks: Boolean = false,
    val allowSubTypeSelection: Boolean = false,
    val defaultIncludeInNetWorth: Boolean = true,
)

data class AccountTemplateItem(
    val id: String,
    val label: String,
    val iconKey: String,
    val colorHex: String,
    val action: AccountCreationAction,
)

data class AccountTemplateSection(
    val id: String,
    val title: String,
    val items: List<AccountTemplateItem>,
)

/**
 * Shared Yimu-inspired account template catalog, subtype labeling, grouping metadata,
 * and common bank quick-name presets used across Assets, Account Management, and Ledger Editor.
 */
object AccountTemplateCatalog {

    val commonBanks: List<String> = listOf(
        "招行",
        "工行",
        "建行",
        "农行",
        "中行",
        "交行",
        "邮储",
        "中信",
        "光大",
        "民生",
        "广发",
        "浦发",
        "平安",
        "兴业",
        "华夏",
    )

    val creatableSubTypes: List<Pair<AccountSubType, String>> = listOf(
        AccountSubType.DEBIT_CARD to "银行卡/储蓄卡",
        AccountSubType.CASH to "现金",
        AccountSubType.ONLINE_WALLET to "网络钱包",
        AccountSubType.CREDIT_CARD to "信用账户",
        AccountSubType.STORED_VALUE to "充值账户",
        AccountSubType.INVEST_CASH to "投资资金户",
        AccountSubType.FIXED_ASSET to "实物资产",
        AccountSubType.LOAN to "分期贷款",
        AccountSubType.RECEIVABLE to "应收/借出",
        AccountSubType.PAYABLE to "应付/借入",
    )

    val editableAssetSubTypes: List<Pair<AccountSubType, String>> = listOf(
        AccountSubType.DEBIT_CARD to "银行卡/储蓄卡",
        AccountSubType.CASH to "现金",
        AccountSubType.ONLINE_WALLET to "网络钱包",
        AccountSubType.STORED_VALUE to "充值账户",
        AccountSubType.INVEST_CASH to "投资资金户",
        AccountSubType.FIXED_ASSET to "实物资产",
    )

    fun compatibleEditableSubTypes(current: AccountSubType): List<Pair<AccountSubType, String>> =
        when (current) {
            AccountSubType.CASH,
            AccountSubType.DEBIT_CARD,
            AccountSubType.ONLINE_WALLET,
            AccountSubType.STORED_VALUE,
            AccountSubType.INVEST_CASH,
            AccountSubType.FIXED_ASSET,
            -> editableAssetSubTypes
            else -> listOf(current to subTypeLabel(current))
        }

    fun subTypeLabel(subType: AccountSubType): String = when (subType) {
        AccountSubType.CASH -> "现金"
        AccountSubType.DEBIT_CARD -> "储蓄卡"
        AccountSubType.ONLINE_WALLET -> "网络钱包"
        AccountSubType.CREDIT_CARD -> "信用账户"
        AccountSubType.STORED_VALUE -> "充值账户"
        AccountSubType.INVEST_CASH -> "投资资金户"
        AccountSubType.INVEST_HOLDING -> "投资持仓"
        AccountSubType.FIXED_ASSET -> "实物资产"
        AccountSubType.LOAN -> "分期贷款"
        AccountSubType.RECEIVABLE -> "应收借出"
        AccountSubType.PAYABLE -> "应付借入"
        AccountSubType.REIMBURSEMENT -> "待报销"
        AccountSubType.CATEGORY -> "分类"
        AccountSubType.TRADING -> "币种对冲"
        AccountSubType.OPENING -> "期初权益"
    }

    fun accountTypeForSubType(subType: AccountSubType): AccountType = when (subType) {
        AccountSubType.CREDIT_CARD,
        AccountSubType.LOAN,
        AccountSubType.PAYABLE,
        -> AccountType.LIABILITY
        else -> AccountType.ASSET
    }

    fun groupTitleForSubType(subType: AccountSubType): String = when (subType) {
        AccountSubType.CASH,
        AccountSubType.DEBIT_CARD,
        -> "资金账户"
        AccountSubType.ONLINE_WALLET -> "网络钱包"
        AccountSubType.CREDIT_CARD -> "信贷账户"
        AccountSubType.STORED_VALUE -> "充值账户"
        AccountSubType.INVEST_CASH,
        AccountSubType.INVEST_HOLDING,
        -> "投资理财"
        AccountSubType.FIXED_ASSET -> "实物资产"
        AccountSubType.LOAN -> "分期贷款"
        AccountSubType.RECEIVABLE,
        AccountSubType.PAYABLE,
        AccountSubType.REIMBURSEMENT,
        -> "往来借贷与报销"
        else -> "其他账户"
    }

    fun groupOrderForSubType(subType: AccountSubType): Int = when (subType) {
        AccountSubType.CASH,
        AccountSubType.DEBIT_CARD,
        -> 0
        AccountSubType.CREDIT_CARD -> 1
        AccountSubType.ONLINE_WALLET -> 2
        AccountSubType.STORED_VALUE -> 3
        AccountSubType.INVEST_CASH,
        AccountSubType.INVEST_HOLDING,
        -> 4
        AccountSubType.LOAN -> 5
        AccountSubType.FIXED_ASSET -> 6
        else -> 7
    }

    fun bankSuggestedName(bankShortName: String, subType: AccountSubType): String = when (subType) {
        AccountSubType.CREDIT_CARD -> "${bankShortName}信用卡"
        AccountSubType.DEBIT_CARD -> "${bankShortName}储蓄卡"
        else -> bankShortName
    }

    fun fallbackReferenceRateDecimal(currency: Currency): String = when (currency) {
        Currency.CNY -> "1"
        Currency.USD -> "7.20"
        Currency.HKD -> "0.92"
    }

    fun sanitizeDecimalInput(
        raw: String,
        maxDecimals: Int = 2,
        allowNegative: Boolean = false,
    ): String {
        val sb = StringBuilder()
        var hasDot = false
        var decimals = 0
        for (idx in raw.indices) {
            val ch = raw[idx]
            when {
                ch == '-' && allowNegative && sb.isEmpty() -> sb.append(ch)
                ch.isDigit() -> {
                    if (hasDot) {
                        if (decimals < maxDecimals) {
                            sb.append(ch)
                            decimals++
                        }
                    } else {
                        sb.append(ch)
                    }
                }
                ch == '.' && !hasDot && maxDecimals > 0 -> {
                    if (sb.isEmpty() || (sb.length == 1 && sb[0] == '-')) {
                        sb.append('0')
                    }
                    sb.append('.')
                    hasDot = true
                }
            }
        }
        return sb.toString()
    }

    /**
     * Full Yimu-style template sections.
     *
     * When [includeSpecializedFlows] is true (e.g. from the Assets tab), tapping Investment /
     * Crypto / Installment Loan / Debt / Reimbursement launches their dedicated domain workflows.
     * When false (e.g. from Account Management), tapping them opens the standard account editor
     * preselected to the corresponding [AccountSubType].
     */
    fun sections(includeSpecializedFlows: Boolean = true): List<AccountTemplateSection> = listOf(
        AccountTemplateSection(
            id = "cash_and_wallets",
            title = "资金账户",
            items = listOf(
                AccountTemplateItem(
                    id = "tpl_bank_card",
                    label = "银行卡",
                    iconKey = "account_balance",
                    colorHex = "#E6A23C",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_bank_card",
                            label = "银行卡",
                            subType = AccountSubType.DEBIT_CARD,
                            iconKey = "account_balance",
                            colorHex = "#1565C0",
                            defaultName = "",
                            namePlaceholder = "如 招行储蓄卡 / 工行工资卡",
                            showBankQuickPicks = true,
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_cash",
                    label = "现金",
                    iconKey = "payments",
                    colorHex = "#D99B26",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_cash",
                            label = "现金",
                            subType = AccountSubType.CASH,
                            iconKey = "payments",
                            colorHex = "#2E7D32",
                            defaultName = "现金",
                            namePlaceholder = "如 钱包现金 / 外币现钞",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_alipay",
                    label = "支付宝",
                    iconKey = "account_balance_wallet",
                    colorHex = "#1677FF",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_alipay",
                            label = "支付宝",
                            subType = AccountSubType.ONLINE_WALLET,
                            iconKey = "account_balance_wallet",
                            colorHex = "#1677FF",
                            defaultName = "支付宝",
                            namePlaceholder = "如 支付宝 / 余额宝",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_wechat",
                    label = "微信钱包",
                    iconKey = "account_balance_wallet",
                    colorHex = "#07C160",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_wechat",
                            label = "微信钱包",
                            subType = AccountSubType.ONLINE_WALLET,
                            iconKey = "account_balance_wallet",
                            colorHex = "#07C160",
                            defaultName = "微信钱包",
                            namePlaceholder = "如 微信零钱 / 零钱通",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_qq_wallet",
                    label = "QQ钱包",
                    iconKey = "account_balance_wallet",
                    colorHex = "#12B7F5",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_qq_wallet",
                            label = "QQ钱包",
                            subType = AccountSubType.ONLINE_WALLET,
                            iconKey = "account_balance_wallet",
                            colorHex = "#12B7F5",
                            defaultName = "QQ钱包",
                            namePlaceholder = "如 QQ钱包",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_jd_finance",
                    label = "京东金融",
                    iconKey = "account_balance_wallet",
                    colorHex = "#E53935",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_jd_finance",
                            label = "京东金融",
                            subType = AccountSubType.ONLINE_WALLET,
                            iconKey = "account_balance_wallet",
                            colorHex = "#E53935",
                            defaultName = "京东小金库",
                            namePlaceholder = "如 京东金融 / 京东小金库",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_cash_custom",
                    label = "自定义",
                    iconKey = "star",
                    colorHex = "#00897B",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_cash_custom",
                            label = "自定义资金户",
                            subType = AccountSubType.DEBIT_CARD,
                            iconKey = "star",
                            colorHex = "#00897B",
                            defaultName = "",
                            namePlaceholder = "自定义资金账户名称",
                            allowSubTypeSelection = true,
                        ),
                    ),
                ),
            ),
        ),
        AccountTemplateSection(
            id = "credit_accounts",
            title = "信贷账户",
            items = listOf(
                AccountTemplateItem(
                    id = "tpl_credit_card",
                    label = "信用卡",
                    iconKey = "credit_card",
                    colorHex = "#C62828",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_credit_card",
                            label = "信用卡",
                            subType = AccountSubType.CREDIT_CARD,
                            iconKey = "credit_card",
                            colorHex = "#C62828",
                            defaultName = "",
                            namePlaceholder = "如 招行信用卡 / 建行龙卡",
                            showBankQuickPicks = true,
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_huabei",
                    label = "花呗",
                    iconKey = "credit_card",
                    colorHex = "#1677FF",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_huabei",
                            label = "花呗",
                            subType = AccountSubType.CREDIT_CARD,
                            iconKey = "credit_card",
                            colorHex = "#1677FF",
                            defaultName = "花呗",
                            namePlaceholder = "如 支付宝花呗",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_baitiao",
                    label = "白条",
                    iconKey = "credit_card",
                    colorHex = "#E53935",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_baitiao",
                            label = "白条",
                            subType = AccountSubType.CREDIT_CARD,
                            iconKey = "credit_card",
                            colorHex = "#E53935",
                            defaultName = "京东白条",
                            namePlaceholder = "如 京东白条",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_loan",
                    label = "分期贷款",
                    iconKey = "receipt_long",
                    colorHex = "#AD1457",
                    action = if (includeSpecializedFlows) {
                        AccountCreationAction.InstallmentLoan
                    } else {
                        AccountCreationAction.StandardAccount(
                            AccountPresetTemplate(
                                id = "tpl_loan",
                                label = "分期贷款",
                                subType = AccountSubType.LOAN,
                                iconKey = "receipt_long",
                                colorHex = "#AD1457",
                                defaultName = "",
                                namePlaceholder = "如 房贷 / 车贷 / 消费分期",
                            ),
                        )
                    },
                ),
                AccountTemplateItem(
                    id = "tpl_credit_custom",
                    label = "自定义",
                    iconKey = "star",
                    colorHex = "#8E24AA",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_credit_custom",
                            label = "自定义信用账户",
                            subType = AccountSubType.CREDIT_CARD,
                            iconKey = "star",
                            colorHex = "#8E24AA",
                            defaultName = "",
                            namePlaceholder = "如 抖音月付 / 美团月付 / 外币卡",
                            allowSubTypeSelection = true,
                        ),
                    ),
                ),
            ),
        ),
        AccountTemplateSection(
            id = "stored_value",
            title = "充值账户",
            items = listOf(
                AccountTemplateItem(
                    id = "tpl_vip_card",
                    label = "会员卡",
                    iconKey = "card_membership",
                    colorHex = "#FB8C00",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_vip_card",
                            label = "会员卡",
                            subType = AccountSubType.STORED_VALUE,
                            iconKey = "card_membership",
                            colorHex = "#FB8C00",
                            defaultName = "",
                            namePlaceholder = "如 山姆卡 / 理发卡 / 健身储值",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_transit_card",
                    label = "公交卡",
                    iconKey = "directions_subway",
                    colorHex = "#2E7D32",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_transit_card",
                            label = "公交卡",
                            subType = AccountSubType.STORED_VALUE,
                            iconKey = "directions_subway",
                            colorHex = "#2E7D32",
                            defaultName = "公交卡",
                            namePlaceholder = "如 交通联合卡 / 地铁卡 / ETC",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_meal_card",
                    label = "饭卡",
                    iconKey = "restaurant",
                    colorHex = "#EF6C00",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_meal_card",
                            label = "饭卡",
                            subType = AccountSubType.STORED_VALUE,
                            iconKey = "restaurant",
                            colorHex = "#EF6C00",
                            defaultName = "饭卡",
                            namePlaceholder = "如 公司饭卡 / 校园卡",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_deposit",
                    label = "押金",
                    iconKey = "shield",
                    colorHex = "#1976D2",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_deposit",
                            label = "押金",
                            subType = AccountSubType.STORED_VALUE,
                            iconKey = "shield",
                            colorHex = "#1976D2",
                            defaultName = "押金",
                            namePlaceholder = "如 租房押金 / 物业押金",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_stored_custom",
                    label = "自定义",
                    iconKey = "star",
                    colorHex = "#00897B",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_stored_custom",
                            label = "自定义充值账户",
                            subType = AccountSubType.STORED_VALUE,
                            iconKey = "star",
                            colorHex = "#00897B",
                            defaultName = "",
                            namePlaceholder = "如 医保卡 / 公积金 / 电商礼品卡",
                            allowSubTypeSelection = true,
                        ),
                    ),
                ),
            ),
        ),
        AccountTemplateSection(
            id = "investments",
            title = "投资理财",
            items = listOf(
                AccountTemplateItem(
                    id = "tpl_invest_asset",
                    label = "股票/基金",
                    iconKey = "trending_up",
                    colorHex = "#006970",
                    action = if (includeSpecializedFlows) {
                        AccountCreationAction.InvestmentAsset(initialAssetClass = null)
                    } else {
                        AccountCreationAction.StandardAccount(
                            AccountPresetTemplate(
                                id = "tpl_invest_cash",
                                label = "证券资金户",
                                subType = AccountSubType.INVEST_CASH,
                                iconKey = "trending_up",
                                colorHex = "#006970",
                                defaultName = "",
                                namePlaceholder = "如 证券资金户 / 美元资金户",
                            ),
                        )
                    },
                ),
                AccountTemplateItem(
                    id = "tpl_crypto",
                    label = "虚拟货币",
                    iconKey = "monetization_on",
                    colorHex = "#8E24AA",
                    action = if (includeSpecializedFlows) {
                        AccountCreationAction.InvestmentAsset(initialAssetClass = AssetClass.CRYPTO)
                    } else {
                        AccountCreationAction.StandardAccount(
                            AccountPresetTemplate(
                                id = "tpl_crypto_cash",
                                label = "加密资金户",
                                subType = AccountSubType.INVEST_CASH,
                                iconKey = "monetization_on",
                                colorHex = "#8E24AA",
                                defaultName = "USDT 资金户",
                                namePlaceholder = "如 交易所资金户 / USDT",
                            ),
                        )
                    },
                ),
                AccountTemplateItem(
                    id = "tpl_invest_cash",
                    label = "投资资金户",
                    iconKey = "account_balance_wallet",
                    colorHex = "#00897B",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_invest_cash",
                            label = "投资资金户",
                            subType = AccountSubType.INVEST_CASH,
                            iconKey = "account_balance_wallet",
                            colorHex = "#00897B",
                            defaultName = "",
                            namePlaceholder = "如 券商人民币户 / 港美股现金户",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_insurance",
                    label = "保险",
                    iconKey = "shield",
                    colorHex = "#1E88E5",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_insurance",
                            label = "保险",
                            subType = AccountSubType.INVEST_CASH,
                            iconKey = "shield",
                            colorHex = "#1E88E5",
                            defaultName = "",
                            namePlaceholder = "如 储蓄险 / 年金险 / 商业险",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_invest_custom",
                    label = "自定义",
                    iconKey = "star",
                    colorHex = "#006970",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_invest_custom",
                            label = "自定义理财户",
                            subType = AccountSubType.INVEST_CASH,
                            iconKey = "star",
                            colorHex = "#006970",
                            defaultName = "",
                            namePlaceholder = "如 理财资金户 / 外汇账户",
                            allowSubTypeSelection = true,
                        ),
                    ),
                ),
            ),
        ),
        AccountTemplateSection(
            id = "fixed_assets",
            title = "实物资产",
            items = listOf(
                AccountTemplateItem(
                    id = "tpl_house",
                    label = "房子",
                    iconKey = "home",
                    colorHex = "#E53935",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_house",
                            label = "房子",
                            subType = AccountSubType.FIXED_ASSET,
                            iconKey = "home",
                            colorHex = "#E53935",
                            defaultName = "房产",
                            namePlaceholder = "如 自住房产 / 车位",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_car",
                    label = "车子",
                    iconKey = "directions_car",
                    colorHex = "#1976D2",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_car",
                            label = "车子",
                            subType = AccountSubType.FIXED_ASSET,
                            iconKey = "directions_car",
                            colorHex = "#1976D2",
                            defaultName = "汽车",
                            namePlaceholder = "如 私家车 / 摩托车",
                        ),
                    ),
                ),
                AccountTemplateItem(
                    id = "tpl_fixed_custom",
                    label = "自定义",
                    iconKey = "star",
                    colorHex = "#546E7A",
                    action = AccountCreationAction.StandardAccount(
                        AccountPresetTemplate(
                            id = "tpl_fixed_custom",
                            label = "自定义实物资产",
                            subType = AccountSubType.FIXED_ASSET,
                            iconKey = "star",
                            colorHex = "#546E7A",
                            defaultName = "",
                            namePlaceholder = "如 数码设备 / 收藏品",
                            allowSubTypeSelection = true,
                        ),
                    ),
                ),
            ),
        ),
        AccountTemplateSection(
            id = "debts_and_reimburse",
            title = "债务与报销",
            items = listOf(
                AccountTemplateItem(
                    id = "tpl_payable",
                    label = "应付款/借入",
                    iconKey = "card_giftcard",
                    colorHex = "#E53935",
                    action = if (includeSpecializedFlows) {
                        AccountCreationAction.CounterpartyDebt(preferPayable = true)
                    } else {
                        AccountCreationAction.StandardAccount(
                            AccountPresetTemplate(
                                id = "tpl_payable",
                                label = "应付款/借入",
                                subType = AccountSubType.PAYABLE,
                                iconKey = "card_giftcard",
                                colorHex = "#E53935",
                                defaultName = "",
                                namePlaceholder = "如 借入对象名称",
                            ),
                        )
                    },
                ),
                AccountTemplateItem(
                    id = "tpl_receivable",
                    label = "应收款/借出",
                    iconKey = "card_giftcard",
                    colorHex = "#2E7D32",
                    action = if (includeSpecializedFlows) {
                        AccountCreationAction.CounterpartyDebt(preferPayable = false)
                    } else {
                        AccountCreationAction.StandardAccount(
                            AccountPresetTemplate(
                                id = "tpl_receivable",
                                label = "应收款/借出",
                                subType = AccountSubType.RECEIVABLE,
                                iconKey = "card_giftcard",
                                colorHex = "#2E7D32",
                                defaultName = "",
                                namePlaceholder = "如 借出对象名称",
                            ),
                        )
                    },
                ),
                AccountTemplateItem(
                    id = "tpl_reimbursement",
                    label = "报销账户",
                    iconKey = "receipt_long",
                    colorHex = "#FB8C00",
                    action = if (includeSpecializedFlows) {
                        AccountCreationAction.Reimbursement
                    } else {
                        AccountCreationAction.StandardAccount(
                            AccountPresetTemplate(
                                id = "tpl_reimbursement_custom",
                                label = "自定义待报销户",
                                subType = AccountSubType.RECEIVABLE,
                                iconKey = "receipt_long",
                                colorHex = "#FB8C00",
                                defaultName = "报销账户",
                                namePlaceholder = "如 公司差旅报销",
                            ),
                        )
                    },
                ),
            ),
        ),
    )
}
