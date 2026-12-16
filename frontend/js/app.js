const API = "/api/medicines";
const EXPIRY_DAYS = 30;

const els = {
    tbody: document.getElementById("medicineTableBody"),
    empty: document.getElementById("emptyState"),
    search: document.getElementById("searchInput"),
    filter: document.getElementById("filterSelect"),
    modal: document.getElementById("modal"),
    form: document.getElementById("medicineForm"),
    modalTitle: document.getElementById("modalTitle"),
    formError: document.getElementById("formError"),
    toast: document.getElementById("toast"),
    addBtn: document.getElementById("addBtn"),
    cancelBtn: document.getElementById("cancelBtn"),
    cardTotal: document.getElementById("cardTotal"),
    cardUnits: document.getElementById("cardUnits"),
    cardValue: document.getElementById("cardValue"),
    cardLowStock: document.getElementById("cardLowStock"),
    cardExpiring: document.getElementById("cardExpiring")
};

let medicines = [];
let toastTimer;

function isLowStock(medicine) {
    return Number(medicine.quantity) <= Number(medicine.reorderLevel);
}

function isExpiringSoon(medicine) {
    const expiry = new Date(medicine.expiryDate);
    const cutoff = new Date();
    cutoff.setHours(0, 0, 0, 0);
    cutoff.setDate(cutoff.getDate() + EXPIRY_DAYS);
    expiry.setHours(0, 0, 0, 0);
    return expiry <= cutoff;
}

function formatCurrency(value) {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR"
    }).format(Number(value || 0));
}

function formatDate(value) {
    return new Date(value).toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric"
    });
}

function showToast(message) {
    els.toast.textContent = message;
    els.toast.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => els.toast.classList.add("hidden"), 2400);
}

async function request(path = "", options = {}) {
    const response = await fetch(`${API}${path}`, {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    });
    if (response.status === 204) {
        return null;
    }
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        throw new Error(data.message || "Request failed");
    }
    return data;
}

function applyFilters(list) {
    const query = els.search.value.trim().toLowerCase();
    const filter = els.filter.value;

    return list.filter((medicine) => {
        const haystack = [medicine.name, medicine.manufacturer, medicine.category, medicine.batchNumber]
            .join(" ")
            .toLowerCase();
        const matchesQuery = !query || haystack.includes(query);
        const low = isLowStock(medicine);
        const expiring = isExpiringSoon(medicine);

        if (filter === "low") {
            return matchesQuery && low;
        }
        if (filter === "expiry") {
            return matchesQuery && expiring;
        }
        if (filter === "alerts") {
            return matchesQuery && (low || expiring);
        }
        return matchesQuery;
    });
}

function renderTable() {
    const rows = applyFilters(medicines);
    els.tbody.innerHTML = "";
    els.empty.classList.toggle("hidden", rows.length > 0);

    rows.forEach((medicine) => {
        const low = isLowStock(medicine);
        const expiring = isExpiringSoon(medicine);
        const tr = document.createElement("tr");
        if (low || expiring) {
            tr.classList.add("row-alert");
        }

        const alerts = [];
        if (low) {
            alerts.push('<span class="badge">Low stock</span>');
        }
        if (expiring) {
            alerts.push('<span class="badge">Expires in 30 days</span>');
        }

        tr.innerHTML = `
            <td>
                <span class="medicine-name">${escapeHtml(medicine.name)}</span>
                <span class="sub">${escapeHtml(medicine.manufacturer)}</span>
            </td>
            <td>${escapeHtml(medicine.category)}</td>
            <td>${escapeHtml(medicine.batchNumber)}</td>
            <td>${medicine.quantity} <span class="sub">Reorder at ${medicine.reorderLevel}</span></td>
            <td>${formatCurrency(medicine.unitPrice)}</td>
            <td>${formatDate(medicine.expiryDate)}</td>
            <td>${alerts.join("") || "—"}</td>
            <td>
                <div class="actions">
                    <button class="btn ghost" data-edit="${medicine.id}" type="button">Edit</button>
                    <button class="btn danger" data-delete="${medicine.id}" type="button">Delete</button>
                </div>
            </td>
        `;
        els.tbody.appendChild(tr);
    });
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}

async function loadSummary() {
    const summary = await request("/summary");
    els.cardTotal.textContent = summary.totalMedicines;
    els.cardUnits.textContent = summary.totalUnits;
    els.cardValue.textContent = formatCurrency(summary.inventoryValue);
    els.cardLowStock.textContent = summary.lowStockCount;
    els.cardExpiring.textContent = summary.expiringSoonCount;
}

async function loadMedicines() {
    medicines = await request();
    renderTable();
    await loadSummary();
}

function openModal(medicine) {
    els.form.reset();
    els.formError.classList.add("hidden");
    els.modalTitle.textContent = medicine ? "Edit Medicine" : "Add Medicine";
    document.getElementById("medicineId").value = medicine ? medicine.id : "";
    if (medicine) {
        document.getElementById("name").value = medicine.name;
        document.getElementById("manufacturer").value = medicine.manufacturer;
        document.getElementById("category").value = medicine.category;
        document.getElementById("batchNumber").value = medicine.batchNumber;
        document.getElementById("quantity").value = medicine.quantity;
        document.getElementById("unitPrice").value = medicine.unitPrice;
        document.getElementById("expiryDate").value = medicine.expiryDate;
        document.getElementById("reorderLevel").value = medicine.reorderLevel;
    }
    els.modal.classList.remove("hidden");
}

function closeModal() {
    els.modal.classList.add("hidden");
}

function readForm() {
    return {
        name: document.getElementById("name").value.trim(),
        manufacturer: document.getElementById("manufacturer").value.trim(),
        category: document.getElementById("category").value.trim(),
        batchNumber: document.getElementById("batchNumber").value.trim(),
        quantity: Number(document.getElementById("quantity").value),
        unitPrice: Number(document.getElementById("unitPrice").value),
        expiryDate: document.getElementById("expiryDate").value,
        reorderLevel: Number(document.getElementById("reorderLevel").value)
    };
}

els.addBtn.addEventListener("click", () => openModal(null));
els.cancelBtn.addEventListener("click", closeModal);
els.modal.addEventListener("click", (event) => {
    if (event.target === els.modal) {
        closeModal();
    }
});
els.search.addEventListener("input", renderTable);
els.filter.addEventListener("change", renderTable);

els.tbody.addEventListener("click", async (event) => {
    const editId = event.target.dataset.edit;
    const deleteId = event.target.dataset.delete;
    if (editId) {
        const medicine = medicines.find((item) => String(item.id) === String(editId));
        openModal(medicine);
    }
    if (deleteId) {
        const medicine = medicines.find((item) => String(item.id) === String(deleteId));
        if (!confirm(`Delete ${medicine.name}?`)) {
            return;
        }
        await request(`/${deleteId}`, { method: "DELETE" });
        showToast("Medicine deleted");
        await loadMedicines();
    }
});

els.form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const id = document.getElementById("medicineId").value;
    const payload = readForm();
    try {
        if (id) {
            await request(`/${id}`, { method: "PUT", body: JSON.stringify(payload) });
            showToast("Medicine updated");
        } else {
            await request("", { method: "POST", body: JSON.stringify(payload) });
            showToast("Medicine added");
        }
        closeModal();
        await loadMedicines();
    } catch (error) {
        els.formError.textContent = error.message;
        els.formError.classList.remove("hidden");
    }
});

loadMedicines().catch((error) => {
    els.empty.textContent = `Unable to load inventory. Start the Spring Boot app and open http://localhost:8080 — ${error.message}`;
    els.empty.classList.remove("hidden");
});
