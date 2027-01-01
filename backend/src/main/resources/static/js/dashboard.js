const user = getUser();
if (!user || !getToken()) {
    window.location.href = '/login.html';
}

let currentSection = 'overview';

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('welcomeText').textContent = `Welcome, ${user.fullName}`;
    document.getElementById('userSubText').textContent = `${user.email} • ${user.departmentOrGrade || 'Campus Member'}`;
    document.getElementById('roleBadge').textContent = user.role;
    if (user.role === 'ADMIN' || user.role === 'TEACHER') {
        document.getElementById('navAdminPanel').classList.remove('d-none');
    }
    const savedLang = getLang();
    document.getElementById('langSelect').value = savedLang;
    applyTranslations(savedLang);
    showSection('overview', document.querySelector('#sidebarNav .nav-link'));
});

function toggleSidebar() {
    document.getElementById('sidebar').classList.toggle('show');
}

function changeLanguage(lang) {
    setLang(lang);
    applyTranslations(lang);
    showSection(currentSection, document.querySelector(`#sidebarNav .nav-link.active`));
}

function applyTranslations(lang) {
    const dict = I18N[lang] || I18N.en;
    document.querySelectorAll('[data-i18n]').forEach(el => {
        const key = el.getAttribute('data-i18n');
        if (dict[key]) el.textContent = dict[key];
    });
}

function showSection(name, navEl) {
    currentSection = name;
    document.querySelectorAll('#sidebarNav .nav-link').forEach(el => el.classList.remove('active'));
    if (navEl) navEl.classList.add('active');
    if (window.innerWidth < 992) document.getElementById('sidebar').classList.remove('show');

    const container = document.getElementById('sectionContainer');
    container.innerHTML = '<div class="text-center py-5"><div class="spinner-border text-teal"></div></div>';

    switch (name) {
        case 'overview': loadOverview(container); break;
        case 'disasters': loadDisasters(container); break;
        case 'firstAid': loadFirstAid(container); break;
        case 'quizzes': loadQuizzes(container); break;
        case 'drills': loadDrills(container); break;
        case 'contacts': loadContacts(container); break;
        case 'checklist': loadChecklist(container); break;
        case 'assistant': loadAssistant(container); break;
        case 'adminPanel': loadAdminPanel(container); break;
    }
}

