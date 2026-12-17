(function () {
    const translations = {
        '拾账': 'Pocket Ledger', '首页': 'Home', '交易': 'Transactions', '记一笔': 'Add entry', '报表': 'Reports', '设置': 'Settings',
        '交易记录': 'Transactions', '收支报表': 'Reports', '分类消费': 'By category', '账户': 'Accounts', '管理': 'Manage',
        '导入微信账单': 'Import WeChat bill', '添加账户': 'Add account', '账户余额': 'Account balance', '当前余额': 'Current balance',
        '留空表示未设置': 'Leave blank to keep unset', '余额起算日期': 'Balance starts on', '父分类（可选）': 'Parent category (optional)',
        '顶级分类': 'Top-level category', '分类名称': 'Category name', '新增分类': 'Add category', '分类预算': 'Category budgets',
        '月度预算': 'Monthly budget', '保存预算': 'Save budget', '保存': 'Save', '保存账户': 'Save account', '取消': 'Cancel',
        '导入预览': 'Import preview', '新增': 'New', '重复': 'Duplicates', '失败跳过': 'Skipped', '待确认': 'Review', '异常行': 'Errors',
        '确认导入': 'Import', '日期': 'Date', '金额': 'Amount', '分类': 'Category', '交易类型': 'Type', '交易对方': 'Merchant',
        '商品': 'Item', '备注': 'Note', '请选择': 'Choose', '收入': 'Income', '支出': 'Expense', '退款': 'Refund',
        '收入待确认': 'Income to review', '资金往来': 'Cash flow', '账户转账': 'Account transfer', '导入错误': 'Import errors',
        '只清空交易': 'Clear transactions', '恢复初始设置': 'Reset app', '账户待确认': 'Account to confirm', '待完善': 'Incomplete',
        '全部': 'All', '交通': 'Transport', '餐饮': 'Food', '购物': 'Shopping', '校园/学习': 'Study', '居住/通讯': 'Home & bills',
        '医疗': 'Health', '娱乐': 'Entertainment', '人情往来': 'Gifts', '其他': 'Other', '收支趋势': 'Trends', '结余': 'Net',
        '确认恢复': 'Confirm reset', '确认清空': 'Confirm clear', '没有导入错误': 'No import errors', '没有交易记录': 'No transactions yet',
        '未设置预算': 'No budget set', '余额未设置': 'Balance not set', '请输入 CLEAR TRANSACTIONS': 'Type CLEAR TRANSACTIONS',
        '请输入 RESET APP': 'Type RESET APP', '起算日前的账单用于统计，不改变余额。': 'Older transactions remain in reports and do not change this balance.',
        '所有数据仅保存在本机。你可以稍后再添加账户、预算或导入微信账单。': 'Your data stays on this device. You can add accounts, budgets, or import a bill later.',
        '记住“交易对方 + 商品”分类规则': 'Remember this merchant + item rule', '添加小票图片': 'Add receipt image',
        '分类预算': 'Category budgets', '本月结余': 'Net this month', '月预算使用': 'Monthly budget used', '账户余额未设置': 'Balance not set',
        '界面语言': 'Language', '导入': 'Import', '查看报表 ↗': 'View reports ↗', '批量指定账户': 'Assign account', '删除选中': 'Delete selected', '取消选择': 'Cancel selection'
    };

    function currentLanguage() {
        return state.prefs && state.prefs.language === 'en';
    }

    function translateLabel(value) {
        const text = value.trim();
        const language = currentLanguage() ? 'en' : 'zh';
        return (I[language] && I[language][text]) || (currentLanguage() ? (translations[text] || text) : text);
    }

    function trText(value) {
        const text = value.trim();
        const language = currentLanguage() ? 'en' : 'zh';
        return (I[language] && I[language][text]) || (currentLanguage() ? (translations[text] || text) : text);
    }

    window.monthTransactions = function () {
        const start = monthStart();
        const end = monthEnd();
        return state.transactions.filter(function (transaction) {
            return transaction.date >= start && transaction.date < end;
        });
    };

    function updateLanguage() {
        document.documentElement.lang = currentLanguage() ? 'en' : 'zh-CN';
        if (currentLanguage()) document.title = 'Pocket Ledger';
        else document.title = '拾账';
        document.querySelectorAll('[data-key]').forEach(function (element) { element.textContent = trText(element.dataset.key); });
        document.querySelectorAll('.section-title,.eyebrow,.chart-card h3,.field label').forEach(function (element) {
            if (!element.dataset.label) element.dataset.label = element.textContent.trim();
            if (element.children.length === 0) element.textContent = translateLabel(element.dataset.label);
        });
        document.querySelectorAll('.setting-row').forEach(function (element) {
            const labelNode = Array.from(element.childNodes).find(function (node) { return node.nodeType === Node.TEXT_NODE && node.textContent.trim(); });
            if (!labelNode) return;
            if (!element.dataset.label) element.dataset.label = labelNode.textContent.trim();
            labelNode.textContent = translateLabel(element.dataset.label) + ' ';
        });
        document.querySelectorAll('button').forEach(function (button) {
            if (button.children.length === 0) {
                if (!button.dataset.label) button.dataset.label = button.textContent.trim();
                button.textContent = translateLabel(button.dataset.label);
            }
        });
        const languageValue = document.getElementById('languageValue');
        if (languageValue) languageValue.textContent = currentLanguage() ? 'English' : '中文';
    }

        window.accountCard = function (account) {
        return '<div class="account-card" data-account="' + esc(account.name) + '" onclick="openAccount(this.dataset.account)"><span>' + esc(account.name) + '</span><b>' + (account.balance == null ? (currentLanguage() ? 'Not set' : '未设置') : money(account.balance)) + '</b></div>';
    };

    window.openAccount = function (name) {
        const account = state.accounts.find(function (item) { return item.name === name; }) || null;
        const title = account ? (currentLanguage() ? 'Account balance' : '账户余额') : (currentLanguage() ? 'Add account' : '添加账户');
        show('<div class="sheet-head"><h2>' + title + '</h2><button class="close" onclick="closeModal()">×</button></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Account name' : '账户名称') + '</label><input id="aname" value="' + esc(account ? account.name : '') + '" ' + (account ? 'readonly' : '') + '></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Current balance (blank keeps unset)' : '当前余额（留空表示未设置）') + '</label><input id="abalance" type="number" step=".01" value="' + (account && account.balance != null ? account.balance : '') + '"></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Balance starts on' : '余额起算日期') + '</label><input id="adate" type="date" value="' + (account && account.openingDate ? account.openingDate : today()) + '"></div>' +
            '<p class="settings-note">' + (currentLanguage() ? 'Older transactions remain in reports and do not change this balance.' : '起算日前的账单用于统计，不改变余额。') + '</p>' +
            '<button class="save-btn" onclick="native(\'addAccount\',document.getElementById(\'aname\').value,document.getElementById(\'abalance\').value,document.getElementById(\'adate\').value);closeModal()">' + (currentLanguage() ? 'Save account' : '保存账户') + '</button>');
    };

    window.entry = function (item) {
        item = item || {};
        const editing = !!item.id;
        const categories = state.categories.map(function (category) {
            return '<option value="' + esc(category.name) + '" ' + (item.category === category.name ? 'selected' : '') + '>' + esc(category.parent ? '↳ ' + category.name : category.name) + '</option>';
        }).join('');
        const accounts = state.accounts.map(function (account) {
            return '<option value="' + esc(account.name) + '" ' + (item.account === account.name ? 'selected' : '') + '>' + esc(account.name) + '</option>';
        }).join('');
        const types = ['支出', '收入', '退款', '收入待确认', '资金往来', '账户转账'];
        const kind = item.kind || state.prefs.lastKind || '支出';
        show('<div class="sheet-head"><h2>' + (editing ? (currentLanguage() ? 'Edit' : '编辑') : (currentLanguage() ? 'Add entry' : '记一笔')) + '</h2><button class="close" onclick="closeModal()">×</button></div>' +
            '<input class="amount-input" id="amount" type="number" step=".01" inputmode="decimal" placeholder="0.00" value="' + (item.amount || '') + '">' +
            '<div class="field"><label>' + (currentLanguage() ? 'Transaction type' : '交易类型') + '</label><select id="kind">' + types.map(function (type) { return '<option value="' + type + '" ' + (kind === type ? 'selected' : '') + '>' + trText(type) + '</option>'; }).join('') + '</select></div>' +
            '<div class="field-grid"><div class="field"><label>' + (currentLanguage() ? 'Category' : '分类') + '</label><select id="category"><option value="">' + (currentLanguage() ? 'Choose' : '请选择') + '</option>' + categories + '</select></div><div class="field"><label>' + (currentLanguage() ? 'Account' : '账户') + '</label><select id="account"><option value="">' + (currentLanguage() ? 'Choose' : '请选择') + '</option>' + accounts + '</select></div></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Date' : '日期') + '</label><input id="date" type="date" value="' + (item.date || today()).slice(0, 10) + '"></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Merchant' : '交易对方') + '</label><input id="merchant" value="' + esc(item.merchant) + '"></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Item' : '商品') + '</label><input id="product" value="' + esc(item.product) + '"></div>' +
            '<div class="field"><label>' + (currentLanguage() ? 'Note' : '备注') + '</label><textarea id="note">' + esc(item.note) + '</textarea></div>' +
            '<div class="field"><label><input id="learn" type="checkbox"> ' + (currentLanguage() ? 'Remember this merchant + item rule' : '记住“交易对方 + 商品”分类规则') + '</label></div>' +
            '<div id="receiptPreview">' + (item.receiptUri ? '<img alt="Receipt" src="' + esc(item.receiptUri) + '" style="max-width:100%;max-height:140px;border-radius:12px">' : '') + '</div>' +
            '<input type="hidden" id="receiptRef" value="' + esc(item.receiptUri || '') + '"><button class="secondary-btn" onclick="native(\'chooseImage\')">＋ ' + (currentLanguage() ? 'Add receipt image' : '添加小票图片') + '</button>' +
            '<button class="save-btn" onclick="saveEntry(' + Number(item.id || 0) + ')">' + (currentLanguage() ? 'Save' : '保存') + '</button>' +
            (editing ? '<button class="secondary-btn" style="color:var(--red)" onclick="deleteCurrent(' + Number(item.id) + ')">' + (currentLanguage() ? 'Delete transaction' : '删除这笔交易') + '</button>' : '') + '</div>');
        document.getElementById('account').value = item.account || state.prefs.lastAccount || '';
    };

    window.saveEntry = function (id) {
        const old = state.transactions.find(function (transaction) { return Number(transaction.id) === Number(id); }) || {};
        const value = {
            id: id,
            amount: Number(document.getElementById('amount').value),
            kind: document.getElementById('kind').value,
            category: document.getElementById('category').value,
            account: document.getElementById('account').value,
            date: document.getElementById('date').value,
            merchant: document.getElementById('merchant').value,
            product: document.getElementById('product').value,
            note: document.getElementById('note').value,
            learnRule: document.getElementById('learn').checked,
            imported: !!old.imported,
            status: old.status && (old.status.indexOf('账户待确认') >= 0 || old.kind === '收入待确认' || (old.kind === '退款' && !old.originalId)) ? old.status : '',
            originalId: old.originalId || 0,
            direction: old.direction || '',
            wxId: old.wxId || '',
            fallbackKey: old.fallbackKey || '',
            originalWxId: old.originalWxId || '',
            flow: old.flow || '',
            fromAccount: old.fromAccount || '',
            toAccount: old.toAccount || '',
            receiptUri: document.getElementById('receiptRef').value
        };
        if (value.amount <= 0) { toast(currentLanguage() ? 'Enter an amount greater than zero' : '请输入金额', true); return; }
        native('saveTransaction', JSON.stringify(value));
    };

    window.deleteCurrent = function (id) {
        const transaction = state.transactions.find(function (item) { return Number(item.id) === Number(id); });
        if (!transaction || !confirm(currentLanguage() ? 'Delete this transaction?' : '确定删除这笔交易吗？')) return;
        lastDeleted = transaction;
        closeModal();
        native('deleteTransaction', id);
        const toastElement = document.getElementById('toast');
        toastElement.textContent = currentLanguage() ? 'Deleted · tap to undo' : '已删除 · 点击此处撤销';
        toastElement.className = 'toast show';
        toastElement.onclick = undoDelete;
    };

    window.undoDelete = function () {
        if (!lastDeleted) return;
        native('restoreTransaction', JSON.stringify(lastDeleted));
        lastDeleted = null;
        toast(currentLanguage() ? 'Deletion undone' : '已撤销删除');
    };

    window.periods = function () {
        const values = [['week', '周', 'Week'], ['month', '月', 'Month'], ['quarter', '季度', 'Quarter'], ['year', '年', 'Year'], ['custom', '自定义', 'Custom']];
        document.getElementById('periodTabs').innerHTML = values.map(function (item) {
            return '<button class="' + (period === item[0] ? 'active' : '') + '" onclick="setPeriod(\'' + item[0] + '\')">' + (currentLanguage() ? item[2] : item[1]) + '</button>';
        }).join('');
        document.getElementById('customRange').style.display = period === 'custom' ? 'block' : 'none';
    };

    function localDate(date) {
        return date.getFullYear() + '-' + String(date.getMonth() + 1).padStart(2, '0') + '-' + String(date.getDate()).padStart(2, '0');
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
            start = document.getElementById('fromDate').value || monthStart();
            end = document.getElementById('toDate').value || today();
        }
        return [start, end];
    };

    window.loadReport = function () {
        periods();
        const dates = range();
        const lastDate = new Date(dates[1] + 'T12:00:00');
        lastDate.setDate(lastDate.getDate() - 1);
        document.getElementById('reportRange').textContent = dates[0] + ' — ' + localDate(lastDate);
        native('report', dates[0], dates[1], reportDrillCategory || '');
    };

    window.categoryDrill = function (name) {
        reportDrillCategory = name;
        period = 'month';
        periodOffset = 0;
        navigate('reports');
    };

    window.renderReport = function () {
        if (!reportData) return;
        const expense = Number(reportData.expense || 0);
        const income = Number(reportData.income || 0);
        document.getElementById('reportMetrics').innerHTML = '<div class="metric"><span>' + (currentLanguage() ? 'Income' : '收入') + '</span><b>' + money(income) + '</b></div><div class="metric"><span>' + (currentLanguage() ? 'Expense' : '支出') + '</span><b>' + money(expense) + '</b></div><div class="metric"><span>' + (currentLanguage() ? 'Net' : '结余') + '</span><b>' + money(income - expense) + '</b></div><div class="metric"><span>' + (currentLanguage() ? 'Account balance' : '账户余额') + '</span><b>' + (state.accounts.some(function (item) { return item.balance != null; }) ? money(reportData.balance || 0) : (currentLanguage() ? 'Not set' : '未设置')) + '</b></div>';
        const daily = reportData.daily || [];
        const max = Math.max(1, ...daily.flatMap(function (item) { return [item.expense, item.income]; }));
        document.getElementById('trendChart').innerHTML = (reportDrillCategory ? '<div>' + esc(reportDrillCategory) + ' · ' + document.getElementById('reportRange').textContent + '</div>' : '') +
            (daily.length ? '<svg class="chart" viewBox="0 0 330 145" preserveAspectRatio="none">' + daily.map(function (item, index) { const width = Math.max(2, 240 / daily.length / 2); const x = index * 240 / daily.length; const expenseHeight = item.expense / max * 125; const incomeHeight = item.income / max * 125; return '<rect x="' + x + '" y="' + (140 - expenseHeight) + '" width="' + width + '" height="' + expenseHeight + '" fill="#d27d5a"/><rect x="' + (x + width + 1) + '" y="' + (140 - incomeHeight) + '" width="' + width + '" height="' + incomeHeight + '" fill="#66a58c"/>'; }).join('') + '</svg>' : '<div class="empty">' + (currentLanguage() ? 'No transactions in this period' : '暂无交易') + '</div>');
        document.getElementById('reportCategories').innerHTML = (reportData.categories || []).map(function (item) { return '<div class="category-row" onclick="categoryDrill(\'' + esc(item.name) + '\')"><div class="cat-icon">' + (C[item.name] || '◈') + '</div><div class="cat-name">' + esc(currentLanguage() ? (translations[item.name] || item.name) : item.name) + '</div><div class="cat-amount">' + money(item.amount) + '</div></div>'; }).join('') || '<div class="empty">' + (currentLanguage() ? 'No category spending' : '暂无分类支出') + '</div>';
    };

    window.renderCategoryBudgets = function () {
        const target = document.getElementById('categoryBudgetsHome');
        if (!target) return;
        target.innerHTML = (state.categoryBudgets || []).map(function (item) { return '<div class="category-row"><div class="cat-name">' + esc(currentLanguage() ? (translations[item.name] || item.name) : item.name) + '</div><div class="cat-amount">' + money(item.spent || 0) + ' / ' + money(item.budget) + '</div></div>'; }).join('') || '<div class="settings-note">' + (currentLanguage() ? 'Set category limits in Settings.' : '在设置中填写分类预算。') + '</div>';
    };

    window.checkBudgetAlerts = function (expense) {
        const month = today().slice(0, 7);
        const key = 'budget-alert-' + month;
        let sent = {};
        try { sent = JSON.parse(localStorage.getItem(key) || '{}'); } catch (error) {}
        const thresholds = [.8, 1];
        if (state.totalBudget) thresholds.forEach(function (threshold) { const id = 'total-' + threshold; if (expense / state.totalBudget >= threshold && !sent[id]) { native('notifyBudget', '拾账', threshold === .8 ? '月度预算已使用 80%' : '月度预算已达到 100%'); sent[id] = true; } });
        (state.categoryBudgets || []).forEach(function (budget) {
            const used = monthTransactions().filter(function (transaction) { return transaction.category === budget.name && (transaction.kind === '支出' || (transaction.kind === '退款' && transaction.originalId)); }).reduce(function (sum, transaction) { return sum + (transaction.kind === '退款' ? -Number(transaction.amount) : Number(transaction.amount)); }, 0);
            thresholds.forEach(function (threshold) { const id = 'category-' + budget.name + '-' + threshold; if (budget.budget && used / budget.budget >= threshold && !sent[id]) { native('notifyBudget', '拾账', budget.name + (threshold === .8 ? '预算已使用 80%' : '预算已达到 100%')); sent[id] = true; } });
        });
        localStorage.setItem(key, JSON.stringify(sent));
    };

    window.openCategory = function () {
        const parentOptions = state.categories.filter(function (item) { return !item.parent; }).map(function (item) { return '<option value="' + esc(item.name) + '">' + esc(item.name) + '</option>'; }).join('');
        show('<div class="sheet-head"><h2>' + (currentLanguage() ? 'Manage categories' : '分类管理') + '</h2><button class="close" onclick="closeModal()">×</button></div>' + state.categories.map(function (item) { return '<div class="category-row"><div class="cat-icon">' + (C[item.name] || '◈') + '</div><div class="cat-name">' + esc(item.parent ? '↳ ' + item.name : item.name) + '</div><div class="cat-amount">' + (item.budget ? money(item.budget) : '') + '</div></div>'; }).join('') +
            '<div class="field"><label>' + (currentLanguage() ? 'Category name' : '分类名称') + '</label><input id="newCategory"></div><div class="field"><label>' + (currentLanguage() ? 'Parent category (optional)' : '父分类（可选）') + '</label><select id="categoryParent"><option value="">' + (currentLanguage() ? 'Top-level category' : '顶级分类') + '</option>' + parentOptions + '</select></div><button class="save-btn" onclick="native(\'addCategory\',document.getElementById(\'newCategory\').value,document.getElementById(\'categoryParent\').value);closeModal()">' + (currentLanguage() ? 'Add category' : '新增分类') + '</button>');
    };

    window.openCategoryBudgets = function () {
        show('<div class="sheet-head"><h2>' + (currentLanguage() ? 'Category budgets' : '分类预算') + '</h2><button class="close" onclick="closeModal()">×</button></div>' + state.categories.map(function (category) { return '<div class="field"><label>' + esc(currentLanguage() ? (translations[category.name] || category.name) : category.name) + '</label><input data-category-budget="' + esc(category.name) + '" type="number" step=".01" value="' + (category.budget || '') + '"></div>'; }).join('') + '<button class="save-btn" onclick="document.querySelectorAll(\'[data-category-budget]\').forEach(function(input){native(\'saveCategoryBudget\',input.dataset.categoryBudget,input.value||\'0\')});closeModal()">' + (currentLanguage() ? 'Save' : '保存') + '</button>');
    };

    window.openBudget = function () {
        show('<div class="sheet-head"><h2>' + (currentLanguage() ? 'Monthly budget' : '月度预算') + '</h2><button class="close" onclick="closeModal()">×</button></div><div class="field"><label>' + (currentLanguage() ? 'Monthly total · ' : '月度总预算 · ') + today().slice(0, 7) + '</label><input class="amount-input" id="budget" type="number" step=".01" value="' + (state.totalBudget || '') + '"></div><button class="save-btn" onclick="native(\'saveBudget\',today().slice(0,7),document.getElementById(\'budget\').value||\'0\');closeModal()">' + (currentLanguage() ? 'Save budget' : '保存预算') + '</button>');
    };

    window.showPendingAccounts = function () {
        const pending = state.transactions.filter(function (item) { return (item.status || '').includes('账户待确认'); });
        if (!pending.length) { toast(currentLanguage() ? 'No transactions need an account' : '没有待确认账户的交易'); return; }
        if (!state.accounts.length) { toast(currentLanguage() ? 'Add an account first' : '请先添加账户', true); return; }
        const rows = pending.map(function (item) { return '<label class="tx"><input type="checkbox" data-account-tx="' + item.id + '"><div class="tx-info"><div class="tx-name">' + esc(item.merchant || item.type) + '</div><div class="tx-detail">' + esc(item.date) + ' · ' + money(item.amount) + '</div></div><div class="tx-right">' + esc(item.kind) + '</div></label>'; }).join('');
        const options = state.accounts.map(function (account) { return '<option value="' + esc(account.name) + '">' + esc(account.name) + '</option>'; }).join('');
        show('<div class="sheet-head"><h2>' + (currentLanguage() ? 'Assign account' : '账户待确认') + '</h2><button class="close" onclick="closeModal()">×</button></div><div class="transactions">' + rows + '</div><div class="field"><label>' + (currentLanguage() ? 'Account' : '账户') + '</label><select id="pendingAccount">' + options + '</select></div><button class="save-btn" onclick="var ids=[].slice.call(document.querySelectorAll(\'[data-account-tx]:checked\')).map(function(x){return Number(x.dataset.accountTx)});if(ids.length){native(\'assignAccounts\',JSON.stringify(ids),document.getElementById(\'pendingAccount\').value);closeModal()}else toast(\'请选择交易\',true)">' + (currentLanguage() ? 'Assign selected' : '指定账户') + '</button>');
    };

    window.showErrors = function () {
        if (!state.errors.length) { toast(currentLanguage() ? 'No import errors' : '没有导入错误'); return; }
        show('<div class="sheet-head"><h2>' + (currentLanguage() ? 'Import errors' : '导入错误') + '</h2><button class="close" onclick="closeModal()">×</button></div>' + state.errors.map(function (item) { return '<div class="field"><b>' + esc(item.message) + '</b><textarea id="err-' + item.id + '">' + esc(item.raw) + '</textarea><button class="secondary-btn" onclick="native(\'fixError\',' + item.id + ',document.getElementById(\'err-' + item.id + '\').value)">' + (currentLanguage() ? 'Fix and save' : '修正并保存') + '</button><button class="text-btn" onclick="native(\'removeError\',' + item.id + ')">' + (currentLanguage() ? 'Remove' : '移除') + '</button></div>'; }).join(''));
    };

    window.toggleLanguage = function () {
        state.prefs.language = currentLanguage() ? 'zh' : 'en';
        native('setPref', 'language', state.prefs.language);
        render();
        updateLanguage();
    };

    window.navigate = function (name) {
        if (page !== name && lastDeleted) { lastDeleted = null; document.getElementById('toast').className = 'toast'; }
        page = name;
        document.querySelectorAll('.screen').forEach(function (screen) { screen.classList.toggle('active', screen.id === name); });
        document.querySelectorAll('.nav [data-page]').forEach(function (button) { button.classList.toggle('active', button.dataset.page === name); });
        render();
        if (name === 'reports') loadReport();
        updateLanguage();
    };

    window.nativeResult = function (method, value) {
        if (method === 'categorySummary') {
            try { state.categoryBudgets = (JSON.parse(value).categories || []).filter(function (item) { return item.budget > 0; }); } catch (error) {}
            renderCategoryBudgets();
            return;
        }
        if (method === 'snapshot') {
            try { state = JSON.parse(value); } catch (error) {}
            if (!state.prefs) state.prefs = { language: 'zh' };
            updateLanguage();
            render();
            if (state.prefs.onboarded === '0') welcome();
            if (window.Ledger) Ledger.categorySummary(today().slice(0, 7));
            updateReceiptRetention();
            return;
        }
        if (method === 'report') {
            try { reportData = JSON.parse(value); } catch (error) {}
            renderReport();
            return;
        }
        if (method === 'imported') {
            closeModal();
            let result = {};
            try { result = JSON.parse(value); } catch (error) {}
            toast(currentLanguage() ? 'Imported ' + (result.added || 0) + ' · duplicates ' + (result.duplicates || 0) + ' · errors ' + (result.errors || 0) : '新增 ' + (result.added || 0) + ' · 重复 ' + (result.duplicates || 0) + ' · 异常 ' + (result.errors || 0));
            if (window.Ledger) Ledger.refresh();
            return;
        }
        if (method === 'errorRow') {
            showErrorRow(value);
            return;
        }
        if (method === 'image') {
            document.getElementById('receiptRef').value = value;
            document.getElementById('receiptPreview').innerHTML = '<img alt="Receipt" src="https://appassets.androidplatform.net/receipt/' + encodeURIComponent(value) + '" style="max-width:100%;max-height:140px;border-radius:12px">';
            updateReceiptRetention();
            return;
        }
        if (method === 'editTransaction') {
            try { entry(JSON.parse(value)); } catch (error) { toast(currentLanguage() ? 'Cannot load transaction' : '无法打开交易', true); }
            return;
        }
        if (method === 'errorDetails') {
            showErrorRow(value);
            return;
        }
        const old = window._pocketLedgerOriginalResult;
        if (old) old(method, value);
        updateLanguage();
    };

    function updateReceiptRetention() {
        if (!window.Ledger || typeof Ledger.keepReceipts !== 'function') return;
        const retained = state.transactions.map(function (item) { return item.receiptUri; }).filter(Boolean);
        if (typeof lastDeleted === 'object' && lastDeleted && lastDeleted.receiptUri) retained.push(lastDeleted.receiptUri);
        const selected = document.getElementById('receiptRef');
        if (selected && selected.value) retained.push(selected.value);
        Ledger.keepReceipts(JSON.stringify(retained));
    }

    window.showErrorRow = function (raw) {
        let value;
        try { value = JSON.parse(raw); } catch (error) { toast('导入行内容无效', true); return; }
        const en = currentLanguage();
        const descriptions = {date: en ? 'Date is invalid' : '日期无效', amount: en ? 'Amount is missing or invalid' : '金额缺失或无效', kind: en ? 'Transaction type is not recognized' : '交易类型无法识别', format: en ? 'Row is malformed' : '账单行格式无效'};
        const categories = state.categories.map(function (item) { return '<option value="' + esc(item.name) + '">' + esc(item.name) + '</option>'; }).join('');
        const accounts = state.accounts.map(function (item) { return '<option value="' + esc(item.name) + '">' + esc(item.name) + '</option>'; }).join('');
        const kinds = ['支出','收入','收入待确认','退款','资金往来','账户转账'];
        show('<div class="sheet-head"><h2>' + (en ? 'Fix imported row' : '修正导入行') + '</h2><button class="close" onclick="closeModal()">×</button></div><p class="settings-note">' + (descriptions[value.error] || descriptions.format) + '</p><div class="field"><label>' + (en ? 'Date' : '交易时间') + '</label><input id="fix-date" type="datetime-local" value="' + esc((value.date || '').replace(' ', 'T').slice(0,16)) + '"></div><div class="field"><label>' + (en ? 'Amount' : '金额（元）') + '</label><input id="fix-amount" inputmode="decimal" type="number" step=".01" value="' + esc(value.amount || '') + '"></div><div class="field"><label>' + (en ? 'Transaction type' : '收支类型') + '</label><select id="fix-kind">' + kinds.map(function (kind) { return '<option value="' + kind + '" ' + (value.kind === kind ? 'selected' : '') + '>' + trText(kind) + '</option>'; }).join('') + '</select></div><div class="field"><label>' + (en ? 'Category' : '分类') + '</label><select id="fix-category"><option value="">' + (en ? 'Choose' : '待确认') + '</option>' + categories + '</select></div><div class="field"><label>' + (en ? 'Account' : '账户') + '</label><select id="fix-account"><option value="">' + (en ? 'To confirm' : '账户待确认') + '</option>' + accounts + '</select></div><button class="save-btn" onclick="saveErrorRow()">' + (en ? 'Save corrected row' : '修正并保存') + '</button>');
        document.getElementById('fix-date').value = (value.date || '').replace(' ', 'T').slice(0,16);
        document.getElementById('fix-category').value = value.category || '';
        document.getElementById('fix-account').value = value.account || '';
        window.pendingErrorRow = value;
    };

    window.saveErrorRow = function () {
        if (!window.pendingErrorRow) return;
        const row = window.pendingErrorRow;
        const enteredDate = document.getElementById('fix-date').value;
        row.date = enteredDate.length === 10 ? enteredDate + 'T00:00:00' : enteredDate.replace('T', ' ') + ':00';
        row.amount = document.getElementById('fix-amount').value;
        row.kind = document.getElementById('fix-kind').value;
        row.category = document.getElementById('fix-category').value;
        row.account = document.getElementById('fix-account').value;
        delete row.error;
        native('fixError', Number(row.errorId || 0), JSON.stringify(row));
        window.pendingErrorRow = null;
        closeModal();
    };

    document.addEventListener('DOMContentLoaded', function () {
        updateLanguage();
        if (window.Ledger) Ledger.ready();
    });
})();
