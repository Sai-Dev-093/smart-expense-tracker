
// ==========================================
// PART 1: SELECT ELEMENTS AND API CONFIGURATION
// ==========================================

// Select Elements

const title = document.getElementById("title");
const amount = document.getElementById("amount");
const category = document.getElementById("category");
const type = document.getElementById("type");
const date = document.getElementById("date");
const submit = document.getElementById("submit");
const expenseForm = document.getElementById("expenseForm");
const transactionBody = document.getElementById("transactionBody");
const search = document.getElementById("search");
const filter = document.getElementById("filter");

const balanceElement = document.getElementById("box1");
const incomeElement = document.getElementById("box2");
const expenseElement = document.getElementById("box3");
const transactionElement = document.getElementById("box4");

// Sidebar

const sidebar = document.getElementById("left");
const sidebarToggle = document.getElementById("sidebarToggle");
const sidebarOverlay = document.getElementById("sidebarOverlay");
const menuItems = document.querySelectorAll(".menuItem");

function closeMobileSidebar() {
    if (sidebar) sidebar.classList.remove("mobileOpen");
    if (sidebarOverlay) sidebarOverlay.classList.remove("show");
    if (sidebarToggle) sidebarToggle.setAttribute("aria-expanded", "false");
}

function openMobileSidebar() {
    if (sidebar) sidebar.classList.add("mobileOpen");
    if (sidebarOverlay) sidebarOverlay.classList.add("show");
    if (sidebarToggle) sidebarToggle.setAttribute("aria-expanded", "true");
}

const dashboardSection = document.getElementById("dashboardSection");
const categoriesSection = document.getElementById("categoriesSection");
const budgetSection = document.getElementById("budgetSection");
const transactionSection = document.getElementById("transactionSection");

const darkModeMenu = document.getElementById("darkModeMenu");

// Dropdowns

const notificationBtn = document.getElementById("notificationBtn");
const notificationDropdown = document.getElementById("notificationDropdown");

const profileBtn = document.getElementById("profileBtn");
const profileDropdown = document.getElementById("profileDropdown");
const logoutBtn = document.getElementById("logoutBtn");

// Budget

const budgetInput = document.getElementById("budgetInput");
const saveBudget = document.getElementById("saveBudget");

// Toast

const toast = document.getElementById("toast");

// ==========================================
// BACKEND API CONFIGURATION
// ==========================================

const API_BASE_URL = "https://smart-expense-tracker-production-133daf8a.up.railway.app/api/transactions";

function getAuthHeaders() {

    const token = sessionStorage.getItem("token");

    if (!token) {
        throw new Error("Your login session has expired. Please log in again.");
    }

    return {
        "Content-Type": "application/json",
        "Authorization": `Bearer ${token}`
    };
}

// Transactions are loaded from Spring Boot (MySQL), not localStorage.

let transactions = [];

// ==========================================
// FETCH TRANSACTIONS FROM SPRING BOOT
// ==========================================

async function fetchTransactions() {

    try {

        const response = await fetch(API_BASE_URL, {
            method: "GET",
            headers: getAuthHeaders()
        });

        if (response.status === 401 || response.status === 403) {

            sessionStorage.removeItem("token");

            showToast("Session expired. Please log in again.");

            window.location.href = "login.html";

            return;
        }

        if (!response.ok) {
            throw new Error(
                `Could not load transactions (HTTP ${response.status}).`
            );
        }

        const data = await response.json();

        transactions = Array.isArray(data) ? data : [];

        applyFilters();
        updateDashboard();
        updateBudgetPage();

        console.log("Transactions loaded from backend:", transactions);

    } catch (error) {

        console.error("Fetch Error:", error);

        showToast(error.message || "Unable to load transactions.");

    }
}

// Budget remains in localStorage

let budget = Number(
    localStorage.getItem("budget")
) || 0;

let editIndex = -1;

// ==========================================
// TOAST MESSAGE
// ==========================================

function showToast(message) {

    toast.textContent = message;

    toast.classList.add("show");

    setTimeout(() => {
        toast.classList.remove("show");
    }, 2500);

}

// ==========================================
// BACKEND ERROR MESSAGE
// ==========================================

async function getApiErrorMessage(response, fallbackMessage) {

    try {

        const body = await response.json();

        return body.message || body.error || fallbackMessage;

    } catch (error) {

        return fallbackMessage;

    }

}