async function loadOverview(container) {
    if (user.role === 'TEACHER') {
        try {
            const res = await apiFetch('/analytics/teacher-summary');
            if (!res || !res.ok) throw new Error('Unable to load teacher dashboard.');
            const t = await res.json();
            container.innerHTML = `
                <div class="row g-3 mb-4">
                    <div class="col-md-3 col-6"><div class="card kpi-card p-3 bg-navy text-white"><small class="opacity-75">Assigned Students</small><h3 class="fw-bold mb-0">${t.totalStudents}</h3></div></div>
                    <div class="col-md-3 col-6"><div class="card kpi-card p-3 bg-teal text-white"><small class="opacity-75">Quizzes Created</small><h3 class="fw-bold mb-0">${t.totalQuizzes}</h3></div></div>
                    <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Avg Student Score</small><h3 class="fw-bold text-primary mb-0">${t.averageStudentScore}%</h3></div></div>
                    <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Upcoming Drills</small><h3 class="fw-bold text-warning mb-0">${t.upcomingDrills}</h3></div></div>
                </div>
                <div class="row g-4 mb-4">
                    <div class="col-lg-7"><div class="card kpi-card p-4 h-100"><h6 class="fw-bold text-navy mb-3">Teaching & Drill Activity</h6><canvas id="teacherChart" height="140"></canvas></div></div>
                    <div class="col-lg-5"><div class="card kpi-card p-4 h-100"><h6 class="fw-bold text-navy mb-3">Quick Actions</h6>
                        <div class="d-grid gap-2">
                            <button class="btn btn-teal" onclick="showSection('quizzes')"><i class="bi bi-plus-circle me-2"></i>Create / Manage Quizzes</button>
                            <button class="btn btn-outline-primary" onclick="showSection('drills')"><i class="bi bi-calendar-plus me-2"></i>Schedule / Record Mock Drill</button>
                            <button class="btn btn-outline-dark" onclick="showSection('adminPanel')"><i class="bi bi-people me-2"></i>Monitor Student Progress</button>
                        </div>
                    </div></div>
                </div>
                <div class="card kpi-card p-4">
                    <h6 class="fw-bold text-navy mb-3">Recent Student Quiz Attempts</h6>
                    ${t.recentAttempts.length === 0 ? '<p class="text-muted small mb-0">No student attempts yet.</p>' : `
                    <div class="table-responsive"><table class="table table-sm align-middle mb-0">
                        <thead><tr><th>Student</th><th>Quiz</th><th>Score</th><th>%</th><th>Status</th></tr></thead>
                        <tbody>${t.recentAttempts.map(a => `<tr><td>${a.studentName}</td><td>${a.quizTitle}</td><td>${a.score}</td><td>${a.percentage}%</td><td><span class="badge ${a.passed ? 'bg-success' : 'bg-danger'}">${a.passed ? 'Passed' : 'Failed'}</span></td></tr>`).join('')}</tbody>
                    </table></div>`}
                </div>`;
            new Chart(document.getElementById('teacherChart'), {
                type: 'bar',
                data: {
                    labels: ['Students', 'Quizzes', 'Quiz Attempts', 'Completed Drills', 'Upcoming Drills'],
                    datasets: [{ data: [t.totalStudents, t.totalQuizzes, t.totalAttempts, t.completedDrills, t.upcomingDrills], backgroundColor: ['#0B1F3A', '#0D9488', '#3B82F6', '#10B981', '#F97316'] }]
                },
                options: { responsive: true, plugins: { legend: { display: false } } }
            });
        } catch (err) {
            container.innerHTML = `<div class="alert alert-danger d-flex justify-content-between align-items-center"><span>${err.message}</span><button class="btn btn-sm btn-outline-danger" onclick="loadOverview(document.getElementById('sectionContainer'))">Retry</button></div>`;
        }
    } else if (user.role === 'ADMIN') {
        const res = await apiFetch('/analytics/summary');
        const stats = await res.json();
        container.innerHTML = `
            <div class="row g-3 mb-4">
                <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Students</small><h3 class="fw-bold text-navy mb-0">${stats.totalStudents}</h3></div></div>
                <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Teachers</small><h3 class="fw-bold text-teal mb-0">${stats.totalTeachers}</h3></div></div>
                <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Avg Quiz Score</small><h3 class="fw-bold text-primary mb-0">${stats.averageQuizScore}%</h3></div></div>
                <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Upcoming Drills</small><h3 class="fw-bold text-warning mb-0">${stats.upcomingDrills}</h3></div></div>
            </div>
            <div class="row g-4">
                <div class="col-lg-7"><div class="card kpi-card p-4"><h6 class="fw-bold text-navy mb-3">Platform Activity Overview</h6><canvas id="adminChart" height="140"></canvas></div></div>
                <div class="col-lg-5"><div class="card kpi-card p-4"><h6 class="fw-bold text-navy mb-3">Quick Actions</h6>
                    <div class="d-grid gap-2">
                        <button class="btn btn-teal" onclick="showSection('drills')"><i class="bi bi-calendar-plus me-2"></i>Schedule Mock Drill</button>
                        <button class="btn btn-outline-primary" onclick="showSection('quizzes')"><i class="bi bi-plus-circle me-2"></i>Manage Quizzes</button>
                        <button class="btn btn-outline-dark" onclick="showSection('adminPanel')"><i class="bi bi-file-earmark-pdf me-2"></i>Export Reports (PDF / CSV)</button>
                    </div>
                </div></div>
            </div>`;
        new Chart(document.getElementById('adminChart'), {
            type: 'bar',
            data: {
                labels: ['Disasters', 'Quizzes', 'Quiz Attempts', 'Completed Drills', 'Upcoming Drills'],
                datasets: [{
                    label: 'Count',
                    data: [stats.totalDisasters, stats.totalQuizzes, stats.totalAttempts, stats.completedDrills, stats.upcomingDrills],
                    backgroundColor: ['#0B1F3A', '#0D9488', '#3B82F6', '#10B981', '#F97316']
                }]
            },
            options: { responsive: true, plugins: { legend: { display: false } } }
        });
    } else {
        try {
            const res = await apiFetch('/analytics/student-summary');
            if (!res || !res.ok) throw new Error('Unable to load student dashboard data.');
            const s = await res.json();
        container.innerHTML = `
            <div class="row g-3 mb-4">
                <div class="col-md-3 col-6"><div class="card kpi-card p-3 bg-navy text-white"><small class="opacity-75">Learning Points</small><h3 class="fw-bold mb-0"><i class="bi bi-star-fill text-warning me-1"></i>${s.points}</h3></div></div>
                <div class="col-md-3 col-6"><div class="card kpi-card p-3 bg-teal text-white"><small class="opacity-75">Preparedness</small><h3 class="fw-bold mb-0">${s.preparednessPercentage}%</h3></div></div>
                <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Avg Quiz Score</small><h3 class="fw-bold text-primary mb-0">${s.averageQuizScore}%</h3></div></div>
                <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Learning Streak</small><h3 class="fw-bold text-warning mb-0"><i class="bi bi-fire me-1"></i>${s.streakDays}d</h3></div></div>
            </div>

            <div class="row g-4 mb-4">
                <div class="col-lg-5">
                    <div class="card kpi-card p-4 h-100">
                        <h6 class="fw-bold text-navy mb-3">Learning & Preparedness Progress</h6>
                        <div style="max-height: 210px;" class="d-flex justify-content-center">
                            <canvas id="studentProgressChart"></canvas>
                        </div>
                        <div class="small text-muted text-center mt-2">
                            Modules: <strong>${s.completedDisasters}/${s.totalDisasters}</strong> • Checklist: <strong>${s.checklistCompleted}/${s.checklistTotal}</strong>
                        </div>
                    </div>
                </div>
                <div class="col-lg-7">
                    <div class="card kpi-card p-4 h-100">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h6 class="fw-bold text-navy mb-0">Recommended Learning Modules</h6>
                            <button class="btn btn-sm btn-outline-primary" onclick="showSection('disasters')">View All</button>
                        </div>
                        ${s.recommendedModules.length === 0 ? '<p class="text-success small mb-0"><i class="bi bi-check-circle-fill me-1"></i>You have completed all disaster modules!</p>' : `
                        <div class="list-group list-group-flush">
                            ${s.recommendedModules.map(m => `
                                <div class="list-group-item px-0 d-flex justify-content-between align-items-center">
                                    <div><strong class="text-navy">${m.title}</strong><div class="small text-muted">${m.category.name}</div></div>
                                    <button class="btn btn-sm btn-teal" onclick="showSection('disasters')">Start</button>
                                </div>`).join('')}
                        </div>`}
                    </div>
                </div>
            </div>

            <div class="row g-4">
                <div class="col-lg-6">
                    <div class="card kpi-card p-4 h-100">
                        <h6 class="fw-bold text-navy mb-3">Upcoming Mock Drills</h6>
                        ${s.upcomingDrills.length === 0 ? '<p class="text-muted small mb-0">No upcoming drills scheduled.</p>' : `
                        <div class="list-group list-group-flush">
                            ${s.upcomingDrills.map(d => `
                                <div class="list-group-item px-0">
                                    <div class="d-flex justify-content-between"><strong>${d.title}</strong><span class="badge bg-warning text-dark">${d.status}</span></div>
                                    <small class="text-muted">${new Date(d.scheduledAt).toLocaleString()} • ${d.targetGroup}</small>
                                </div>`).join('')}
                        </div>`}
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card kpi-card p-4 h-100">
                        <h6 class="fw-bold text-navy mb-3">Recent Quiz Attempts & Achievements</h6>
                        ${s.achievements.length > 0 ? `<div class="mb-3">${s.achievements.map(a => `<span class="badge bg-warning text-dark me-1 mb-1"><i class="bi bi-award-fill me-1"></i>${a.badgeName}</span>`).join('')}</div>` : ''}
                        ${s.recentAttempts.length === 0 ? '<p class="text-muted small mb-0">No quizzes attempted yet. <a href="#" onclick="showSection(\'quizzes\')">Take a quiz</a></p>' : `
                        <div class="table-responsive"><table class="table table-sm align-middle mb-0">
                            <thead><tr><th>Quiz</th><th>Score</th><th>%</th></tr></thead>
                            <tbody>${s.recentAttempts.map(a => `<tr><td>${a.quiz.title}</td><td>${a.score}/${a.totalMarks}</td><td><span class="badge bg-success">${a.percentage}%</span></td></tr>`).join('')}</tbody>
                        </table></div>`}
                    </div>
                </div>
            </div>`;

        const remaining = Math.max(0, s.totalDisasters - s.completedDisasters);
        new Chart(document.getElementById('studentProgressChart'), {
            type: 'doughnut',
            data: {
                labels: ['Completed Modules', 'Remaining Modules'],
                datasets: [{ data: [s.completedDisasters, remaining], backgroundColor: ['#0D9488', '#E2E8F0'] }]
            },
            options: { responsive: true, cutout: '68%', plugins: { legend: { position: 'bottom' } } }
        });
        } catch (err) {
            container.innerHTML = `<div class="alert alert-danger d-flex justify-content-between align-items-center"><span>${err.message}</span><button class="btn btn-sm btn-outline-danger" onclick="loadOverview(document.getElementById('sectionContainer'))">Retry</button></div>`;
        }
    }
}

