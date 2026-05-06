let token = "";
let role = "";
let page = 0;
const size = 5;

const loginCard = document.getElementById("loginCard");
const dashboard = document.getElementById("dashboard");
const roleBadge = document.getElementById("roleBadge");
const employeeForm = document.getElementById("employeeForm");

const api = async (url, options = {}) => {
    const headers = options.headers || {};
    if (token) headers.Authorization = `Bearer ${token}`;
    if (!headers["Content-Type"] && options.body) headers["Content-Type"] = "application/json";
    const res = await fetch(url, { ...options, headers });
    if (!res.ok) throw new Error(await res.text());
    if (res.status === 204) return null;
    return res.json();
};

document.getElementById("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
        const data = await api("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({
                username: document.getElementById("username").value,
                password: document.getElementById("password").value
            })
        });
        token = data.token;
        role = data.role;
        roleBadge.textContent = role;
        loginCard.classList.add("hidden");
        dashboard.classList.remove("hidden");
        if (role === "ROLE_ADMIN" || role === "ROLE_HR") employeeForm.classList.remove("hidden");
        loadEmployees();
    } catch {
        document.getElementById("loginMsg").textContent = "Invalid credentials";
    }
});

document.getElementById("filterBtn").addEventListener("click", () => { page = 0; loadEmployees(); });
document.getElementById("prevBtn").addEventListener("click", () => { if (page > 0) { page--; loadEmployees(); } });
document.getElementById("nextBtn").addEventListener("click", () => { page++; loadEmployees(); });
document.getElementById("logoutBtn").addEventListener("click", () => location.reload());

employeeForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const id = document.getElementById("empId").value;
    const payload = {
        name: document.getElementById("empName").value,
        email: document.getElementById("empEmail").value,
        department: document.getElementById("empDept").value,
        designation: document.getElementById("empDesg").value
    };
    const method = id ? "PUT" : "POST";
    const url = id ? `/api/employees/${id}` : "/api/employees";
    await api(url, { method, body: JSON.stringify(payload) });
    employeeForm.reset();
    document.getElementById("empId").value = "";
    loadEmployees();
});

async function loadEmployees() {
    try {
        const q = encodeURIComponent(document.getElementById("search").value || "");
        const dept = encodeURIComponent(document.getElementById("department").value || "");
        const data = await api(`/api/employees?q=${q}&dept=${dept}&page=${page}&size=${size}`);

        if (page >= data.totalPages && data.totalPages > 0) {
            page = data.totalPages - 1;
            return loadEmployees();
        }

        document.getElementById("pageInfo").textContent = `Page ${data.number + 1} of ${data.totalPages || 1}`;
        const body = document.getElementById("employeeBody");
        body.innerHTML = "";
        data.content.forEach(emp => {
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${emp.id}</td><td>${emp.name}</td><td>${emp.email}</td><td>${emp.department}</td><td>${emp.designation}</td>
                <td>${actionButtons(emp)}</td>`;
            body.appendChild(tr);
        });
    } catch (e) {
        console.error(e);
    }
}

function actionButtons(emp) {
    let out = "";
    if (role === "ROLE_ADMIN" || role === "ROLE_HR") {
        out += `<button onclick='editEmp(${JSON.stringify(emp)})'>Edit</button>`;
    }
    if (role === "ROLE_ADMIN") {
        out += `<button onclick='deleteEmp(${emp.id})'>Delete</button>`;
    }
    return out;
}

window.editEmp = (emp) => {
    document.getElementById("empId").value = emp.id;
    document.getElementById("empName").value = emp.name;
    document.getElementById("empEmail").value = emp.email;
    document.getElementById("empDept").value = emp.department;
    document.getElementById("empDesg").value = emp.designation;
};

window.deleteEmp = async (id) => {
    await api(`/api/employees/${id}`, { method: "DELETE" });
    loadEmployees();
};