// ==========================================
// DISPLAY TRANSACTIONS
// ==========================================

function displayTransactions(list = transactions) {

    transactionBody.innerHTML = "";

    if (list.length === 0) {

        transactionBody.innerHTML = `
            <tr>
                <td colspan="7" style="text-align:center;padding:25px;">
                    No Transactions Found
                </td>
            </tr>
        `;

        return;
    }

    for (let i = 0; i < list.length; i++) {

        const originalIndex = transactions.indexOf(list[i]);

        transactionBody.innerHTML += `
            <tr>
                <td>${i + 1}</td>

                <td>${list[i].title}</td>

                <td>
                    ₹${Number(list[i].amount).toLocaleString("en-IN")}
                </td>

                <td>${list[i].category}</td>

                <td>${list[i].type}</td>

                <td>${list[i].date}</td>

                <td>
                    <button class="editBtn"
                        onclick="editTransaction(${originalIndex})">
                        ✏️ Edit
                    </button>

                    <button class="deleteBtn"
                        onclick="deleteTransaction(${originalIndex})">
                        🗑 Delete
                    </button>
                </td>
            </tr>
        `;

    }

}

// ==========================================
// PART 2: DASHBOARD CALCULATIONS
// ==========================================

function updateDashboard() {

    let totalIncome = 0;
    let totalExpense = 0;

    for (let i = 0; i < transactions.length; i++) {

        if (transactions[i].type === "Income") {

            totalIncome += Number(transactions[i].amount);

        } else {

            totalExpense += Number(transactions[i].amount);

        }

    }

    const totalBalance = totalIncome - totalExpense;

    balanceElement.textContent =
        `₹${totalBalance.toLocaleString("en-IN")}`;

    incomeElement.textContent =
        `₹${totalIncome.toLocaleString("en-IN")}`;

    expenseElement.textContent =
        `₹${totalExpense.toLocaleString("en-IN")}`;

    transactionElement.textContent = transactions.length;

    updateCategoryOverview();
    updateTopCategories();
    updateBudget();

}

// ==========================================
// SEARCH AND FILTER
// ==========================================

function applyFilters() {

    const keyword = search.value.trim().toLowerCase();
    const selected = filter.value;

    const filteredTransactions = [];

    for (let i = 0; i < transactions.length; i++) {

        const transaction = transactions[i];

        const searchMatch =
            transaction.title.toLowerCase().includes(keyword) ||
            transaction.category.toLowerCase().includes(keyword) ||
            transaction.type.toLowerCase().includes(keyword) ||
            transaction.amount.toString().includes(keyword) ||
            transaction.date.includes(keyword);

        const filterMatch =
            selected === "All" ||
            transaction.type === selected ||
            transaction.category === selected;

        if (searchMatch && filterMatch) {

            filteredTransactions.push(transaction);

        }

    }

    displayTransactions(filteredTransactions);

}

// ==========================================
// SEARCH EVENT
// ==========================================

search.addEventListener("input", applyFilters);

// ==========================================
// FILTER EVENT
// ==========================================

filter.addEventListener("change", applyFilters);

// ==========================================
// SIDEBAR NAVIGATION
// ==========================================

menuItems.forEach(function(item) {

    item.addEventListener("click", function() {

        menuItems.forEach(function(menu) {

            menu.classList.remove("active");

        });

        item.classList.add("active");

        const section = item.dataset.section;

        if (section === "dashboard") {

            dashboardSection.style.display = "block";
            categoriesSection.style.display = "none";
            budgetSection.style.display = "none";

        }

        if (section === "transactions") {

            dashboardSection.style.display = "block";
            categoriesSection.style.display = "none";
            budgetSection.style.display = "none";

            setTimeout(function() {

                transactionSection.scrollIntoView({
                    behavior: "smooth"
                });

            }, 50);

        }

        if (section === "categories") {

            dashboardSection.style.display = "none";
            categoriesSection.style.display = "block";
            budgetSection.style.display = "none";

        }

        if (section === "budget") {

            dashboardSection.style.display = "none";
            categoriesSection.style.display = "none";
            budgetSection.style.display = "block";

            updateBudgetPage();

        }

        // Close the drawer after any navigation choice on mobile.
        if (window.innerWidth <= 700) {
            closeMobileSidebar();
        }

    });

});

// ==========================================
// SIDEBAR COLLAPSE / MOBILE MENU
// ==========================================

