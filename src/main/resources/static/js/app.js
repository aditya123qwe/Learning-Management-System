// =====================================================
// LMSPS Monolith — Shared JavaScript Utilities
//
// DIFFERENCE FROM MICROSERVICES VERSION:
//   Original:  API_BASE = http://localhost:8092  (API Gateway, fixed port)
//   Monolith:  API_BASE = same origin as this page (dynamic — port-independent)
//
// Using window.location.origin means this works on ANY port.
// No gateway, no Eureka, no individual service ports.
// =====================================================

// Always call the same server that served this page.
// Works on port 8075, 8080, or any other port automatically.
const API_BASE = window.location.origin;
const AUTH_STORAGE_KEY = 'lmsps-auth';

function frontendPath(fileName) {
    return window.location.pathname.toLowerCase().includes('/pages/') ? `../${fileName}` : fileName;
}

// Only one server to check — the monolith itself
const SERVICES = [
    { name: 'LMSPS Monolith', url: `${API_BASE}/api/auth/status`, port: window.location.port || 80 },
];

// ---- Toast notification ----
function showToast(message, type = 'success') {
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const id = 'toast-' + Date.now();
    const bgClass = type === 'success' ? 'bg-success' : type === 'danger' ? 'bg-danger' : 'bg-warning text-dark';
    container.insertAdjacentHTML('beforeend', `
        <div id="${id}" class="toast align-items-center text-white ${bgClass} border-0 show mb-2" role="alert">
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        </div>
    `);
    setTimeout(() => document.getElementById(id)?.remove(), 4000);
}

// ---- Generic fetch wrapper ----
async function apiFetch(url, options = {}) {
    try {
        const authHeader = getAuthHeader();
        const res = await fetch(url, {
            headers: { 'Content-Type': 'application/json', ...(authHeader ? { 'Authorization': authHeader } : {}), ...options.headers },
            ...options
        });
        if (!res.ok) {
            const err = await res.json().catch(() => ({ message: 'Request failed' }));
            throw new Error(err.message || err.error || `HTTP ${res.status}`);
        }
        if (res.status === 204) return null;
        const json = await res.json().catch(() => null);
        // Unwrap ApiResponse wrapper { success, message, data } transparently
        if (json && typeof json === 'object' && !Array.isArray(json)
            && Object.prototype.hasOwnProperty.call(json, 'success')
            && Object.prototype.hasOwnProperty.call(json, 'data')) {
            return json.data;
        }
        return json;
    } catch (e) {
        throw e;
    }
}

function getStoredAuth() {
    const raw = localStorage.getItem(AUTH_STORAGE_KEY);
    if (!raw) return null;
    try { return JSON.parse(raw); }
    catch { localStorage.removeItem(AUTH_STORAGE_KEY); return null; }
}

function setStoredAuth(auth) {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(auth));
}

function getAuthHeader() {
    const auth = getStoredAuth();
    if (auth?.token) return `Bearer ${auth.token}`;
    if (!auth?.username || !auth?.password) return null;
    return 'Basic ' + btoa(`${auth.username}:${auth.password}`);
}

function clearAuth() { localStorage.removeItem(AUTH_STORAGE_KEY); }

function currentProfile() {
    const auth = getStoredAuth();
    return auth?.profile || auth?.user || null;
}

function authApiBases() {
    return [API_BASE];
}

function isUnavailableResponse(res, payload) {
    if (res?.status === 503) return true;
    const msg = String(payload?.message || payload?.error || '').toLowerCase();
    return msg.includes('service unavailable') || msg.includes('no servers available');
}

function unwrapApiPayload(json) {
    if (json && typeof json === 'object' && !Array.isArray(json)
        && Object.prototype.hasOwnProperty.call(json, 'success')
        && Object.prototype.hasOwnProperty.call(json, 'data')) {
        return json.data;
    }
    return json;
}