async function loadDisasters(container) {
    const [dRes, cRes] = await Promise.all([apiFetch('/disasters'), apiFetch('/disasters/categories')]);
    const disasters = await dRes.json();
    const categories = await cRes.json();
    const lang = getLang();

    container.innerHTML = `
        <div class="d-flex flex-wrap gap-2 mb-4 justify-content-between align-items-center">
            <div class="input-group" style="max-width: 340px;">
                <input type="text" id="disasterSearch" class="form-control" placeholder="Search disasters...">
                <button class="btn btn-teal" onclick="filterDisasters()"><i class="bi bi-search"></i></button>
            </div>
            <select id="catFilter" class="form-select w-auto" onchange="filterDisasters()">
                <option value="">All Categories</option>
                ${categories.map(c => `<option value="${c.id}">${lang === 'ta' && c.nameTa ? c.nameTa : c.name}</option>`).join('')}
            </select>
        </div>
        <div class="row g-4" id="disasterGrid"></div>`;
    renderDisasterCards(disasters);
}

async function filterDisasters() {
    const q = document.getElementById('disasterSearch').value;
    const catId = document.getElementById('catFilter').value;
    let url = '/disasters';
    if (q) url += `?q=${encodeURIComponent(q)}`;
    else if (catId) url += `?categoryId=${catId}`;
    const res = await apiFetch(url);
    renderDisasterCards(await res.json());
}

function renderDisasterCards(list) {
    const lang = getLang();
    const grid = document.getElementById('disasterGrid');
    if (list.length === 0) {
        grid.innerHTML = '<div class="col-12 text-center text-muted py-4">No matching disasters found.</div>';
        return;
    }
    grid.innerHTML = list.map(d => `
        <div class="col-md-6 col-lg-4">
            <div class="card feature-card h-100 p-3">
                <span class="badge bg-light-blue text-navy align-self-start mb-2">${d.category.name}</span>
                <h5 class="fw-bold text-navy">${lang === 'ta' && d.titleTa ? d.titleTa : d.title}</h5>
                <p class="small text-muted flex-grow-1">${lang === 'ta' && d.summaryTa ? d.summaryTa : d.summary}</p>
                <button class="btn btn-outline-primary btn-sm mt-2" onclick='openDisasterModal(${JSON.stringify(d).replace(/'/g, "&#39;")})'>
                    <i class="bi bi-book-half me-1"></i>Learn Guidelines
                </button>
            </div>
        </div>`).join('');
}