sidebarToggle.addEventListener("click", function(event) {
    event.stopPropagation();

    if (window.innerWidth <= 700) {
        const isOpen = sidebar.classList.contains("mobileOpen");
        if (isOpen) {
            closeMobileSidebar();
        } else {
            openMobileSidebar();
        }
    } else {
        sidebar.classList.toggle("collapsed");
    }
});

// Close drawer when the backdrop is tapped.
if (sidebarOverlay) {
    sidebarOverlay.addEventListener("click", closeMobileSidebar);
}

// Close drawer with Escape.
document.addEventListener("keydown", function(event) {
    if (event.key === "Escape") closeMobileSidebar();
});

// If the screen becomes desktop-sized, clear mobile drawer state.
window.addEventListener("resize", function() {
    if (window.innerWidth > 700) closeMobileSidebar();
});

// ==========================================
// DARK MODE
// ==========================================

darkModeMenu.addEventListener("click", function() {

    document.body.classList.toggle("dark");

    const darkMode =
        document.body.classList.contains("dark");

    localStorage.setItem("darkMode", darkMode);

    showToast(
        darkMode
            ? "Dark mode enabled"
            : "Light mode enabled"
    );

});

if (localStorage.getItem("darkMode") === "true") {

    document.body.classList.add("dark");

}

// ==========================================
// PART 3: ADD / UPDATE TRANSACTION
// ==========================================

expenseForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    // Validate title
    if (title.value.trim() === "") {

        showToast("Please enter a title.");
        title.focus();
        return;

    }

    // Validate amount
    if (amount.value === "" || Number(amount.value) <= 0) {

        showToast("Amount must be greater than 0.");
        amount.focus();
        return;

    }

    // Validate date
    if (date.value === "") {

        showToast("Please select a date.");
        date.focus();
        return;

    }

    // Prepare transaction data
    const transaction = {

        title: title.value.trim(),
        amount: Number(amount.value),
        category: category.value,
        type: type.value,
        date: date.value

    };

    try {

        let response;

        // ADD NEW TRANSACTION
        if (editIndex === -1) {

            response = await fetch(API_BASE_URL, {

                method: "POST",
                headers: getAuthHeaders(),
                body: JSON.stringify(transaction)

            });

        }

        // UPDATE EXISTING TRANSACTION
        else {

            const existingTransaction = transactions[editIndex];

            if (!existingTransaction || !existingTransaction.id) {

                throw new Error("Transaction ID not found.");

            }

            response = await fetch(
                `${API_BASE_URL}/${existingTransaction.id}`,
                {

                    method: "PUT",
                    headers: getAuthHeaders(),
                    body: JSON.stringify(transaction)

                }
            );

        }

        // Check response
        if (!response.ok) {

            const errorMessage = await getApiErrorMessage(
                response,
                "Unable to save transaction."
            );

            throw new Error(errorMessage);

        }

        // Reset editing state
        editIndex = -1;

        submit.textContent = "Add Transaction";

        // Reset form
        expenseForm.reset();

        // Reset search and filter
        search.value = "";
        filter.value = "All";

        // Reload transactions from backend
        await fetchTransactions();

        showToast("Transaction saved successfully!");

        title.focus();

    } catch (error) {

        console.error("Transaction Error:", error);

        showToast(error.message);

    }

});

// ==========================================
// EDIT TRANSACTION
// ==========================================

function editTransaction(index) {

    const transaction = transactions[index];

    if (!transaction) {

        showToast("Transaction not found.");
        return;

    }

    editIndex = index;

    title.value = transaction.title;
    amount.value = transaction.amount;
    category.value = transaction.category;
    type.value = transaction.type;
    date.value = transaction.date;

    submit.textContent = "Update Transaction";

    dashboardSection.scrollIntoView({

        behavior: "smooth"

    });

    title.focus();

}

// ==========================================
// DELETE TRANSACTION
// ==========================================