async function authRequest(path, payload) {
    let lastErr = null;
    for (const base of authApiBases()) {
        for (let attempt = 1; attempt <= 3; attempt++) {
            try {
                const res = await fetch(`${base}${path}`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
                const body = await res.json().catch(() => ({}));
                if (res.ok && body?.success !== false) return body;
                if (isUnavailableResponse(res, body)) {
                    lastErr = new Error(body.message || body.error || `HTTP ${res.status}`);
                    if (attempt < 3) await new Promise(r => setTimeout(r, 1200));
                    continue;
                }
                throw new Error(body.message || body.error || `Request failed (HTTP ${res.status})`);
            } catch (err) {
                lastErr = err;
                if (attempt < 3) await new Promise(r => setTimeout(r, 1200));
            }
        }
    }
    const raw = String(lastErr?.message || '').toLowerCase();
    if (raw.includes('failed to fetch') || raw.includes('networkerror')) {
        throw new Error('Cannot reach the monolith. Start it with: .\\mvnw.cmd spring-boot:run (port 8080)');
    }
    throw lastErr || new Error('Server unavailable');
}

async function refreshCurrentUser() {
    const auth = getStoredAuth();
    if (!auth) return null;
    const authHeader = getAuthHeader();
    try {
        const res = await fetch(`${API_BASE}/api/auth/me`, {
            headers: authHeader ? { Authorization: authHeader } : {}
        });
        const json = await res.json().catch(() => null);
        if (res.ok) {
            const profile = unwrapApiPayload(json);
            if (profile) {
                setStoredAuth({ ...auth, profile, user: profile });
                applyRoleVisibility(profile);
                return profile;
            }
        }
        if (res.status === 401 || res.status === 403) { clearAuth(); return null; }
    } catch { clearAuth(); }
    return null;
}

function hasRole(profile, role) {
    return (profile?.authorities || []).includes(`ROLE_${role}`);
}

function currentRoles()  { return currentProfile()?.authorities || []; }
function isStudent()     { return currentRoles().includes('ROLE_STUDENT'); }
function isInstructor()  { return currentRoles().includes('ROLE_INSTRUCTOR') || currentRoles().includes('ROLE_FACULTY'); }
function isAdmin()       { return currentRoles().includes('ROLE_ADMIN'); }
function isRegistrar()   { return currentRoles().includes('ROLE_REGISTRAR'); }

function allowedProvisionRoles(profile) {
    if (hasRole(profile, 'ADMIN'))     return ['REGISTRAR', 'INSTRUCTOR', 'STUDENT'];
    if (hasRole(profile, 'REGISTRAR')) return ['INSTRUCTOR', 'STUDENT'];
    return [];
}

function setupAccountProvision(profile) {
    const section   = document.getElementById('accountProvisionSection');
    const form      = document.getElementById('accountProvisionForm');
    const roleSelect = document.getElementById('newRole');
    if (!section || !form || !roleSelect) return;
    const roles = allowedProvisionRoles(profile);
    if (roles.length === 0) { section.classList.add('d-none'); return; }
    section.classList.remove('d-none');
    roleSelect.innerHTML = roles.map(r => `<option value="${r}">${r}</option>`).join('');
    if (form.dataset.bound === '1') return;
    form.dataset.bound = '1';
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        try {
            await createManagedUser({
                username: document.getElementById('newUsername').value.trim(),
                password: document.getElementById('newPassword').value,
                displayName: document.getElementById('newDisplayName').value.trim(),
                role: roleSelect.value
            });
            form.reset();
            roleSelect.innerHTML = roles.map(r => `<option value="${r}">${r}</option>`).join('');
            showToast('Account created successfully.');
        } catch (err) { showToast(err.message || 'Account creation failed', 'danger'); }
    });
}

async function getStudentCourseCodes() {
    const profile = currentProfile();
    if (!profile?.studentId) return [];
    try {
        const courses = await apiFetch(`${API_BASE}/api/enrollment/students/${profile.studentId}/courses`);
        return [...new Set((courses || [])
            .map(c => c?.courseCode)
            .filter(Boolean)
            .map(code => String(code).trim().toUpperCase()))];
    } catch { return []; }
}

async function getAllCourses() {
    try { return (await apiFetch(`${API_BASE}/api/enrollment/courses`)) || []; }
    catch { return []; }
}

async function getAllStudentsList() {
    try { return (await apiFetch(`${API_BASE}/api/enrollment/students`)) || []; }
    catch { return []; }
}