function openDisasterModal(d) {
    document.getElementById('dmTitle').textContent = d.title;
    document.getElementById('dmBody').innerHTML = `
        <p>${d.summary}</p>
        <div class="row g-3 mb-3">
            <div class="col-md-6"><div class="p-3 bg-light rounded"><strong>Causes:</strong><br><small>${d.causes}</small></div></div>
            <div class="col-md-6"><div class="p-3 bg-light rounded"><strong>Warning Signs:</strong><br><small>${d.warningSigns}</small></div></div>
        </div>
        <div class="accordion mb-3" id="phaseAcc">
            <div class="accordion-item"><h2 class="accordion-header"><button class="accordion-button" data-bs-toggle="collapse" data-bs-target="#p1">1. Before Disaster (Preparation)</button></h2><div id="p1" class="accordion-collapse collapse show"><div class="accordion-body">${d.beforePrecautions}</div></div></div>
            <div class="accordion-item"><h2 class="accordion-header"><button class="accordion-button collapsed" data-bs-toggle="collapse" data-bs-target="#p2">2. During Disaster (Immediate Action)</button></h2><div id="p2" class="accordion-collapse collapse"><div class="accordion-body fw-semibold text-danger">${d.duringInstructions}</div></div></div>
            <div class="accordion-item"><h2 class="accordion-header"><button class="accordion-button collapsed" data-bs-toggle="collapse" data-bs-target="#p3">3. After Disaster (Recovery)</button></h2><div id="p3" class="accordion-collapse collapse"><div class="accordion-body">${d.afterPrecautions}</div></div></div>
        </div>
        <div class="alert alert-warning small"><strong><i class="bi bi-lightbulb me-1"></i>Safety Tip:</strong> ${d.safetyTips}</div>
        ${d.videoUrl ? `<div class="ratio ratio-16x9"><iframe src="${d.videoUrl}" allowfullscreen></iframe></div>` : ''}
        <div class="text-muted small mt-2">Reviewed by: ${d.reviewedBy || 'NDMA Guidelines'}</div>`;
    document.getElementById('dmCompleteBtn').onclick = async () => {
        const res = await apiFetch(`/progress/${d.id}/complete`, { method: 'POST' });
        const data = await res.json();
        user.points = data.points;
        localStorage.setItem('dpres_user', JSON.stringify(user));
        showToast('Module completed! +20 Learning Points awarded.', 'success');
        bootstrap.Modal.getInstance(document.getElementById('disasterModal')).hide();
    };
    new bootstrap.Modal(document.getElementById('disasterModal')).show();
}

async function loadFirstAid(container) {
    const res = await apiFetch('/first-aid');
    const items = await res.json();
    const lang = getLang();
    container.innerHTML = `
        <div class="alert alert-info small mb-4"><i class="bi bi-info-circle-fill me-2"></i><strong>Medical Disclaimer:</strong> First-aid content is for educational awareness only and does not replace professional medical assistance. In emergencies, call <strong>108</strong> or <strong>112</strong>.</div>
        <div class="row g-4">
            ${items.map(f => `
                <div class="col-md-6">
                    <div class="card feature-card p-4 h-100">
                        <div class="d-flex align-items-center gap-3 mb-2">
                            <i class="bi ${f.iconClass || 'bi-heart-pulse'} fs-2 text-danger"></i>
                            <div><h5 class="fw-bold mb-0">${lang === 'ta' && f.titleTa ? f.titleTa : f.title}</h5><small class="text-muted">${f.category}</small></div>
                        </div>
                        <p class="small mb-2">${lang === 'ta' && f.stepsTa ? f.stepsTa : f.steps}</p>
                        <div class="small text-danger bg-light p-2 rounded"><strong>Avoid:</strong> ${f.doNotDo}</div>
                    </div>
                </div>`).join('')}
        </div>`;
}

async function loadDrills(container) {
    const res = await apiFetch('/drills');
    const drills = await res.json();
    const canManage = user.role === 'ADMIN' || user.role === 'TEACHER';
    container.innerHTML = `
        ${canManage ? `
        <div class="card kpi-card p-4 mb-4">
            <h6 class="fw-bold text-navy mb-3">Schedule New Mock Drill</h6>
            <form id="drillForm" class="row g-2">
                <div class="col-md-4"><input type="text" id="dTitle" class="form-control" placeholder="Drill Title" required></div>
                <div class="col-md-3"><input type="datetime-local" id="dDate" class="form-control" required></div>
                <div class="col-md-3"><input type="text" id="dGroup" class="form-control" placeholder="Target Class/Group" required></div>
                <div class="col-md-2"><button class="btn btn-teal w-100">Schedule</button></div>
            </form>
        </div>` : ''}
        <div class="card kpi-card p-4 mb-4">
            <h6 class="fw-bold text-navy mb-3">Mock Drill Schedule & History</h6>
            <div class="table-responsive"><table class="table align-middle">
                <thead><tr><th>Title</th><th>Target Group</th><th>Scheduled</th><th>Status</th>${canManage ? '<th>Actions</th>' : ''}</tr></thead>
                <tbody>${drills.map(d => `
                    <tr>
                        <td class="fw-semibold">${d.title}</td>
                        <td>${d.targetGroup}</td>
                        <td>${new Date(d.scheduledAt).toLocaleString()}</td>
                        <td><span class="badge ${d.status === 'COMPLETED' ? 'bg-success' : (d.status === 'CANCELLED' ? 'bg-secondary' : 'bg-warning text-dark')}">${d.status}</span></td>
                        ${canManage ? `<td>
                            <button class="btn btn-sm btn-outline-primary me-1" onclick="openDrillRecordForm(${d.id}, '${d.title.replace(/'/g, "\\'")}')">Record</button>
                            <button class="btn btn-sm btn-outline-info me-1" onclick="viewDrillRecords(${d.id})">Logs</button>
                            ${d.status === 'SCHEDULED' ? `<button class="btn btn-sm btn-outline-danger" onclick="cancelDrill(${d.id})">Cancel</button>` : ''}
                        </td>` : ''}
                    </tr>`).join('')}</tbody>
            </table></div>
        </div>
        <div id="drillRecordArea"></div>`;
    if (canManage) {
        document.getElementById('drillForm').addEventListener('submit', async (ev) => {
            ev.preventDefault();
            await apiFetch('/drills', {
                method: 'POST',
                body: JSON.stringify({
                    title: document.getElementById('dTitle').value,
                    scheduledAt: document.getElementById('dDate').value,
                    targetGroup: document.getElementById('dGroup').value
                })
            });
            showToast('Mock drill scheduled!');
            loadDrills(container);
        });
    }
}