async function deleteTransaction(index) {

    const transaction = transactions[index];

    if (!transaction || !transaction.id) {

        showToast("Transaction not found.");
        return;

    }

    const confirmed = confirm(
        "Are you sure you want to delete this transaction?"
    );

    if (!confirmed) {

        return;

    }

    try {

        const response = await fetch(
            `${API_BASE_URL}/${transaction.id}`,
            {

                method: "DELETE",
                headers: getAuthHeaders()

            }
        );

        if (!response.ok) {

            const errorMessage = await getApiErrorMessage(
                response,
                "Unable to delete transaction."
            );

            throw new Error(errorMessage);

        }

        // Clear edit mode if this transaction was being edited
        if (editIndex === index) {

            editIndex = -1;

            expenseForm.reset();

            submit.textContent = "Add Transaction";

        }

        // Reload updated list
        await fetchTransactions();

        showToast("Transaction deleted successfully!");

    } catch (error) {

        console.error("Delete Error:", error);

        showToast(error.message);

    }

}

// ==========================================
// PART 4: NOTIFICATION DROPDOWN
// ==========================================

notificationBtn.addEventListener("click", function(event) {

    event.stopPropagation();

    notificationDropdown.classList.toggle("show");

    profileDropdown.classList.remove("show");

});

// ==========================================
// PROFILE DROPDOWN
// ==========================================

profileBtn.addEventListener("click", function(event) {

    event.stopPropagation();

    profileDropdown.classList.toggle("show");

    notificationDropdown.classList.remove("show");

});

// ==========================================
// CLOSE DROPDOWNS
// ==========================================

document.addEventListener("click", function() {

    notificationDropdown.classList.remove("show");

    profileDropdown.classList.remove("show");

});

// ==========================================
// PROFILE
// ==========================================

document.getElementById("profileOption").addEventListener(
    "click",
    function() {

        showToast("Profile page coming later.");

    }
);

// ==========================================
// SETTINGS
// ==========================================

document.getElementById("settingsOption").addEventListener(
    "click",
    function() {

        showToast("Settings page coming later.");

    }
);

// ==========================================
// LOGOUT
// ==========================================

logoutBtn.addEventListener("click", function() {

    const confirmed = confirm(
        "Are you sure you want to logout?"
    );

    if (!confirmed) {

        return;

    }

    // Remove authentication token
    sessionStorage.removeItem("token");

    // Clear current transaction data from memory
    transactions = [];

    editIndex = -1;

    // Reset form
    expenseForm.reset();

    submit.textContent = "Add Transaction";

    // Reset dashboard
    applyFilters();

    updateDashboard();

    showToast("Logged out successfully.");

    // Redirect to login page
    setTimeout(function() {

        window.location.href = "login.html";

    }, 1000);

});

// ==========================================
// GREETING
// ==========================================

function updateGreeting() {

    const hour = new Date().getHours();

    let message;

    if (hour < 12) {

        message =
            "Good Morning! Manage your money wisely.";

    } else if (hour < 18) {

        message =
            "Good Afternoon! Keep tracking your expenses.";

    } else {

        message =
            "Good Evening! Review your spending today.";

    }

    document.getElementById("greeting").textContent = message;

}

// ==========================================
// PART 5: CATEGORY OVERVIEW
// ==========================================



function updateCategoryOverview() {

    const totals = {
        Food: 0,
        Transport: 0,
        Shopping: 0,
        Bills: 0,
        Entertainment: 0
    };

    let totalExpense = 0;

    // Calculate category-wise expenses
    for (const transaction of transactions) {

        const transactionType = String(transaction.type)
            .trim()
            .toLowerCase();

        if (transactionType !== "expense") {
            continue;
        }

        const transactionAmount = Number(transaction.amount) || 0;

        totalExpense += transactionAmount;

        // Match category without case sensitivity
        const categoryKey = Object.keys(totals).find(
            key => key.toLowerCase() ===
                String(transaction.category).trim().toLowerCase()
        );

        if (categoryKey) {
            totals[categoryKey] += transactionAmount;
        }
    }

    // Display category totals
    document.getElementById("foodTotal").textContent =
        `₹${totals.Food.toLocaleString("en-IN")}`;

    document.getElementById("transportTotal").textContent =
        `₹${totals.Transport.toLocaleString("en-IN")}`;

    document.getElementById("shoppingTotal").textContent =
        `₹${totals.Shopping.toLocaleString("en-IN")}`;

    document.getElementById("billsTotal").textContent =
        `₹${totals.Bills.toLocaleString("en-IN")}`;

    document.getElementById("entertainmentTotal").textContent =
        `₹${totals.Entertainment.toLocaleString("en-IN")}`;

    // Calculate monthly budget usage
    const overviewCircle =
        document.getElementById("overviewCircle");

    const percentage = budget > 0
        ? Math.round((totalExpense / budget) * 100)
        : 0;

    document.getElementById("expensePercentage").textContent =
        `${percentage}%`;

    // Draw circle
    const circlePercentage = Math.min(percentage, 100);
    const angle = circlePercentage * 3.6;

    overviewCircle.style.background =
        `conic-gradient(
            #2563eb 0deg ${angle}deg,
            #e5e7eb ${angle}deg 360deg
        )`;
}