async function getStudentsByCourse(courseCode) {
    if (!courseCode) return [];
    const target = String(courseCode).trim().toUpperCase();
    try {
        const direct = (await apiFetch(`${API_BASE}/api/enrollment/students/course/${encodeURIComponent(courseCode)}`)) || [];
        if (Array.isArray(direct) && direct.length > 0) return direct;
    } catch {}

    // Fallback: derive the list by scanning students and checking each student's courses.
    try {
        const all = await getAllStudentsList();
        if (!Array.isArray(all) || all.length === 0) return [];
        const checks = await Promise.all((all || []).map(async student => {
            if (!student?.studentId) return null;
            try {
                const courses = await apiFetch(`${API_BASE}/api/enrollment/students/${student.studentId}/courses`);
                const hasCourse = (courses || []).some(c => String(c?.courseCode || '').trim().toUpperCase() === target);
                return hasCourse ? student : null;
            } catch {
                return null;
            }
        }));
        return checks.filter(Boolean);
    } catch {
        return [];
    }
}

async function getInstructorCourseCodes() {
    try {
        const assigned = await apiFetch(`${API_BASE}/api/auth/my-courses`);
        if (Array.isArray(assigned)) {
            return [...new Set(assigned
                .filter(Boolean)
                .map(code => String(code).trim().toUpperCase()))];
        }
    } catch {}
    return [];
}

async function getRoleScopedCourses() {
    const courses = await getAllCourses();
    if (!Array.isArray(courses) || courses.length === 0) return [];
    if (isInstructor() && !isAdmin() && !isRegistrar()) {
        const codes = await getInstructorCourseCodes();
        if (!codes.length) return [];
        const s = new Set(codes.map(code => String(code).trim().toUpperCase()));
        return courses.filter(c => s.has(String(c.courseCode || '').trim().toUpperCase()));
    }
    if (isStudent() && !isAdmin() && !isInstructor() && !isRegistrar()) {
        const codes = await getStudentCourseCodes();
        if (!codes.length) return [];
        const s = new Set(codes.map(code => String(code).trim().toUpperCase()));
        return courses.filter(c => s.has(String(c.courseCode || '').trim().toUpperCase()));
    }
    return courses;
}

async function getRoleScopedCourseCodes() {
    return (await getRoleScopedCourses()).map(c => c.courseCode).filter(Boolean);
}

function populateCourseDropdown(selectId, courses, fillNameId) {
    const sel = document.getElementById(selectId);
    if (!sel) return;
    const current = sel.value;
    sel.innerHTML = '<option value="">-- Select Course --</option>' +
        courses.map(c => `<option value="${c.courseCode}" data-name="${(c.courseName || '').replace(/"/g, '&quot;')}">${c.courseCode} — ${c.courseName || ''}</option>`).join('');
    if (current) sel.value = current;
    if (fillNameId && !sel.dataset.nameBound) {
        sel.dataset.nameBound = '1';
        sel.addEventListener('change', () => {
            const name = sel.options[sel.selectedIndex]?.dataset.name || '';
            const el = document.getElementById(fillNameId);
            if (el) el.value = name;
        });
    }
}

function populateStudentDropdown(selectId, students) {
    const sel = document.getElementById(selectId);
    if (!sel) return;
    const current = sel.value;
    sel.innerHTML = '<option value="">-- Select Student --</option>' +
        students.map(s => `<option value="${s.studentId}">${s.rollNumber} — ${s.fullName}</option>`).join('');
    if (current) sel.value = current;
}

