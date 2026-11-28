// ===== Keep the correct page highlighted in both navigation bars =====
function setActiveNavigation() {
    const currentPage = window.location.pathname.split("/").pop() || "index.html";

    document.querySelectorAll(".nav-link, .bottom-nav-item").forEach((link) => {
        const href = link.getAttribute("href");
        if (!href || href === "#" || href.startsWith("javascript:")) {
            link.classList.remove("active");
            link.removeAttribute("aria-current");
            return;
        }

        const linkPage = new URL(href, window.location.href).pathname.split("/").pop();
        const isCurrentPage = linkPage === currentPage;

        link.classList.toggle("active", isCurrentPage);
        if (isCurrentPage) {
            link.setAttribute("aria-current", "page");
        } else {
            link.removeAttribute("aria-current");
        }
    });
}

// ===== Universal Mobile Navigation Drawer Handler =====
function initMobileNavigation() {
    const menuToggle = document.getElementById("menuToggle");
    const openMobileMenu = document.getElementById("openMobileMenu");
    const sidebar = document.getElementById("sidebar");
    const sidebarOverlay = document.getElementById("sidebarOverlay");

    function toggleSidebar(e) {
        if (e) e.preventDefault();
        if (sidebar && sidebarOverlay) {
            sidebar.classList.toggle("open");
            sidebarOverlay.classList.toggle("active");
        }
    }

    if (menuToggle) menuToggle.onclick = toggleSidebar;
    if (openMobileMenu) openMobileMenu.onclick = toggleSidebar;
    if (sidebarOverlay) sidebarOverlay.onclick = toggleSidebar;
}

// ===== Format Currency Helper =====
function formatCurrency(amount) {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 0
    }).format(Number(amount || 0));
}

// ===== Load Admin Dashboard Stats =====
async function loadDashboard() {
    // Agar Dashboard page ke elements present nahi hain toh return karein
    const totalProjectsEl = document.getElementById("totalProjects");
    if (!totalProjectsEl) return;

    const token = sessionStorage.getItem("fmsToken");

    if (!token) {
        window.location.replace("/login.html");
        return;
    }

    try {
        const userResponse = await fetch("/api/auth/me", {
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!userResponse.ok) {
            sessionStorage.removeItem("fmsToken");
            sessionStorage.removeItem("fmsUser");
            window.location.replace("/login.html");
            return;
        }

        const user = await userResponse.json();

        if (user.role !== "ADMIN") {
            window.location.replace("/login.html");
            return;
        }

        // Safe DOM updates for names
        const adminName = document.getElementById("adminName");
        const welcomeName = document.getElementById("welcomeName");
        if (adminName) adminName.textContent = user.name || "Administrator";
        if (welcomeName) welcomeName.textContent = user.name || "Admin";

        const response = await fetch("/api/dashboard", {
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!response.ok) {
            throw new Error("Unable to load dashboard statistics.");
        }

        const data = await response.json();

        // Safe DOM updates for statistics
        if (document.getElementById("totalProjects")) document.getElementById("totalProjects").textContent = data.totalProjects ?? 0;
        if (document.getElementById("activeProjects")) document.getElementById("activeProjects").textContent = data.activeProjects ?? 0;
        if (document.getElementById("totalClients")) document.getElementById("totalClients").textContent = data.totalClients ?? 0;
        if (document.getElementById("totalEmployees")) document.getElementById("totalEmployees").textContent = data.totalEmployees ?? 0;
        if (document.getElementById("pendingAttendanceRequests")) document.getElementById("pendingAttendanceRequests").textContent = data.pendingAttendanceRequests ?? 0;
        if (document.getElementById("totalRevenue")) document.getElementById("totalRevenue").textContent = formatCurrency(data.totalRevenue);
        if (document.getElementById("totalExpenses")) document.getElementById("totalExpenses").textContent = formatCurrency(data.totalExpenses);
        if (document.getElementById("totalProfit")) document.getElementById("totalProfit").textContent = formatCurrency(data.totalProfit);
        if (document.getElementById("pendingPayments")) document.getElementById("pendingPayments").textContent = formatCurrency(data.pendingPayments);

    } catch (error) {
        console.error("Dashboard error:", error);
        const message = document.querySelector(".dashboard-panel p");
        if (message) message.textContent = error.message;
    }
}

// ===== Live attendance request notifications (admin dashboard) =====
function startAttendanceNotifications() {
    const badge = document.getElementById("attendanceNotificationBadge");
    const toast = document.getElementById("adminNotificationToast");
    const toastText = document.getElementById("adminNotificationText");
    const dismiss = document.getElementById("dismissAdminNotification");
    if (!badge || !toast) return;

    const token = sessionStorage.getItem("fmsToken");
    let knownPendingIds = null;
    let pollInProgress = false;
    let toastTimer = null;

    if (dismiss) dismiss.addEventListener("click", () => { toast.hidden = true; });

    async function refreshAttendanceNotifications() {
        if (pollInProgress || document.hidden) return;
        pollInProgress = true;
        try {
            const response = await fetch("/api/attendance-requests/pending", {
                headers: { Authorization: `Bearer ${token}`, "Cache-Control": "no-cache" },
                cache: "no-store"
            });
            if (!response.ok) return;
            const pending = await response.json();
            const requests = Array.isArray(pending) ? pending : [];
            badge.textContent = String(requests.length);
            badge.hidden = requests.length === 0;

            const currentIds = new Set(requests.map(request => String(request.id)));
            if (knownPendingIds !== null) {
                const newlySubmitted = requests.filter(request => !knownPendingIds.has(String(request.id)));
                if (newlySubmitted.length) {
                    const latest = newlySubmitted[0];
                    const employee = latest.employeeName || "An employee";
                    const project = latest.projectName ? " · " + latest.projectName : "";
                    if (toastText) toastText.textContent = employee + " submitted an attendance request" + project + ".";
                    toast.hidden = false;
                    clearTimeout(toastTimer);
                    toastTimer = setTimeout(() => { toast.hidden = true; }, 9000);
                }
            }
            knownPendingIds = currentIds;
        } catch (error) {
            console.error("Attendance notification check failed:", error);
        } finally {
            pollInProgress = false;
        }
    }

    refreshAttendanceNotifications();
    window.setInterval(refreshAttendanceNotifications, 10000);
    document.addEventListener("visibilitychange", () => {
        if (!document.hidden) refreshAttendanceNotifications();
    });
}

// ===== Global Logout Handler =====
function initLogout() {
    const logoutButton = document.getElementById("logoutButton");
    if (logoutButton) {
        logoutButton.onclick = (e) => {
            e.preventDefault();
            sessionStorage.removeItem("fmsToken");
            sessionStorage.removeItem("fmsUser");
            window.location.replace("/login.html");
        };
    }
}

// ===== Safe App Initialization =====
function initApp() {
    // Priority 1: Navigation binding pehle ensure karein
    setActiveNavigation();
    initMobileNavigation();
    initLogout();
    
    // Priority 2: Dashboard data loading
    loadDashboard();
    startAttendanceNotifications();
}

if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", initApp);
} else {
    initApp();
}