function openDrillRecordForm(drillId, title) {
    const area = document.getElementById('drillRecordArea');
    area.innerHTML = `
        <div class="card kpi-card p-4">
            <h6 class="fw-bold text-navy mb-3">Record Observations: ${title}</h6>
            <form id="recForm" class="row g-2">
                <div class="col-md-3"><input type="number" id="rCount" class="form-control form-control-sm" placeholder="Participants Count" required min="1"></div>
                <div class="col-md-3"><input type="number" step="0.1" id="rTime" class="form-control form-control-sm" placeholder="Evacuation Time (mins)" required></div>
                <div class="col-md-6"><input type="text" id="rObs" class="form-control form-control-sm" placeholder="Observations & remarks" required></div>
                <div class="col-md-9"><input type="text" id="rImp" class="form-control form-control-sm" placeholder="Areas for improvement"></div>
                <div class="col-md-3"><button class="btn btn-teal btn-sm w-100">Save Record</button></div>
            </form>
        </div>`;
    document.getElementById('recForm').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        await apiFetch(`/drills/${drillId}/records`, {
            method: 'POST',
            body: JSON.stringify({
                participantsCount: parseInt(document.getElementById('rCount').value),
                evacuationTimeMinutes: parseFloat(document.getElementById('rTime').value),
                observations: document.getElementById('rObs').value,
                improvementAreas: document.getElementById('rImp').value
            })
        });
        showToast('Drill observations recorded!');
        loadDrills(document.getElementById('sectionContainer'));
    });
}

async function viewDrillRecords(drillId) {
    const res = await apiFetch(`/drills/${drillId}/records`);
    const recs = await res.json();
    const area = document.getElementById('drillRecordArea');
    area.innerHTML = `
        <div class="card kpi-card p-4">
            <h6 class="fw-bold text-navy mb-3">Drill Execution Logs</h6>
            ${recs.length === 0 ? '<p class="text-muted small mb-0">No observations recorded yet.</p>' : recs.map(r => `
                <div class="p-3 bg-light rounded mb-2">
                    <strong>Participants:</strong> ${r.participantsCount} • <strong>Evacuation Time:</strong> ${r.evacuationTimeMinutes} mins<br>
                    <small><strong>Observations:</strong> ${r.observations}</small><br>
                    <small class="text-muted"><strong>Improvements:</strong> ${r.improvementAreas || 'None'}</small>
                </div>`).join('')}
        </div>`;
}

async function cancelDrill(drillId) {
    await apiFetch(`/drills/${drillId}/status`, { method: 'PUT', body: JSON.stringify({ status: 'CANCELLED' }) });
    showToast('Drill cancelled.', 'warning');
    loadDrills(document.getElementById('sectionContainer'));
}

async function loadContacts(container) {
    const res = await apiFetch('/contacts');
    const contacts = await res.json();
    const isAdmin = user.role === 'ADMIN';
    container.innerHTML = `
        ${isAdmin ? `
        <div class="card kpi-card p-4 mb-4">
            <h6 class="fw-bold text-navy mb-3">Add Emergency Contact (Admin)</h6>
            <form id="contactForm" class="row g-2">
                <div class="col-md-3"><input type="text" id="cName" class="form-control" placeholder="Contact Name" required></div>
                <div class="col-md-3"><input type="text" id="cPhone" class="form-control" placeholder="Phone Number" required></div>
                <div class="col-md-2"><select id="cCat" class="form-select"><option value="INSTITUTIONAL">INSTITUTIONAL</option><option value="NATIONAL">NATIONAL</option><option value="FIRE">FIRE</option><option value="AMBULANCE">AMBULANCE</option><option value="POLICE">POLICE</option></select></div>
                <div class="col-md-2"><input type="text" id="cDesc" class="form-control" placeholder="Description"></div>
                <div class="col-md-2"><button class="btn btn-teal w-100">Add</button></div>
            </form>
        </div>` : ''}
        <div class="row g-3">${contacts.map(c => `
        <div class="col-md-4">
            <div class="card feature-card p-3 h-100">
                <div class="d-flex justify-content-between align-items-start mb-2">
                    <span class="badge bg-navy">${c.category}</span>
                    ${isAdmin ? `<button class="btn btn-sm btn-outline-danger" onclick="deleteContact(${c.id})"><i class="bi bi-trash"></i></button>` : ''}
                </div>
                <h6 class="fw-bold">${c.name}</h6>
                <p class="small text-muted flex-grow-1">${c.description || ''}</p>
                <a href="tel:${c.phoneNumber}" class="btn btn-teal btn-sm"><i class="bi bi-telephone-fill me-2"></i>${c.phoneNumber}</a>
            </div>
        </div>`).join('')}</div>`;
    if (isAdmin) {
        document.getElementById('contactForm').addEventListener('submit', async (ev) => {
            ev.preventDefault();
            await apiFetch('/contacts', {
                method: 'POST',
                body: JSON.stringify({
                    name: document.getElementById('cName').value,
                    phoneNumber: document.getElementById('cPhone').value,
                    category: document.getElementById('cCat').value,
                    description: document.getElementById('cDesc').value
                })
            });
            loadContacts(container);
        });
    }
}