function applyRoleVisibility(profile) {
    const navLinks = document.querySelectorAll('.navbar-nav .nav-link');
    navLinks.forEach(link => {
        const href = (link.getAttribute('href') || '').toLowerCase();
        let visible = true;
        if (href.includes('enrollment')) visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'REGISTRAR');
        if (href.includes('schedule'))   visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY') || hasRole(profile, 'STUDENT');
        if (href.includes('content'))    visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY') || hasRole(profile, 'STUDENT');
        if (href.includes('assessment')) visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY') || hasRole(profile, 'STUDENT');
        if (href.includes('attendance')) visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY') || hasRole(profile, 'STUDENT');
        link.parentElement.style.display = visible ? '' : 'none';
    });
    document.querySelectorAll('.module-card').forEach(card => {
        const link = card.querySelector('a[href]');
        if (!link) return;
        const href = link.getAttribute('href').toLowerCase();
        let visible = true;
        if (href.includes('enrollment')) visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'REGISTRAR');
        if (href.includes('schedule'))   visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY') || hasRole(profile, 'STUDENT');
        if (href.includes('content'))    visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY') || hasRole(profile, 'STUDENT');
        if (href.includes('assessment')) visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY') || hasRole(profile, 'STUDENT');
        if (href.includes('attendance')) visible = hasRole(profile, 'ADMIN') || hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY') || hasRole(profile, 'STUDENT');
        const col = card.closest('.col-md-4');
        if (col) col.style.display = visible ? '' : 'none';
    });
    setupAccountProvision(profile);
    renderUserBadge(profile);
}

function renderUserBadge(profile) {
    const nav = document.querySelector('.navbar-nav.ms-auto');
    if (!nav) return;
    nav.querySelectorAll('.dynamic-user-nav').forEach(n => n.remove());
    if (!profile) {
        nav.insertAdjacentHTML('beforeend', `
            <li class="nav-item dynamic-user-nav"><a class="nav-link" href="${frontendPath('login.html')}">Login</a></li>
        `);
        return;
    }
    nav.insertAdjacentHTML('beforeend', `
        <li class="nav-item dynamic-user-nav">
            <button type="button" class="btn nav-link text-light d-flex align-items-center border-0 bg-transparent p-0" id="profileBtn" title="View profile details">
                <i class="bi bi-person-circle me-1"></i>${profile.displayName}
            </button>
        </li>
        <li class="nav-item dynamic-user-nav d-flex align-items-center ms-2">
            <button type="button" class="btn btn-sm btn-light text-dark border-0 rounded-pill px-3" id="logoutBtn">
                <i class="bi bi-box-arrow-right me-1"></i>Logout
            </button>
        </li>
    `);
    document.getElementById('profileBtn')?.addEventListener('click', openProfileModal);
    document.getElementById('logoutBtn')?.addEventListener('click', logoutUser);
}

function ensureProfileModal() {
    if (document.getElementById('profileModal')) return;
    document.body.insertAdjacentHTML('beforeend', `
        <div class="modal fade" id="profileModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-lg modal-dialog-scrollable">
                <div class="modal-content border-0 shadow">
                    <div class="modal-header bg-primary text-white">
                        <h5 class="modal-title"><i class="bi bi-person-vcard me-2"></i>My Profile</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div id="profileBasic" class="mb-3"></div>
                        <div id="profileRoleDetails"></div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Close</button>
                    </div>
                </div>
            </div>
        </div>
    `);
}

function renderProfileBasic(profile) {
    const roles = (profile?.authorities || []).map(a => `<span class="badge bg-dark me-1">${a}</span>`).join('') || '<span class="text-muted">—</span>';
    return `
        <div class="card border-0 bg-light">
            <div class="card-body py-3">
                <div class="row g-2 small">
                    <div class="col-md-6"><strong>Name:</strong> ${profile?.displayName || '—'}</div>
                    <div class="col-md-6"><strong>Username:</strong> ${profile?.username || '—'}</div>
                    <div class="col-md-6"><strong>User ID:</strong> ${profile?.id ?? '—'}</div>
                    <div class="col-md-6"><strong>Student ID:</strong> ${profile?.studentId ?? '—'}</div>
                    <div class="col-md-6"><strong>Teacher ID:</strong> ${profile?.teacherId || '—'}</div>
                    <div class="col-12"><strong>Roles:</strong> ${roles}</div>
                </div>
            </div>
        </div>
    `;
}

