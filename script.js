
async function loadData() {
    try {
        const response = await fetch("/api/report");
        const data = await response.json();

        document.getElementById("income").innerText = "₹" + data.income;
        document.getElementById("expenses").innerText = "₹" + data.totalExpenses;
        document.getElementById("savings").innerText = "₹" + data.savings;
        document.getElementById("percentage").innerText =
            data.percentage.toFixed(2) + "%";

        const list = document.getElementById("expenseList");
        list.innerHTML = "";

        data.expenses.forEach(expense => {
            const row = document.createElement("tr");

            const categoryCell = document.createElement("td");
            categoryCell.textContent = expense.category;

            const amountCell = document.createElement("td");
            amountCell.textContent = "₹" + expense.amount;

            row.appendChild(categoryCell);
            row.appendChild(amountCell);
            list.appendChild(row);
        });

    } catch (error) {
        document.getElementById("message").innerText =
            "Unable to connect to Java server.";
    }
}

async function addExpense() {
    const category = document.getElementById("category").value;
    const amount = document.getElementById("amount").value;

    if (!category.trim() || !amount || Number(amount) <= 0) {
        alert("Enter valid expense details!");
        return;
    }

    const body = new URLSearchParams();
    body.append("category", category);
    body.append("amount", amount);

    try {
        const response = await fetch("/api/expense", {
            method: "POST",
            body: body
        });

        const result = await response.json();

        if (!response.ok || result.error) {
            throw new Error("Invalid expense");
        }

        document.getElementById("category").value = "";
        document.getElementById("amount").value = "";

        document.getElementById("message").innerText =
            "Expense added successfully!";

        loadData();

    } catch (error) {
        document.getElementById("message").innerText =
            "Unable to add expense.";
    }
}

loadData();