async function deleteContact(id) {
    await apiFetch(`/contacts/${id}`, { method: 'DELETE' });
    loadContacts(document.getElementById('sectionContainer'));
}

async function loadChecklist(container, filter = 'ALL') {
    const res = await apiFetch('/checklists');
    const items = await res.json();
    const doneCount = items.filter(i => i.completed).length;
    const pct = items.length > 0 ? Math.round((doneCount / items.length) * 100) : 0;
    const filtered = items.filter(i => filter === 'ALL' || (filter === 'DONE' ? i.completed : !i.completed));

    container.innerHTML = `
        <div class="card kpi-card p-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <h5 class="fw-bold text-navy mb-0">Personal Emergency Preparedness Checklist</h5>
                <span class="badge bg-teal fs-6">${doneCount}/${items.length} (${pct}%)</span>
            </div>
            <div class="progress mb-3" style="height: 8px;"><div class="progress-bar bg-teal" style="width: ${pct}%"></div></div>
            <div class="d-flex gap-2 mb-3">
                <button class="btn btn-sm ${filter === 'ALL' ? 'btn-teal' : 'btn-outline-secondary'}" onclick="loadChecklist(document.getElementById('sectionContainer'), 'ALL')">All</button>
                <button class="btn btn-sm ${filter === 'PENDING' ? 'btn-teal' : 'btn-outline-secondary'}" onclick="loadChecklist(document.getElementById('sectionContainer'), 'PENDING')">Pending</button>
                <button class="btn btn-sm ${filter === 'DONE' ? 'btn-teal' : 'btn-outline-secondary'}" onclick="loadChecklist(document.getElementById('sectionContainer'), 'DONE')">Completed</button>
            </div>
            <form id="chkForm" class="row g-2 mb-3">
                <div class="col-md-3"><input type="text" id="chkCat" class="form-control form-control-sm" placeholder="Category (e.g. Kit)" required></div>
                <div class="col-md-7"><input type="text" id="chkText" class="form-control form-control-sm" placeholder="Add preparedness item..." required></div>
                <div class="col-md-2"><button class="btn btn-teal btn-sm w-100">Add Item</button></div>
            </form>
            <div class="list-group">
                ${filtered.length === 0 ? '<div class="text-muted small py-3 text-center">No items in this filter.</div>' : filtered.map(i => `
                    <label class="list-group-item d-flex align-items-center gap-3">
                        <input class="form-check-input mt-0" type="checkbox" ${i.completed ? 'checked' : ''} onchange="toggleCheck(${i.id}, '${filter}')">
                        <span class="${i.completed ? 'text-decoration-line-through text-muted' : ''}"><strong>[${i.category}]</strong> ${i.itemText}</span>
                    </label>`).join('')}
            </div>
        </div>`;
    document.getElementById('chkForm').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        await apiFetch('/checklists', {
            method: 'POST',
            body: JSON.stringify({
                category: document.getElementById('chkCat').value,
                itemText: document.getElementById('chkText').value
            })
        });
        showToast('Checklist item added!');
        loadChecklist(container, filter);
    });
}

async function toggleCheck(id, filter = 'ALL') {
    await apiFetch(`/checklists/${id}/toggle`, { method: 'PUT' });
    loadChecklist(document.getElementById('sectionContainer'), filter);
}

function loadAssistant(container) {
    const suggestions = [
        'What should I do during an earthquake?',
        'How to prepare an emergency kit?',
        'What are tsunami warning signs?',
        'What should I do during a fire?'
    ];
    container.innerHTML = `
        <div class="card kpi-card p-4">
            <h5 class="fw-bold text-navy mb-2"><i class="bi bi-robot text-teal me-2"></i>AI Disaster Learning Assistant</h5>
            <p class="small text-muted mb-2">Educational guidance based on official NDMA/IMD protocols. For real-time emergencies, always dial <strong>112</strong>.</p>
            <div class="d-flex flex-wrap gap-2 mb-3">
                ${suggestions.map(q => `<button class="btn btn-sm btn-outline-primary" onclick="askSuggested('${q}')">${q}</button>`).join('')}
            </div>
            <div class="chat-box mb-3" id="chatBox">
                <div class="chat-msg-bot">Hello! I am your Disaster Preparedness Assistant. How can I help you stay safe today?</div>
            </div>
            <form id="chatForm" class="input-group">
                <input type="text" id="chatInput" class="form-control" placeholder="Ask a disaster safety question..." required>
                <button class="btn btn-teal">Send</button>
            </form>
        </div>`;
    document.getElementById('chatForm').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const input = document.getElementById('chatInput');
        const q = input.value;
        input.value = '';
        await sendChatQuestion(q);
    });
}