async function buildRoleSpecificProfile(profile) {
    const sections = [];

    if (profile?.studentId != null) {
        const [student, courses] = await Promise.all([
            apiFetch(`${API_BASE}/api/enrollment/students/${profile.studentId}`).catch(() => null),
            apiFetch(`${API_BASE}/api/enrollment/students/${profile.studentId}/courses`).catch(() => [])
        ]);

        const courseHtml = (courses || []).length
            ? `<ul class="mb-0">${courses.map(c => `<li>${c.courseCode} — ${c.courseName || ''}</li>`).join('')}</ul>`
            : '<span class="text-muted">No enrolled courses.</span>';

        sections.push(`
            <div class="card border-0 mb-3">
                <div class="card-header bg-success text-white">Student Details</div>
                <div class="card-body small">
                    <div><strong>Roll Number:</strong> ${student?.rollNumber || '—'}</div>
                    <div><strong>Program:</strong> ${student?.program || '—'}</div>
                    <div><strong>Semester:</strong> ${student?.semester ?? '—'}</div>
                    <div><strong>Status:</strong> ${student?.enrollmentStatus || '—'}</div>
                    <div class="mt-2"><strong>Enrolled Courses:</strong>${courseHtml}</div>
                </div>
            </div>
        `);
    }

    if (hasRole(profile, 'INSTRUCTOR') || hasRole(profile, 'FACULTY')) {
        const courses = await apiFetch(`${API_BASE}/api/auth/my-courses`).catch(() => []);
        sections.push(`
            <div class="card border-0 mb-3">
                <div class="card-header bg-warning text-dark">Instructor Details</div>
                <div class="card-body small">
                    <div><strong>Teacher ID:</strong> ${profile?.teacherId || '—'}</div>
                    <div class="mt-2"><strong>Assigned Courses:</strong>
                        ${(courses || []).length ? `<ul class="mb-0">${courses.map(c => `<li>${c}</li>`).join('')}</ul>` : '<span class="text-muted">No assigned courses.</span>'}
                    </div>
                </div>
            </div>
        `);
    }

    if (hasRole(profile, 'ADMIN') || hasRole(profile, 'REGISTRAR')) {
        sections.push(`
            <div class="card border-0 mb-3">
                <div class="card-header bg-secondary text-white">Staff Access</div>
                <div class="card-body small">
                    <div><strong>Account Type:</strong> ${hasRole(profile, 'ADMIN') ? 'Administrator' : 'Registrar'}</div>
                    <div class="text-muted mt-1">This role can manage users and operational modules based on granted authorities.</div>
                </div>
            </div>
        `);
    }

    if (!sections.length) {
        sections.push('<div class="alert alert-info mb-0">No role-specific profile data found.</div>');
    }
    return sections.join('');
}

async function openProfileModal() {
    const profile = currentProfile();
    if (!profile) {
        showToast('Please login to view profile details.', 'warning');
        return;
    }

    ensureProfileModal();
    document.getElementById('profileBasic').innerHTML = renderProfileBasic(profile);
    document.getElementById('profileRoleDetails').innerHTML = '<div class="text-muted small">Loading role details...</div>';
    const modal = new bootstrap.Modal(document.getElementById('profileModal'));
    modal.show();

    try {
        document.getElementById('profileRoleDetails').innerHTML = await buildRoleSpecificProfile(profile);
    } catch (err) {
        document.getElementById('profileRoleDetails').innerHTML = '<div class="alert alert-danger mb-0">Unable to load profile details.</div>';
        showToast(err.message || 'Unable to load profile details', 'danger');
    }
}

async function bootstrapAuth() {
    const path = window.location.pathname.toLowerCase();
    const publicPage  = path.endsWith('/login.html');
    const deprecated  = path.endsWith('/signup.html');
    const rootPath    = path === '/' || path.endsWith('/frontend/') || path.endsWith('/frontend');
    const auth = getStoredAuth();
    if (rootPath)    { window.location.href = auth ? frontendPath('index.html') : frontendPath('login.html'); return; }
    if (deprecated)  { window.location.href = auth ? frontendPath('index.html') : frontendPath('login.html'); return; }
    if (publicPage)  renderUserBadge(null);
    if (!auth && !publicPage) { window.location.href = frontendPath('login.html'); return; }
    if (auth) {
        const profile = await refreshCurrentUser();
        if (!profile && !publicPage) { window.location.href = frontendPath('login.html'); return; }
        if (profile && publicPage)   { window.location.href = frontendPath('index.html'); return; }
        if (profile && !publicPage)  applyRoleVisibility(profile);
    }
}