// ==========================================
// TOP CATEGORIES
// ==========================================

function updateTopCategories() {

    const topContainer =
        document.getElementById("topCategories");

    if (!topContainer) return;

    const categoryTotals = {};

    transactions.forEach(function(transaction) {

        if (transaction.type.toLowerCase() !== "expense") return;

        const name = transaction.category;

        categoryTotals[name] =
            (categoryTotals[name] || 0) + Number(transaction.amount);

    });

    const sortedCategories = Object.entries(categoryTotals)
        .sort(function(a, b) {

            return b[1] - a[1];

        })
        .slice(0, 5);

    topContainer.innerHTML = "";

    sortedCategories.forEach(function([name, total]) {

        const item = document.createElement("div");

        item.className = "top-category-item";

        item.innerHTML = `
            <span>${name}</span>
            <strong>₹${total.toFixed(2)}</strong>
        `;

        topContainer.appendChild(item);

    });

    if (sortedCategories.length === 0) {

        topContainer.innerHTML = "<p>No expense data available.</p>";

    }

}

// ==========================================
// SAVE BUDGET
// ==========================================

saveBudget.addEventListener("click", function() {

    const newBudget = Number(budgetInput.value);

    if (!newBudget || newBudget <= 0) {

        showToast("Please enter a valid budget.");
        return;

    }

    budget = newBudget;

    localStorage.setItem("budget", budget);

    updateBudget();

    updateBudgetPage();

    showToast("Budget saved successfully!");

});

// ==========================================
// UPDATE BUDGET
// ==========================================


function updateBudget() {

    const totalExpense = transactions
        .filter(function(transaction) {
            return transaction.type.toLowerCase() === "expense";
        })
        .reduce(function(total, transaction) {
            return total + Number(transaction.amount);
        }, 0);

    const remaining = budget - totalExpense;

    const budgetValue = document.getElementById("budgetAmount");
    const spentValue = document.getElementById("budgetSpent");
    const remainingValue = document.getElementById("budgetRemaining");

    if (budgetValue) {
        budgetValue.textContent = `₹${budget.toLocaleString("en-IN")}`;
    }

    if (spentValue) {
        spentValue.textContent = `₹${totalExpense.toLocaleString("en-IN")}`;
    }

    if (remainingValue) {
        remainingValue.textContent = `₹${remaining.toLocaleString("en-IN")}`;
    }

    const progressBar = document.getElementById("budgetProgress");

    if (progressBar) {
        const percentage = budget > 0
            ? Math.min((totalExpense / budget) * 100, 100)
            : 0;

        progressBar.style.width = percentage + "%";
    }

}


// ==========================================
// UPDATE BUDGET PAGE
// ==========================================

function updateBudgetPage() {

    const totalExpense = transactions
        .filter(function(transaction) {
            return transaction.type.toLowerCase() === "expense";
        })
        .reduce(function(total, transaction) {
            return total + Number(transaction.amount);
        }, 0);

    const remaining = budget - totalExpense;

    const pageBudget = document.getElementById("budgetPageAmount");
    const pageSpent = document.getElementById("budgetPageSpent");
    const pageRemaining = document.getElementById("budgetPageRemaining");

    if (pageBudget) {
        pageBudget.textContent = `₹${budget.toLocaleString("en-IN")}`;
    }

    if (pageSpent) {
        pageSpent.textContent = `₹${totalExpense.toLocaleString("en-IN")}`;
    }

    if (pageRemaining) {
        pageRemaining.textContent = `₹${remaining.toLocaleString("en-IN")}`;
    }

}


// ==========================================
// INITIAL PAGE LOADING
// ==========================================

updateGreeting();

updateBudget();

updateBudgetPage();

// Load transactions from Spring Boot backend
fetchTransactions();

// Make functions accessible to inline HTML onclick
window.editTransaction = editTransaction;
window.deleteTransaction = deleteTransaction;