async function askSuggested(q) {
    await sendChatQuestion(q);
}

async function sendChatQuestion(q) {
    const box = document.getElementById('chatBox');
    box.innerHTML += `<div class="chat-msg-user">${q}</div>`;
    box.scrollTop = box.scrollHeight;
    try {
        const res = await apiFetch('/assistant/ask', { method: 'POST', body: JSON.stringify({ question: q }) });
        const data = await res.json();
        box.innerHTML += `<div class="chat-msg-bot">${data.answer}<div class="text-muted mt-1" style="font-size:0.7rem;">${data.disclaimer}</div></div>`;
    } catch {
        box.innerHTML += `<div class="chat-msg-bot text-danger">Unable to reach assistant right now.</div>`;
    }
    box.scrollTop = box.scrollHeight;
}

function showToast(message, type = 'success') {
    const container = document.getElementById('toastContainer');
    if (!container) return;
    const id = 'toast_' + Date.now();
    container.insertAdjacentHTML('beforeend', `
        <div id="${id}" class="toast align-items-center text-bg-${type} border-0" role="alert">
            <div class="d-flex"><div class="toast-body">${message}</div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button></div>
        </div>`);
    const el = document.getElementById(id);
    const t = new bootstrap.Toast(el, { delay: 3000 });
    t.show();
    el.addEventListener('hidden.bs.toast', () => el.remove());
}

function openProfileModal() {
    document.getElementById('profName').value = user.fullName || '';
    document.getElementById('profDept').value = user.departmentOrGrade || '';
    new bootstrap.Modal(document.getElementById('profileModal')).show();
}

document.addEventListener('DOMContentLoaded', () => {
    const pf = document.getElementById('profileForm');
    if (pf) {
        pf.addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const res = await apiFetch('/users/profile', {
                method: 'PUT',
                body: JSON.stringify({
                    fullName: document.getElementById('profName').value,
                    departmentOrGrade: document.getElementById('profDept').value
                })
            });
            if (res.ok) {
                const updated = await res.json();
                user.fullName = updated.fullName;
                user.departmentOrGrade = updated.departmentOrGrade;
                localStorage.setItem('dpres_user', JSON.stringify(user));
                document.getElementById('welcomeText').textContent = `Welcome, ${user.fullName}`;
                showToast('Profile updated successfully!');
                bootstrap.Modal.getInstance(document.getElementById('profileModal')).hide();
            } else {
                showToast('Failed to update profile.', 'danger');
            }
        });
    }
    const pwf = document.getElementById('passwordForm');
    if (pwf) {
        pwf.addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const res = await apiFetch('/users/change-password', {
                method: 'PUT',
                body: JSON.stringify({
                    oldPassword: document.getElementById('oldPass').value,
                    newPassword: document.getElementById('newPass').value
                })
            });
            const data = await res.json();
            if (res.ok) {
                pwf.reset();
                showToast('Password updated successfully!');
            } else {
                showToast(data.error || 'Password update failed.', 'danger');
            }
        });
    }
});