async function loginUser(username, password) {
    const response = await authRequest('/api/auth/login', { username, password });
    if (!response?.success) throw new Error(response?.message || response?.error || 'Login failed');
    const payload = response.data || {};
    const profile = payload.user || payload;
    const token   = payload.accessToken || null;
    setStoredAuth({ username, profile, user: profile, token, tokenType: payload.tokenType || 'Bearer', expiresAtEpochSeconds: payload.expiresAtEpochSeconds || null });
    return profile;
}

async function signupUser(payload) {
    return createManagedUser({ ...payload, role: payload.role || 'STUDENT' });
}

async function createManagedUser(payload) {
    return apiFetch(`${API_BASE}/api/auth/users`, { method: 'POST', body: JSON.stringify(payload) });
}

function logoutUser() { clearAuth(); window.location.href = frontendPath('login.html'); }

// ---- Server health check — only one server in monolith mode ----
async function checkAllServices() {
    const container = document.getElementById('serviceStatus');
    if (!container) return;

    container.innerHTML = `
        <div class="col-md-4 col-lg-3">
            <div class="card border-0 shadow-sm text-center p-3" id="status-8080">
                <div class="spinner-border spinner-border-sm text-secondary mx-auto mb-2" role="status"></div>
                <small class="text-muted">LMSPS Monolith</small>
            </div>
        </div>
    `;

    const card = document.getElementById('status-8080');
    try {
        const res = await fetch(`${API_BASE}/api/auth/status`, {
            method: 'GET', cache: 'no-store', signal: AbortSignal.timeout(3000)
        });
        const reachable = res.ok || res.status === 401 || res.status === 403;
        card.innerHTML = reachable ? `
            <i class="bi bi-check-circle-fill text-success fs-4 mb-1"></i>
            <div class="fw-semibold small">LMSPS Monolith</div>
            <span class="badge bg-success">Online :8080</span>
            <div class="text-muted" style="font-size:0.7rem">All modules active</div>
        ` : `
            <i class="bi bi-x-circle-fill text-danger fs-4 mb-1"></i>
            <div class="fw-semibold small">LMSPS Monolith</div>
            <span class="badge bg-danger">Offline :8080</span>
        `;
    } catch {
        card.innerHTML = `
            <i class="bi bi-x-circle-fill text-danger fs-4 mb-1"></i>
            <div class="fw-semibold small">LMSPS Monolith</div>
            <span class="badge bg-danger">Offline :8080</span>
            <div class="text-muted" style="font-size:0.7rem">Run: mvnw spring-boot:run</div>
        `;
    }
}

document.addEventListener('DOMContentLoaded', bootstrapAuth);


// ---- Render a simple table ----
function renderTable(containerId, columns, data, actionsFn) {
    const container = document.getElementById(containerId);
    if (!container) return;
    if (!data || data.length === 0) {
        container.innerHTML = '<div class="alert alert-info">No records found.</div>';
        return;
    }
    const rows = data.map(item => `
        <tr>
            ${columns.map(col => `<td>${formatCell(item[col.key], col.type)}</td>`).join('')}
            ${actionsFn ? `<td>${actionsFn(item)}</td>` : ''}
        </tr>
    `).join('');
    container.innerHTML = `
        <div class="table-responsive">
            <table class="table table-hover table-bordered align-middle small">
                <thead class="table-dark">
                    <tr>
                        ${columns.map(c => `<th>${c.label}</th>`).join('')}
                        ${actionsFn ? '<th>Actions</th>' : ''}
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        </div>
    `;
}

function formatCell(value, type) {
    if (value === null || value === undefined) return '<span class="text-muted">—</span>';
    if (type === 'badge') return `<span class="badge badge-status-${value}">${value}</span>`;
    if (type === 'datetime') return value ? value.replace('T', ' ').substring(0, 16) : '—';
    return value;
}

function confirmDelete(msg) {
    return confirm(msg || 'Are you sure you want to delete this record?');
}

