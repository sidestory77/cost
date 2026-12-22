(function () {
    const translations = {
        'cost': 'cost', '首页': 'Home', '交易': 'Transactions', '记一笔': 'Add entry', '报表': 'Reports', '设置': 'Settings',
        '交易记录': 'Transactions', '收支报表': 'Reports', '分类消费': 'By category', '账户': 'Accounts', '管理': 'Manage',
        '导入微信账单': 'Import WeChat bill', '添加账户': 'Add account', '账户余额': 'Account balance', '当前余额': 'Current balance',
        '留空表示未设置': 'Leave blank to keep unset', '所属大类（可选）': 'Group (optional)',
        '新建一个大类': 'New main category', '放在哪个大类': 'Place under', '大类': 'Main category', '大类合计': 'Main total', '小类': 'Subcategory', '个小类': 'subcategories',
        '分类名称': 'Category name', '新增分类': 'Add category', '分类预算': 'Category budgets',
        '月度预算': 'Monthly budget', '保存预算': 'Save budget', '保存': 'Save', '保存账户': 'Save account', '取消': 'Cancel',
        '导入预览': 'Import preview', '新增': 'New', '重复': 'Duplicates', '失败跳过': 'Skipped', '待确认': 'Review', '异常行': 'Errors',
        '确认导入': 'Import', '日期': 'Date', '金额': 'Amount', '分类': 'Category', '交易类型': 'Type', '交易对方': 'Merchant',
        '商品': 'Item', '备注': 'Note', '请选择': 'Choose', '收入': 'Income', '支出': 'Expense', '退款': 'Refund', '报销': 'Reimbursement',
        '批量修改': 'Bulk edit', '批量修改类型': 'Change transaction type',
        '改类型': 'Type', '改分类': 'Category', '改账户': 'Account', '删除': 'Delete',
        '搜索交易': 'Search transactions', '清空搜索': 'Clear search', '搜索交易对方、商品、备注、分类、账户或金额': 'Search merchant, item, note, category, account or amount',
        '全选匹配项': 'Select all matches', '取消全选': 'Deselect all', '没有符合条件的交易': 'No matching transactions',
        '显示更多': 'Show more', '转出账户': 'From account', '转入账户': 'To account', '资金方向': 'Direction',
        '中性': 'Neutral', '确认修改': 'Confirm changes', '检查批量修改': 'Review bulk edit', '返回修改': 'Back',
        '批量修改已保存': 'Bulk changes saved', '请选择资金方向': 'Choose a direction', '请重新选择交易': 'Select the transactions again',
        '请单独编辑账户转账': 'Edit transfers separately', '请取消选择账户转账': 'Deselect account transfers',
        '请取消选择资金往来': 'Deselect cash flows', '笔已关联退款需单独编辑': 'Linked refunds need individual editing',
        '笔请单独编辑': 'transactions must be edited separately',
        '退款必须关联原消费，保存后请逐笔完成关联。已关联退款不能批量选择。': 'Refunds need an original purchase. Link each one after saving. Linked refunds cannot be selected.',
        '转出和转入账户必须不同。': 'Choose two different accounts.', '确认收入后再改为普通收入。': 'Confirm the income before marking it as regular income.',
        '请选择两个不同账户': 'Choose two different accounts', '请先添加账户或分类': 'Add an account or category first',
        '已选择': 'Selected', '匹配笔数': 'matches', '笔': 'transactions', '总金额': 'Total amount', '类型变为': 'New type',
        '交易类型变为': 'New transaction type', '分类修改为': 'Set category to', '账户修改为': 'Set account to',
        '账户转账可改类型或删除，改分类和账户前请取消勾选。': 'Transfers can change type or be deleted. Deselect them before changing category or account.',
        '批量修改': 'Bulk edit', '删除': 'Delete', '改类型': 'Type', '改分类': 'Category', '改账户': 'Account',
        '收入待确认': 'Income to review', '资金往来': 'Cash flow', '账户转账': 'Account transfer', '导入错误': 'Import errors',
        '只清空交易': 'Clear transactions', '恢复初始设置': 'Reset app', '账户待确认': 'Account to confirm', '待完善': 'Incomplete',
        '全部': 'All', '交通': 'Transport', '餐饮': 'Food', '购物': 'Shopping', '校园/学习': 'Study', '居住/通讯': 'Home & bills',
        '医疗': 'Health', '娱乐': 'Entertainment', '人情往来': 'Gifts', '其他': 'Other', '收支趋势': 'Trends', '结余': 'Net',
        '早餐': 'Breakfast', '午餐': 'Lunch', '晚餐': 'Dinner', '零食饮料': 'Snacks & drinks',
        '公交地铁': 'Public transport', '打车': 'Taxi', '火车机票': 'Trains & flights',
        '日用品': 'Household goods', '服饰': 'Clothing', '数码': 'Electronics',
        '教材文具': 'Books & supplies', '打印资料': 'Printing', '培训课程': 'Courses',
        '房租房贷': 'Rent & mortgage', '水电燃气': 'Utilities', '手机网络': 'Phone & internet',
        '挂号购药': 'Clinic & medicine', '检查治疗': 'Tests & treatment',
        '影视会员': 'Streaming', '游戏': 'Games', '运动健身': 'Fitness',
        '礼物': 'Presents', '红包礼金': 'Red envelopes',
        '确认恢复': 'Confirm reset', '确认清空': 'Confirm clear', '没有导入错误': 'No import errors', '没有交易记录': 'No transactions yet',
        '未设置预算': 'No budget set', '余额未设置': 'Balance not set',
        '所有数据仅保存在本机。你可以稍后再添加账户、预算或导入微信账单。': 'Your data stays on this device. You can add accounts, budgets, or import a bill later.',
        '预算执行': 'Budget performance', '管理预算': 'Manage budgets', '总预算': 'Total budget',
        '按所选日期折算': 'Prorated by selected dates', '该月预算': 'Monthly budget',
        '自然月预算合计': 'Natural-month budgets combined', '所选月份未设置总预算': 'No total budget is set for this month',
        '已超出': 'Over budget', '当前范围未设置预算': 'No budget is set for this range',
        '可在“设置 → 月度预算 / 分类预算”中设置。': 'Set monthly and category budgets in Settings.',
        '该分类未设置预算': 'No budget is set for this category',
        '可在“设置 → 分类预算”中填写。': 'Set it in Settings → Category budgets.',
        '欢迎使用 cost': 'Welcome to cost', '开始使用': 'Get started',
        '个性化界面': 'Personalize the interface', '更换背景图片': 'Change background',
        '导入一张背景图片，再拖动滑块调整卡片透明度，预览会同步变化。': 'Choose a background, then adjust card opacity. The preview updates as you move the slider.',
        '界面预览': 'Interface preview', '卡片预览': 'Card preview',
        '稍后可在“设置 → 外观与背景”中继续修改。': 'You can change this later in Settings → Appearance.',
        '在微信按下面的路径导出账单，再回到 cost 首页点击“导入微信账单”。': 'Export the bill in WeChat using the path below, then tap Import WeChat bill on the Home screen.',
        '微信账单导出路径': 'WeChat bill export path', '微信': 'WeChat', '我': 'Me', '服务': 'Services',
        '钱包': 'Wallet', '账单': 'Bills', '右上角 → 下载账单': 'Top right → Download bill',
        '用于个人对账': 'For personal reconciliation',
        '记住“交易对方 + 商品”分类规则': 'Remember this merchant + item rule', '添加小票图片': 'Add receipt image',
        '分类预算': 'Category budgets', '本月结余': 'Net this month', '月预算使用': 'Monthly budget used', '账户余额未设置': 'Balance not set',
        '界面语言': 'Language', '导入': 'Import', '查看报表 ↗': 'View reports ↗', '批量指定账户': 'Assign account', '删除选中': 'Delete selected', '取消选择': 'Cancel selection', '交易时间': 'Transaction time', '开始日期': 'Start date', '结束日期': 'End date', '应用日期范围': 'Apply date range', '清除日期范围': 'Clear date range',
        '外观与背景': 'Appearance', '简约蓝': 'Simple blue', '可爱粉': 'Cute pink', '编辑部棕': 'Editorial brown', '薄荷绿': 'Mint', '晴空黄': 'Sunny yellow', '樱桃红': 'Cherry red', '石墨灰': 'Graphite', '选择风格': 'Choose style', '图标风格': 'Icon style', '清简线稿': 'Clean lines', '软萌圆角': 'Soft rounded', '柔和实心': 'Soft solid', '柔彩徽章': 'Soft colors', '导入背景图片': 'Import background image', '清除背景图片': 'Clear background image', '当前背景已导入': 'Custom background selected', '未设置背景图片': 'No custom background', '背景图片': 'Background image', '卡片不透明度': 'Card opacity', '更透': 'More transparent', '更清晰': 'More solid', '数值越低，背景越明显': 'Lower values reveal more of your background', '导入背景图片后可看到透出效果': 'Import a background to preview this effect', '数值越低，背景越明显；0% 时卡片底色完全透明，文字、图标和按钮仍保留。': 'Lower values reveal more of your background. At 0%, card fills are fully transparent while text, icons and buttons remain visible.', '导入背景图片后可看到透出效果；0% 时卡片底色完全透明，文字、图标和按钮仍保留。': 'Import a background to preview this effect. At 0%, card fills are fully transparent while text, icons and buttons remain visible.',
        '主题': 'Theme', '图标': 'Icons', '背景': 'Background', '显示': 'Display',
        '数据导出': 'Export data', '交易明细表（CSV）': 'Transactions (CSV)', '结构化备份（JSON）': 'Structured backup (JSON)',
        '正在准备导出…': 'Preparing export…', '已导出，请到保存位置查看': 'Exported. Open it from the location you chose.',
        '无法打开系统保存位置': 'Could not open the system save dialog', '无法生成导出文件': 'Could not prepare the export',
        '无法写入导出文件': 'Could not write the export file', '导出内容已失效，请重新导出': 'The export expired. Please try again.',
        '画面模式': 'Display mode', '白天模式': 'Light', '黑夜模式': 'Dark', '自动': 'Auto',
        '点击趋势图查看当天具体收支': 'Tap the chart to see that day’s exact amounts',
        '收支趋势图，点击或使用方向键选择日期': 'Income and expense trend. Tap or use the arrow keys to choose a date',
        '点击趋势图查看每月具体收支': 'Tap the chart to see each month’s totals',
        '点击趋势图查看每年具体收支': 'Tap the chart to see each year’s totals',
        '收支趋势图，点击或使用方向键选择月份': 'Income and expense trend. Tap or use the arrow keys to choose a month',
        '收支趋势图，点击或使用方向键选择年份': 'Income and expense trend. Tap or use the arrow keys to choose a year',
        '按天汇总': 'Daily totals', '按月汇总': 'Monthly totals', '按年汇总': 'Yearly totals',
        '净支出': 'Net spending', '结余': 'Net',
        '自动 · 当前白天，06:00–18:00 使用白天模式': 'Auto · Light now, 06:00–18:00 uses light mode',
        '自动 · 当前黑夜，18:00–次日 06:00 使用黑夜模式': 'Auto · Dark now, 18:00–06:00 uses dark mode',
        '跟随设备本地时区，在 06:00 和 18:00 自动切换': 'Follows the device time zone and switches automatically at 06:00 and 18:00',
        '拆分明细': 'Split details', '细分这笔支出': 'Split this expense', '把一次消费拆到不同分类，适合多人代付或混合消费': 'Split one purchase across categories for shared or mixed spending',
        '添加一项': 'Add item', '取消细分': 'Remove split', '收起': 'Collapse', '分类': 'Category', '金额': 'Amount', '备注（如：对方代付）': 'Note (for example: paid by a friend)',
        '请填写有效的拆分明细': 'Enter valid split details', '拆分明细至少需要两项': 'Add at least two split items', '拆分明细合计必须等于交易金额': 'Split amounts must add up to the transaction amount',
        '只有支出可以拆分明细': 'Only expenses can be split', '已拆分交易不能关联退款': 'A split expense cannot be linked to a refund',
        '有退款关联的交易不能拆分': 'A transaction with a linked refund cannot be split', '已拆分交易请先取消拆分': 'Remove the split before changing this transaction type',
        '已拆分交易请单独编辑': 'Edit split transactions individually', '请先取消拆分': 'Remove the split first',
        '已拆分': 'Split', '项': 'items', '剩余': 'Remaining', '未拆分': 'Not split',
        '消费占比': 'Spending share', '按大类汇总': 'By main category', '按小类展开': 'By subcategory',
        '暂无分类支出': 'No spending', '正向分类金额': 'Positive category totals',
        '环形图按正向分类金额展示占比': 'The ring chart shows shares using positive category totals.',
        '核对截图': 'Review screenshot', '截图导入': 'Import screenshot', '选择账单截图': 'Choose a bill screenshot',
        '正在识别截图…': 'Reading screenshot…', '已识别截图，请核对后保存': 'Screenshot read. Check the fields and save.',
        '未识别到金额，请手动填写': 'Amount not found. Enter it manually.',
        '已从截图提取信息，请核对金额、时间和分类后保存。': 'Details were extracted from the screenshot. Check the amount, time, and category before saving.',
        '交易账单（Excel）': 'Transaction ledger (Excel)',
        '带表头、冻结首行和筛选，金额列可直接在 Excel 或 WPS 中计算。': 'Includes a header, frozen first row, filters, and numeric amount columns for Excel or WPS.',
        '登记退款': 'Record refund', '登记报销': 'Record reimbursement',
        '已删除整个分期计划': 'Installment plan deleted',
        '可报销': 'Reimbursable', '标记为可报销消费，收到报销后可一键冲减': 'Mark a purchase as reimbursable and offset it when paid back',
        '不计入收支预算': 'Exclude from income, spending and budgets',
        '保留账户流水，但不计入报表、趋势、分类消费和预算': 'Keep the account transaction without counting it in reports, trends, categories or budgets',
        '分期消费': 'Installment purchase', '分为多期': 'Split into installments',
        '首期日期': 'First payment date', '期数': 'Number of periods',
        '分期总额': 'Purchase total', '本期金额': 'This payment', '分几期': 'Number of payments',
        '每期金额按总额平均分摊，末期会自动补齐分币差额。': 'Payments are split evenly; the final period absorbs any cent difference.',
        '登记这笔消费的退款': 'Refund this purchase', '登记这笔消费的报销': 'Record reimbursement for this purchase',
        '关联原消费': 'Original purchase', '退款或报销会沿用原消费的分类': 'Refunds and reimbursements inherit the original category',
        '请选择原消费': 'Choose the original purchase', '剩余可退报': 'Remaining recoverable',
        '请核对原消费日期和剩余可退报金额': 'Check the purchase date and remaining recoverable amount',
        '请先检查已关联的退款或报销': 'Check linked refunds or reimbursements before editing this purchase',
        '已拆分交易不能关联退款或报销': 'Split purchases cannot be linked to a refund or reimbursement',
        '有退款或报销关联的交易不能拆分': 'Purchases with a linked refund or reimbursement cannot be split',
        '分期消费不能同时拆分明细': 'Installment purchases cannot also use split details',
        '分期期数需为 2 到 60 期，且每期金额至少为 0.01 元': 'Choose 2 to 60 periods, with at least 0.01 yuan per period',
        '分期交易请单独编辑': 'Edit installment transactions separately',
        '这笔交易请单独编辑': 'Edit this transaction separately',
        '每期': 'Each period', '总额': 'Total',
        '删除整个分期计划吗？': 'Delete the whole installment plan?',
        '删除后，这个计划的所有期数都会一起移除。': 'All periods in this plan will be removed.',
        '部分报销': 'Partly reimbursed', '已报销': 'Reimbursed', '待报销': 'Awaiting reimbursement',
        '报销进度': 'Reimbursement progress', '不计收支': 'Excluded',
        '本月': 'This month', '共': 'of', '期': 'periods', '首期': 'First',
        '每期约': 'About', '末期': 'Final',
        '净资产趋势': 'Net asset trend', '净资产': 'Net assets', '平均值': 'Average',
        '请先为全部账户设置余额': 'Set a balance for every account first',
        '此范围暂无已发生的净资产数据': 'No completed net asset history in this range',
        '点击净资产趋势图查看净资产': 'Tap the net asset trend to view net assets',
        '净资产趋势图，点击或使用方向键查看净资产': 'Net asset trend. Tap or use the arrow keys to view net assets',
        '单类趋势': 'Category trend', '消费趋势': 'Spending trend', '收入趋势': 'Income trend',
        '类别': 'Category', '点击趋势图查看金额': 'Tap the trend to view an amount',
        '单类趋势图，点击或使用方向键查看金额': 'Category trend. Tap or use the arrow keys to view an amount',
        '这个范围内还没有可查看的消费或收入': 'No spending or income is available in this range',
        '这个范围内没有该类别的数据': 'No data for this category in this range'
    };

    const labels = {
        net: '本月结余', income: '收入', expense: '支出', budgetUse: '月预算使用', importWx: '导入微信账单',
        addEntry: '记一笔', categories: '分类消费', accounts: '账户', transactions: '交易记录', reports: '收支报表',
        settings: '设置', privacy: '所有记账数据仅保存在本机，不使用网络服务或遥测。'
    };
    Object.assign(translations, {
        '本月概览': 'MONTHLY OVERVIEW', '分类管理': 'Manage categories', '＋ 添加账户': '＋ Add account', '应用': 'Apply',
        '批量指定分类': 'Set category', '取消选择': 'Deselect', '交易记录': 'Transactions',
        '收支报表': 'Reports', '所有记账数据仅保存在本机，不使用网络服务或遥测。': 'Your ledger stays on this device. No network access or telemetry.',
        '撤销失败': 'Could not undo deletion', '账户金额无效或名称为空': 'Check the account name and amount',
        '请核对原消费日期和剩余可退金额': 'Check the purchase date and remaining refundable amount',
        '请先检查已关联的退款': 'Check linked refunds before changing this purchase',
        '无法读取账单，请确认是微信导出的 .xlsx 文件。': 'Choose a WeChat bill in .xlsx format.',
        '无法读取这张小票图片。': 'Could not open the receipt image.', '修正内容无效': 'Check the corrected fields',
        '无法批量修改交易': 'Could not update the selected transactions', '请检查金额、日期和账户': 'Check amount, date and account',
        '账户余额（截至结束日）': 'Account balance (as of period end)', '当前账户余额': 'Current account balance',
        '点小分类查看金额与流水': 'Tap a subcategory for its amount and transactions',
        '未细分到小类': 'Directly assigned to main category',
        '请输入分类名称': 'Enter a category name', '分类名称已存在': 'That category already exists',
        '分类名称不能超过20个字': 'Use 20 characters or fewer', '请选择有效的大类': 'Choose a valid main category',
        '无法添加分类': 'Could not add the category', '它会作为小类，花费同时计入所选大类的合计。': 'It will be a subcategory whose spending also counts toward its main category.',
        '大类预算按全部小类合计，小类预算只统计该小类。': 'A main category budget includes all its subcategories. A subcategory budget tracks only that subcategory.',
        '请先勾选要修改的交易': 'Select the transactions you want to change first',
        '将删除全部交易、账户、自定义分类、预算和设置，并恢复默认分类。此操作无法撤销。': 'This deletes all transactions, accounts, custom categories, budgets, and settings, then restores the default categories. It cannot be undone.',
        '将删除全部交易和导入记录，账户余额回到已记录的余额，分类、账户和预算设置会保留。此操作无法撤销。': 'This deletes all transactions and import errors, restores accounts to their recorded balance, and keeps categories, accounts, and budgets. It cannot be undone.',
        '请填写有效的拆分明细': 'Enter valid split details', '拆分明细至少需要两项': 'Add at least two split items',
        '拆分明细合计必须等于交易金额': 'Split amounts must add up to the transaction amount',
        '只有支出可以拆分明细': 'Only expenses can be split', '已拆分交易不能关联退款': 'A split expense cannot be linked to a refund',
        '有退款关联的交易不能拆分': 'A transaction with a linked refund cannot be split',
        '已拆分交易请先取消拆分': 'Remove the split before changing this transaction type',
        '已拆分交易请单独编辑': 'Edit split transactions individually'
    });
    const lineGlyphs = new Map([
        ['餐饮', '<path d="M4 11.5h16c-.3 4.6-3.4 8-8 8s-7.7-3.4-8-8Z" fill="currentColor" fill-opacity=".14"/><path d="M3.2 11.5h17.6M8.4 8c-.9-.9.8-1.6 0-2.6M12 8c-.9-.9.8-1.6 0-2.6M15.6 8c-.9-.9.8-1.6 0-2.6M9.3 19h5.4"/>'],
        ['交通', '<rect x="5" y="4.5" width="14" height="14" rx="4" fill="currentColor" fill-opacity=".14"/><path d="M8 8.2h8v4.2H8z" fill="currentColor" fill-opacity=".24"/><path d="M8.2 15.3h.1M15.7 15.3h.1" stroke-width="2.2"/><path d="m8.5 18.5-1.3 2M15.5 18.5l1.3 2M7 18.5h10"/>'],
        ['购物', '<path d="M5.6 8.6h12.8l1 10.9H4.6z" fill="currentColor" fill-opacity=".14"/><path d="M9 9V7.2a3 3 0 0 1 6 0V9M9.2 12.2c1.8.9 3.8.9 5.6 0"/>'],
        ['校园/学习', '<path d="M4 6.8c2.7-.7 5.3-.1 8 1.6 2.7-1.7 5.3-2.3 8-1.6v11.4c-2.7-.6-5.3 0-8 1.6-2.7-1.6-5.3-2.2-8-1.6z" fill="currentColor" fill-opacity=".12"/><path d="M12 8.4v11.4M7.2 10.2c1.1-.1 2.1.1 2.8.4M14 10.6c.7-.3 1.7-.5 2.8-.4M7.2 13.4c1.1-.1 2.1.1 2.8.4M14 13.8c.7-.3 1.7-.5 2.8-.4"/>'],
        ['居住/通讯', '<path d="M3.7 11.5 12 4.7l8.3 6.8"/><path d="M6.2 10.2v9.2h11.6v-9.2" fill="currentColor" fill-opacity=".12"/><path d="M10 19.4v-5.1a2 2 0 0 1 4 0v5.1"/>'],
        ['医疗', '<rect x="4" y="7.2" width="16" height="12.6" rx="4" fill="currentColor" fill-opacity=".13"/><path d="M9 7.2V6a1.8 1.8 0 0 1 1.8-1.8h2.4A1.8 1.8 0 0 1 15 6v1.2M12 10.8v5.6M9.2 13.6h5.6"/>'],
        ['娱乐', '<path d="M5.1 13.1V12a6.9 6.9 0 0 1 13.8 0v1.1"/><rect x="4" y="12.5" width="3.8" height="6.6" rx="1.9" fill="currentColor" fill-opacity=".18"/><rect x="16.2" y="12.5" width="3.8" height="6.6" rx="1.9" fill="currentColor" fill-opacity=".18"/>'],
        ['人情往来', '<rect x="4.3" y="10.1" width="15.4" height="9.6" rx="2" fill="currentColor" fill-opacity=".12"/><rect x="3.2" y="7.1" width="17.6" height="4" rx="1.5" fill="currentColor" fill-opacity=".23"/><path d="M12 7.2v12.5M12 7.1C10.7 4.3 7.6 3.6 7.4 5.5c-.2 1.5 2 1.6 4.6 1.6ZM12 7.1c1.3-2.8 4.4-3.5 4.6-1.6.2 1.5-2 1.6-4.6 1.6Z"/>'],
        ['其他', '<path d="M12 4.4c.5 4 2 5.6 6.1 6.2-4.1.6-5.6 2.2-6.1 6.2-.5-4-2-5.6-6.1-6.2 4.1-.6 5.6-2.2 6.1-6.2Z" fill="currentColor" fill-opacity=".16"/><circle cx="18.2" cy="16.8" r="1.3" fill="currentColor" stroke="none"/><circle cx="6.3" cy="17.2" r=".9" fill="currentColor" stroke="none" opacity=".55"/>']
    ]);
    const cuteGlyphs = new Map([
        ['餐饮', '<path d="M4 11h16c-.4 5.3-3.6 8.8-8 8.8S4.4 16.3 4 11Z" fill="currentColor" fill-opacity=".92"/><path d="M8.6 8.8c-.9-1.1.6-1.8.1-3M12 8.8c-.9-1.1.6-1.8.1-3M15.4 8.8c-.9-1.1.6-1.8.1-3" fill="none" stroke="currentColor" stroke-width="2" stroke-opacity=".55"/><path d="M9 14.6c.6.6 1.4.6 2 0M13 14.6c.6.6 1.4.6 2 0" fill="none" stroke="var(--card)" stroke-width="1.25"/>'],
        ['交通', '<rect x="4.3" y="3.8" width="15.4" height="14.7" rx="5" fill="currentColor" fill-opacity=".92"/><rect x="7.5" y="6.8" width="9" height="4.4" rx="1.8" fill="var(--card)" fill-opacity=".72"/><circle cx="8.5" cy="14.3" r="1.25" fill="var(--card)"/><circle cx="15.5" cy="14.3" r="1.25" fill="var(--card)"/><path d="M7.4 18.4h9.2M8.4 19.3l-1 1.1M15.6 19.3l1 1.1" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round"/>'],
        ['购物', '<path d="M5.3 8.7h13.4l.9 10.2c.1.9-.6 1.6-1.5 1.6H5.9c-.9 0-1.6-.7-1.5-1.6z" fill="currentColor" fill-opacity=".92"/><path d="M8.8 9V7.5a3.2 3.2 0 0 1 6.4 0V9" fill="none" stroke="currentColor" stroke-width="2.4"/><path d="M12 14.1c-.9-1.5-3.1-.3-2.1 1.4.5.8 1.4 1.4 2.1 1.9.7-.5 1.6-1.1 2.1-1.9 1-1.7-1.2-2.9-2.1-1.4Z" fill="var(--card)" stroke="none"/>'],
        ['校园/学习', '<path d="M3.9 6.6c2.8-.7 5.6 0 8.1 1.8 2.5-1.8 5.3-2.5 8.1-1.8v11.3c-2.8-.5-5.6.2-8.1 1.7-2.5-1.5-5.3-2.2-8.1-1.7z" fill="currentColor" fill-opacity=".92"/><path d="M12 8.4v11.2" fill="none" stroke="var(--card)" stroke-width="1.7"/><path d="M14.8 8.1v4.7l1.4-1 1.4 1V8.6" fill="var(--card)" fill-opacity=".82" stroke="none"/>'],
        ['居住/通讯', '<path d="M12 3.8 3.8 11h2.4v8.4h11.6V11h2.4Z" fill="currentColor" fill-opacity=".92"/><path d="M10 19.4v-4.7a2 2 0 0 1 4 0v4.7Z" fill="var(--card)"/>'],
        ['医疗', '<rect x="4" y="7.2" width="16" height="12.8" rx="4.5" fill="currentColor" fill-opacity=".92"/><path d="M9 7.2V6a1.8 1.8 0 0 1 1.8-1.8h2.4A1.8 1.8 0 0 1 15 6v1.2" fill="none" stroke="currentColor" stroke-width="2.2"/><path d="M12 10.7v5.8M9.1 13.6h5.8" fill="none" stroke="var(--card)" stroke-width="2.3" stroke-linecap="round"/>'],
        ['娱乐', '<path d="M5 13.1V12a7 7 0 0 1 14 0v1.1" fill="none" stroke="currentColor" stroke-width="2.6"/><rect x="3.8" y="12.3" width="4" height="7" rx="2" fill="currentColor" fill-opacity=".92"/><rect x="16.2" y="12.3" width="4" height="7" rx="2" fill="currentColor" fill-opacity=".92"/>'],
        ['人情往来', '<rect x="4.2" y="10.1" width="15.6" height="9.7" rx="2.4" fill="currentColor" fill-opacity=".92"/><rect x="3.1" y="7" width="17.8" height="4.2" rx="1.8" fill="currentColor" fill-opacity=".92"/><path d="M12 7.2v12.6" fill="none" stroke="var(--card)" stroke-width="1.8"/><path d="M12 7.1C10.4 4.2 7.2 3.7 7.3 5.7c.1 1.4 2.2 1.5 4.7 1.4ZM12 7.1c1.6-2.9 4.8-3.4 4.7-1.4-.1 1.4-2.2 1.5-4.7 1.4Z" fill="currentColor"/>'],
        ['其他', '<path d="M12 4.3c.6 4 2.2 5.6 6.2 6.3-4 .6-5.6 2.3-6.2 6.3-.6-4-2.2-5.7-6.2-6.3 4-.7 5.6-2.3 6.2-6.3Z" fill="currentColor" fill-opacity=".92"/><circle cx="18.3" cy="16.8" r="1.45" fill="currentColor" fill-opacity=".8" stroke="none"/><circle cx="6.2" cy="17.3" r="1" fill="currentColor" fill-opacity=".55" stroke="none"/>']
    ]);
    const solidGlyphs = new Map([
        ['餐饮', '<path d="M4 11.2h16c-.3 4.8-3.3 8.3-8 8.3s-7.7-3.5-8-8.3Z" fill-opacity=".82"/><path d="M3.2 11.2h17.6M9.3 19.5h5.4" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/><path d="M8.4 8.2c-.8-.8.7-1.4 0-2.5M12 8.2c-.8-.8.7-1.4 0-2.5M15.6 8.2c-.8-.8.7-1.4 0-2.5" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-opacity=".68"/>'],
        ['交通', '<rect x="5" y="4.5" width="14" height="14" rx="4.4" fill-opacity=".8"/><rect x="8" y="7.7" width="8" height="4.4" rx="1.6" fill="currentColor" fill-opacity=".38"/><circle cx="8.6" cy="15.1" r="1.05"/><circle cx="15.4" cy="15.1" r="1.05"/><path d="m8.5 18.5-1.3 2M15.5 18.5l1.3 2M7 18.5h10" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>'],
        ['购物', '<path d="M5.5 8.6h13l1 10.9h-15z" fill-opacity=".8"/><path d="M9 9V7.2a3 3 0 0 1 6 0V9" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"/>'],
        ['校园/学习', '<path d="M4 6.8c2.7-.7 5.3-.1 8 1.6 2.7-1.7 5.3-2.3 8-1.6v11.4c-2.7-.6-5.3 0-8 1.6-2.7-1.6-5.3-2.2-8-1.6z" fill-opacity=".76"/><path d="M12 8.4v11.4" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>'],
        ['居住/通讯', '<path d="M6.2 10.2v9.2h11.6v-9.2z" fill-opacity=".78"/><path d="M3.7 11.5 12 4.7l8.3 6.8" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/><path d="M10 19.4v-5.1a2 2 0 0 1 4 0v5.1Z"/>'],
        ['医疗', '<rect x="4" y="7.2" width="16" height="12.6" rx="4" fill-opacity=".8"/><path d="M9 7.2V6a1.8 1.8 0 0 1 1.8-1.8h2.4A1.8 1.8 0 0 1 15 6v1.2M12 10.8v5.6M9.2 13.6h5.6" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>'],
        ['娱乐', '<path d="M5 13.1V12a7 7 0 0 1 14 0v1.1" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><rect x="4" y="12.5" width="3.8" height="6.6" rx="1.9" fill-opacity=".88"/><rect x="16.2" y="12.5" width="3.8" height="6.6" rx="1.9" fill-opacity=".88"/>'],
        ['人情往来', '<rect x="4.3" y="10.1" width="15.4" height="9.6" rx="2" fill-opacity=".76"/><rect x="3.2" y="7.1" width="17.6" height="4" rx="1.5" fill-opacity=".92"/><path d="M12 7.2v12.5M12 7.1C10.7 4.3 7.6 3.6 7.4 5.5c-.2 1.5 2 1.6 4.6 1.6ZM12 7.1c1.3-2.8 4.4-3.5 4.6-1.6.2 1.5-2 1.6-4.6 1.6Z" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>'],
        ['其他', '<path d="M12 4.4c.5 4 2 5.6 6.1 6.2-4.1.6-5.6 2.2-6.1 6.2-.5-4-2-5.6-6.1-6.2 4.1-.6 5.6-2.2 6.1-6.2Z" fill-opacity=".86"/><circle cx="18.2" cy="16.8" r="1.3"/><circle cx="6.3" cy="17.2" r=".9" fill-opacity=".55"/>']
    ]);
    const stampGlyphs = new Map([
        ['餐饮', '<path d="M3.5 10.8h17c-.4 5.4-3.7 8.8-8.5 8.8s-8.1-3.4-8.5-8.8Z"/><path d="M8.2 8.6c-.9-1.2.3-2.1.6-3.2M12 8.6c-.9-1.2.3-2.1.6-3.2M15.8 8.6c-.9-1.2.3-2.1.6-3.2" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-opacity=".62"/>'],
        ['交通', '<rect x="4.4" y="3.7" width="15.2" height="14.8" rx="4.3"/><path d="M7.5 7h9a1.7 1.7 0 0 1 1.7 1.7v2.8H5.8V8.7A1.7 1.7 0 0 1 7.5 7Z" fill="var(--accent)"/><circle cx="8.6" cy="14.3" r="1.15" fill="var(--accent)"/><circle cx="15.4" cy="14.3" r="1.15" fill="var(--accent)"/><path d="M8 18.5v1.6M16 18.5v1.6" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>'],
        ['购物', '<path d="M5.2 8.1h13.6a1.4 1.4 0 0 1 1.4 1.3l.7 9.3a1.7 1.7 0 0 1-1.7 1.8H4.8a1.7 1.7 0 0 1-1.7-1.8l.7-9.3a1.4 1.4 0 0 1 1.4-1.3Z"/><path d="M8.6 8.1V7a3.4 3.4 0 0 1 6.8 0v1.1" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round"/><path d="M12 12.2c-.9 1-2.4 1.8-2.4 3.2a2 2 0 0 0 2.4 1.9 2 2 0 0 0 2.4-1.9c0-1.4-1.5-2.2-2.4-3.2Z" fill="var(--accent)"/>'],
        ['校园/学习', '<path d="M3.5 6.3c2.8-.8 5.7-.1 8.5 1.8 2.8-1.9 5.7-2.6 8.5-1.8v11.6c-2.8-.6-5.7 0-8.5 1.7-2.8-1.7-5.7-2.3-8.5-1.7Z"/><path d="M12 8.1v11.5" fill="none" stroke="var(--accent)" stroke-width="1.8" stroke-linecap="round"/><path d="M15 8.5v4.4l1.4-1 1.4 1V8.9" fill="var(--accent)"/>'],
        ['居住/通讯', '<path d="M12 3.8 3.8 11h2.4v8.3h11.6V11h2.4Z"/><rect x="10" y="13.1" width="4" height="6.2" rx="1.3" fill="var(--accent)"/>'],
        ['医疗', '<rect x="4" y="7.4" width="16" height="12.8" rx="3.7"/><path d="M9 7.4V6a1.8 1.8 0 0 1 1.8-1.8h2.4A1.8 1.8 0 0 1 15 6v1.4" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round"/><path d="M11 10.5h2v2.1h2.1v2H13v2.1h-2v-2.1H8.9v-2H11Z" fill="var(--accent)"/>'],
        ['娱乐', '<path d="M4.8 13v-1a7.2 7.2 0 0 1 14.4 0v1" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round"/><rect x="3.2" y="12" width="4.8" height="7.6" rx="2.4"/><rect x="16" y="12" width="4.8" height="7.6" rx="2.4"/>'],
        ['人情往来', '<rect x="4.4" y="10.2" width="15.2" height="9.3" rx="1.6"/><rect x="3.2" y="7" width="17.6" height="4.2" rx="1.4"/><rect x="10.8" y="7" width="2.4" height="12.5" fill="var(--accent)"/><path d="M12 7.2C10.4 4.3 7.2 3.8 7.3 5.7c.1 1.4 2.2 1.5 4.7 1.5ZM12 7.2c1.6-2.9 4.8-3.4 4.7-1.4-.1 1.4-2.2 1.5-4.7 1.4Z"/>'],
        ['其他', '<path d="M11 3.2c.7 4.4 2.4 6.1 6.8 6.8-4.4.7-6.1 2.4-6.8 6.8-.7-4.4-2.4-6.1-6.8-6.8 4.4-.7 6.1-2.4 6.8-6.8Z"/><circle cx="18" cy="17" r="2.1"/><circle cx="6.2" cy="18" r="1.2" fill-opacity=".7"/>']
    ]);
    const iconSetNames = {line: '清简线稿', cute: '软萌圆角', solid: '柔和实心', pastel: '柔彩徽章'};
    const categoryGlyphSets = {line: lineGlyphs, cute: cuteGlyphs, solid: stampGlyphs, pastel: solidGlyphs};
    const categoryTones = new Map([
        ['餐饮', 'food'], ['交通', 'transit'], ['购物', 'shopping'], ['校园/学习', 'study'],
        ['居住/通讯', 'home'], ['医疗', 'health'], ['娱乐', 'fun'], ['人情往来', 'gifts'], ['其他', 'other']
    ]);
    const iconPreviewCategories = [['餐饮', 'food'], ['购物', 'shopping'], ['娱乐', 'fun']];
    function categoryRootName(name) {
        const value = String(name || '');
        const item = (state.categories || []).find(category => category.name === value);
        return item && item.parent ? item.parent : value;
    }
    function categoryChildren(name) {
        return (state.categories || []).filter(category => category.parent === name);
    }
    function categoryDisplayName(name) {
        const value = name || '待确认';
        const root = categoryRootName(value);
        return root && root !== value ? trText(root) + ' · ' + trText(value) : trText(value);
    }
    function categoryOptionLabel(name, isGroup) {
        if (isGroup) return trText(name) + ' · ' + trText('大类');
        return categoryRootName(name) !== name ? '↳ ' + trText(name) : trText(name);
    }
    function categorySelectOptions(selected, placeholder) {
        const value = selected || '';
        const categories = state.categories || [];
        let html = '<option value="">' + esc(trText(placeholder || '请选择')) + '</option>';
        const included = new Set();
        for (const root of categories.filter(item => !item.parent)) {
            const children = categories.filter(item => item.parent === root.name);
            included.add(root.name);
            if (children.length) {
                html += '<optgroup label="' + esc(trText(root.name)) + '">';
                html += '<option value="' + esc(root.name) + '" ' + (root.name === value ? 'selected' : '') + '>' + esc(categoryOptionLabel(root.name, true)) + '</option>';
                for (const child of children) {
                    included.add(child.name);
                    html += '<option value="' + esc(child.name) + '" ' + (child.name === value ? 'selected' : '') + '>' + esc(categoryOptionLabel(child.name, false)) + '</option>';
                }
                html += '</optgroup>';
            } else {
                html += '<option value="' + esc(root.name) + '" ' + (root.name === value ? 'selected' : '') + '>' + esc(trText(root.name)) + '</option>';
            }
        }
        if (value && !included.has(value)) {
            html += '<option value="' + esc(value) + '" selected>' + esc(categoryDisplayName(value)) + '</option>';
        }
        return html;
    }
    function categoryTone(name) {
        return categoryTones.get(categoryRootName(name)) || 'other';
    }
    function categoryIcon(name, requestedSet) {
        const selectedSet = iconSetNames[requestedSet] ? requestedSet :
            (iconSetNames[state.prefs.iconSet] ? state.prefs.iconSet : 'line');
        const glyphs = categoryGlyphSets[selectedSet];
        const glyph = glyphs.get(categoryRootName(name)) || glyphs.get('其他');
        if (selectedSet === 'solid' || selectedSet === 'pastel') {
            return '<svg class="category-glyph glyph-' + selectedSet + '" viewBox="0 0 24 24" fill="currentColor" stroke="none" aria-hidden="true" focusable="false">' + glyph + '</svg>';
        }
        const strokeWidth = selectedSet === 'cute' ? '2.15' : '1.8';
        return '<svg class="category-glyph glyph-' + selectedSet + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="' + strokeWidth + '" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">' + glyph + '</svg>';
    }
    const selection = new Set();
    const deleted = [];
    let state = {transactions: [], accounts: [], categories: [], errors: [], prefs: {language: 'zh'}};
    let page = 'home', filter = '全部', period = 'month', periodOffset = 0, reportDrillCategory = '';
    let pendingDelete = null, restoring = false, importing = false, imageTarget = null, toastTimer, backgroundDraft = '';
    let currentReport = '';
    let txQuery = '', choosing = false, visibleTransactions = 100, pendingBulk = null, bulkSubmitting = false, bulkField = '', bulkActiveField = '', searchComposing = false;
    let searchCompositionBase = '', searchCompositionDraft = '';
    let transactionFrom = '', transactionTo = '';
    let customReportRange = null;
    let reportReturnScrollY = 0, restoreReportScroll = false;
    let splitDraft = [], splitExpanded = false;
    let displayModeTimer = null, appliedSystemBarMode = '', appearanceTab = 'theme';
    let trendContext = null, trendSelectedDate = '';
    const richTrendContexts = new Map(), richTrendSelections = new Map();
    let seriesKind = '', seriesCategory = '';
    const el = id => document.getElementById(id);
    const currentLanguage = () => state.prefs.language === 'en';
    const pick = (zh, en) => currentLanguage() ? en : zh;
    function trText(text) {
        return currentLanguage() && Object.prototype.hasOwnProperty.call(translations, text) ? translations[text] : text;
    }
    function esc(value) {
        return String(value == null ? '' : value).replace(/[&<>"']/g, c => ({'&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#39;'})[c]);
    }
    function money(value) {
        return '¥' + Number(value || 0).toLocaleString('zh-CN', {minimumFractionDigits: 2, maximumFractionDigits: 2});
    }
    window.native = function (method, ...args) {
        if (window.Ledger && Ledger[method]) return Ledger[method].apply(Ledger, args);
        toast(pick('请在 Android App 内使用', 'Open the Android app to continue'), true);
    }
    function toast(message, error) {
        clearTimeout(toastTimer);
        el('toast').textContent = message;
        el('toast').className = 'toast show' + (error ? ' error' : '');
        toastTimer = setTimeout(() => { el('toast').className = 'toast'; }, 2800);
    }
    function show(html) {
        el('sheet').innerHTML = html;
        el('modal').className = 'modal-backdrop show';
        el('sheet').scrollTop = 0;
    }
    window.closeModal = function () {
        if (importing || el('saveEntryButton')?.disabled || el('cropSave')?.dataset.saving) return;
        if (el('confirmImport')) native('cancelImport');
        const hasReceipt = !!el('receiptRef');
        const cancelCrop = !!backgroundDraft;
        const closesBulkForm = !!el('sheet').querySelector('#bulkValue,.bulk-summary');
        if (cancelCrop) {
            backgroundDraft = '';
            native('cancelBackgroundCrop');
        }
        el('modal').className = 'modal-backdrop';
        el('sheet').innerHTML = '';
        if (closesBulkForm) setBulkActive('');
        if (hasReceipt || cancelCrop) updateReceiptRetention();
    };
    function updateLanguage() {
        document.documentElement.lang = pick('zh-CN', 'en');
        document.title = trText('cost');
        document.querySelectorAll('[data-key]').forEach(element => {
            element.textContent = trText(labels[element.dataset.key] || element.dataset.key);
        });
        document.querySelectorAll('.section-title:not([data-key]),.eyebrow,.chart-card h3:not([id]):not([data-key]),.top button,.section-head button,.subhead button,.toolbar button,.setting-row').forEach(element => {
            const node = Array.from(element.childNodes).find(n => n.nodeType === Node.TEXT_NODE && n.textContent.trim());
            if (!node) return;
            if (!element.dataset.label) element.dataset.label = node.textContent.trim();
            node.textContent = trText(element.dataset.label);
        });
        el('languageValue').textContent = pick('中文', 'English');
    }
    const appearanceNames = {
        simple: '简约蓝', cute: '可爱粉', editorial: '编辑部棕',
        mint: '薄荷绿', sunshine: '晴空黄', cherry: '樱桃红', graphite: '石墨灰'
    };
    const colorModeNames = {day: '白天模式', night: '黑夜模式', auto: '自动'};
    const appearanceTabNames = {theme: '主题', icons: '图标', background: '背景', display: '显示'};
    const colorModeIcons = {
        day: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="12" cy="12" r="3.6"/><path d="M12 2.8v2.1M12 19.1v2.1M2.8 12h2.1M19.1 12h2.1M5.5 5.5l1.5 1.5M17 17l1.5 1.5M18.5 5.5 17 7M7 17l-1.5 1.5"/></svg>',
        night: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M18.9 15.8A8.2 8.2 0 0 1 8.2 5.1 8.4 8.4 0 1 0 18.9 15.8Z"/></svg>',
        auto: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="8.1"/><path d="M12 3.9a8.1 8.1 0 0 1 0 16.2Z" fill="currentColor" stroke="none"/></svg>'
    };
    function normalizedColorMode(value) {
        return colorModeNames[value] ? value : 'auto';
    }
    function effectiveColorMode(now = new Date()) {
        const mode = normalizedColorMode(state.prefs.colorMode);
        if (mode !== 'auto') return mode;
        const hour = now.getHours();
        return hour >= 6 && hour < 18 ? 'day' : 'night';
    }
    function nextColorModeBoundary(now = new Date()) {
        const next = new Date(now.getTime());
        const hour = now.getHours();
        if (hour >= 6 && hour < 18) {
            next.setHours(18, 0, 0, 0);
        } else {
            if (hour >= 18) next.setDate(next.getDate() + 1);
            next.setHours(6, 0, 0, 0);
        }
        return Math.max(1000, next.getTime() - now.getTime() + 1000);
    }
    function applyColorMode(now = new Date()) {
        const preference = normalizedColorMode(state.prefs.colorMode);
        const effective = effectiveColorMode(now);
        document.body.dataset.colorMode = effective;
        const meta = document.querySelector('meta[name="theme-color"]');
        if (meta) meta.setAttribute('content', getComputedStyle(document.body).getPropertyValue('--paper').trim() || (effective === 'night' ? '#10141b' : '#ffffff'));
        if (appliedSystemBarMode !== effective) {
            appliedSystemBarMode = effective;
            if (window.Ledger && Ledger.setSystemBars) native('setSystemBars', effective === 'night');
        }
        clearTimeout(displayModeTimer);
        displayModeTimer = null;
        if (preference === 'auto') {
            displayModeTimer = setTimeout(function () {
                const previous = document.body.dataset.colorMode;
                applyColorMode();
                if (previous !== document.body.dataset.colorMode && state.prefs.onboarded !== '0') render();
            }, nextColorModeBoundary(now));
        }
    }
    function refreshColorMode() {
        const previous = document.body.dataset.colorMode;
        applyColorMode();
        if (previous && previous !== document.body.dataset.colorMode && state.prefs.onboarded !== '0') render();
    }
    function normalizedPanelOpacity(value) {
        if (value === '' || value == null) return 75;
        const number = Number(value);
        return Number.isFinite(number) ? Math.max(0, Math.min(100, Math.round(number))) : 75;
    }
    function opacitySliderVisual(percent) {
        const slider = el('panelOpacity');
        if (!slider) return;
        slider.value = String(percent);
        slider.style.setProperty('--opacity-fill', percent + '%');
        el('panelOpacityValue').textContent = percent + '%';
    }
    function reflectPanelOpacity(percent) {
        document.body.style.setProperty('--panel-opacity', (percent / 100).toFixed(2));
        document.body.classList.toggle('zero-panel-opacity', percent === 0);
    }
    window.previewPanelOpacity = function (value) {
        const percent = normalizedPanelOpacity(value);
        reflectPanelOpacity(percent);
        opacitySliderVisual(percent);
    };
    window.setPanelOpacity = function (value) {
        const percent = normalizedPanelOpacity(value);
        state.prefs.panelOpacity = String(percent);
        window.previewPanelOpacity(percent);
        native('setPref', 'panelOpacity', String(percent));
    };
    function applyAppearance() {
        const appearance = state.prefs.appearance || 'simple';
        document.body.dataset.appearance = appearanceNames[appearance] ? appearance : 'simple';
        document.body.dataset.iconSet = iconSetNames[state.prefs.iconSet] ? state.prefs.iconSet : 'line';
        reflectPanelOpacity(normalizedPanelOpacity(state.prefs.panelOpacity));
        const token = state.prefs.backgroundImage || '';
        if (token) {
            document.documentElement.style.setProperty('--user-bg', "url('https://appassets.androidplatform.net/receipt/" + encodeURIComponent(token) + "')");
            document.body.classList.add('has-user-background');
        } else {
            document.documentElement.style.removeProperty('--user-bg');
            document.body.classList.remove('has-user-background');
        }
        applyColorMode();
    }
    window.openAppearance = function (requestedTab) {
        if (appearanceTabNames[requestedTab]) appearanceTab = requestedTab;
        const current = state.prefs.appearance || 'simple';
        const currentIconSet = iconSetNames[state.prefs.iconSet] ? state.prefs.iconSet : 'line';
        const currentColorMode = normalizedColorMode(state.prefs.colorMode);
        const opacity = normalizedPanelOpacity(state.prefs.panelOpacity);
        const tabs = Object.keys(appearanceTabNames).map(key =>
            '<button class="appearance-tab ' + (key === appearanceTab ? 'active' : '') + '" role="tab" aria-selected="' + (key === appearanceTab ? 'true' : 'false') + '" data-appearance-tab="' + key + '" onclick="openAppearance(\'' + key + '\')">' + trText(appearanceTabNames[key]) + '</button>').join('');
        let panel = '';
        if (appearanceTab === 'theme') {
            const options = Object.keys(appearanceNames).map(key => {
                const name = trText(appearanceNames[key]);
                return '<button class="appearance-option ' + (key === current ? 'active' : '') + '" aria-label="' + esc(name) + '" title="' +
                    esc(name) + '" onclick="setAppearance(\'' + key + '\')"><span class="appearance-swatch appearance-' + key + '"></span><b>' +
                    (key === current ? '✓' : '') + '</b></button>';
            }).join('');
            panel = '<p class="settings-note">' + trText('选择风格') + '</p><div class="appearance-options">' + options + '</div>';
        } else if (appearanceTab === 'icons') {
            const iconOptions = Object.keys(iconSetNames).map(key => {
                const name = trText(iconSetNames[key]);
                return '<button class="icon-style-option ' + (key === currentIconSet ? 'active' : '') + '" data-icon-set="' + key +
                    '" aria-label="' + esc(name) + '" title="' + esc(name) + '" onclick="setIconSet(\'' + key + '\')"><span class="icon-style-preview">' +
                    iconPreviewCategories.map(([category, tone]) => '<span class="icon-preview-chip preview-' + key + '" data-tone="' + tone + '">' +
                        categoryIcon(category, key) + '</span>').join('') + '</span></button>';
            }).join('');
            panel = '<p class="settings-note">' + trText('图标风格') + '</p><div class="icon-style-options">' + iconOptions + '</div>';
        } else if (appearanceTab === 'background') {
            const background = state.prefs.backgroundImage ? trText('当前背景已导入') : trText('未设置背景图片');
            panel = '<div class="appearance-background"><div><b>' + trText('背景图片') + '</b><span id="backgroundStatus">' + background + '</span></div><button class="secondary-btn" onclick="chooseBackground()">' + trText('导入背景图片') + '</button>' +
                (state.prefs.backgroundImage ? '<button class="text-btn" onclick="clearBackground()">' + trText('清除背景图片') + '</button>' : '') + '</div>' +
                '<div class="appearance-opacity"><div class="appearance-opacity-head"><b>' + trText('卡片不透明度') + '</b><output id="panelOpacityValue" for="panelOpacity">' + opacity + '%</output></div>' +
                '<input id="panelOpacity" type="range" min="0" max="100" step="1" value="' + opacity + '" style="--opacity-fill:' + opacity + '%" aria-label="' + trText('卡片不透明度') + '" oninput="previewPanelOpacity(this.value)" onchange="setPanelOpacity(this.value)">' +
                '<div class="appearance-opacity-scale"><span>' + trText('更透') + '</span><span>' + trText('更清晰') + '</span></div>' +
                '<p class="appearance-opacity-note">' + trText(state.prefs.backgroundImage ? '数值越低，背景越明显；0% 时卡片底色完全透明，文字、图标和按钮仍保留。' : '导入背景图片后可看到透出效果；0% 时卡片底色完全透明，文字、图标和按钮仍保留。') + '</p></div>';
        } else {
            const modeOptions = Object.keys(colorModeNames).map(key => '<button class="display-mode-option ' + (key === currentColorMode ? 'active' : '') + '" data-color-mode="' + key + '" onclick="setColorMode(\'' + key + '\')"><span class="display-mode-icon">' + colorModeIcons[key] + '</span><span>' + trText(colorModeNames[key]) + '</span></button>').join('');
            const modeStatus = currentColorMode === 'auto'
                ? trText(effectiveColorMode() === 'day' ? '自动 · 当前白天，06:00–18:00 使用白天模式' : '自动 · 当前黑夜，18:00–次日 06:00 使用黑夜模式')
                : pick((currentColorMode === 'day' ? '白天模式' : '黑夜模式') + '固定开启，可随时切换为自动。', (currentColorMode === 'day' ? 'Light' : 'Dark') + ' mode is fixed. You can switch to Auto at any time.');
            panel = '<p class="settings-note">' + trText('画面模式') + '</p><div class="display-mode-options">' + modeOptions + '</div><p class="display-mode-status">' + modeStatus + '</p>';
        }
        show('<div class="sheet-head"><h2>' + trText('外观与背景') + '</h2><button class="close" onclick="closeModal()">×</button></div>' +
            '<div class="appearance-tabs" role="tablist" aria-label="' + trText('外观与背景') + '">' + tabs + '</div>' +
            '<div class="appearance-panel" role="tabpanel" data-panel="' + appearanceTab + '">' + panel + '</div>');
    };
    window.setColorMode = function (key) {
        if (!colorModeNames[key]) return;
        state.prefs.colorMode = key;
        applyAppearance();
        native('setPref', 'colorMode', key);
        openAppearance('display');
        settings();
    };
    function showBackgroundCrop(token) {
        backgroundDraft = token;
        show('<div class="sheet-head"><h2>' + pick('裁切背景图片', 'Crop background') + '</h2><button class="close" onclick="closeBackgroundCrop()">×</button></div>' +
            '<p class="crop-help">' + pick('拖动图片调整位置，使用滑块缩放，框内区域会作为背景。', 'Drag to position and use the slider to zoom. The framed area becomes the background.') + '</p>' +
            '<div class="crop-preview" id="cropPreview"><img id="cropImage" src="https://appassets.androidplatform.net/receipt/' + encodeURIComponent(token) + '"><div class="crop-window"></div></div>' +
            '<div class="crop-controls"><span>−</span><input id="cropZoom" type="range" min="1" max="2.5" step="0.01" value="1"><span>＋</span></div>' +
            '<button class="save-btn" id="cropSave" disabled>' + pick('使用此裁切', 'Use this crop') + '</button>');
        const image = el('cropImage');
        const preview = el('cropPreview');
        const frame = preview.querySelector('.crop-window');
        const save = el('cropSave');
        const zoom = el('cropZoom');
        const ratio = window.innerWidth / window.innerHeight;
        const height = Math.min(preview.clientHeight * .92, preview.clientWidth * .92 / ratio);
        frame.style.width = height * ratio + 'px';
        frame.style.height = height + 'px';
        let offsetX = 0, offsetY = 0, startX, startY, pointer;
        function renderCrop() {
            if (!image.naturalWidth) return;
            const bounds = frame.getBoundingClientRect();
            const scale = Math.max(bounds.width / image.naturalWidth, bounds.height / image.naturalHeight) * Number(zoom.value);
            const limitX = (image.naturalWidth * scale - bounds.width) / 2;
            const limitY = (image.naturalHeight * scale - bounds.height) / 2;
            offsetX = Math.max(-limitX, Math.min(limitX, offsetX));
            offsetY = Math.max(-limitY, Math.min(limitY, offsetY));
            image.style.transform = 'translate(calc(-50% + ' + offsetX + 'px), calc(-50% + ' + offsetY + 'px)) scale(' + scale + ')';
        }
        image.onload = () => { renderCrop(); save.disabled = false; };
        image.onerror = () => toast(pick('无法读取背景图片，请重新选择', 'Could not open this image'), true);
        zoom.oninput = renderCrop;
        preview.onpointerdown = event => {
            if (!event.isPrimary) return;
            pointer = event.pointerId;
            startX = event.clientX - offsetX;
            startY = event.clientY - offsetY;
            preview.setPointerCapture(pointer);
        };
        preview.onpointermove = event => {
            if (pointer !== event.pointerId) return;
            offsetX = event.clientX - startX;
            offsetY = event.clientY - startY;
            renderCrop();
        };
        preview.onlostpointercapture = () => { pointer = null; };
        save.onclick = () => {
            const box = frame.getBoundingClientRect(), rect = image.getBoundingClientRect();
            const width = Math.min(1, box.width / rect.width), height = Math.min(1, box.height / rect.height);
            const left = Math.min(1 - width, Math.max(0, (box.left - rect.left) / rect.width));
            const top = Math.min(1 - height, Math.max(0, (box.top - rect.top) / rect.height));
            save.disabled = true;
            save.dataset.saving = '1';
            native('saveBackgroundCrop', left, top, width, height);
        };
        updateReceiptRetention();
    }
    window.closeBackgroundCrop = function () {
        if (el('cropSave')?.dataset.saving) return;
        closeModal();
        if (state.prefs.onboarded === '0') welcome(true);
        else openAppearance('background');
    };
    window.setAppearance = function (key) {
        if (!appearanceNames[key]) return;
        state.prefs.appearance = key;
        applyAppearance();
        native('setPref', 'appearance', key);
        openAppearance('theme');
        settings();
    };
    window.setIconSet = function (key) {
        if (!iconSetNames[key]) return;
        state.prefs.iconSet = key;
        applyAppearance();
        native('setPref', 'iconSet', key);
        document.querySelectorAll('.icon-style-option').forEach(function (button) {
            button.classList.toggle('active', button.dataset.iconSet === key);
        });
        settings();
    };
    window.chooseBackground = function () { native('chooseBackgroundImage'); };
    window.clearBackground = function () {
        state.prefs.backgroundImage = '';
        applyAppearance();
        native('setPref', 'backgroundImage', '');
        updateReceiptRetention();
        if (state.prefs.onboarded === '0') welcome(true);
        else openAppearance();
        settings();
    };
    window.today = function () {
        return state.today || new Date(Date.now() + 8 * 3600000).toISOString().slice(0, 10);
    }
    function monthStart(offset = 0) {
        const date = new Date(today() + 'T12:00:00');
        date.setMonth(date.getMonth() + offset, 1);
        return localDate(date);
    }
    function monthEnd(offset = 0) { return monthStart(offset + 1); }
    function monthTotals() {
        const start = monthStart(), end = monthEnd();
        let expense = 0, income = 0;
        const categories = new Map();
        for (const row of state.transactions) {
            if (row.date < start || row.date >= end) continue;
            if (row.excludeStats) continue;
            const amount = Math.round(row.amount * 100);
            if (row.kind === '收入' && row.status !== '待确认') income += amount;
            if (row.kind !== '支出' && !((row.kind === '退款' || row.kind === '报销') && row.originalId)) continue;
            if (row.kind === '支出' && Array.isArray(row.splits) && row.splits.length) {
                for (const part of row.splits) {
                    const partCents = Math.round(Number(part.amount) * 100);
                    const partName = part.category || '待确认';
                    categories.set(partName, (categories.get(partName) || 0) + partCents);
                    expense += partCents;
                }
            } else {
                const spent = row.kind === '支出' ? amount : -amount;
                const name = row.category || '待确认';
                categories.set(name, (categories.get(name) || 0) + spent);
                expense += spent;
            }
        }
        const rolledUp = new Map();
        for (const [leaf, spent] of categories) {
            const root = categoryRootName(leaf);
            rolledUp.set(root, (rolledUp.get(root) || 0) + spent);
            if (root !== leaf) rolledUp.set(leaf, spent);
        }
        return {income: income / 100, expense: expense / 100, categories: rolledUp};
    }
    function categoryRow(name, amount, max, level) {
        const width = max ? Math.max(0, 100 * amount / max) : 0;
        const bar = max && width ? '<div class="barline"><i style="width:' + width + '%"></i></div>' : '';
        const child = level === 'child';
        return '<button class="category-row' + (child ? ' child-row' : level === 'major' ? ' major-row' : '') + '" data-category="' + esc(name) + '" data-category-level="' + esc(level || 'root') + '" onclick="categoryDrill(this.dataset.category)">' +
            '<span class="cat-icon" data-tone="' + categoryTone(name) + '">' + categoryIcon(name) + '</span><div class="cat-name">' + esc((child ? '↳ ' : '') + trText(name)) + bar +
            '</div><div class="cat-amount">' + money(amount) + ' <span class="arrow">›</span></div></button>';
    }
    function hierarchicalCategoryRows(categories) {
        const totals = categories instanceof Map ? categories : new Map((categories || []).map(item => [item.name, item.amount]));
        const rows = [], handled = new Set();
        const roots = (state.categories || []).filter(item => !item.parent).map(item => item.name);
        for (const name of totals.keys()) if (!roots.includes(name)) roots.push(name);
        for (const root of roots) {
            if (!totals.has(root)) continue;
            const children = categoryChildren(root).filter(child => totals.has(child.name));
            rows.push({name: root, amount: totals.get(root), level: children.length ? 'major' : 'root'});
            handled.add(root);
            for (const child of children) {
                rows.push({name: child.name, amount: totals.get(child.name), level: 'child'});
                handled.add(child.name);
            }
        }
        for (const [name, amount] of totals) {
            if (!handled.has(name)) rows.push({name, amount, level: 'root'});
        }
        return rows;
    }
    function reportCategoryGroups(categories) {
        const totals = new Map((categories || []).map(item => [item.name, item.amount]));
        const groups = [], handled = new Set();
        for (const root of (state.categories || []).filter(item => !item.parent)) {
            if (!totals.has(root.name)) continue;
            const totalCents = Math.round(Number(totals.get(root.name) || 0) * 100);
            const children = categoryChildren(root.name).map(function (child) {
                const amountCents = Math.round(Number(totals.get(child.name) || 0) * 100);
                handled.add(child.name);
                return {name: child.name, amount: amountCents / 100, cents: amountCents};
            });
            const childCents = children.reduce((sum, child) => sum + child.cents, 0);
            groups.push({name: root.name, amount: totalCents / 100, children: children,
                unassigned: (totalCents - childCents) / 100, hasChildren: children.length > 0});
            handled.add(root.name);
        }
        for (const [name, amount] of totals) {
            if (!handled.has(name)) groups.push({name, amount: Number(amount || 0), children: [], unassigned: 0, hasChildren: false});
        }
        return groups;
    }
    function reportChildRow(name, amount, parentAmount) {
        const cents = Math.round(Number(amount || 0) * 100);
        const parentCents = Math.max(0, Math.round(Number(parentAmount || 0) * 100));
        const width = parentCents && cents > 0 ? Math.min(100, 100 * cents / parentCents) : 0;
        const bar = width ? '<div class="barline"><i style="width:' + width + '%"></i></div>' : '';
        return '<button class="category-row child-row' + (cents === 0 ? ' zero-row' : '') + '" data-category="' + esc(name) +
            '" data-category-level="child" onclick="categoryDrill(this.dataset.category)">' +
            '<span class="cat-icon" data-tone="' + categoryTone(name) + '">' + categoryIcon(name) + '</span>' +
            '<div class="cat-name">↳ ' + esc(trText(name)) + bar + '</div><div class="cat-amount">' + money(amount) +
            ' <span class="arrow">›</span></div></button>';
    }
    function reportCategoryGroup(group, max) {
        if (!group.hasChildren) return categoryRow(group.name, group.amount, max, 'root');
        const children = group.children.map(child => reportChildRow(child.name, child.amount, group.amount)).join('');
        const cents = Math.round(Number(group.unassigned || 0) * 100);
        const unassigned = cents === 0 ? '' : '<div class="category-unassigned"><span>' + esc(trText('未细分到小类')) +
            '</span><b>' + money(group.unassigned) + '</b></div>';
        return '<section class="category-group">' + categoryRow(group.name, group.amount, max, 'major') +
            '<div class="category-breakdown">' + children + unassigned + '</div></section>';
    }
    function categoryShareItems(data, groups, detail) {
        let items;
        if (detail && reportDrillCategory) {
            const selected = reportDrillCategory;
            const group = groups.find(item => item.name === selected);
            if (group) {
                const totalCents = Math.round(Number(group.amount || 0) * 100);
                if (group.children && group.children.length) {
                    items = group.children
                        .map(child => ({name: child.name, amount: child.amount, cents: Math.round(Number(child.amount || 0) * 100), tone: categoryTone(child.name), clickable: false}))
                        .filter(item => item.cents !== 0);
                    const unassignedCents = Math.round(Number(group.unassigned || 0) * 100);
                    if (unassignedCents !== 0) items.push({name: '未细分到小类', amount: unassignedCents / 100, cents: unassignedCents, tone: 'unassigned', clickable: false});
                    if (!items.length && totalCents !== 0) items.push({name: group.name, amount: group.amount, cents: totalCents, tone: categoryTone(group.name), clickable: false});
                } else {
                    items = [{name: group.name, amount: group.amount, cents: totalCents, tone: categoryTone(group.name), clickable: false}];
                }
            } else {
                const owner = groups.find(item => item.children && item.children.some(child => child.name === selected));
                const child = owner && owner.children.find(item => item.name === selected);
                items = child
                    ? [{name: child.name, amount: child.amount, cents: Math.round(Number(child.amount || 0) * 100), tone: categoryTone(child.name), clickable: false}]
                    : [{name: selected, amount: Number(data.expense || 0), cents: Math.round(Number(data.expense || 0) * 100), tone: categoryTone(selected), clickable: false}];
            }
        } else {
            items = groups.map(group => ({
                name: group.name, amount: Number(group.amount || 0), cents: Math.round(Number(group.amount || 0) * 100),
                tone: categoryTone(group.name), clickable: true
            }));
        }
        return items.filter(item => item.cents !== 0).sort((left, right) => right.cents - left.cents || left.name.localeCompare(right.name));
    }
    function sharePercent(cents, totalCents) {
        if (!(totalCents > 0) || !(cents > 0)) return '—';
        const percent = cents * 100 / totalCents;
        if (percent < 0.01) return '<0.01%';
        if (percent >= 10) return Math.round(percent) + '%';
        if (percent >= 1) return percent.toFixed(1).replace(/\.0$/, '') + '%';
        return percent.toFixed(2).replace(/0+$/, '').replace(/\.$/, '') + '%';
    }
    function categoryShare(data, groups, detail) {
        const items = categoryShareItems(data, groups, detail);
        const positive = items.filter(item => item.cents > 0);
        const totalCents = positive.reduce((sum, item) => sum + item.cents, 0);
        if (!positive.length || totalCents <= 0) return '<div class="empty">' + pick('暂无分类支出', 'No spending') + '</div>';
        const circumference = 2 * Math.PI * 48;
        let offset = 0;
        const slices = positive.map(function (item) {
            const start = offset;
            offset += item.cents;
            const fullLength = circumference * item.cents / totalCents;
            const length = positive.length === 1 ? circumference : Math.max(0.8, fullLength - Math.min(2.2, fullLength * 0.25));
            const rotation = start / totalCents * 360 - 90;
            return '<circle class="share-slice share-tone-' + item.tone + '" cx="70" cy="70" r="48" stroke-dasharray="' +
                length.toFixed(3) + ' ' + (circumference - length).toFixed(3) + '" transform="rotate(' + rotation.toFixed(3) + ' 70 70)"/>';
        }).join('');
        const legend = items.map(function (item) {
            const percent = sharePercent(item.cents, totalCents);
            const label = trText(item.name);
            const content = '<span class="share-dot share-tone-' + item.tone + '"></span><span class="share-name">' + esc(label) +
                '</span><span class="share-value"><b>' + money(item.amount) + '</b><small>' + percent + '</small></span>';
            if (item.clickable) {
                return '<button type="button" class="share-legend-row" data-category="' + esc(item.name) + '" aria-label="' +
                    esc(label + ' ' + money(item.amount) + ' ' + percent) + '" onclick="categoryDrill(this.dataset.category)">' + content + '</button>';
            }
            return '<div class="share-legend-row">' + content + '</div>';
        }).join('');
        const hasNonPositive = items.some(item => item.cents < 0);
        const centerLabel = hasNonPositive ? trText('正向分类金额') : trText('净支出');
        const summary = items.map(item => trText(item.name) + ' ' + sharePercent(item.cents, totalCents)).join('，');
        return '<div class="category-share"><div class="share-visual"><svg class="share-donut" viewBox="0 0 140 140" role="img" aria-label="' +
            esc(trText('消费占比') + '：' + summary) + '"><title>' + esc(trText('消费占比')) + '</title><circle class="share-track" cx="70" cy="70" r="48"/>' +
            slices + '</svg><div class="share-center"><span>' + esc(centerLabel) + '</span><b>' + money(totalCents / 100) + '</b></div></div><div class="share-legend">' +
            legend + '</div></div>' + (hasNonPositive ? '<p class="share-note">' + trText('环形图按正向分类金额展示占比') + '</p>' : '');
    }
    function home() {
        const {expense, income, categories} = monthTotals();
        el('homeMonth').textContent = new Date(today() + 'T12:00:00').toLocaleDateString(pick('zh-CN', 'en-US'), {year:'numeric', month:'long'});
        el('incomeAmount').textContent = money(income);
        el('expenseAmount').textContent = money(expense);
        el('netAmount').textContent = money(income - expense);
        const balances = state.accounts.filter(a => a.balance != null);
        el('balanceSummary').textContent = balances.length && balances.length === state.accounts.length
            ? pick('余额 ', 'Balance ') + money(balances.reduce((sum, a) => sum + a.balance, 0))
            : trText('余额未设置');
        const budget = state.totalBudget;
        const ratio = budget ? Math.max(0, expense / budget * 100) : 0;
        el('budgetCaption').textContent = budget ? Math.round(ratio) + '% · ' + money(expense) + ' / ' + money(budget) : trText('未设置预算');
        el('budgetProgress').style.width = Math.min(100, ratio) + '%';
        const rows = hierarchicalCategoryRows(categories);
        const largest = Math.max(0, ...rows.filter(row => row.level !== 'child').map(row => row.amount / 100));
        el('categoryRanking').innerHTML = rows.map(row => categoryRow(row.name, row.amount / 100, largest, row.level)).join('') ||
            '<div class="empty">' + pick('暂无分类支出', 'No spending this month') + '</div>';
        el('homeAccounts').innerHTML = accountCards();
        renderCategoryBudgets();
    }
    function accountCards() {
        return state.accounts.map(accountCard).join('') || '<button class="account-card" onclick="openAccount()">＋ ' + trText('添加账户') + '</button>';
    }
    function settings() {
        el('accountSettings').innerHTML = accountCards();
        el('settingsBudget').innerHTML = state.totalBudget ? money(state.totalBudget) + ' <span class="arrow">›</span>' : '<span class="arrow">›</span>';
        el('errorCount').innerHTML = state.errors.length + ' <span class="arrow">›</span>';
        el('appearanceValue').innerHTML = trText(appearanceNames[state.prefs.appearance || 'simple']) + ' <span class="arrow">›</span>';
    }
    function render() {
        applyAppearance();
        updateLanguage();
        if (page === 'home') home();
        if (page === 'settings') settings();
        if (page === 'transactions') renderTransactions();
        if (page === 'reports') loadReport();
    }
    window.openEntry = () => entry({});
    window.openImport = () => native('importFile');
    window.openScreenshotImport = () => {
        toast(trText('选择账单截图'));
        native('pickScreenshot');
    };
    window.accountCard = function (account) {
        return '<button class="account-card" data-account="' + esc(account.name) + '" onclick="openAccount(this.dataset.account)"><span>' + esc(account.name) + '</span><b>' + (account.balance == null ? (currentLanguage() ? 'Not set' : '未设置') : money(account.balance)) + '</b></button>';
    };

    window.openAccount = function (name) {
        const account = state.accounts.find(item => item.name === name);
        const title = account ? (currentLanguage() ? 'Account balance' : '账户余额') : (currentLanguage() ? 'Add account' : '添加账户');
        show('<div class="sheet-head"><h2>' + title + '</h2><button class="close" onclick="closeModal()">×</button></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Account name' : '账户名称') + '</label><input id="aname" value="' + esc(account ? account.name : '') + '" ' + (account ? 'readonly' : '') + '></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Current balance (optional)' : '余额金额（留空表示未设置）') + '</label><input id="abalance" type="number" step=".01" value="' + (account && account.balance != null ? account.balance : '') + '"></div>' +
            '<p class="settings-note">' + (currentLanguage() ? 'Enter the balance you have now. New or edited entries update it automatically, and choosing an earlier report date recalculates the balance from the recorded ledger.' : '填写现在的余额即可。之后新增或修改收支都会更新余额；切换报表日期时，会按当时的流水重新计算余额。') + '</p>' +
            '<button class="save-btn" onclick="saveAccount()">' + (currentLanguage() ? 'Save account' : '保存账户') + '</button>');
    };

    window.saveAccount = function () {
        const name = el('aname').value.trim();
        if (!name || !el('abalance').checkValidity()) {
            return toast(pick('请检查账户名称和余额金额', 'Check the account name and balance'), true);
        }
        native('addAccount', name, el('abalance').value);
        closeModal();
    };
    function entryTime(date) {
        if (!date) return new Date(Date.now() + 8 * 3600000).toISOString().slice(0, 19);
        return date.length === 10 ? date + 'T00:00:00' : date.replace(' ', 'T');
    }
    function decimalCents(value) {
        const text = String(value == null ? '' : value).trim();
        if (!text) return null;
        if (!/^\d+(?:\.\d{1,2})?$/.test(text)) return NaN;
        const pieces = text.split('.');
        const cents = Number(pieces[0]) * 100 + Number((pieces[1] || '').padEnd(2, '0'));
        return Number.isSafeInteger(cents) ? cents : NaN;
    }
    function splitCategoryOptions(selected) {
        return categorySelectOptions(selected, '请选择分类');
    }
    function updateSplitSummary() {
        const summary = el('splitSummary');
        if (!summary || !splitExpanded) return;
        const total = decimalCents(el('amount').value);
        let sum = 0, invalid = !(total > 0);
        for (const part of splitDraft) {
            const cents = decimalCents(part.amount);
            if (Number.isNaN(cents)) invalid = true;
            else sum += cents || 0;
        }
        const difference = (total || 0) - sum;
        const ready = !invalid && splitDraft.length >= 2 && splitDraft.every(part => part.category && decimalCents(part.amount) > 0) && difference === 0;
        summary.className = 'split-summary ' + (ready ? 'ready' : invalid || difference < 0 ? 'invalid' : '');
        const differenceText = difference < 0 ? pick('超出 ', 'Over ') + money(Math.abs(difference) / 100) : trText('剩余') + ' ' + money(difference / 100);
        summary.textContent = trText('已分') + ' ' + money(sum / 100) + ' / ' + money((total || 0) / 100) + ' · ' + differenceText;
    }
    window.updateSplitSummary = updateSplitSummary;
    function renderSplitEditor() {
        const section = el('splitSection');
        if (!section) return;
        if (!el('kind') || el('kind').value !== '支出') {
            section.hidden = true;
            section.innerHTML = '';
            return;
        }
        section.hidden = false;
        if (!splitExpanded) {
            section.innerHTML = '<button type="button" class="split-toggle" onclick="beginSplit()"><span><b>' + trText('细分这笔支出') +
                '</b><span>' + trText('把一次消费拆到不同分类，适合多人代付或混合消费') + '</span></span><span class="arrow">›</span></button>';
            return;
        }
        const rows = splitDraft.map(function (part, index) {
            return '<div class="split-row" data-split-index="' + index + '"><div class="split-main">' +
                '<div class="split-field"><label>' + trText('分类') + '</label><select data-split-field="category" onchange="updateSplitDraft(this)">' + splitCategoryOptions(part.category) + '</select></div>' +
                '<div class="split-field"><label>' + trText('金额') + '</label><input type="number" min="0" step=".01" inputmode="decimal" data-split-field="amount" value="' + esc(part.amount) + '" oninput="updateSplitDraft(this)"></div></div>' +
                '<div class="split-note-line"><div class="split-field"><label>' + trText('备注（如：对方代付）') + '</label><input data-split-field="note" value="' + esc(part.note || '') + '" oninput="updateSplitDraft(this)"></div>' +
                '<button type="button" class="split-remove" aria-label="' + trText('删除') + '" onclick="removeSplitItem(' + index + ')" ' + (splitDraft.length <= 2 ? 'disabled' : '') + '>×</button></div></div>';
        }).join('');
        section.innerHTML = '<div class="split-editor"><div class="split-editor-head"><b>' + trText('拆分明细') +
            '</b><button type="button" onclick="cancelSplit()">' + trText('取消细分') + '</button></div><div class="split-list">' + rows + '</div>' +
            '<div class="split-summary" id="splitSummary"></div><button type="button" class="split-add" onclick="addSplitItem()">＋ ' + trText('添加一项') + '</button></div>';
        updateSplitSummary();
    }
    function syncSplitDraft() {
        if (!splitExpanded) return;
        el('splitSection').querySelectorAll('.split-row').forEach(function (row) {
            const index = Number(row.dataset.splitIndex);
            if (!splitDraft[index]) return;
            row.querySelectorAll('[data-split-field]').forEach(input => {
                splitDraft[index][input.dataset.splitField] = input.value;
            });
        });
    }
    window.updateSplitDraft = function (control) {
        const row = control.closest('.split-row');
        if (!row) return;
        splitDraft[Number(row.dataset.splitIndex)][control.dataset.splitField] = control.value;
        updateSplitSummary();
    };
    window.beginSplit = function () {
        const category = el('category').value || (state.categories[0] && state.categories[0].name) || '';
        splitDraft = [{category: category, amount: el('amount').value, note: ''}, {category: '', amount: '', note: ''}];
        splitExpanded = true;
        renderSplitEditor();
    };
    window.addSplitItem = function () {
        syncSplitDraft();
        splitDraft.push({category: '', amount: '', note: ''});
        renderSplitEditor();
    };
    window.removeSplitItem = function (index) {
        if (splitDraft.length <= 2) return;
        syncSplitDraft();
        splitDraft.splice(index, 1);
        renderSplitEditor();
    };
    window.cancelSplit = function () {
        splitDraft = [];
        splitExpanded = false;
        renderSplitEditor();
    };
    function validatedSplits(totalText) {
        if (!splitExpanded && !splitDraft.length) return [];
        syncSplitDraft();
        if (splitDraft.length < 2) return {error: '拆分明细至少需要两项'};
        const total = decimalCents(totalText);
        let sum = 0;
        const result = [];
        for (const part of splitDraft) {
            const category = String(part.category || '').trim();
            const cents = decimalCents(part.amount);
            if (!category || !(cents > 0) || Number.isNaN(cents)) return {error: '请填写有效的拆分明细'};
            sum += cents;
            result.push({category: category, amount: cents / 100, note: String(part.note || '').trim()});
        }
        if (sum !== total) return {error: '拆分明细合计必须等于交易金额'};
        return result;
    }
    window.chooseReceipt = function () {
        imageTarget = el('receiptRef');
        native('chooseImage');
    };
    function resolveScreenshotCategory(value) {
        const name = String(value || '').trim();
        if (!name) return '';
        if ((state.categories || []).some(category => category.name === name)) return name;
        const root = (state.categories || []).find(category => !category.parent
            && (category.name.includes(name) || name.includes(category.name)));
        return root ? root.name : '';
    }
    function resolveScreenshotAccount(hint) {
        const value = String(hint || '').trim();
        if (!value) return '';
        const names = (state.accounts || []).map(account => account.name);
        if (names.includes(value)) return value;
        const matched = names.find(name => name.includes(value) || value.includes(name));
        return matched || state.prefs.lastAccount || '';
    }
    function recoveryRemainingCents(original, ignoreId) {
        if (!original || original.kind !== '支出') return 0;
        const originalCents = Math.round(Number(original.amount || 0) * 100);
        const recovered = (state.transactions || []).filter(function (row) {
            return Number(row.originalId) === Number(original.id) && Number(row.id) !== Number(ignoreId || 0)
                && (row.kind === '退款' || row.kind === '报销');
        }).reduce((sum, row) => sum + Math.round(Number(row.amount || 0) * 100), 0);
        return Math.max(0, originalCents - recovered);
    }
    function recoveryOriginalOptions(item, kind) {
        const editingId = Number((item && item.id) || 0);
        const todayText = entryTime().slice(0, 10);
        return (state.transactions || []).filter(function (transaction) {
            return transaction.kind === '支出' && Number(transaction.id) !== editingId
                && !(Array.isArray(transaction.splits) && transaction.splits.length)
                && String(transaction.date || '').slice(0, 10) <= todayText
                && recoveryRemainingCents(transaction, editingId) > 0;
        }).map(function (transaction) {
            const remaining = recoveryRemainingCents(transaction, editingId) / 100;
            const title = transaction.merchant || transaction.product || trText(transaction.category || '支出');
            const period = transaction.installmentPlan
                ? ' · ' + transaction.installmentIndex + '/' + transaction.installmentCount + trText('期') : '';
            return '<option value="' + transaction.id + '">' +
                esc(title + ' · ' + String(transaction.date).slice(0, 10) + period + ' · ' +
                    trText('剩余可退报') + ' ' + money(remaining)) + '</option>';
        }).join('');
    }
    function openRecovery(kind, originalId) {
        const original = (state.transactions || []).find(item => Number(item.id) === Number(originalId || 0));
        if (original) {
            const remaining = recoveryRemainingCents(original, 0) / 100;
            entry({
                source: kind === '退款' ? 'refund' : 'reimbursement', kind: kind, originalId: original.id,
                amount: remaining > 0 ? remaining.toFixed(2) : '', date: entryTime(),
                account: original.account || state.prefs.lastAccount || '', category: original.category || '',
                merchant: original.merchant || '', product: original.product || '', note: ''
            });
        } else {
            entry({source: kind === '退款' ? 'refund' : 'reimbursement', kind: kind, date: entryTime()});
        }
    }
    window.openRefund = originalId => openRecovery('退款', originalId);
    window.openReimbursement = originalId => openRecovery('报销', originalId);
    window.entry = function (item) {
        item = item || {};
        const editing = !!item.id;
        const editingPlan = !!item.installmentPlan;
        if (!editing && !item.category) item.category = state.prefs.lastCategory || '';
        const categories = categorySelectOptions(item.category, '请选择');
        const accounts = state.accounts.map(function (account) {
            return '<option value="' + esc(account.name) + '" ' + (item.account === account.name ? 'selected' : '') + '>' + esc(account.name) + '</option>';
        }).join('');
        const transferAccounts = state.accounts.map(function (account) {
            return '<option value="' + esc(account.name) + '">' + esc(account.name) + '</option>';
        }).join('');
        const types = ['支出', '收入', '退款', '报销', '收入待确认', '资金往来', '账户转账'];
        const kind = item.kind || (state.prefs.lastKind === '收入' ? '收入' : '支出');
        splitDraft = Array.isArray(item.splits) ? item.splits.map(part => ({category: part.category || '', amount: part.amount, note: part.note || ''})) : [];
        splitExpanded = splitDraft.length >= 2;
        const heading = editing ? (editingPlan ? trText('分期消费') + ' · ' + item.installmentIndex + '/' + item.installmentCount : (currentLanguage() ? 'Edit' : '编辑')) :
            item.source === 'screenshot' ? trText('核对截图') :
            item.source === 'refund' ? trText('登记退款') :
            item.source === 'reimbursement' ? trText('登记报销') : (currentLanguage() ? 'Add entry' : '记一笔');
        let entryNotice = '';
        if (item.source === 'screenshot') entryNotice = '<p class="screenshot-import-note">' + trText('已从截图提取信息，请核对金额、时间和分类后保存。') + '</p>';
        else if (item.source === 'refund' || kind === '退款') entryNotice = '<p class="entry-notice">' + trText('退款或报销会沿用原消费的分类') + ' · ' + trText('请核对原消费日期和剩余可退报金额') + '</p>';
        else if (item.source === 'reimbursement' || kind === '报销') entryNotice = '<p class="entry-notice">' + trText('退款或报销会沿用原消费的分类') + ' · ' + trText('请核对原消费日期和剩余可退报金额') + '</p>';
        else if (editingPlan) entryNotice = '<p class="entry-notice">' + trText('分期') + ' ' + item.installmentIndex + '/' + item.installmentCount +
            ' · ' + trText('分期总额') + ' ' + money(item.installmentTotal || item.amount) + '</p>';
        const recoveryButtons = editing && item.kind === '支出' && !(Array.isArray(item.splits) && item.splits.length)
            && recoveryRemainingCents(item, 0) > 0
            ? '<div class="recovery-actions"><button class="secondary-btn" onclick="openRefund(' + Number(item.id) + ')">↩ ' + trText('登记退款') + '</button>' +
              '<button class="secondary-btn" onclick="openReimbursement(' + Number(item.id) + ')">✓ ' + trText('登记报销') + '</button></div>' : '';
        show('<div class="sheet-head"><h2>' + heading + '</h2><button class="close" onclick="closeModal()">×</button></div>' + entryNotice +
            '<input type="hidden" id="editingTransactionId" value="' + Number(item.id || 0) + '"><input type="hidden" id="editingPlan" value="' + esc(item.installmentPlan || '') + '">' +
            '<div class="quick-amount">' +
            '<div class="quick-amount-field"><label class="quick-amount-label" id="amountLabel" for="amount">' + trText(editingPlan ? '本期金额' : '金额') + '</label>' +
            '<input class="amount-input" id="amount" type="number" step=".01" inputmode="decimal" placeholder="0.00" value="' + (item.amount || '') + '" oninput="updateSplitSummary();updateInstallmentPreview()"></div>' +
            '<button class="save-btn" id="saveEntryButton" onclick="saveEntry(' + Number(item.id || 0) + ')">' + (currentLanguage() ? 'Save' : '保存') + '</button>' +
            '</div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Transaction type' : '交易类型') + '</label><select id="kind" onchange="updateEntryKindFields()" ' + (editingPlan ? 'disabled' : '') + '>' + types.map(function (type) { return '<option value="' + type + '" ' + (kind === type ? 'selected' : '') + '>' + trText(type) + '</option>'; }).join('') + '</select></div>' +
            '<div class="field-grid"><div class="field"><label>' + (currentLanguage() ? 'Category' : '分类') + '</label><select id="category">' + categories + '</select></div><div class="field"><label>' + (currentLanguage() ? 'Account' : '账户') + '</label><select id="account"><option value="">' + (currentLanguage() ? 'Choose' : '请选择') + '</option>' + accounts + '</select></div></div>' +
            '<div id="splitSection" class="split-section"></div>' +
            '<div id="transferFields" style="display:none"><div class="field"><label>' + (currentLanguage() ? 'From account' : '转出账户') + '</label><select id="fromAccount"><option value="">' + (currentLanguage() ? 'Choose' : '请选择') + '</option>' + transferAccounts + '</select></div><div class="field"><label>' + (currentLanguage() ? 'To account' : '转入账户') + '</label><select id="toAccount"><option value="">' + (currentLanguage() ? 'Choose' : '请选择') + '</option>' + transferAccounts + '</select></div></div>' +
            '<div class="field" id="refundOriginalField" style="display:none"><label>' + (currentLanguage() ? 'Original expense' : '关联原消费') + '</label><select id="refundOriginal" onchange="selectRefundOriginal()"><option value="">' + trText('请选择原消费') + '</option>' + recoveryOriginalOptions(item, kind) + '</select>' +
            '<p class="settings-note" style="margin:6px 0 0">' + trText('退款或报销会沿用原消费的分类') + '</p></div>' +
            '<div class="field" id="flowDirectionField" style="display:none"><label>' + (currentLanguage() ? 'Direction' : '资金方向') + '</label><select id="flowDirection"><option value="中性">' + pick('中性', 'Neutral') + '</option><option value="支出">' + (currentLanguage() ? 'Outflow' : '支出') + '</option><option value="收入">' + (currentLanguage() ? 'Inflow' : '收入') + '</option></select></div>' +
            (!editingPlan ? '<div class="installment-box" id="installmentSection" hidden><label class="option-toggle"><input id="installmentEnabled" type="checkbox" onchange="updateInstallmentPreview()"><span><b>' + trText('分期消费') + '</b><small>' + trText('每期金额按总额平均分摊，末期会自动补齐分币差额。') + '</small></span></label><div id="installmentFields" hidden><div class="installment-row"><label for="installmentCount">' + trText('分几期') + '<input id="installmentCount" type="number" min="2" max="60" step="1" value="6" inputmode="numeric" oninput="updateInstallmentPreview()"></label></div><p class="installment-preview" id="installmentPreview"></p></div></div>' : '') +
            '<div class="entry-options"><label class="option-toggle" id="reimbursableField"><input id="reimbursable" type="checkbox" ' + (item.reimbursable ? 'checked' : '') + '><span><b>' + trText('可报销') + '</b><small>' + trText('标记为可报销消费，收到报销后可一键冲减') + '</small></span></label>' +
            '<label class="option-toggle" id="excludeStatsField"><input id="excludeStats" type="checkbox" ' + (item.excludeStats ? 'checked' : '') + '><span><b>' + trText('不计入收支预算') + '</b><small>' + trText('保留账户流水，但不计入报表、趋势、分类消费和预算') + '</small></span></label></div>' +
            '<div class="field"><label>' + pick('时间', 'Date and time') + '</label><input id="date" type="datetime-local" step="1" value="' + esc(entryTime(item.date)) + '"></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Merchant' : '交易对方') + '</label><input id="merchant" value="' + esc(item.merchant) + '"></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Item' : '商品') + '</label><input id="product" value="' + esc(item.product) + '"></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Note' : '备注') + '</label><textarea id="note">' + esc(item.note) + '</textarea></div>' +
            '<div class="field"><label><input id="learn" type="checkbox" checked> ' + (currentLanguage() ? 'Remember this merchant + item rule' : '记住“交易对方 + 商品”分类规则') + '</label></div>' +
            '<div id="receiptPreview">' + (item.receiptUri ? '<img alt="Receipt" src="https://appassets.androidplatform.net/receipt/' + encodeURIComponent(item.receiptUri) + '" style="max-width:100%;max-height:140px;border-radius:12px">' : '') + '</div>' +
            '<input type="hidden" id="receiptRef" value="' + esc(item.receiptUri || '') + '"><button class="secondary-btn" onclick="chooseReceipt()">＋ ' + (currentLanguage() ? 'Add receipt image' : '添加小票图片') + '</button>' +
            recoveryButtons +
            (editing ? '<button class="secondary-btn" style="color:var(--red)" onclick="deleteCurrent(' + Number(item.id) + ')">' + (currentLanguage() ? 'Delete transaction' : '删除这笔交易') + '</button>' : ''));
        document.getElementById('account').value = editing ? item.account : (item.account || state.prefs.lastAccount || '');
        document.getElementById('fromAccount').value = item.fromAccount || item.account || state.prefs.lastAccount || '';
        document.getElementById('toAccount').value = item.toAccount || '';
        document.getElementById('refundOriginal').value = item.originalId || '';
        const savedDirection = item.direction || item.type || '';
        document.getElementById('flowDirection').value = savedDirection === '中性' ? '中性' : savedDirection.includes('收入') ? '收入' : '支出';
        updateEntryKindFields();
        renderSplitEditor();
        if (!editing && !item.amount) el('amount').focus({preventScroll: true});
    };

    window.updateEntryKindFields = function () {
        const kind = document.getElementById('kind').value;
        const isTransfer = kind === '账户转账';
        const isCashFlow = kind === '资金往来';
        const isRecovery = kind === '退款' || kind === '报销';
        const editingPlan = !!el('editingPlan').value;
        document.getElementById('transferFields').style.display = isTransfer ? 'block' : 'none';
        document.getElementById('refundOriginalField').style.display = isRecovery ? 'block' : 'none';
        document.getElementById('category').parentElement.style.display = isTransfer || isRecovery || isCashFlow ? 'none' : '';
        document.getElementById('account').parentElement.style.display = isTransfer ? 'none' : '';
        el('learn').closest('.field').style.display = kind === '支出' ? '' : 'none';
        el('flowDirectionField').style.display = isCashFlow ? 'block' : 'none';
        el('reimbursableField').style.display = kind === '支出' ? '' : 'none';
        el('excludeStatsField').style.display = isRecovery ? 'none' : '';
        const installmentSection = el('installmentSection');
        if (installmentSection) {
            installmentSection.hidden = !!Number(el('editingTransactionId').value) || kind !== '支出';
            if (installmentSection.hidden) el('installmentEnabled').checked = false;
        }
        const splitSection = document.getElementById('splitSection');
        const installmentActive = !!el('installmentEnabled') && el('installmentEnabled').checked;
        if (splitSection) splitSection.hidden = kind !== '支出' || editingPlan || installmentActive;
        if (splitSection && kind === '支出' && !editingPlan && !installmentActive) renderSplitEditor();
        updateInstallmentPreview();
    };

    window.updateInstallmentPreview = function () {
        const section = el('installmentSection');
        if (!section) return;
        const enabled = el('installmentEnabled').checked && el('kind').value === '支出';
        if (el('amountLabel')) el('amountLabel').textContent = trText(enabled ? '分期总额' : '金额');
        if (enabled && splitExpanded) {
            el('installmentEnabled').checked = false;
            toast(trText('分期消费不能同时拆分明细'), true);
            el('splitSection').hidden = false;
            return;
        }
        el('installmentFields').hidden = !enabled;
        el('splitSection').hidden = el('kind').value !== '支出' || !!el('editingPlan').value || enabled;
        if (!enabled) {
            el('installmentPreview').textContent = '';
            return;
        }
        const count = Number(el('installmentCount').value);
        const total = decimalCents(el('amount').value);
        if (!Number.isInteger(count) || count < 2 || count > 60 || !(total >= count)) {
            el('installmentPreview').textContent = trText('分期期数需为 2 到 60 期，且每期金额至少为 0.01 元');
            return;
        }
        const base = Math.floor(total / count);
        const last = base + total % count;
        const text = trText('分期总额') + ' ' + money(total / 100) + ' ÷ ' + count + ' ' + trText('期') + ' · ' +
            (total % count === 0
                ? trText('每期约') + ' ' + money(base / 100)
                : trText('每期约') + ' ' + money(base / 100) + ' · ' + trText('末期') + ' ' + money(last / 100));
        el('installmentPreview').textContent = text;
    };

    window.selectRefundOriginal = function () {
        const original = state.transactions.find(function (transaction) {
            return Number(transaction.id) === Number(document.getElementById('refundOriginal').value);
        });
        if (!original) return;
        document.getElementById('category').value = original.category || '';
        if (original.account) el('account').value = original.account;
        if (!el('merchant').value) el('merchant').value = original.merchant || '';
        if (!el('product').value) el('product').value = original.product || original.category || '';
        const remaining = recoveryRemainingCents(original, Number(el('editingTransactionId').value || 0)) / 100;
        if (remaining > 0) el('amount').value = remaining.toFixed(2);
    };

    window.saveEntry = function (id) {
        const button = el('saveEntryButton');
        if (button.disabled) return;
        const old = state.transactions.find(t => t.id === id) || {};
        const kind = el('kind').value;
        const transfer = kind === '账户转账';
        const recovery = kind === '退款' || kind === '报销';
        const amount = el('amount');
        if (!amount.checkValidity() || Number(amount.value) <= 0) {
            return toast(pick('请填写正数金额，最多两位小数', 'Enter a positive amount with up to two decimals'), true);
        }
        const amountCents = decimalCents(amount.value);
        const installmentEnabled = !id && kind === '支出' && !!el('installmentEnabled') && el('installmentEnabled').checked;
        const installmentCount = installmentEnabled ? Number(el('installmentCount').value) : 0;
        if (installmentEnabled && (!Number.isInteger(installmentCount) || installmentCount < 2 || installmentCount > 60 || amountCents < installmentCount)) {
            return toast(trText('分期期数需为 2 到 60 期，且每期金额至少为 0.01 元'), true);
        }
        if (installmentEnabled && splitDraft.length) return toast(trText('分期消费不能同时拆分明细'), true);
        const from = el('fromAccount').value, to = el('toAccount').value;
        if (transfer && (!from || !to || from === to)) return toast(pick('请选择两个不同账户', 'Choose two different accounts'), true);
        if (kind !== '支出' && splitDraft.length) return toast(trText('请先取消拆分'), true);
        const originalId = recovery ? Number(el('refundOriginal').value || 0) : 0;
        if (recovery && originalId <= 0) return toast(trText('请选择原消费'), true);
        if (originalId > 0) {
            const original = state.transactions.find(item => Number(item.id) === originalId);
            const remaining = recoveryRemainingCents(original, id);
            if (!original || amountCents > remaining) return toast(trText('请核对原消费日期和剩余可退报金额'), true);
        }
        const splits = kind === '支出' && !installmentEnabled ? validatedSplits(amount.value) : [];
        if (!Array.isArray(splits)) return toast(trText(splits.error), true);
        let date = el('date').value;
        if (!date) return toast(pick('请选择日期', 'Choose a date'), true);
        if (date.length === 16) date += ':00';
        if (old.date && entryTime(old.date) === date) date = old.date;
        const value = Object.assign({}, old, {
            id, kind, date, amount: Number(amount.value), type: old.type || kind,
            category: splits.length ? splits[0].category : el('category').value, account: transfer ? from : el('account').value,
            fromAccount: transfer ? from : '', toAccount: transfer ? to : '',
            merchant: el('merchant').value, product: el('product').value, note: el('note').value,
            learnRule: el('learn').checked && old.category !== el('category').value,
            originalId: originalId,
            direction: kind === '资金往来' ? el('flowDirection').value : old.direction || '',
            receiptUri: el('receiptRef').value, splits: splits,
            installmentCount: installmentEnabled ? installmentCount : (old.installmentCount || 0),
            reimbursable: kind === '支出' && el('reimbursable').checked,
            excludeStats: el('excludeStats').checked
        });
        button.disabled = !!window.Ledger;
        native('saveTransaction', JSON.stringify(value));
    };

    window.deleteCurrent = function (id) {
        if (pendingDelete || restoring || el('saveEntryButton').disabled) return;
        const item = state.transactions.find(t => t.id === id);
        if (!item) return;
        if (item.installmentPlan) {
            const message = trText('删除整个分期计划吗？') + ' ' + item.installmentIndex + '/' + item.installmentCount + ' · ' + trText('删除后，这个计划的所有期数都会一起移除。');
            if (!confirm(message)) return;
            closeModal();
            native('deleteInstallment', item.installmentPlan);
            return;
        }
        if (!confirm(pick('确定删除这笔交易吗？', 'Delete this transaction?'))) return;
        pendingDelete = item;
        closeModal();
        native('deleteTransaction', id);
    };
    function showUndoDelete() {
        const undo = el('undoDelete');
        undo.textContent = pick('已删除 · 撤销', 'Deleted · Undo') + (deleted.length > 1 ? ' (' + deleted.length + ')' : '');
        undo.classList.toggle('show', !!deleted.length);
        undo.disabled = restoring || !deleted.length;
        undo.hidden = !deleted.length;
    }
    window.undoDelete = function () {
        if (!deleted.length || restoring || pendingDelete) return;
        restoring = true;
        showUndoDelete();
        native('restoreTransaction', JSON.stringify(deleted[deleted.length - 1]));
    };
    function updateReceiptRetention() {
        if (!window.Ledger || !Ledger.keepReceipts) return;
        const retained = state.transactions.concat(deleted, pendingDelete).filter(Boolean).map(item => item.receiptUri).filter(Boolean);
        if (state.prefs.backgroundImage) retained.push(state.prefs.backgroundImage);
        if (backgroundDraft) retained.push(backgroundDraft);
        if (el('receiptRef') && el('receiptRef').value) retained.push(el('receiptRef').value);
        native('keepReceipts', JSON.stringify(retained));
    }

    function txCard(row, selectable) {
        const selected = selectable && selection.has(row.id);
        const incoming = ['收入', '收入待确认', '退款', '报销'].includes(row.kind) || (row.kind === '资金往来' && row.direction === '收入');
        const outgoing = row.kind === '支出' || (row.kind === '资金往来' && row.direction === '支出');
        const badges = [];
        if (row.status || !row.complete) badges.push(row.status || '待完善');
        if (row.installmentPlan) badges.push(row.installmentIndex + '/' + row.installmentCount + ' ' + trText('期'));
        if (row.excludeStats) badges.push(trText('不计收支'));
        const badge = badges.join(' · ');
        const parts = row.kind === '支出' && Array.isArray(row.splits) ? row.splits : [];
        const hasSplits = parts.length > 0;
        const account = row.kind === '账户转账' ? row.fromAccount + ' → ' + row.toAccount : row.account || trText('账户待确认');
        const label = hasSplits ? trText('已拆分') + ' · ' + parts.length + ' ' + trText('项') : row.kind === '支出' ? categoryDisplayName(row.category || row.kind) : trText(row.kind);
        const title = row.merchant || row.product || trText(row.type || row.kind);
        const details = [];
        if (row.product && row.product !== title) details.push(pick('商品 ', 'Item ') + row.product);
        if (row.note) details.push(pick('备注 ', 'Note ') + row.note);
        if (row.type && row.type !== row.kind && !row.installmentPlan) details.push(pick('类型 ', 'Type ') + trText(row.type));
        if (row.installmentPlan) details.push(trText('分期消费') + ' ' + row.installmentIndex + '/' + row.installmentCount + ' · ' +
            trText('每期') + ' ' + money(row.amount) + ' · ' + trText('总额') + ' ' + money(row.installmentTotal || row.amount));
        if (row.kind === '资金往来' && row.direction) details.push(pick('方向 ', 'Direction ') + trText(row.direction));
        if (row.kind === '账户转账') details.push(pick('转账 ', 'Transfer ') + row.fromAccount + ' → ' + row.toAccount);
        if ((row.kind === '退款' || row.kind === '报销') && row.originalId) {
            const original = state.transactions.find(transaction => Number(transaction.id) === Number(row.originalId));
            details.push(pick('关联原消费 ', 'Original ') + (original ? [original.merchant || original.product || trText('支出'), original.date.slice(0, 10), money(original.amount)].join(' · ') : '#' + row.originalId));
        }
        const linkedReimbursements = row.kind === '支出'
            ? state.transactions.filter(transaction => transaction.kind === '报销' && Number(transaction.originalId) === Number(row.id))
            : [];
        if (row.kind === '支出' && (row.reimbursable || linkedReimbursements.length)) {
            const reimbursed = linkedReimbursements.reduce((sum, transaction) => sum + Number(transaction.amount || 0), 0);
            const progress = reimbursed <= 0 ? trText('待报销') : reimbursed + 0.00001 >= Number(row.amount) ? trText('已报销') : trText('部分报销');
            details.push(trText('报销进度') + ' ' + money(reimbursed) + ' / ' + money(row.amount) + ' · ' + progress);
        }
        if (row.excludeStats) details.push(trText('不计入收支预算'));
        const iconCategory = hasSplits ? parts[0].category : row.category;
        const icon = selectable && choosing ? (selected ? '✓' : '') : categoryIcon(iconCategory);
        const tone = categoryTone(iconCategory);
        const splitHtml = hasSplits ? '<div class="tx-splits">' + parts.map(function (part) {
            return '<div class="tx-split"><span class="tx-split-icon">' + categoryIcon(part.category) + '</span><span class="tx-split-name">' + esc(categoryDisplayName(part.category || '待确认')) + '</span><span class="tx-split-amount">' + money(part.amount) + '</span>' +
                (part.note ? '<span class="tx-split-note">' + esc(part.note) + '</span>' : '') + '</div>';
        }).join('') + '</div>' : '';
        const action = selectable && choosing ? 'toggleSelect(' + row.id + ')' : 'editRow(' + row.id + ')';
        const selectableRow = selectable && isBulkEligible(row);
        const rowClass = 'tx' + (selected ? ' selected' : '') + (!selectableRow && choosing ? ' tx-unselectable' : '');
        return '<div class="' + rowClass + '" onclick="' + action + '">' +
            (selectable ? '<button class="tx-icon" data-tone="' + tone + '" aria-label="' + pick('选择', 'Select') + '" aria-pressed="' + selected + '" ' +
            (selectableRow ? 'onclick="event.stopPropagation();toggleSelect(' + row.id + ')"' : 'disabled title="' + trText('这笔交易请单独编辑') + '"') + '>' + icon + '</button>' : '<div class="tx-icon" data-tone="' + tone + '">' + icon + '</div>') +
            '<div class="tx-info"><div class="tx-name">' + esc(title) + '</div><div class="tx-detail">' + esc(label + ' · ' + account) + '</div>' +
            splitHtml +
            (details.length ? '<div class="tx-extra">' + details.map(value => '<div>' + esc(value) + '</div>').join('') + '</div>' : '') +
            '<div class="tx-date">' + esc(row.date.replace('T', ' ').slice(0, 16)) + (row.receiptUri ? ' · ' + pick('有小票', 'Receipt') : '') + (row.imported ? ' · ' + pick('导入', 'Imported') : '') + '</div></div>' +
            '<div class="tx-right"><div class="tx-amount' + (incoming ? ' income' : '') + '">' + (incoming ? '+' : outgoing ? '−' : '') + money(row.amount) + '</div>' +
            (badge ? '<span class="tx-badge">' + esc(trText(badge)) + '</span>' : '') + '</div></div>';
    }
    window.editRow = id => native('editTransaction', id);
    function sheetHeader(title) {
        return '<div class="sheet-head"><h2>' + esc(title) + '</h2><button class="close" onclick="closeModal()" aria-label="' + pick('关闭', 'Close') + '">×</button></div>';
    }
    function bulkSearchRows() { return state.transactions.filter(matchesTransaction); }
    function bulkSelectedRows() {
        return Array.from(selection).map(id => state.transactions.find(row => row.id === id)).filter(Boolean);
    }
    function isBulkEligible(row) { return !row.installmentPlan && !(Number(row.originalId) > 0); }
    function normalizeSearch(value) { return String(value || '').trim().toLocaleLowerCase(); }
    function categorySearchTerms(name) {
        if (!name) return [];
        const root = categoryRootName(name);
        return root && root !== name ? [name, trText(name), root, trText(root)] : [name, trText(name)];
    }
    function matchesSearch(row) {
        const words = normalizeSearch(txQuery).split(/\s+/).filter(Boolean);
        if (!words.length) return true;
        const related = (row.kind === '退款' || row.kind === '报销') && row.originalId
            ? state.transactions.find(transaction => Number(transaction.id) === Number(row.originalId))
            : null;
        const splitFields = (Array.isArray(row.splits) ? row.splits : []).flatMap(function (part) {
            return categorySearchTerms(part.category).concat([part.note, String(part.amount), Number(part.amount).toFixed(2), money(part.amount)]);
        });
        const fields = Object.values(row).filter(value => value != null && typeof value !== 'object')
            .concat(related ? Object.values(related).filter(value => value != null && typeof value !== 'object') : [])
            .concat(categorySearchTerms(row.category))
            .concat(related ? categorySearchTerms(related.category) : [])
            .concat(splitFields)
            .concat([String(row.amount), Number(row.amount).toFixed(2), money(row.amount)])
            .map(value => String(value).toLocaleLowerCase());
        return words.every(word => fields.some(value => value.includes(word)));
    }
    function matchesFilter(row) {
        const rowDate = String(row.date || '').slice(0, 10);
        if (transactionFrom && rowDate < transactionFrom) return false;
        if (transactionTo && rowDate > transactionTo) return false;
        if (filter === '全部') return true;
        if (filter === '待确认') return ['待确认','账户待确认'].includes(row.status);
        if (filter === '待完善') return !row.complete || row.status === '待完善';
        if (filter === '账户待确认') return row.status === filter;
        if (filter === '分期') return !!row.installmentPlan;
        if (filter === '不计收支') return !!row.excludeStats;
        return row.kind === filter;
    }
    function matchesTransaction(row) { return matchesFilter(row) && matchesSearch(row); }
    function renderTransactions() {
        const filters = ['全部','待确认','账户待确认','待完善','支出','收入','收入待确认','退款','报销','资金往来','账户转账','分期','不计收支'];
        const hasDates = !!(transactionFrom || transactionTo);
        el('transactionDates').classList.toggle('active', hasDates);
        el('transactionDates').textContent = pick('交易时间', 'Dates');
        el('transactionRange').hidden = !hasDates;
        el('transactionRangeLabel').textContent = (transactionFrom || pick('不限', 'Any')) + ' — ' + (transactionTo || pick('不限', 'Any'));
        el('clearDateFilter').setAttribute('aria-label', trText('清除日期范围'));
        el('filters').innerHTML = filters.map(name => '<button class="chip ' + (filter === name ? 'active' : '') +
            '" data-filter="' + esc(name) + '" onclick="setFilter(this.dataset.filter)">' + trText(name) + '</button>').join('');
        if (el('txSearch').value !== txQuery) el('txSearch').value = txQuery;
        el('txSearch').placeholder = trText('搜索交易');
        el('txSearch').setAttribute('aria-label', trText('搜索交易对方、商品、备注、分类、账户或金额'));
        el('clearSearch').setAttribute('aria-label', trText('清空搜索'));
        el('clearSearch').hidden = !txQuery;
        const rows = bulkSearchRows();
        const eligible = rows.filter(isBulkEligible);
        const rowIds = new Set(eligible.map(row => row.id));
        for (const id of selection) if (!rowIds.has(id)) selection.delete(id);
        el('transactionList').classList.toggle('choosing', choosing);
        const display = rows.slice(0, visibleTransactions);
        el('transactionList').innerHTML = display.map(row => txCard(row, choosing)).join('') ||
            '<div class="empty">' + trText(txQuery || hasDates || filter !== '全部' ? '没有符合条件的交易' : '没有交易记录') + '</div>';
        el('moreTransactions').hidden = rows.length <= display.length;
        el('moreTransactions').textContent = trText('显示更多') + ' · ' + (rows.length - display.length);
        el('bulkToolbar').hidden = !choosing;
        const selectedRows = bulkSelectedRows();
        const hasTransfer = selectedRows.some(row => row.kind === '账户转账');
        const hasCashFlow = selectedRows.some(row => row.kind === '资金往来');
        const hasSplitRows = selectedRows.some(row => Array.isArray(row.splits) && row.splits.length);
        el('bulkToolbar').querySelector('button:nth-child(2)').disabled = hasTransfer || hasCashFlow || hasSplitRows;
        el('bulkToolbar').querySelector('button:nth-child(3)').disabled = hasTransfer;
        el('beginBulk').hidden = choosing;
        el('cancelBulk').hidden = !choosing;
        el('selectResults').hidden = !choosing || !eligible.length;
        el('selectResults').textContent = eligible.length && eligible.every(row => selection.has(row.id))
            ? trText('取消全选') : trText('全选匹配项') + ' · ' + eligible.length;
        const lockedRows = rows.length - eligible.length;
        el('selectHint').textContent = choosing && !selection.size
            ? trText('请先勾选要修改的交易')
            : selection.size
            ? trText('已选择') + ' ' + selection.size + ' / ' + rows.length + ' ' + trText('笔') +
                (lockedRows ? ' · ' + lockedRows + ' ' + trText('笔请单独编辑') : '') +
                (hasTransfer ? ' · ' + trText('账户转账可改类型或删除，改分类和账户前请取消勾选。') : '')
            : rows.length + ' ' + trText('匹配笔数') +
                (lockedRows ? ' · ' + lockedRows + ' ' + trText('笔请单独编辑') : '') +
                (hasTransfer ? ' · ' + trText('账户转账可改类型或删除，改分类和账户前请取消勾选。') : '');
    }
    function dateSheet(title, from, to, apply, optional = false) {
        function field(id, label, value) {
            return '<div class="field"><label for="' + id + '">' + trText(label) + '</label>' +
                '<input id="' + id + '" type="date" max="9999-12-31" value="' + value + '"></div>';
        }
        show(sheetHeader(title) + field('fromDate', '开始日期', from) + field('toDate', '结束日期', to) +
            '<div role="alert" class="danger" id="dateError"></div>' +
            '<button class="save-btn" id="applyDates">' + trText('应用日期范围') + '</button>' +
            (optional ? '<button class="secondary-btn" onclick="clearTransactionDates()">' + trText('清除日期范围') + '</button>' : ''));
        const error = el('dateError');
        el('fromDate').oninput = el('toDate').oninput = () => { error.textContent = ''; };
        el('applyDates').onclick = () => {
            const start = el('fromDate').value, end = el('toDate').value;
            if (!el('fromDate').validity.valid || !el('toDate').validity.valid || (!optional && (!start || !end))) {
                error.textContent = pick('请选择有效的开始和结束日期', 'Choose valid start and end dates');
                return;
            }
            if (start && end && start > end) {
                error.textContent = pick('结束日期不能早于开始日期', 'End date cannot be before start date');
                return;
            }
            closeModal();
            apply(start, end);
        };
    }
    function setTransactionDates(from, to) {
        transactionFrom = from;
        transactionTo = to;
        visibleTransactions = 100;
        selection.clear();
        setBulkActive('');
        renderTransactions();
    }
    window.openTransactionDates = function () {
        dateSheet(trText('交易时间'), transactionFrom, transactionTo, setTransactionDates, true);
    };
    window.clearTransactionDates = function () {
        closeModal();
        setTransactionDates('', '');
    };
    window.setFilter = function (value) {
        filter = value;
        selection.clear();
        setBulkActive('');
        visibleTransactions = 100;
        renderTransactions();
    };
    window.beginBulk = function () {
        if (!bulkSearchRows().some(isBulkEligible)) return toast(trText('没有可操作的交易'), true);
        choosing = true;
        selection.clear();
        setBulkActive('');
        renderTransactions();
    };
    window.cancelSelection = function () {
        if (bulkSubmitting) return;
        choosing = false;
        selection.clear();
        pendingBulk = null;
        setBulkActive('');
        renderTransactions();
    };
    window.toggleSelect = function (id) {
        const row = state.transactions.find(item => item.id === Number(id));
        if (!row || !isBulkEligible(row)) return toast(trText('这笔交易请单独编辑'), true);
        choosing = true;
        if (selection.has(row.id)) selection.delete(row.id);
        else selection.add(row.id);
        if (!selection.size) setBulkActive('');
        renderTransactions();
    };
    window.selectResults = function () {
        const rows = bulkSearchRows().filter(isBulkEligible);
        if (!rows.length) return toast(trText('没有可操作的交易'), true);
        const allSelected = rows.every(row => selection.has(row.id));
        if (allSelected) rows.forEach(row => selection.delete(row.id));
        else rows.forEach(row => selection.add(row.id));
        if (!selection.size) setBulkActive('');
        renderTransactions();
    };
    window.searchTransactions = function (value) {
        const query = normalizeSearch(value);
        if (query !== normalizeSearch(txQuery)) {
            selection.clear();
            setBulkActive('');
            visibleTransactions = 100;
        }
        txQuery = value;
        renderTransactions();
    };
    window.clearSearch = function () {
        selection.clear();
        setBulkActive('');
        searchComposing = false;
        searchCompositionBase = '';
        searchCompositionDraft = '';
        txQuery = '';
        visibleTransactions = 100;
        el('txSearch').value = '';
        renderTransactions();
        el('txSearch').focus();
    };
    window.showMoreTransactions = function () {
        visibleTransactions += 100;
        renderTransactions();
    };
    function setBulkActive(field) {
        bulkActiveField = field || '';
        document.querySelectorAll('#bulkToolbar [data-bulk-action]').forEach(function (button) {
            const active = button.dataset.bulkAction === bulkActiveField;
            button.classList.toggle('active', active);
            button.setAttribute('aria-pressed', active ? 'true' : 'false');
        });
    }
    function beginBulkForm(field, title) {
        if (bulkSubmitting) return;
        bulkField = field;
        setBulkActive(field);
        if (!selection.size) return toast(trText('请先勾选要修改的交易'), true);
        const rows = bulkSelectedRows();
        if ((field === 'account' || field === 'category') && rows.some(row => row.kind === '账户转账')) {
            return toast(trText('请先取消选择账户转账'), true);
        }
        if (field === 'category' && rows.some(row => row.kind === '资金往来')) {
            return toast(trText('请先取消选择资金往来'), true);
        }
        if (field === 'category' && rows.some(row => Array.isArray(row.splits) && row.splits.length)) {
            return toast(trText('已拆分交易请单独编辑'), true);
        }
        const values = field === 'account' ? state.accounts.map(item => item.name) :
            field === 'category' ? state.categories.map(item => item.name) :
            ['支出','收入','收入待确认','退款','报销','资金往来','账户转账'];
        if (!values.length) return toast(trText('请先添加账户或分类'), true);
        const shared = value => rows.every(row => row[value] === rows[0][value]) ? rows[0][value] : '';
        const accountOptions = (id, label, value) => '<div class="field"><label>' + trText(label) + '</label><select id="' + id + '"><option value="">' + trText('请选择') + '</option>' +
            state.accounts.map(item => '<option value="' + esc(item.name) + '" ' + (item.name === value ? 'selected' : '') + '>' + esc(item.name) + '</option>').join('') + '</select></div>';
        const choiceOptions = field === 'category'
            ? categorySelectOptions(shared(field), '请选择')
            : values.map(value => '<option value="' + esc(value) + '" ' + (value === shared(field) ? 'selected' : '') + '>' + esc(field === 'account' ? value : trText(value)) + '</option>').join('');
        let fields = '<div class="field"><label>' + trText(title) + '</label><select id="bulkValue">' +
            choiceOptions + '</select></div>';
        if (field === 'kind') {
            const accountNames = state.accounts.map(item => item.name);
            const defaultFrom = accountNames.includes(shared('fromAccount')) ? shared('fromAccount') : '';
            const defaultTo = accountNames.includes(shared('toAccount')) ? shared('toAccount') : '';
            const direction = ['支出','收入','中性'].includes(shared('direction'))
                ? shared('direction') : shared('kind') === '支出' ? '支出' : '收入';
            fields += '<div id="bulkCashFlow" hidden class="field"><label>' + trText('资金方向') + '</label><select id="bulkDirection">' +
                ['支出','收入','中性'].map(item => '<option value="' + item + '" ' + (item === direction ? 'selected' : '') + '>' + trText(item) + '</option>').join('') + '</select></div>';
            fields += '<div id="bulkTransfer" hidden>' + accountOptions('bulkFrom','转出账户',defaultFrom) + accountOptions('bulkTo','转入账户',defaultTo) + '</div>';
            fields += '<p id="bulkHelp" class="settings-note"></p>';
        }
        const summary = '<p class="settings-note">' + trText('已选择') + ' ' + rows.length + ' ' + trText('笔') + ' · ' +
            trText('总金额') + ' ' + money(rows.reduce((total, row) => total + Number(row.amount || 0), 0)) + '</p>';
        show(sheetHeader(trText('批量修改')) + summary + fields + '<button class="save-btn" onclick="reviewBulk()">' + trText('检查批量修改') + '</button>');
        if (field === 'kind') {
            el('bulkValue').onchange = updateBulkKindFields;
            updateBulkKindFields();
        }
    }
    function updateBulkKindFields() {
        const kind = el('bulkValue').value;
        el('bulkCashFlow').hidden = kind !== '资金往来';
        el('bulkTransfer').hidden = kind !== '账户转账';
        const help = {
            '退款': pick('退款必须关联原消费，保存后请逐笔完成关联。已关联退款不能批量选择。', 'Refunds need an original purchase. Link each one after saving. Linked refunds cannot be selected.'),
            '报销': pick('报销同样需要关联原消费，并会自动冲减消费而不计作收入。', 'Reimbursements need an original purchase and offset spending without becoming income.'),
            '账户转账': pick('转出和转入账户必须不同。', 'Choose two different accounts.'),
            '收入待确认': pick('确认收入后再改为普通收入。', 'Confirm the income before marking it as regular income.')
        };
        el('bulkHelp').textContent = help[kind] || '';
        el('bulkHelp').hidden = !help[kind];
    }
    window.bulkKind = () => beginBulkForm('kind', '批量修改类型');
    window.bulkCategory = () => beginBulkForm('category', '批量指定分类');
    window.bulkAccount = () => beginBulkForm('account', '批量指定账户');
    window.bulkDelete = function () {
        const rows = bulkSelectedRows();
        if (bulkSubmitting) return;
        setBulkActive('delete');
        if (!rows.length) return toast(trText('请先勾选要修改的交易'), true);
        const total = money(rows.reduce((sum, row) => sum + Number(row.amount || 0), 0));
        if (!confirm(pick('确定删除 ' + rows.length + ' 笔交易，共 ' + total + '？批量删除无法撤销。',
            'Delete ' + rows.length + ' transactions totaling ' + total + '? This cannot be undone.'))) {
            setBulkActive('');
            return;
        }
        bulkSubmitting = true;
        document.querySelectorAll('#bulkToolbar button').forEach(button => { button.disabled = true; });
        native('deleteTransactions', JSON.stringify(rows.map(row => row.id)));
    };
    window.reviewBulk = function () {
        if (!selection.size || bulkSubmitting) return;
        const activeField = bulkField;
        const value = el('bulkValue').value;
        const options = {};
        if (activeField === 'kind' && value === '资金往来') options.direction = el('bulkDirection').value;
        if (activeField === 'kind' && value === '账户转账') {
            options.fromAccount = el('bulkFrom').value;
            options.toAccount = el('bulkTo').value;
            if (!options.fromAccount || !options.toAccount || options.fromAccount === options.toAccount) {
                return toast(trText('请选择两个不同账户'), true);
            }
        }
        const rows = bulkSelectedRows();
        if (activeField === 'kind' && value !== '支出' && rows.some(row => Array.isArray(row.splits) && row.splits.length)) {
            return toast(trText('已拆分交易请单独编辑'), true);
        }
        pendingBulk = {ids: rows.map(row => row.id), field: activeField, value, options};
        const targetLabel = activeField === 'kind' ? '交易类型变为' : activeField === 'category' ? '分类修改为' : '账户修改为';
        const target = activeField === 'account' ? value : trText(value);
        const extra = options.direction ? ' · ' + trText('资金方向') + ' · ' + trText(options.direction) :
            options.fromAccount ? ' · ' + options.fromAccount + ' → ' + options.toAccount : '';
        show(sheetHeader(trText('确认修改')) + '<div class="bulk-summary"><b>' + rows.length + ' ' + trText('笔交易') + ' · ' +
            money(rows.reduce((total, row) => total + Number(row.amount || 0), 0)) + '</b>' +
            esc(trText(targetLabel) + ' · ' + target + extra) + '</div><button class="save-btn" onclick="commitBulk()">' +
            trText('确认修改') + '</button><button class="secondary-btn" onclick="backToBulkForm()">' + trText('返回修改') + '</button>');
    };
    window.backToBulkForm = function () {
        if (!pendingBulk) return;
        const {field} = pendingBulk;
        beginBulkForm(field, field === 'kind' ? '批量修改类型' : field === 'category' ? '批量指定分类' : '批量指定账户');
    };
    window.commitBulk = function () {
        if (!pendingBulk || bulkSubmitting) return;
        bulkSubmitting = true;
        el('sheet').querySelectorAll('button,select').forEach(control => { control.disabled = true; });
        native('saveBatch', JSON.stringify(Object.assign({}, pendingBulk, pendingBulk.options)));
    };
    window.showPendingAccounts = function () {
        transactionFrom = transactionTo = txQuery = '';
        filter = '账户待确认';
        navigate('transactions');
    };
    window.periods = function () {
        const values = [['week', '周', 'Week'], ['month', '月', 'Month'], ['quarter', '季度', 'Quarter'], ['year', '年', 'Year'], ['custom', '自定义', 'Custom']];
        document.getElementById('periodTabs').innerHTML = values.map(function (item) {
            return '<button class="' + (period === item[0] ? 'active' : '') + '" onclick="setPeriod(\'' + item[0] + '\')">' + (currentLanguage() ? item[2] : item[1]) + '</button>';
        }).join('');
    };

    window.setPeriod = function (value) {
        if (value === 'custom') return openReportDates();
        period = value;
        periodOffset = 0;

        loadReport();
    };

    function localDate(date) {
        return String(date.getFullYear()).padStart(4, '0') + '-' + String(date.getMonth() + 1).padStart(2, '0') + '-' + String(date.getDate()).padStart(2, '0');
    }

    window.range = function () {
        const date = new Date(today() + 'T12:00:00');
        let start;
        let end;
        if (period === 'week') {
            date.setDate(date.getDate() - (date.getDay() + 6) % 7 + periodOffset * 7);
            start = localDate(date);
            date.setDate(date.getDate() + 7);
            end = localDate(date);
        } else if (period === 'month') {
            start = monthStart(periodOffset);
            end = monthEnd(periodOffset);
        } else if (period === 'quarter') {
            date.setMonth(Math.floor(date.getMonth() / 3) * 3 + periodOffset * 3, 1);
            start = localDate(date);
            date.setMonth(date.getMonth() + 3);
            end = localDate(date);
        } else if (period === 'year') {
            date.setMonth(0, 1);
            date.setFullYear(date.getFullYear() + periodOffset);
            start = localDate(date);
            date.setFullYear(date.getFullYear() + 1);
            end = localDate(date);
        } else {
            return customReportRange;
        }
        return [start, shiftDay(end, -1)];
    };

    function shiftDay(value, days) {
        const date = new Date(value + 'T12:00:00');
        date.setDate(date.getDate() + days);
        return localDate(date);
    }

    window.shiftReport = function (step) {
        periodOffset += step;
        loadReport();
    };
    window.loadReport = function () {
        periods();
        const [start, end] = range();
        // The picker includes both dates. SQLite compares against the next day's midnight.
        const until = shiftDay(end, 1);
        if (start >= until) return toast(pick('请检查日期范围', 'Check the date range'), true);
        el('reportRange').textContent = start + ' — ' + end;
        document.querySelectorAll('.report-range-nav .arrow-btn').forEach(button => { button.disabled = period === 'custom'; });
        currentReport = JSON.stringify([start, until, reportDrillCategory]);
        if (window.Ledger) native('report', start, until, reportDrillCategory);
        else renderReport({from: start, to: until, categories: [], daily: [], expense: 0, income: 0});
    };
    window.openReportDates = function () {
        const [start, end] = range();
        dateSheet(pick('报表日期范围', 'Report dates'), start, end, (from, to) => {
            customReportRange = [from, to];
            period = 'custom';
            periodOffset = 0;
            loadReport();
        });
    };
    window.categoryDrill = function (name) {
        if (page !== 'reports') {
            period = 'month';
            periodOffset = 0;
            reportReturnScrollY = 0;
        } else {
            reportReturnScrollY = window.scrollY || 0;
        }
        reportDrillCategory = name;
        seriesKind = 'expense';
        seriesCategory = name;
        navigate('reports');
    };
    window.exitCategoryDrill = function () {
        reportDrillCategory = '';
        restoreReportScroll = true;
        loadReport();
    };
    function trendDetailHtml(key) {
        if (!trendContext) return '';
        const bucket = trendContext.bucketMap.get(key) || {expense: 0, income: 0};
        const expense = Number(bucket.expense || 0), income = Number(bucket.income || 0);
        let dateLabel;
        if (trendContext.unit === 'month') {
            dateLabel = new Date(key + '-01T12:00:00').toLocaleDateString(pick('zh-CN', 'en-US'), {year: 'numeric', month: 'long'});
        } else if (trendContext.unit === 'year') {
            dateLabel = pick(key + '年', key);
        } else {
            dateLabel = new Date(key + 'T12:00:00').toLocaleDateString(pick('zh-CN', 'en-US'), {year: 'numeric', month: 'long', day: 'numeric', weekday: 'short'});
        }
        if (reportDrillCategory) {
            return '<div class="trend-detail-date">' + esc(dateLabel) + '</div><div class="trend-detail-grid single"><div class="trend-value expense"><span>' +
                esc(categoryDisplayName(reportDrillCategory) + ' · ' + trText('净支出')) + '</span><b>' + money(expense) + '</b></div></div>';
        }
        const balance = income - expense;
        const balanceClass = balance > 0 ? ' income' : balance < 0 ? ' expense' : '';
        return '<div class="trend-detail-date">' + esc(dateLabel) + '</div><div class="trend-detail-grid">' +
            '<div class="trend-value expense"><span>' + trText('净支出') + '</span><b>' + money(expense) + '</b></div>' +
            '<div class="trend-value income"><span>' + trText('收入') + '</span><b>' + money(income) + '</b></div>' +
            '<div class="trend-value' + balanceClass + '"><span>' + trText('结余') + '</span><b>' + money(balance) + '</b></div></div>';
    }
    window.selectTrendDay = function (key) {
        if (!trendContext || !trendContext.bucketMap.has(key)) return;
        trendSelectedDate = key;
        const bucket = trendContext.bucketMap.get(key);
        const svg = document.querySelector('#trendChart svg.chart');
        const focus = el('trendFocus');
        if (svg && focus) {
            const markerWidth = Math.max(trendContext.step, 3);
            const x = Math.max(0, Math.min(320 - markerWidth, (bucket.index + 0.5) * trendContext.step - markerWidth / 2));
            focus.setAttribute('x', x);
            focus.setAttribute('width', markerWidth);
            focus.style.opacity = '1';
            svg.querySelectorAll('.chart-bar').forEach(bar => bar.classList.toggle('trend-dim', bar.dataset.trendDate !== key));
            svg.setAttribute('aria-label', key + ' · ' + (trendDetailHtml(key).replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim()));
        }
        const detail = el('trendDetail');
        if (detail) {
            detail.className = 'trend-detail';
            detail.innerHTML = trendDetailHtml(key);
        }
    };
    window.selectTrendAt = function (event, svg) {
        if (!trendContext) return;
        const box = svg.getBoundingClientRect();
        if (!box.width) return;
        const x = Math.max(0, Math.min(319.999, (event.clientX - box.left) / box.width * 320));
        const index = Math.min(trendContext.buckets.length - 1, Math.floor(x / trendContext.step));
        window.selectTrendDay(trendContext.buckets[index].key);
        svg.focus({preventScroll: true});
    };
    window.handleTrendKey = function (event, svg) {
        if (!trendContext) return;
        const keys = ['ArrowLeft', 'ArrowRight', 'Home', 'End', 'Enter', ' '];
        if (!keys.includes(event.key)) return;
        event.preventDefault();
        const selected = trendContext.bucketMap.get(trendSelectedDate);
        const current = selected ? selected.index : -1;
        if (event.key === 'Enter' || event.key === ' ') {
            if (current < 0) window.selectTrendDay(trendContext.buckets[0].key);
            return;
        }
        let next = current;
        if (event.key === 'Home') next = 0;
        else if (event.key === 'End') next = trendContext.buckets.length - 1;
        else if (event.key === 'ArrowRight') next = current < 0 ? 0 : current + 1;
        else if (event.key === 'ArrowLeft') next = current < 0 ? trendContext.buckets.length - 1 : current - 1;
        next = Math.max(0, Math.min(trendContext.buckets.length - 1, next));
        window.selectTrendDay(trendContext.buckets[next].key);
        svg.focus({preventScroll: true});
    };
    function trendBucketsFor(data) {
        const days = Math.round((Date.parse(data.to) - Date.parse(data.from)) / 86400000);
        const unit = days <= 31 ? 'day' : days <= 366 ? 'month' : 'year';
        const buckets = [], bucketMap = new Map();
        function add(key) {
            const bucket = {key: key, index: buckets.length, expenseCents: 0, incomeCents: 0, expense: 0, income: 0};
            buckets.push(bucket);
            bucketMap.set(key, bucket);
        }
        if (unit === 'day') {
            for (let offset = 0; offset < days; offset++) add(shiftDay(data.from, offset));
        } else {
            const end = new Date(data.to + 'T12:00:00');
            const start = new Date(data.from + 'T12:00:00');
            const cursor = unit === 'month'
                ? new Date(start.getFullYear(), start.getMonth(), 1, 12)
                : new Date(start.getFullYear(), 0, 1, 12);
            while (cursor < end) {
                const key = localDate(cursor).slice(0, unit === 'month' ? 7 : 4);
                add(key);
                if (unit === 'month') cursor.setMonth(cursor.getMonth() + 1);
                else cursor.setFullYear(cursor.getFullYear() + 1);
            }
        }
        for (const day of data.daily || []) {
            const key = unit === 'day' ? day.date : unit === 'month' ? day.date.slice(0, 7) : day.date.slice(0, 4);
            const bucket = bucketMap.get(key);
            if (!bucket) continue;
            bucket.expenseCents += Math.round(Number(day.expense || 0) * 100);
            bucket.incomeCents += Math.round(Number(day.income || 0) * 100);
        }
        for (const bucket of buckets) {
            bucket.expense = bucket.expenseCents / 100;
            bucket.income = bucket.incomeCents / 100;
            delete bucket.expenseCents;
            delete bucket.incomeCents;
        }
        return {unit: unit, buckets: buckets, bucketMap: bucketMap};
    }
    function trend(data) {
        if (!data.daily.length) {
            trendContext = null;
            trendSelectedDate = '';
            return '<div class="empty">' + pick('暂无交易', 'No transactions in this period') + '</div>';
        }
        const aggregation = trendBucketsFor(data);
        const unit = aggregation.unit, buckets = aggregation.buckets, bucketMap = aggregation.bucketMap;
        const step = 320 / buckets.length;
        const maxBarWidth = unit === 'day' ? 20 : unit === 'month' ? 34 : 46;
        const width = Math.min(maxBarWidth, step / 2.5);
        const high = buckets.reduce((max, bucket) => Math.max(max, bucket.expense, bucket.income), 0);
        const low = buckets.reduce((min, bucket) => Math.min(min, bucket.expense), 0);
        const scale = 125 / (high - low || 1);
        const zero = 10 + high * scale;
        trendContext = {data: data, unit: unit, buckets: buckets, bucketMap: bucketMap, step: step};
        if (trendSelectedDate && !bucketMap.has(trendSelectedDate)) trendSelectedDate = '';
        function bar(key, series, x, value, color) {
            const height = Math.abs(value) * scale;
            if (!height) return '';
            return '<rect class="chart-bar" data-trend-date="' + key + '" data-trend-series="' + series + '" x="' + x + '" y="' + (value > 0 ? zero - height : zero) + '" width="' + width + '" height="' + height + '" fill="' + color + '"/>';
        }
        const expenseColor = getComputedStyle(document.body).getPropertyValue('--chart-expense').trim() || '#bd6d32';
        const incomeColor = getComputedStyle(document.body).getPropertyValue('--chart-income').trim() || '#356ac3';
        const bars = buckets.map(bucket => {
            const center = (bucket.index + 0.5) * step;
            return bar(bucket.key, 'expense', center - width, bucket.expense, expenseColor) +
                bar(bucket.key, 'income', center, bucket.income, incomeColor);
        }).join('');
        const legend = '<div class="legend"><span>' + pick('净支出', 'Net spending') + '</span>' +
            (reportDrillCategory ? '' : '<span>' + trText('收入') + '</span>') + '</div>';
        const scaleLabel = trText(unit === 'day' ? '按天汇总' : unit === 'month' ? '按月汇总' : '按年汇总');
        const idle = trText(unit === 'day' ? '点击趋势图查看当天具体收支' : unit === 'month' ? '点击趋势图查看每月具体收支' : '点击趋势图查看每年具体收支');
        const label = trText(unit === 'day' ? '收支趋势图，点击或使用方向键选择日期' : unit === 'month' ? '收支趋势图，点击或使用方向键选择月份' : '收支趋势图，点击或使用方向键选择年份');
        const firstLabel = unit === 'day' ? data.from : buckets[0].key;
        const lastLabel = unit === 'day' ? new Date(Date.parse(data.to) - 86400000).toISOString().slice(0, 10) : buckets[buckets.length - 1].key;
        return '<div class="trend-meta">' + legend + '<span class="trend-granularity">' + esc(scaleLabel) + '</span></div>' +
            '<div class="trend-detail idle" id="trendDetail">' + idle + '</div>' +
            '<svg class="chart" viewBox="0 0 320 145" preserveAspectRatio="none" tabindex="0" role="group" aria-label="' + esc(label) + '" onclick="selectTrendAt(event,this)" onkeydown="handleTrendKey(event,this)">' +
            '<rect id="trendFocus" class="chart-focus" x="0" y="2" width="0" height="141" rx="4"/>' +
            '<path stroke="' + (getComputedStyle(document.body).getPropertyValue('--line').trim() || '#c4cec6') + '" d="M0 ' + zero + 'h320"/>' + bars + '</svg>' +
            '<div class="chart-labels"><span>' + esc(firstLabel) + '</span><span>' + esc(lastLabel) + '</span></div>';
    }
    function richPointLabel(context, point) {
        if (!point) return '';
        if (context.unit === 'month') {
            return new Date(point.key + '-01T12:00:00').toLocaleDateString(pick('zh-CN', 'en-US'), {year: 'numeric', month: 'long'});
        }
        if (context.unit === 'year') return pick(point.key + '年', point.key);
        return new Date(point.date + 'T12:00:00').toLocaleDateString(pick('zh-CN', 'en-US'), {year: 'numeric', month: 'long', day: 'numeric', weekday: 'short'});
    }
    function richPointDetail(context, point) {
        return richPointLabel(context, point) + ' · ' + trText(context.valueLabel) + ' ' + money(point.value);
    }
    function selectRichPoint(name, key) {
        const context = richTrendContexts.get(name);
        if (!context) return;
        const point = context.pointMap.get(key);
        if (!point) return;
        richTrendSelections.set(name, key);
        const svg = document.querySelector('#' + name + 'TrendChart svg.chart');
        const focus = el(name + 'TrendFocus');
        if (svg && focus) {
            focus.setAttribute('x', point.x);
            focus.setAttribute('width', '.8');
            focus.style.opacity = '1';
            svg.querySelectorAll('.asset-point').forEach(dot => {
                dot.classList.toggle('selected', dot.dataset.assetKey === key);
            });
            svg.setAttribute('aria-label', richPointDetail(context, point));
        }
        const detail = el(name + 'TrendDetail');
        if (detail) {
            detail.className = 'asset-selection';
            detail.innerHTML = '<b>' + esc(richPointLabel(context, point)) + '</b><span>' + money(point.value) +
                '</span><span class="asset-chevron">›</span>';
        }
    }
    window.selectRichAt = function (name, event, svg) {
        const context = richTrendContexts.get(name);
        if (!context) return;
        const box = svg.getBoundingClientRect();
        if (!box.width) return;
        const x = Math.max(0, Math.min(320, (event.clientX - box.left) / box.width * 320));
        const nearest = context.points.reduce((best, point) =>
            Math.abs(point.x - x) < Math.abs(best.x - x) ? point : best
        );
        selectRichPoint(name, nearest.key);
        svg.focus({preventScroll: true});
    };
    window.handleRichTrendKey = function (name, event, svg) {
        const context = richTrendContexts.get(name);
        if (!context) return;
        const keys = ['ArrowLeft', 'ArrowRight', 'Home', 'End', 'Enter', ' '];
        if (!keys.includes(event.key)) return;
        event.preventDefault();
        const selected = context.pointMap.get(richTrendSelections.get(name));
        const current = selected ? selected.index : -1;
        if (event.key === 'Enter' || event.key === ' ') {
            if (current < 0) selectRichPoint(name, context.points[0].key);
            return;
        }
        let next = current;
        if (event.key === 'Home') next = 0;
        else if (event.key === 'End') next = context.points.length - 1;
        else if (event.key === 'ArrowRight') next = current < 0 ? 0 : current + 1;
        else if (event.key === 'ArrowLeft') next = current < 0 ? context.points.length - 1 : current - 1;
        next = Math.max(0, Math.min(context.points.length - 1, next));
        selectRichPoint(name, context.points[next].key);
        svg.focus({preventScroll: true});
    };
    function assetAxisCompact(value) {
        const absolute = Math.abs(value);
        if (absolute >= 1000000) return (value / 1000000).toFixed(absolute >= 10000000 ? 0 : 1).replace(/\.0$/, '') + 'M';
        if (absolute >= 1000) return (value / 1000).toFixed(absolute >= 10000 ? 0 : 1).replace(/\.0$/, '') + 'k';
        if (absolute >= 10 || Number.isInteger(value)) return String(Math.round(value));
        return value.toFixed(1).replace(/\.0$/, '');
    }
    function assetAxisLabel(point, unit) {
        if (unit === 'year') return point.key;
        if (unit === 'month') {
            return currentLanguage()
                ? new Date(point.key + '-01T12:00:00').toLocaleDateString('en-US', {year: '2-digit', month: 'short'})
                : point.key.slice(5) + '月';
        }
        return point.date.slice(5);
    }
    function assetSmoothPath(coords, baseline, closed) {
        if (!coords.length) return '';
        let path = 'M' + coords[0].x.toFixed(1) + ' ' + coords[0].y.toFixed(1);
        for (let index = 1; index < coords.length; index++) {
            const previous = coords[index - 1], point = coords[index];
            const middle = (previous.x + point.x) / 2;
            path += ' C' + middle.toFixed(1) + ' ' + previous.y.toFixed(1) + ' ' +
                middle.toFixed(1) + ' ' + point.y.toFixed(1) + ' ' +
                point.x.toFixed(1) + ' ' + point.y.toFixed(1);
        }
        if (closed && coords.length > 1) {
            path += ' L' + coords[coords.length - 1].x.toFixed(1) + ' ' + baseline +
                ' L' + coords[0].x.toFixed(1) + ' ' + baseline + ' Z';
        }
        return path;
    }
    function assetTrend(data) {
        const points = Array.isArray(data.assetTrend) ? data.assetTrend : [];
        if (data.balanceComplete === false) {
            richTrendContexts.delete('asset');
            richTrendSelections.delete('asset');
            return '<div class="empty">' + esc(trText('请先为全部账户设置余额')) + '</div>';
        }
        if (!points.length) {
            richTrendContexts.delete('asset');
            richTrendSelections.delete('asset');
            return '<div class="empty">' + esc(trText('此范围暂无已发生的净资产数据')) + '</div>';
        }
        return renderRichTrend('asset', {
            unit: data.assetTrendUnit || 'day',
            points: points.map(point => ({key: String(point.key), date: point.date, value: Number(point.balance || 0)})),
            title: '净资产趋势', valueLabel: '净资产', color: 'var(--chart-expense)',
            idle: '点击净资产趋势图查看净资产', ariaLabel: '净资产趋势图，点击或使用方向键查看净资产'
        });
    }
    function seriesControls(kind, categories, hasExpense, hasIncome) {
        const options = categories.map(item => '<option value="' + esc(item.category) + '"' +
            (item.category === seriesCategory ? ' selected' : '') + '>' + esc(categoryDisplayName(item.category)) + '</option>').join('');
        return '<div class="series-controls"><div class="series-kind-tabs" role="tablist" aria-label="' + esc(trText('单类趋势')) + '">' +
            '<button type="button" class="' + (kind === 'expense' ? 'active' : '') + '" onclick="setSeriesKind(\'expense\')"' +
            (hasExpense ? '' : ' disabled') + '>' + esc(trText('支出')) + '</button>' +
            '<button type="button" class="' + (kind === 'income' ? 'active' : '') + '" onclick="setSeriesKind(\'income\')"' +
            (hasIncome ? '' : ' disabled') + '>' + esc(trText('收入')) + '</button></div>' +
            '<label class="series-category-select"><span>' + esc(trText('类别')) + '</span>' +
            '<select id="seriesCategorySelect" aria-label="' + esc(trText('类别')) + '" onchange="setSeriesCategory(this.value)">' +
            options + '</select></label></div>';
    }
    function categorySeriesTrend(data) {
        const trends = Array.isArray(data.categoryTrends) ? data.categoryTrends : [];
        const back = reportDrillCategory
            ? '<button class="text-btn" onclick="exitCategoryDrill()"><span class="arrow">‹</span> ' + pick('返回全部分类', 'All categories') + '</button>'
            : '';
        if (!trends.length) {
            richTrendContexts.delete('category');
            richTrendSelections.delete('category');
            return back + '<div class="empty">' + esc(trText('这个范围内还没有可查看的消费或收入')) + '</div>';
        }
        const hasExpense = trends.some(item => item.kind === 'expense');
        const hasIncome = trends.some(item => item.kind === 'income');
        if (seriesKind !== 'expense' && seriesKind !== 'income' || seriesKind === 'expense' && !hasExpense || seriesKind === 'income' && !hasIncome) {
            seriesKind = hasExpense ? 'expense' : 'income';
            seriesCategory = '';
        }
        const categories = trends.filter(item => item.kind === seriesKind);
        const preferred = seriesKind === 'expense' && reportDrillCategory ? reportDrillCategory : '';
        if (!categories.some(item => item.category === seriesCategory)) {
            seriesCategory = categories.some(item => item.category === preferred) ? preferred : categories[0].category;
        }
        const selected = categories.find(item => item.category === seriesCategory) || categories[0];
        const isExpense = seriesKind === 'expense';
        return back + renderRichTrend('category', {
            unit: data.assetTrendUnit || 'day',
            points: (selected.points || []).map(point => ({
                key: String(point.key), date: point.date, value: Number(point.amount || 0)
            })),
            title: isExpense ? '消费趋势' : '收入趋势',
            valueLabel: isExpense ? '净支出' : '收入',
            color: isExpense ? 'var(--chart-expense)' : 'var(--chart-income)',
            idle: '点击趋势图查看金额',
            ariaLabel: '单类趋势图，点击或使用方向键查看金额',
            controls: seriesControls(seriesKind, categories, hasExpense, hasIncome)
        });
    }
    window.setSeriesKind = function (kind) {
        if (kind === seriesKind) return;
        seriesKind = kind;
        seriesCategory = '';
        reportDrillCategory = '';
        loadReport();
    };
    window.setSeriesCategory = function (category) {
        const previous = seriesCategory;
        seriesCategory = category;
        const leftDetail = !!reportDrillCategory && (seriesKind !== 'expense' || previous !== category);
        if (leftDetail) reportDrillCategory = '';
        if (previous !== category || leftDetail) loadReport();
    };
    function renderRichTrend(name, config) {
        const values = config.points.map(point => Number(point.value || 0));
        const lowest = Math.min(...values), highest = Math.max(...values);
        const distance = highest - lowest;
        const rawStep = Math.max(distance / 4, Math.abs(highest) * .025, .01);
        const magnitude = Math.pow(10, Math.floor(Math.log10(rawStep)));
        const normalized = rawStep / magnitude;
        const stepSize = (normalized <= 1 ? 1 : normalized <= 2 ? 2 : normalized <= 2.5 ? 2.5 : normalized <= 5 ? 5 : 10) * magnitude;
        let scaleLow = Math.floor((lowest - stepSize * .25) / stepSize) * stepSize;
        let scaleHigh = Math.ceil((highest + stepSize * .25) / stepSize) * stepSize;
        if (scaleHigh <= scaleLow) scaleHigh = scaleLow + stepSize * 2;
        const plotLeft = 6, plotRight = 314, plotTop = 12, plotBottom = 132, baseline = 138;
        const step = config.points.length === 1 ? 304 : (plotRight - plotLeft) / (config.points.length - 1);
        const coords = config.points.map((point, index) => ({
            key: point.key, date: point.date, value: values[index], index: index,
            x: config.points.length === 1 ? 160 : plotLeft + index * step,
            y: plotTop + (scaleHigh - values[index]) / (scaleHigh - scaleLow || 1) * (plotBottom - plotTop)
        }));
        const pointMap = new Map(coords.map(point => [point.key, point]));
        richTrendContexts.set(name, {
            unit: config.unit, points: coords, pointMap: pointMap, step: step, valueLabel: config.valueLabel
        });
        if (richTrendSelections.has(name) && !pointMap.has(richTrendSelections.get(name))) richTrendSelections.delete(name);

        const path = assetSmoothPath(coords, baseline, false);
        const area = assetSmoothPath(coords, baseline, true);
        const tickValues = [];
        const tickCount = Math.max(2, Math.round((scaleHigh - scaleLow) / stepSize));
        for (let index = 0; index <= tickCount; index++) tickValues.push(scaleLow + index * stepSize);
        const horizontalGrid = tickValues.map(value => {
            const y = plotTop + (scaleHigh - value) / (scaleHigh - scaleLow) * (plotBottom - plotTop);
            return '<line class="asset-grid" x1="0" x2="320" y1="' + y.toFixed(1) + '" y2="' + y.toFixed(1) + '"/>';
        }).join('');
        const gridIndexes = coords.length <= 5 ? coords.map(point => point.index) :
            [...new Set([0, Math.floor((coords.length - 1) / 4), Math.floor((coords.length - 1) / 2),
                Math.floor((coords.length - 1) * 3 / 4), coords.length - 1])];
        const verticalGrid = gridIndexes.map(index => {
            const x = coords[index].x.toFixed(1);
            return '<line class="asset-grid" x1="' + x + '" x2="' + x + '" y1="4" y2="' + baseline + '"/>';
        }).join('');
        const dots = coords.map(point => '<circle class="asset-point' + (coords.length === 1 ? ' selected' : '') +
            '" data-asset-key="' + esc(point.key) + '" cx="' + point.x.toFixed(1) + '" cy="' + point.y.toFixed(1) + '" r="3.3"/>').join('');
        const average = values.reduce((sum, value) => sum + value, 0) / values.length;
        const labelIndexes = coords.length === 1 ? [0] : coords.length === 2 ? [0, 1] :
            [0, Math.floor((coords.length - 1) / 2), coords.length - 1];
        const xLabels = [...new Set(labelIndexes)].map(index =>
            '<span>' + esc(assetAxisLabel(coords[index], config.unit)) + '</span>').join('');
        const yLabels = [...tickValues].reverse().map(value =>
            '<span>' + esc(assetAxisCompact(value)) + '</span>').join('');
        const titleIcon = '<span class="asset-title-icon" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 15.5 9.2 10l3.1 3.3L19 6"/><path d="M15.8 6H19v3.2"/></svg></span>';
        const chartIcon = '<span class="asset-chart-icon" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 18V7M4 17h16"/><path d="m7 14 3.5-3 3 2 4.5-5"/></svg></span>';
        const gradient = name + 'AreaGradient';
        return '<div class="rich-trend" style="--rich-color:' + config.color + '"><div class="asset-header"><div class="asset-heading">' + titleIcon +
            '<div class="asset-title-copy"><b>' + esc(trText(config.title)) + '</b><span>' + esc(trText('平均值')) + ' ' +
            money(average) + '</span></div></div>' + chartIcon + '</div>' + (config.controls || '') +
            '<div class="asset-selection idle" id="' + name + 'TrendDetail">' + esc(trText(config.idle)) + '</div>' +
            '<div class="asset-plot"><div class="asset-y-axis">' + yLabels + '</div>' +
            '<svg class="chart" viewBox="0 0 320 145" preserveAspectRatio="none" tabindex="0" role="group" aria-label="' +
            esc(trText(config.ariaLabel)) + '" onclick="selectRichAt(\'' + name + '\',event,this)" onkeydown="handleRichTrendKey(\'' + name + '\',event,this)">' +
            '<defs><linearGradient id="' + gradient + '" x1="0" y1="0" x2="0" y2="1">' +
            '<stop offset="0" class="asset-gradient-top"/><stop offset="1" class="asset-gradient-bottom"/></linearGradient></defs>' +
            horizontalGrid + verticalGrid +
            '<rect id="' + name + 'TrendFocus" class="chart-focus" x="0" y="4" width="0" height="134" rx="0"/>' +
            (coords.length > 1 ? '<path class="asset-area" d="' + area + '"/>' : '') +
            '<path class="asset-line" d="' + path + '"/>' + dots + '</svg>' +
            '</div><div class="asset-x-labels">' + xLabels + '</div></div>';
    }
    function renderReport(data) {
        const rows = data.transactions || [];
        const detail = !!reportDrillCategory;
        const name = categoryDisplayName(reportDrillCategory);
        const metrics = detail ? [[name + pick(' · 净支出', ' · Net spending'), money(data.expense)], [pick('交易笔数', 'Transactions'), rows.length]] : [
            [trText('收入'), money(data.income)], [trText('支出'), money(data.expense)], [trText('结余'), money(data.income - data.expense)],
            [trText(data.balanceCurrent === true ? '当前账户余额' : '账户余额（截至结束日）'), data.balanceComplete === true ? money(data.balance) : pick('未设置', 'Not set')]
        ];
        el('reportMetrics').innerHTML = metrics.map(([label, value]) => '<div class="metric"><span>' + esc(label) + '</span><b>' + value + '</b></div>').join('');
        renderReportBudget(data, detail);
        el('assetTrendCard').hidden = detail;
        el('flowTrendCard').hidden = detail;
        el('categoryTrendCard').hidden = false;
        el('assetTrendChart').innerHTML = assetTrend(data);
        el('categoryTrendChart').innerHTML = categorySeriesTrend(data);
        for (const name of ['asset', 'category']) {
            const selection = richTrendSelections.get(name);
            if (richTrendContexts.has(name) && selection) selectRichPoint(name, selection);
        }
        el('trendChart').innerHTML = trend(data);
        if (!detail && trendContext && trendSelectedDate) window.selectTrendDay(trendSelectedDate);
        el('reportCategories').parentElement.hidden = detail;
        const categoryGroups = reportCategoryGroups(data.categories);
        el('categoryShareHint').textContent = trText(detail ? '按小类展开' : '按大类汇总');
        el('categoryShare').innerHTML = categoryShare(data, categoryGroups, detail);
        const largestCategory = Math.max(0, ...categoryGroups.map(group => group.amount));
        el('reportCategories').innerHTML = categoryGroups.map(group => reportCategoryGroup(group, largestCategory)).join('') || '<div class="empty">' + pick('暂无分类支出', 'No spending') + '</div>';
        el('categoryTransactionCard').style.display = detail ? 'block' : 'none';
        el('categoryTransactionTitle').textContent = pick('分类交易 · ', 'Transactions · ') + name;
        el('categoryTransactions').innerHTML = rows.map(row => txCard(row, false)).join('') || '<div class="empty">' + trText('没有交易记录') + '</div>';
        if (restoreReportScroll) {
            restoreReportScroll = false;
            requestAnimationFrame(() => window.scrollTo(0, reportReturnScrollY));
        }
    }

    function calendarDayNumber(value) {
        const parts = String(value).split('-').map(Number);
        return Math.floor(Date.UTC(parts[0], parts[1] - 1, parts[2]) / 86400000);
    }

    function reportBudgetMonths(start, end) {
        const startParts = start.split('-').map(Number);
        const endParts = end.split('-').map(Number);
        const endExclusive = shiftDay(end, 1);
        const months = [];
        let year = startParts[0];
        let month = startParts[1];
        while (year < endParts[0] || (year === endParts[0] && month <= endParts[1])) {
            const monthText = String(year).padStart(4, '0') + '-' + String(month).padStart(2, '0');
            const monthStart = monthText + '-01';
            const nextYear = month === 12 ? year + 1 : year;
            const nextMonth = month === 12 ? 1 : month + 1;
            const monthEndExclusive = String(nextYear).padStart(4, '0') + '-' + String(nextMonth).padStart(2, '0') + '-01';
            const coveredStart = start > monthStart ? start : monthStart;
            const coveredEnd = endExclusive < monthEndExclusive ? endExclusive : monthEndExclusive;
            const days = Math.max(0, calendarDayNumber(coveredEnd) - calendarDayNumber(coveredStart));
            const daysInMonth = calendarDayNumber(monthEndExclusive) - calendarDayNumber(monthStart);
            if (days > 0) months.push({month: monthText, days: days, daysInMonth: daysInMonth});
            year = nextYear;
            month = nextMonth;
        }
        return months;
    }

    function proratedBudgetCents(monthlyCents, months) {
        return months.reduce(function (sum, item) {
            return sum + Math.round(monthlyCents * item.days / item.daysInMonth);
        }, 0);
    }

    function reportBudgetRow(label, spentCents, budgetCents, total) {
        const ratio = budgetCents > 0 ? spentCents / budgetCents * 100 : 0;
        const width = Math.max(0, Math.min(100, ratio));
        const exceeded = spentCents > budgetCents;
        const remaining = budgetCents - spentCents;
        const result = exceeded ? trText('已超出') + ' ' + money(Math.abs(remaining) / 100) : trText('剩余') + ' ' + money(Math.max(0, remaining) / 100);
        return '<div class="report-budget-row' + (total ? ' total' : '') + (exceeded ? ' over' : '') + '">' +
            '<div class="report-budget-row-head"><b>' + esc(label) + '</b><span class="report-budget-amount">' +
            money(spentCents / 100) + ' / ' + money(budgetCents / 100) + '</span></div>' +
            '<div class="report-budget-meter"><i style="width:' + width.toFixed(1) + '%"></i></div>' +
            '<div class="report-budget-meta"><span>' + Math.max(0, Math.round(ratio)) + '%</span><span>' + result + '</span></div></div>';
    }

    function renderReportBudget(data, detail) {
        if (!el('reportBudgetBody')) return;
        const start = data.from || range()[0];
        const end = shiftDay(data.to || shiftDay(range()[1], 1), -1);
        const months = reportBudgetMonths(start, end);
        const prorated = months.some(item => item.days < item.daysInMonth);
        el('reportBudgetHint').textContent = trText(prorated ? '按所选日期折算' : months.length === 1 ? '该月预算' : '自然月预算合计');

        const categoryBudgets = (state.categories || []).filter(function (category) {
            return Number(category.budget || 0) > 0;
        });
        if (detail) {
            const category = categoryBudgets.find(item => item.name === reportDrillCategory);
            if (!category) {
                el('reportBudgetBody').innerHTML = '<p class="report-budget-empty"><b>' + trText('该分类未设置预算') + '</b>' +
                    trText('可在“设置 → 分类预算”中填写。') + '</p>';
                return;
            }
            const monthlyCents = Math.round(Number(category.budget) * 100);
            const spentCents = Math.round(Number(data.expense || 0) * 100);
            el('reportBudgetBody').innerHTML = reportBudgetRow(categoryDisplayName(category.name), spentCents,
                proratedBudgetCents(monthlyCents, months), true);
            return;
        }

        const totalBudgets = new Map((state.budgets || []).map(function (item) {
            return [item.month, Math.max(0, Math.round(Number(item.total || 0) * 100))];
        }));
        const missingMonths = months.filter(item => !(totalBudgets.get(item.month) > 0));
        const totalBudget = missingMonths.length === 0 && months.length > 0
            ? months.reduce((sum, item) => sum + Math.round(totalBudgets.get(item.month) * item.days / item.daysInMonth), 0)
            : 0;
        let body = '';
        if (totalBudget > 0 && missingMonths.length === 0) {
            body += reportBudgetRow(trText('总预算'), Math.round(Number(data.expense || 0) * 100), totalBudget, true);
        } else {
            const message = missingMonths.length === 1 && months.length === 1
                ? trText('所选月份未设置总预算')
                : pick('所选范围有 ' + missingMonths.length + ' 个月未设置总预算，暂不计算总预算使用率。',
                    missingMonths.length + ' months in this range have no total budget, so total budget usage is hidden.');
            body += '<p class="report-budget-warning">' + esc(message) + '</p>';
        }

        const spentByCategory = new Map((data.categories || []).map(function (row) {
            return [row.name, Math.round(Number(row.amount || 0) * 100)];
        }));
        if (categoryBudgets.length > 0) {
            body += '<div class="report-budget-section-label">' + trText('分类预算') + '</div>' +
                categoryBudgets.map(function (category) {
                    const child = categoryRootName(category.name) !== category.name;
                    const label = (child ? '↳ ' : '') + categoryDisplayName(category.name);
                    return reportBudgetRow(label, spentByCategory.get(category.name) || 0,
                        proratedBudgetCents(Math.round(Number(category.budget) * 100), months), false);
                }).join('');
        } else if (!(totalBudget > 0)) {
            body = '<p class="report-budget-empty"><b>' + trText('当前范围未设置预算') + '</b>' +
                trText('可在“设置 → 月度预算 / 分类预算”中设置。') + '</p>';
        }
        el('reportBudgetBody').innerHTML = body;
    }

    function checkBudgetAlerts() {
        if (!window.Ledger) return;
        const month = today().slice(0, 7);
        const key = 'budget-alert-' + month;
        let sent = {};
        try { sent = JSON.parse(localStorage.getItem(key) || '{}'); } catch (ignored) {}
        function check(id, label, spent, limit) {
            if (!(limit > 0)) return;
            for (const percent of [80, 100]) {
                const token = id + '-' + percent / 100;
                if (sent[token] || Math.round(spent * 100) * 100 < Math.round(limit * 100) * percent) continue;
                const body = label + pick('预算已使用 ', ' budget used · ') + percent + '%';
                if (native('notifyBudget', 'cost', body)) {
                    sent[token] = true;
                    localStorage.setItem(key, JSON.stringify(sent));
                }
            }
        }
        check('total', pick('月度', 'Monthly'), monthTotals().expense, state.totalBudget);
        for (const item of state.categoryBudgets || []) check('category-' + item.name, trText(item.name), item.spent, item.budget);
    }

    window.renderCategoryBudgets = function () {
        const target = document.getElementById('categoryBudgetsHome');
        if (!target) return;
        target.innerHTML = (state.categoryBudgets || []).map(function (item) {
            const child = categoryRootName(item.name) !== item.name;
            return '<div class="category-row' + (child ? ' child-row' : '') + '"><div class="cat-name">' + esc(child ? '↳ ' + categoryDisplayName(item.name) : trText(item.name)) + '</div><div class="cat-amount">' + money(item.spent || 0) + ' / ' + money(item.budget) + '</div></div>';
        }).join('') || '<div class="settings-note">' + (currentLanguage() ? 'Set category limits in Settings.' : '在设置中填写分类预算。') + '</div>';
    };

    function categoryManagerRows() {
        const categories = state.categories || [];
        const roots = categories.filter(item => !item.parent);
        const listed = new Set();
        const rows = [];
        for (const root of roots) {
            const children = categories.filter(item => item.parent === root.name);
            listed.add(root.name);
            rows.push({item: root, children: children.length, level: children.length ? 'major' : 'root'});
            for (const child of children) {
                listed.add(child.name);
                rows.push({item: child, parent: root.name, level: 'child'});
            }
        }
        for (const item of categories) if (!listed.has(item.name)) rows.push({item, level: item.parent ? 'child' : 'root'});
        return rows.map(function (row) {
            const item = row.item;
            const child = row.level === 'child';
            const label = child ? '↳ ' + esc(trText(item.name)) : esc(trText(item.name)) + (row.level === 'major' ? ' <span class="category-kind">' + esc(trText('大类')) + '</span>' : '');
            const right = item.budget ? money(item.budget) : row.level === 'major' ? row.children + ' ' + trText('个小类') : '';
            return '<div class="category-row manager-row' + (child ? ' child-row' : row.level === 'major' ? ' major-row' : '') + '" data-category="' + esc(item.name) + '" data-category-level="' + esc(row.level) + '"><div class="cat-icon" data-tone="' + categoryTone(item.name) + '">' + categoryIcon(item.name) + '</div><div class="cat-name">' + label + '</div><div class="cat-amount">' + right + '</div></div>';
        }).join('');
    }

    window.openCategory = function () {
        const groupOptions = state.categories.filter(item => !item.parent).map(item => '<option value="' + esc(item.name) + '">' + esc(pick('归入「' + trText(item.name) + '」', 'Under “' + trText(item.name) + '”')) + '</option>').join('');
        show('<div class="sheet-head"><h2>' + (currentLanguage() ? 'Manage categories' : '分类管理') + '</h2><button class="close" onclick="closeModal()">×</button></div>' +
            '<div class="category-manager">' + categoryManagerRows() + '</div>' +
            '<div class="field"><label>' + trText('分类名称') + '</label><input id="newCategory" maxlength="20" placeholder="' + esc(pick('例如：夜宵、咖啡', 'For example: coffee')) + '"></div>' +
            '<div class="field"><label>' + trText('放在哪个大类') + '</label><select id="categoryParent"><option value="">' + trText('新建一个大类') + '</option>' + groupOptions + '</select></div>' +
            '<p class="settings-note">' + trText('它会作为小类，花费同时计入所选大类的合计。') + '</p>' +
            '<button class="save-btn" onclick="submitCategory()">' + trText('新增分类') + '</button>');
    };

    window.submitCategory = function () {
        const input = el('newCategory');
        const name = input.value.trim();
        if (!name) return toast(trText('请输入分类名称'), true);
        if (name.length > 20) return toast(trText('分类名称不能超过20个字'), true);
        if (state.categories.some(item => item.name.toLocaleLowerCase() === name.toLocaleLowerCase())) {
            return toast(trText('分类名称已存在'), true);
        }
        const group = el('categoryParent').value;
        native('addCategory', name, group);
        closeModal();
    };

    window.openCategoryBudgets = function () {
        show('<div class="sheet-head"><h2>' + (currentLanguage() ? 'Category budgets' : '分类预算') + '</h2><button class="close" onclick="closeModal()">×</button></div>' +
            '<p class="settings-note">' + trText('大类预算按全部小类合计，小类预算只统计该小类。') + '</p>' +
            state.categories.map(function (category) {
                const child = !!category.parent;
                const hasChildren = categoryChildren(category.name).length > 0;
                const label = child ? '↳ ' + categoryDisplayName(category.name) : trText(category.name) + (hasChildren ? ' · ' + trText('大类合计') : '');
                return '<div class="field"><label>' + esc(label) + '</label><input data-category-budget="' + esc(category.name) + '" data-category-level="' + (child ? 'child' : hasChildren ? 'major' : 'root') + '" type="number" step=".01" value="' + (category.budget || '') + '"></div>';
            }).join('') +
            '<button class="save-btn" onclick="document.querySelectorAll(\'[data-category-budget]\').forEach(function(input){native(\'saveCategoryBudget\',input.dataset.categoryBudget,input.value||\'0\')});native(\'refresh\');closeModal()">' + (currentLanguage() ? 'Save' : '保存') + '</button>');
    };

    window.openBudget = function () {
        show('<div class="sheet-head"><h2>' + (currentLanguage() ? 'Monthly budget' : '月度预算') + '</h2><button class="close" onclick="closeModal()">×</button></div><div class="field"><label>' + (currentLanguage() ? 'Monthly total · ' : '月度总预算 · ') + today().slice(0, 7) + '</label><input class="amount-input" id="budget" type="number" step=".01" value="' + (state.totalBudget || '') + '"></div><button class="save-btn" onclick="native(\'saveBudget\',today().slice(0,7),document.getElementById(\'budget\').value||\'0\');closeModal()">' + (currentLanguage() ? 'Save budget' : '保存预算') + '</button>');
    };

    function preview(result) {
        const counts = [['新增',result.added], ['重复',result.duplicates], ['失败跳过',result.skipped], ['待确认',result.pending], ['异常行',result.errors]];
        show(sheetHeader(trText('导入预览')) + '<div class="preview-grid">' + counts.map(([name, count]) =>
            '<div class="preview-stat"><span>' + trText(name) + '</span><b>' + count + '</b></div>').join('') + '</div>' +
            '<p class="settings-note">' + pick('导入后可在交易列表批量修改分类、账户和交易类型。', 'Edit categories, accounts and types in Transactions after importing.') + '</p>' +
            '<button class="save-btn" id="confirmImport" onclick="confirmBill()">' + trText('确认导入') + '</button>' +
            '<button class="secondary-btn" onclick="closeModal()">' + trText('取消') + '</button>');
    }
    function setImportBusy(active) {
        importing = active;
        if (!el('confirmImport')) return;
        el('sheet').querySelectorAll('button').forEach(button => { button.disabled = active; });
        el('confirmImport').textContent = active ? pick('正在导入…', 'Importing…') : trText('确认导入');
    }
    window.confirmBill = function () {
        if (importing) return;
        setImportBusy(true);
        native('confirmImport');
    };
    window.showErrors = function () {
        if (!state.errors.length) return toast(trText('没有导入错误'));
        const rows = state.errors.map(item => {
            const raw = JSON.parse(item.raw);
            const description = [raw.date, raw.merchant, raw.product, raw.amount].filter(Boolean).join(' · ');
            return '<div class="field"><b>' + esc(trText(item.message)) + '</b><div class="tx-detail">' + esc(description) + '</div>' +
                '<button class="text-btn" onclick="editError(' + item.id + ')">' + pick('修正', 'Fix') + '</button>' +
                '<button class="text-btn danger" onclick="removeError(' + item.id + ')">' + pick('移除', 'Remove') + '</button></div>';
        });
        show(sheetHeader(trText('导入错误')) + rows.join(''));
    };
    window.editError = id => native('editImportError', id);
    window.removeError = function (id) {
        if (!confirm(pick('移除此异常行？', 'Remove this row?'))) return;
        native('removeError', id);
        closeModal();
    };
    window.showErrorRow = function (raw) {
        let value;
        try { value = JSON.parse(raw); } catch (error) { toast('导入行内容无效', true); return; }
        const en = currentLanguage();
        const descriptions = {date: en ? 'Date is invalid' : '日期无效', amount: en ? 'Amount is missing or invalid' : '金额缺失或无效', kind: en ? 'Transaction type is not recognized' : '交易类型无法识别', format: en ? 'Row is malformed' : '账单行格式无效'};
        const categories = categorySelectOptions(value.category || '', '待确认');
        const known = state.accounts.slice();
        if (value.account && !known.some(a => a.name === value.account)) known.push({name: value.account});
        const accounts = known.map(function (item) { return '<option value="' + esc(item.name) + '">' + esc(item.name) + '</option>'; }).join('');
        const kinds = ['支出','收入','收入待确认','退款','报销','资金往来'];
        show('<div class="sheet-head"><h2>' + (en ? 'Fix imported row' : '修正导入行') + '</h2><button class="close" onclick="closeModal()">×</button></div><p class="settings-note">' + (descriptions[value.error] || descriptions.format) + '</p><div class="field"><label>' + (en ? 'Date' : '交易时间') + '</label><input id="fix-date" type="datetime-local" step="1" value="' + esc((value.date || '').replace(' ', 'T').slice(0,19)) + '"></div><div class="field"><label>' + (en ? 'Amount' : '金额（元）') + '</label><input id="fix-amount" inputmode="decimal" type="number" step=".01" value="' + esc(value.amount || '') + '"></div><div class="field"><label>' + (en ? 'Transaction type' : '收支类型') + '</label><select id="fix-kind">' + kinds.map(function (kind) { return '<option value="' + kind + '" ' + (value.kind === kind ? 'selected' : '') + '>' + trText(kind) + '</option>'; }).join('') + '</select></div><div class="field"><label>' + (en ? 'Category' : '分类') + '</label><select id="fix-category">' + categories + '</select></div><div class="field"><label>' + (en ? 'Account' : '账户') + '</label><select id="fix-account"><option value="">' + (en ? 'To confirm' : '账户待确认') + '</option>' + accounts + '</select></div><button class="save-btn" onclick="saveErrorRow()">' + (en ? 'Save corrected row' : '修正并保存') + '</button>');
        document.getElementById('fix-date').value = (value.date || '').replace(' ', 'T').slice(0,19);
        document.getElementById('fix-category').value = value.category || '';
        document.getElementById('fix-account').value = value.account || '';
        window.pendingErrorRow = value;
    };

    window.saveErrorRow = function () {
        if (!window.pendingErrorRow) return;
        const row = window.pendingErrorRow;
        const enteredDate = document.getElementById('fix-date').value;
        if (!enteredDate || !(Number(el('fix-amount').value) > 0)) return toast(pick('请填写日期和金额', 'Check the date and amount'), true);
        row.date = enteredDate.length === 16 ? enteredDate + ':00' : enteredDate;
        row.amount = document.getElementById('fix-amount').value;
        row.kind = document.getElementById('fix-kind').value;
        row.category = document.getElementById('fix-category').value;
        row.account = document.getElementById('fix-account').value;
        delete row.error;
        native('fixError', Number(row.errorId || 0), JSON.stringify(row));
        window.pendingErrorRow = null;
        closeModal();
    };

    function welcome(force) {
        if (!force && el('modal').classList.contains('show')) return;
        const opacity = normalizedPanelOpacity(state.prefs.panelOpacity);
        const background = state.prefs.backgroundImage ? trText('当前背景已导入') : trText('未设置背景图片');
        const wechatImportSteps = ['微信', '我', '服务', '钱包', '账单', '右上角 → 下载账单', '用于个人对账'];
        show('<div class="sheet-head"><h2>' + trText('欢迎使用 cost') + '</h2><button class="close" onclick="finishWelcome()" aria-label="' +
            pick('关闭', 'Close') + '">×</button></div>' +
            '<p class="welcome-intro" id="intro">' + trText('所有数据仅保存在本机。你可以稍后再添加账户、预算或导入微信账单。') + '</p>' +
            '<div class="welcome-language"><label for="lang">' + trText('界面语言') + '</label>' +
            '<select id="lang" onchange="welcomeLanguage()"><option value="zh">中文</option><option value="en">English</option></select></div>' +
            '<section class="welcome-personalize"><h3>' + trText('个性化界面') + '</h3>' +
            '<p>' + trText('导入一张背景图片，再拖动滑块调整卡片透明度，预览会同步变化。') + '</p>' +
            '<div class="welcome-preview" role="img" aria-label="' + trText('界面预览') + '">' +
            '<div class="welcome-preview-card"><span>' + trText('卡片预览') + '</span><b>¥ 128.00</b></div></div>' +
            '<div class="welcome-background"><div><b>' + trText('背景图片') + '</b><span id="backgroundStatus">' + background + '</span></div>' +
            '<button class="secondary-btn" onclick="chooseBackground()">' + trText(state.prefs.backgroundImage ? '更换背景图片' : '导入背景图片') + '</button>' +
            (state.prefs.backgroundImage ? '<button class="text-btn" onclick="clearBackground()">' + trText('清除背景图片') + '</button>' : '') + '</div>' +
            '<div class="appearance-opacity"><div class="appearance-opacity-head"><b>' + trText('卡片不透明度') + '</b><output id="panelOpacityValue" for="panelOpacity">' + opacity + '%</output></div>' +
            '<input id="panelOpacity" type="range" min="0" max="100" step="1" value="' + opacity + '" style="--opacity-fill:' + opacity + '%" aria-label="' + trText('卡片不透明度') + '" oninput="previewPanelOpacity(this.value)" onchange="setPanelOpacity(this.value)">' +
            '<div class="appearance-opacity-scale"><span>' + trText('更透') + '</span><span>' + trText('更清晰') + '</span></div>' +
            '<p class="appearance-opacity-note">' + trText('数值越低，背景越明显；0% 时卡片底色完全透明，文字、图标和按钮仍保留。') + '</p></div></section>' +
            '<section class="welcome-import-guide"><h3>' + trText('导入微信账单') + '</h3>' +
            '<p>' + trText('在微信按下面的路径导出账单，再回到 cost 首页点击“导入微信账单”。') + '</p>' +
            '<ol class="welcome-import-steps" aria-label="' + trText('微信账单导出路径') + '">' +
            wechatImportSteps.map(step => '<li>' + trText(step) + '</li>').join('') + '</ol></section>' +
            '<button class="save-btn" id="start" onclick="finishWelcome()">' + trText('开始使用') + '</button>' +
            '<p class="welcome-later">' + trText('稍后可在“设置 → 外观与背景”中继续修改。') + '</p>');
        el('lang').value = state.prefs.language;
    }
    window.welcomeLanguage = function () {
        state.prefs.language = el('lang').value === 'en' ? 'en' : 'zh';
        native('setPref', 'language', state.prefs.language);
        welcome(true);
    };
    window.finishWelcome = function () {
        state.prefs.language = el('lang').value;
        state.prefs.onboarded = '1';
        native('setPref', 'language', state.prefs.language);
        native('setPref', 'onboarded', '1');
        closeModal();
        render();
    };
    window.toggleLanguage = function () {
        state.prefs.language = pick('en', 'zh');
        native('setPref', 'language', state.prefs.language);
        render();
    };
    window.clearFlow = () => confirmClear(false);
    window.resetFlow = () => confirmClear(true);
    window.openExport = function () {
        const option = function (kind, badge, title, description) {
            return '<button class="export-option" data-export-kind="' + kind + '" onclick="startExport(\'' + kind + '\')"><span class="export-badge">' + badge + '</span><span><b>' + trText(title) + '</b><small>' + description + '</small></span><span class="arrow">›</span></button>';
        };
        show(sheetHeader(trText('数据导出')) +
            '<div class="export-options">' +
            option('xlsx', 'XLSX', '交易账单（Excel）', trText('带表头、冻结首行和筛选，金额列可直接在 Excel 或 WPS 中计算。')) +
            option('csv', 'CSV', '交易明细表（CSV）', pick('每笔收支、转账和拆分占一行，可用 Excel 或 WPS 打开。', 'One row per transaction or split item. Opens in Excel or WPS.')) +
            option('json', 'JSON', '结构化备份（JSON）', pick('包含交易、分类、账户、预算和分类规则，适合备份或迁移。', 'Includes transactions, categories, accounts, budgets and learned rules for backup or migration.')) +
            '</div><p class="settings-note">' + pick('保存位置由你选择。JSON 不包含小票图片和自定义背景图片。', 'You choose where to save it. JSON does not include receipt images or your custom background.') + '</p>');
    };
    window.startExport = function (kind) {
        if (kind !== 'xlsx' && kind !== 'csv' && kind !== 'json') return;
        document.querySelectorAll('.export-option').forEach(function (button) { button.disabled = true; });
        toast(trText('正在准备导出…'));
        native(kind === 'xlsx' ? 'exportXlsx' : kind === 'csv' ? 'exportCsv' : 'exportJson');
    };
    function confirmClear(reset) {
        show(sheetHeader(trText(reset ? '恢复初始设置' : '只清空交易')) +
            '<p class="settings-note">' + trText(reset ?
                '将删除全部交易、账户、自定义分类、预算和设置，并恢复默认分类。此操作无法撤销。' :
                '将删除全部交易和导入记录，账户余额回到已记录的余额，分类、账户和预算设置会保留。此操作无法撤销。') + '</p>' +
            '<button class="save-btn danger-confirm" id="clearButton" onclick="confirmClearAction(' + (reset ? 'true' : 'false') + ')">' + trText(reset ? '确认恢复' : '确认清空') + '</button>' +
            '<button class="secondary-btn" onclick="closeModal()">' + trText('取消') + '</button>');
    }
    window.confirmClearAction = function (reset) {
        native(reset ? 'resetAll' : 'clearTransactions');
        closeModal();
    };
    window.navigate = function (name) {
        if (page !== name) {
            selection.clear();
            choosing = false;
            pendingBulk = null;
            bulkSubmitting = false;
            setBulkActive('');
            deleted.length = 0;
            pendingDelete = null;
            showUndoDelete();
            if (name !== 'reports') reportDrillCategory = '';
            if (name !== 'transactions') filter = '全部';
            updateReceiptRetention();
        }
        page = name;
        document.querySelectorAll('.screen').forEach(screen => screen.classList.toggle('active', screen.id === name));
        document.querySelectorAll('.nav [data-page]').forEach(button => button.classList.toggle('active', button.dataset.page === name));
        render();
        window.scrollTo(0, 0);
    };
    window.handleBack = function () {
        if (el('modal').classList.contains('show')) closeModal();
        else if (choosing) cancelSelection();
        else if (reportDrillCategory) exitCategoryDrill();
        else if (page !== 'home') navigate('home');
        else return false;
        return true;
    };
    function snapshot(raw) {
        const next = JSON.parse(raw);
        const reset = next.prefs.onboarded === '0' && state.prefs.onboarded === '1';
        state = next;
        if (reset) {
            transactionFrom = transactionTo = txQuery = '';
            customReportRange = null;
            Object.keys(localStorage).filter(key => key.startsWith('budget-alert-')).forEach(key => localStorage.removeItem(key));
            period = 'month';
            periodOffset = 0;
            navigate('home');
        } else render();
        if (state.prefs.onboarded === '0') welcome();
        if (window.Ledger) native('categorySummary', today().slice(0, 7));
        updateReceiptRetention();
    }
    function importComplete(result) {
        setImportBusy(false);
        el('sheet').innerHTML = '';
        closeModal();
        const summary = [['新增', result.added], ['重复', result.duplicates], ['失败跳过', result.skipped], ['待确认', result.pending], ['异常行', result.errors]];
        toast(summary.map(([key, value]) => trText(key) + ' ' + value).join(' · '));
    }
    window.nativeResult = function (method, value) {
        switch (method) {
            case 'snapshot':
                snapshot(value);
                break;
            case 'categorySummary':
                state.categoryBudgets = JSON.parse(value).categories.filter(c => c.budget > 0);
                renderCategoryBudgets();
                checkBudgetAlerts();
                break;
            case 'screenshotProcessing':
                imageTarget = null;
                toast(trText('正在识别截图…'));
                break;
            case 'screenshotParsed': {
                const draft = JSON.parse(value);
                draft.category = resolveScreenshotCategory(draft.category);
                draft.account = resolveScreenshotAccount(draft.accountHint);
                entry(draft);
                updateReceiptRetention();
                toast(trText(draft.amount ? '已识别截图，请核对后保存' : '未识别到金额，请手动填写'));
                break;
            }
            case 'report': {
                const data = JSON.parse(value);
                if (page === 'reports' && currentReport === JSON.stringify([data.from, data.to, data.selectedCategory])) renderReport(data);
                break;
            }
            case 'editTransaction': {
                const row = JSON.parse(value);
                if (row.id) entry(row);
                break;
            }
            case 'deleteTransaction':
                if (pendingDelete) deleted.push(pendingDelete);
                pendingDelete = null;
                showUndoDelete();
                break;
            case 'installmentDeleted':
                toast(pick('已删除整个分期计划', 'Installment plan deleted'));
                break;
            case 'batchDeleted':
                bulkSubmitting = false;
                closeModal();
                choosing = false;
                selection.clear();
                setBulkActive('');
                toast(pick('已删除选中交易', 'Selected transactions deleted'));
                break;
            case 'batchSaved':
                bulkSubmitting = false;
                choosing = false;
                selection.clear();
                pendingBulk = null;
                setBulkActive('');
                closeModal();
                toast(trText('批量修改已保存'));
                break;
            case 'batchFailed':
                bulkSubmitting = false;
                if (el('modal').classList.contains('show')) {
                    el('sheet').querySelectorAll('button,select').forEach(control => { control.disabled = false; });
                }
                toast(trText(value), true);
                break;
            case 'restored':
                restoring = false;
                deleted.pop();
                showUndoDelete();
                toast(pick('已撤销删除', 'Deletion undone'));
                break;
            case 'saved':
                if (el('saveEntryButton')) {
                    el('saveEntryButton').disabled = false;
                    closeModal();
                }
                toast(pick('已保存', 'Saved'));
                break;
            case 'preview':
                preview(JSON.parse(value));
                break;
            case 'imported':
                importComplete(JSON.parse(value));
                break;
            case 'errorDetails':
                showErrorRow(value);
                break;
            case 'image':
                if (imageTarget && imageTarget === el('receiptRef')) {
                    imageTarget.value = value;
                    el('receiptPreview').innerHTML = '<img alt="' + pick('小票', 'Receipt') + '" src="https://appassets.androidplatform.net/receipt/' + encodeURIComponent(value) + '">';
                    updateReceiptRetention();
                }
                imageTarget = null;
                break;
            case 'backgroundImage':
                state.prefs.backgroundImage = value;
                backgroundDraft = '';
                applyAppearance();
                if (state.prefs.onboarded === '0') welcome(true);
                else openAppearance();
                settings();
                break;
            case 'backgroundSource':
                showBackgroundCrop(value);
                break;
            case 'exported':
                closeModal();
                toast(trText('已导出，请到保存位置查看'));
                break;
            case 'exportCancelled':
                openExport();
                break;
            case 'error':
                document.querySelectorAll('.export-option').forEach(function (button) { button.disabled = false; });
                if (el('cropSave')?.dataset.saving) {
                    delete el('cropSave').dataset.saving;
                    el('cropSave').disabled = false;
                }
                if (bulkSubmitting) {
                    bulkSubmitting = false;
                    el('bulkToolbar').querySelectorAll('button').forEach(button => { button.disabled = false; });
                    if (el('modal').classList.contains('show')) {
                        el('sheet').querySelectorAll('button,select').forEach(control => { control.disabled = false; });
                    }
                }
                if (value === '撤销失败') restoring = false;
                if (value === '删除失败') pendingDelete = null;
                showUndoDelete();
                if (el('saveEntryButton')) el('saveEntryButton').disabled = false;
                if (importing) setImportBusy(false);
                toast(trText(value), true);
                break;
        }
    };
    document.addEventListener('DOMContentLoaded', () => {
        document.addEventListener('visibilitychange', () => {
            if (!document.hidden) refreshColorMode();
        });
        window.addEventListener('focus', refreshColorMode);
        const searchInput = el('txSearch');
        function rememberSearchComposition(value) {
            searchCompositionDraft = value;
            // Keep any unrelated redraw from replacing text the IME is still showing.
            txQuery = value;
        }
        function finishSearchComposition(value) {
            const endValue = value == null ? searchInput.value : value;
            const recovered = endValue === searchCompositionBase && searchCompositionDraft !== searchCompositionBase
                ? searchCompositionDraft
                : endValue;
            searchComposing = false;
            searchCompositionBase = '';
            searchCompositionDraft = '';
            searchTransactions(recovered);
        }
        searchInput.addEventListener('compositionstart', event => {
            searchComposing = true;
            searchCompositionBase = event.target.value;
            searchCompositionDraft = event.target.value;
        });
        searchInput.addEventListener('compositionupdate', event => {
            rememberSearchComposition(event.target.value);
        });
        searchInput.addEventListener('compositionend', event => {
            finishSearchComposition(event.target.value);
        });
        searchInput.addEventListener('input', event => {
            if (searchComposing) rememberSearchComposition(event.target.value);
            else searchTransactions(event.target.value);
        });
        searchInput.addEventListener('blur', event => {
            if (searchComposing) finishSearchComposition(searchCompositionDraft);
            else searchTransactions(event.target.value);
        });
        if (window.Ledger) native('ready');
        else render();
    });
})();