async function loadAdminPanel(container) {
    const [spRes, uRes, iRes] = await Promise.all([
        apiFetch('/users/students-progress'),
        user.role === 'ADMIN' ? apiFetch('/users') : Promise.resolve(null),
        user.role === 'ADMIN' ? apiFetch('/institutions') : Promise.resolve(null)
    ]);
    const students = await spRes.json();
    const users = uRes ? await uRes.json() : [];
    const institutions = iRes ? await iRes.json() : [];

    container.innerHTML = `
        <div class="card kpi-card p-4 mb-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                <h5 class="fw-bold text-navy mb-0">Export Preparedness Reports</h5>
                <div class="d-flex gap-2">
                    <button class="btn btn-outline-success btn-sm" onclick="downloadReport('/api/reports/export/csv', 'preparedness_report.csv')"><i class="bi bi-filetype-csv me-1"></i>Export CSV</button>
                    <button class="btn btn-outline-danger btn-sm" onclick="downloadReport('/api/reports/export/pdf', 'preparedness_report.pdf')"><i class="bi bi-filetype-pdf me-1"></i>Export PDF</button>
                </div>
            </div>
        </div>
        ${user.role === 'ADMIN' ? `
        <div class="card kpi-card p-4 mb-4">
            <h5 class="fw-bold text-navy mb-3">Institution Management</h5>
            <form id="instForm" class="row g-2 mb-3">
                <div class="col-md-4"><input type="text" id="iName" class="form-control form-control-sm" placeholder="Institution Name" required></div>
                <div class="col-md-2"><select id="iType" class="form-select form-select-sm"><option value="College">College</option><option value="School">School</option></select></div>
                <div class="col-md-2"><input type="text" id="iCity" class="form-control form-control-sm" placeholder="City" required></div>
                <div class="col-md-2"><input type="text" id="iState" class="form-control form-control-sm" placeholder="State" required></div>
                <div class="col-md-2"><button class="btn btn-teal btn-sm w-100">Add Institution</button></div>
            </form>
            <div class="table-responsive"><table class="table table-sm align-middle mb-0">
                <thead><tr><th>Name</th><th>Type</th><th>City</th><th>State</th></tr></thead>
                <tbody>${institutions.map(i => `<tr><td class="fw-semibold">${i.name}</td><td>${i.type}</td><td>${i.city || '-'}</td><td>${i.state || '-'}</td></tr>`).join('')}</tbody>
            </table></div>
        </div>` : ''}
        <div class="card kpi-card p-4 mb-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <h5 class="fw-bold text-navy mb-0">Student Progress Monitoring</h5>
                <input type="text" id="studentSearch" class="form-control form-control-sm" style="max-width:240px;" placeholder="Search student..." oninput="filterStudentTable(this.value)">
            </div>
            <div class="table-responsive"><table class="table table-sm align-middle" id="studentProgressTable">
                <thead><tr><th>Name</th><th>Dept / Grade</th><th>Points</th><th>Modules</th><th>Quizzes</th><th>Avg Score</th></tr></thead>
                <tbody>${students.map(s => `
                    <tr>
                        <td class="fw-semibold">${s.fullName}<div class="small text-muted">${s.email}</div></td>
                        <td>${s.departmentOrGrade}</td>
                        <td><span class="badge bg-warning text-dark">${s.points}</span></td>
                        <td>${s.completedDisasters}/${s.totalDisasters}</td>
                        <td>${s.quizAttemptsCount}</td>
                        <td><span class="badge bg-teal">${s.averageQuizScore}%</span></td>
                    </tr>`).join('')}</tbody>
            </table></div>
        </div>
        ${user.role === 'ADMIN' ? `
        <div class="card kpi-card p-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <h5 class="fw-bold text-navy mb-0">User Management (Admin)</h5>
                <input type="text" class="form-control form-control-sm" style="max-width:220px;" placeholder="Search users..." oninput="filterUsersTable(this.value)">
            </div>
            <form id="createUserForm" class="row g-2 mb-3">
                <div class="col-md-3"><input type="text" id="uName" class="form-control form-control-sm" placeholder="Full Name" required></div>
                <div class="col-md-3"><input type="email" id="uEmail" class="form-control form-control-sm" placeholder="Email" required></div>
                <div class="col-md-2"><input type="password" id="uPass" class="form-control form-control-sm" placeholder="Password" required minlength="6"></div>
                <div class="col-md-2"><select id="uRole" class="form-select form-select-sm"><option value="STUDENT">STUDENT</option><option value="TEACHER">TEACHER</option><option value="ADMIN">ADMIN</option></select></div>
                <div class="col-md-2"><button class="btn btn-teal btn-sm w-100">Create User</button></div>
            </form>
            <div class="table-responsive"><table class="table table-sm align-middle" id="allUsersTable">
                <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Dept/Grade</th><th>Status</th><th>Action</th></tr></thead>
                <tbody>${users.map(u => `
                    <tr>
                        <td>${u.fullName}</td><td>${u.email}</td><td><span class="badge bg-navy">${u.role.name}</span></td>
                        <td>${u.departmentOrGrade || '-'}</td>
                        <td><span class="badge ${u.active ? 'bg-success' : 'bg-secondary'}">${u.active ? 'Active' : 'Disabled'}</span></td>
                        <td><button class="btn btn-sm btn-outline-warning" onclick="toggleUser(${u.id})">Toggle</button></td>
                    </tr>`).join('')}</tbody>
            </table></div>
        </div>` : ''}`;

    if (user.role === 'ADMIN') {
        document.getElementById('instForm').addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const res = await apiFetch('/institutions', {
                method: 'POST',
                body: JSON.stringify({
                    name: document.getElementById('iName').value,
                    type: document.getElementById('iType').value,
                    city: document.getElementById('iCity').value,
                    state: document.getElementById('iState').value
                })
            });
            if (res.ok) { showToast('Institution added!'); loadAdminPanel(container); }
        });
        document.getElementById('createUserForm').addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const res = await apiFetch('/users', {
                method: 'POST',
                body: JSON.stringify({
                    fullName: document.getElementById('uName').value,
                    email: document.getElementById('uEmail').value,
                    password: document.getElementById('uPass').value,
                    role: document.getElementById('uRole').value
                })
            });
            const data = await res.json();
            if (res.ok) { showToast('User created!'); loadAdminPanel(container); }
            else { showToast(data.error || 'Failed to create user', 'danger'); }
        });
    }
}

function filterUsersTable(query) {
    const q = query.toLowerCase();
    document.querySelectorAll('#allUsersTable tbody tr').forEach(tr => {
        tr.style.display = tr.textContent.toLowerCase().includes(q) ? '' : 'none';
    });
}

function filterStudentTable(query) {
    const q = query.toLowerCase();
    document.querySelectorAll('#studentProgressTable tbody tr').forEach(tr => {
        tr.style.display = tr.textContent.toLowerCase().includes(q) ? '' : 'none';
    });
}

async function toggleUser(id) {
    await apiFetch(`/users/${id}/toggle-status`, { method: 'PUT' });
    loadAdminPanel(document.getElementById('sectionContainer'));
}

async function downloadReport(url, filename) {
    const res = await fetch(url, { headers: { 'Authorization': `Bearer ${getToken()}` } });
    const blob = await res.blob();
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    a.click();
}
