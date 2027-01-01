let activeQuizData = null;
let activeAnswers = {};
let currentQIndex = 0;
let quizTimerInterval = null;
let remainingSeconds = 0;

async function loadQuizzes(container, selectedCategory = 'ALL') {
    if (quizTimerInterval) {
        clearInterval(quizTimerInterval);
        quizTimerInterval = null;
    }
    try {
        const [statsRes, quizzesRes] = await Promise.all([
            apiFetch('/quizzes/dashboard-stats'),
            apiFetch(`/quizzes${selectedCategory !== 'ALL' ? '?category=' + encodeURIComponent(selectedCategory) : ''}`)
        ]);
        if (!statsRes.ok || !quizzesRes.ok) {
            throw new Error('Failed to load quiz data from server.');
        }
        const stats = await statsRes.json();
        const quizzes = await quizzesRes.json();
        const canManage = user.role === 'ADMIN' || user.role === 'TEACHER';
        const categories = ['ALL', 'Earthquake', 'Flood', 'Cyclone', 'Fire', 'Industrial', 'General'];

        container.innerHTML = `
            <!-- KPI Row -->
            <div class="row g-3 mb-4">
                <div class="col-md-2 col-6"><div class="card kpi-card p-3"><small class="text-muted">Available</small><h4 class="fw-bold text-navy mb-0">${stats.availableQuizzes}</h4></div></div>
                <div class="col-md-2 col-6"><div class="card kpi-card p-3"><small class="text-muted">Completed</small><h4 class="fw-bold text-teal mb-0">${stats.completedQuizzes}</h4></div></div>
                <div class="col-md-2 col-6"><div class="card kpi-card p-3"><small class="text-muted">Pending</small><h4 class="fw-bold text-warning mb-0">${stats.pendingQuizzes}</h4></div></div>
                <div class="col-md-3 col-6"><div class="card kpi-card p-3"><small class="text-muted">Average Score</small><h4 class="fw-bold text-primary mb-0">${stats.averageScore}%</h4></div></div>
                <div class="col-md-3 col-12"><div class="card kpi-card p-3"><small class="text-muted">Highest Score</small><h4 class="fw-bold text-success mb-0">${stats.highestScore}%</h4></div></div>
            </div>

            ${canManage ? `
            <div class="card kpi-card p-4 mb-4">
                <h6 class="fw-bold text-navy mb-3"><i class="bi bi-plus-circle me-2 text-teal"></i>Create New Quiz (Teacher / Admin)</h6>
                <form id="createQuizForm" class="row g-2">
                    <div class="col-md-4"><input type="text" id="qTitle" class="form-control form-control-sm" placeholder="Quiz Title" required></div>
                    <div class="col-md-2">
                        <select id="qCat" class="form-select form-select-sm">
                            <option value="Earthquake">Earthquake</option>
                            <option value="Flood">Flood</option>
                            <option value="Cyclone">Cyclone</option>
                            <option value="Fire">Fire</option>
                            <option value="Industrial">Industrial</option>
                            <option value="General">General</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <select id="qDiff" class="form-select form-select-sm">
                            <option value="EASY">EASY</option>
                            <option value="MEDIUM" selected>MEDIUM</option>
                            <option value="HARD">HARD</option>
                        </select>
                    </div>
                    <div class="col-md-2"><input type="number" id="qDur" class="form-control form-control-sm" value="10" min="1" placeholder="Mins" required></div>
                    <div class="col-md-2"><input type="number" id="qPass" class="form-control form-control-sm" value="60" min="1" max="100" placeholder="Pass %" required></div>
                    <div class="col-12"><input type="text" id="qQues" class="form-control form-control-sm" placeholder="Scenario Question Text" required></div>
                    <div class="col-md-3"><input type="text" id="qOpt1" class="form-control form-control-sm" placeholder="Option A (Correct)" required></div>
                    <div class="col-md-3"><input type="text" id="qOpt2" class="form-control form-control-sm" placeholder="Option B" required></div>
                    <div class="col-md-3"><input type="text" id="qOpt3" class="form-control form-control-sm" placeholder="Option C" required></div>
                    <div class="col-md-3"><input type="text" id="qOpt4" class="form-control form-control-sm" placeholder="Option D" required></div>
                    <div class="col-12"><button class="btn btn-teal btn-sm">Publish Quiz</button></div>
                </form>
            </div>` : ''}

            <!-- Category Filters & Search -->
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
                <div class="d-flex flex-wrap gap-2">
                    ${categories.map(c => `
                        <button class="btn btn-sm ${selectedCategory === c ? 'btn-teal' : 'btn-outline-secondary'}"
                                onclick="loadQuizzes(document.getElementById('sectionContainer'), '${c}')">${c}</button>
                    `).join('')}
                </div>
                <input type="text" id="quizSearchInput" class="form-control form-control-sm" style="max-width:220px;" placeholder="Search quizzes..." oninput="filterQuizCards(this.value)">
            </div>
            <div id="editQuizArea" class="mb-4"></div>

            <!-- Quiz Cards -->
            <div class="row g-4 mb-4" id="quizCardsGrid">
                ${quizzes.length === 0 ? '<div class="col-12 text-center text-muted py-4">No quizzes found in this category.</div>' : quizzes.map(q => `
                    <div class="col-md-6 col-lg-4 quiz-card-col">
                        <div class="card feature-card p-4 h-100 d-flex flex-column">
                            <div class="d-flex justify-content-between align-items-start mb-2">
                                <span class="badge bg-navy">${q.categoryName}</span>
                                <div>
                                    <span class="badge ${q.attempted ? 'bg-success' : 'bg-warning text-dark'}">${q.attempted ? 'Completed' : 'Pending'}</span>
                                    ${canManage ? `<button class="btn btn-sm btn-outline-primary ms-1 py-0 px-1" title="Edit" onclick="editQuiz(${q.id})"><i class="bi bi-pencil"></i></button><button class="btn btn-sm btn-outline-danger ms-1 py-0 px-1" title="Delete" onclick="deleteQuiz(${q.id})"><i class="bi bi-trash"></i></button>` : ''}
                                </div>
                            </div>
                            <h5 class="fw-bold text-navy">${q.title}</h5>
                            <p class="small text-muted flex-grow-1">${q.description || ''}</p>
                            <div class="small text-muted mb-3">
                                <i class="bi bi-list-check me-1"></i>${q.questionCount} Qs •
                                <i class="bi bi-clock me-1"></i>${q.timeLimitMinutes}m •
                                <i class="bi bi-award me-1"></i>Pass: ${q.passingPercentage}%
                            </div>
                            <button class="btn btn-teal btn-sm w-100" onclick="startQuiz(${q.id})">
                                <i class="bi bi-play-fill me-1"></i>${q.attempted ? 'Retake Assessment' : 'Start Quiz'}
                            </button>
                        </div>
                    </div>`).join('')}
            </div>

            <!-- Recent Assessment History -->
            <div class="card kpi-card p-4">
                <h6 class="fw-bold text-navy mb-3">Recent Assessment History</h6>
                ${stats.recentAttempts.length === 0 ? '<p class="text-muted small mb-0">No assessments completed yet.</p>' : `
                <div class="table-responsive"><table class="table table-sm align-middle mb-0">
                    <thead><tr><th>Quiz</th><th>Category</th><th>Score</th><th>%</th><th>Status</th><th>Date</th><th>Action</th></tr></thead>
                    <tbody>${stats.recentAttempts.map(a => `
                        <tr>
                            <td class="fw-semibold">${a.quiz.title}</td>
                            <td><span class="badge bg-light text-navy border">${a.quiz.categoryName || 'General'}</span></td>
                            <td>${a.score}/${a.totalMarks}</td>
                            <td>${a.percentage}%</td>
                            <td><span class="badge ${a.passed ? 'bg-success' : 'bg-danger'}">${a.passed ? 'Passed' : 'Failed'}</span></td>
                            <td>${new Date(a.completedAt).toLocaleDateString()}</td>
                            <td><button class="btn btn-sm btn-outline-primary" onclick="reviewAttempt(${a.id})">Review</button></td>
                        </tr>`).join('')}</tbody>
                </table></div>`}
            </div>`;

        if (canManage) {
            document.getElementById('createQuizForm').addEventListener('submit', async (ev) => {
                ev.preventDefault();
                await apiFetch('/quizzes', {
                    method: 'POST',
                    body: JSON.stringify({
                        title: document.getElementById('qTitle').value,
                        categoryName: document.getElementById('qCat').value,
                        difficulty: document.getElementById('qDiff').value,
                        timeLimitMinutes: parseInt(document.getElementById('qDur').value),
                        passingPercentage: parseFloat(document.getElementById('qPass').value),
                        description: 'Published by ' + user.fullName,
                        questions: [{
                            questionText: document.getElementById('qQues').value,
                            explanation: 'Verified by faculty.',
                            marks: 1,
                            options: [
                                { optionText: document.getElementById('qOpt1').value, correct: true },
                                { optionText: document.getElementById('qOpt2').value, correct: false },
                                { optionText: document.getElementById('qOpt3').value, correct: false },
                                { optionText: document.getElementById('qOpt4').value, correct: false }
                            ]
                        }]
                    })
                });
                loadQuizzes(container, selectedCategory);
            });
        }
    } catch (err) {
        container.innerHTML = `<div class="alert alert-danger">Error loading Quizzes & Assessments: ${err.message}</div>`;
    }
}

async function startQuiz(quizId) {
    const container = document.getElementById('sectionContainer');
    container.innerHTML = '<div class="text-center py-5"><div class="spinner-border text-teal"></div></div>';
    const res = await apiFetch(`/quizzes/${quizId}/start`, { method: 'POST' });
    activeQuizData = await res.json();
    activeAnswers = {};
    currentQIndex = 0;
    remainingSeconds = activeQuizData.remainingSeconds;

    if (quizTimerInterval) clearInterval(quizTimerInterval);
    quizTimerInterval = setInterval(() => {
        remainingSeconds--;
        const timerEl = document.getElementById('quizTimer');
        if (timerEl) {
            const m = Math.floor(Math.max(0, remainingSeconds) / 60);
            const s = Math.max(0, remainingSeconds) % 60;
            timerEl.textContent = `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
        }
        if (remainingSeconds <= 0) {
            clearInterval(quizTimerInterval);
            submitQuizAnswers(true);
        }
    }, 1000);

    renderQuizQuestion();
}

function renderQuizQuestion() {
    const container = document.getElementById('sectionContainer');
    const q = activeQuizData.questions[currentQIndex];
    const total = activeQuizData.questions.length;
    const answeredCount = Object.keys(activeAnswers).length;
    const m = Math.floor(Math.max(0, remainingSeconds) / 60);
    const s = Math.max(0, remainingSeconds) % 60;

    container.innerHTML = `
        <div class="card kpi-card p-4">
            <div class="d-flex flex-wrap justify-content-between align-items-center border-bottom pb-3 mb-3 gap-2">
                <div>
                    <span class="badge bg-navy mb-1">${activeQuizData.categoryName}</span>
                    <h5 class="fw-bold text-navy mb-0">${activeQuizData.title}</h5>
                </div>
                <div class="d-flex align-items-center gap-3">
                    <span class="badge bg-danger fs-6 px-3 py-2"><i class="bi bi-stopwatch me-1"></i><span id="quizTimer">${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}</span></span>
                    <button class="btn btn-outline-secondary btn-sm" onclick="loadQuizzes(document.getElementById('sectionContainer'))">Exit</button>
                </div>
            </div>

            <div class="progress mb-3" style="height: 8px;">
                <div class="progress-bar bg-teal" style="width: ${Math.round((answeredCount / total) * 100)}%"></div>
            </div>

            <div class="d-flex flex-wrap gap-1 mb-4">
                ${activeQuizData.questions.map((item, idx) => `
                    <button class="btn btn-sm ${idx === currentQIndex ? 'btn-dark' : (activeAnswers[item.id] ? 'btn-teal' : 'btn-outline-secondary')}"
                            onclick="currentQIndex=${idx}; renderQuizQuestion();">${idx + 1}</button>
                `).join('')}
            </div>

            <h6 class="fw-bold mb-3">Question ${currentQIndex + 1} of ${total}</h6>
            <p class="fs-5 mb-4">${q.questionText}</p>

            <div class="d-flex flex-column gap-2 mb-4">
                ${q.options.map(opt => `
                    <label class="p-3 border rounded-3 d-flex align-items-center gap-3 cursor-pointer ${activeAnswers[q.id] === opt.id ? 'bg-light-blue border-primary' : ''}">
                        <input type="radio" name="qOption" value="${opt.id}" ${activeAnswers[q.id] === opt.id ? 'checked' : ''}
                               onchange="activeAnswers[${q.id}]=${opt.id}; renderQuizQuestion();">
                        <span>${opt.optionText}</span>
                    </label>
                `).join('')}
            </div>

            <div class="d-flex justify-content-between">
                <button class="btn btn-outline-secondary" ${currentQIndex === 0 ? 'disabled' : ''} onclick="currentQIndex--; renderQuizQuestion();">Previous</button>
                <div class="d-flex gap-2">
                    ${currentQIndex < total - 1
                        ? `<button class="btn btn-primary" onclick="currentQIndex++; renderQuizQuestion();">Next</button>`
                        : `<button class="btn btn-teal px-4" onclick="confirmSubmitQuiz()">Submit Assessment</button>`}
                </div>
            </div>
        </div>`;
}

function confirmSubmitQuiz() {
    const unanswered = activeQuizData.questions.length - Object.keys(activeAnswers).length;
    const msg = unanswered > 0
        ? `You have ${unanswered} unanswered question(s). Are you sure you want to submit?`
        : 'Are you sure you want to submit your assessment?';
    if (confirm(msg)) {
        submitQuizAnswers(false);
    }
}

async function submitQuizAnswers(autoSubmitted) {
    if (quizTimerInterval) clearInterval(quizTimerInterval);
    const container = document.getElementById('sectionContainer');
    container.innerHTML = '<div class="text-center py-5"><div class="spinner-border text-teal"></div></div>';

    const res = await apiFetch(`/quizzes/${activeQuizData.quizId}/submit`, {
        method: 'POST',
        body: JSON.stringify(activeAnswers)
    });
    const r = await res.json();

    container.innerHTML = `
        <div class="card kpi-card p-4 mb-4">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h4 class="fw-bold text-navy mb-0">${autoSubmitted ? 'Time Expired — ' : ''}Assessment Result</h4>
                <span class="badge fs-6 ${r.passed ? 'bg-success' : 'bg-danger'}">${r.passed ? 'PASSED' : 'FAILED'}</span>
            </div>
            <div class="row g-3 mb-3 text-center">
                <div class="col-md-3 col-6"><div class="p-3 bg-light rounded"><strong>Score</strong><div class="fs-4 fw-bold text-navy">${r.score}/${r.totalMarks}</div></div></div>
                <div class="col-md-3 col-6"><div class="p-3 bg-light rounded"><strong>Percentage</strong><div class="fs-4 fw-bold text-teal">${r.percentage}%</div></div></div>
                <div class="col-md-3 col-6"><div class="p-3 bg-light rounded"><strong>Correct / Wrong</strong><div class="fs-5 fw-bold">${r.correctCount} / ${r.incorrectCount}</div></div></div>
                <div class="col-md-3 col-6"><div class="p-3 bg-light rounded"><strong>Points Earned</strong><div class="fs-4 fw-bold text-warning">+${r.pointsEarned}</div></div></div>
            </div>
            <button class="btn btn-teal btn-sm" onclick="loadQuizzes(document.getElementById('sectionContainer'))">Back to Quiz Dashboard</button>
        </div>
        <div class="card kpi-card p-4">
            <h6 class="fw-bold text-navy mb-3">Answer Review & Explanations</h6>
            ${r.feedback.map((f, idx) => `
                <div class="mb-3 p-3 rounded ${f.correct ? 'bg-success-subtle' : 'bg-danger-subtle'}">
                    <strong>${idx + 1}. ${f.questionText}</strong><br>
                    <small><strong>Your Answer:</strong> ${f.selectedOptionText} | <strong>Correct Answer:</strong> ${f.correctOptionText}</small><br>
                    <small class="text-muted">${f.explanation}</small>
                </div>`).join('')}
        </div>`;
}

async function reviewAttempt(attemptId) {
    const container = document.getElementById('sectionContainer');
    const res = await apiFetch(`/quizzes/attempts/${attemptId}/review`);
    const data = await res.json();
    container.innerHTML = `
        <div class="card kpi-card p-4">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="fw-bold text-navy mb-0">Review: ${data.attempt.quiz.title} (${data.attempt.percentage}%)</h5>
                <button class="btn btn-sm btn-outline-secondary" onclick="loadQuizzes(document.getElementById('sectionContainer'))">Back</button>
            </div>
            ${data.review.map((f, idx) => `
                <div class="mb-3 p-3 rounded ${f.correct ? 'bg-success-subtle' : 'bg-danger-subtle'}">
                    <strong>${idx + 1}. ${f.questionText}</strong><br>
                    <small><strong>Your Answer:</strong> ${f.selectedOptionText} | <strong>Correct Answer:</strong> ${f.correctOptionText}</small><br>
                    <small class="text-muted">${f.explanation}</small>
                </div>`).join('')}
        </div>`;
}

async function deleteQuiz(id) {
    if (!confirm('Delete this quiz?')) return;
    const res = await apiFetch(`/quizzes/${id}`, { method: 'DELETE' });
    if (res.ok) {
        if (typeof showToast === 'function') showToast('Quiz deleted.', 'warning');
        loadQuizzes(document.getElementById('sectionContainer'));
    } else {
        const d = await res.json();
        if (typeof showToast === 'function') showToast(d.error || 'Cannot delete quiz.', 'danger');
    }
}

function filterQuizCards(query) {
    const q = query.toLowerCase();
    document.querySelectorAll('.quiz-card-col').forEach(col => {
        col.style.display = col.textContent.toLowerCase().includes(q) ? '' : 'none';
    });
}

async function editQuiz(id) {
    const res = await apiFetch(`/quizzes/${id}/manage`);
    if (!res.ok) {
        const d = await res.json();
        if (typeof showToast === 'function') showToast(d.error || 'Unauthorized', 'danger');
        return;
    }
    const quiz = await res.json();
    const area = document.getElementById('editQuizArea');
    area.innerHTML = `
        <div class="card kpi-card p-4 border-primary">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h6 class="fw-bold text-navy mb-0">Edit Quiz: ${quiz.title}</h6>
                <button class="btn btn-sm btn-outline-secondary" onclick="document.getElementById('editQuizArea').innerHTML=''">Close</button>
            </div>
            <form id="editQuizForm" class="row g-2">
                <div class="col-md-4"><label class="small">Title</label><input type="text" id="eqTitle" class="form-control form-control-sm" value="${quiz.title}" required></div>
                <div class="col-md-2"><label class="small">Category</label><input type="text" id="eqCat" class="form-control form-control-sm" value="${quiz.categoryName || 'General'}" required></div>
                <div class="col-md-2"><label class="small">Difficulty</label><select id="eqDiff" class="form-select form-select-sm"><option ${quiz.difficulty==='EASY'?'selected':''}>EASY</option><option ${quiz.difficulty==='MEDIUM'?'selected':''}>MEDIUM</option><option ${quiz.difficulty==='HARD'?'selected':''}>HARD</option></select></div>
                <div class="col-md-2"><label class="small">Mins</label><input type="number" id="eqDur" class="form-control form-control-sm" value="${quiz.timeLimitMinutes}" min="1" required></div>
                <div class="col-md-2"><label class="small">Pass %</label><input type="number" id="eqPass" class="form-control form-control-sm" value="${quiz.passingPercentage}" min="1" max="100" required></div>
                <div class="col-12"><label class="small">Description</label><input type="text" id="eqDesc" class="form-control form-control-sm" value="${quiz.description || ''}"></div>
                <div class="col-12 mt-2"><strong class="small">Questions (${quiz.questions.length})</strong> <button type="button" class="btn btn-xs btn-outline-teal btn-sm py-0" onclick="addEditQuestionRow()">+ Add Question</button></div>
                <div id="eqQuestionsList" class="col-12">
                    ${quiz.questions.map((q, idx) => renderEditQuestionRow(q, idx)).join('')}
                </div>
                <div class="col-12 mt-2"><button class="btn btn-teal btn-sm">Save Changes</button></div>
            </form>
        </div>`;

    document.getElementById('editQuizForm').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const rows = document.querySelectorAll('.eq-row');
        const questions = Array.from(rows).map(r => {
            const correctIdx = parseInt(r.querySelector('.eq-correct').value);
            const opts = Array.from(r.querySelectorAll('.eq-opt')).map((o, i) => ({
                optionText: o.value,
                correct: i === correctIdx
            }));
            return {
                questionText: r.querySelector('.eq-qtext').value,
                marks: 1,
                explanation: 'Verified by faculty.',
                options: opts
            };
        });
        const uRes = await apiFetch(`/quizzes/${id}`, {
            method: 'PUT',
            body: JSON.stringify({
                title: document.getElementById('eqTitle').value,
                description: document.getElementById('eqDesc').value,
                categoryName: document.getElementById('eqCat').value,
                difficulty: document.getElementById('eqDiff').value,
                timeLimitMinutes: parseInt(document.getElementById('eqDur').value),
                passingPercentage: parseFloat(document.getElementById('eqPass').value),
                questions
            })
        });
        const data = await uRes.json();
        if (uRes.ok) {
            if (typeof showToast === 'function') showToast(data.message || 'Quiz updated!');
            loadQuizzes(document.getElementById('sectionContainer'));
        } else {
            if (typeof showToast === 'function') showToast(data.error || 'Update failed', 'danger');
        }
    });
}

function renderEditQuestionRow(q = { questionText: '', options: [{optionText:'',correct:true},{optionText:'',correct:false},{optionText:'',correct:false},{optionText:'',correct:false}] }, idx = 0) {
    const correctIdx = Math.max(0, q.options.findIndex(o => o.correct));
    return `
        <div class="eq-row p-2 border rounded mb-2 bg-light">
            <div class="d-flex justify-content-between mb-1">
                <input type="text" class="form-control form-control-sm eq-qtext me-2" placeholder="Question text" value="${q.questionText}" required>
                <button type="button" class="btn btn-sm btn-outline-danger py-0" onclick="this.closest('.eq-row').remove()">Remove</button>
            </div>
            <div class="row g-1">
                ${[0,1,2,3].map(i => `<div class="col-md-3"><input type="text" class="form-control form-control-sm eq-opt" placeholder="Option ${i+1}" value="${q.options[i]?.optionText || ''}" required></div>`).join('')}
            </div>
            <div class="mt-1 small">Correct Option:
                <select class="form-select form-select-sm d-inline-block w-auto eq-correct">
                    <option value="0" ${correctIdx===0?'selected':''}>Option 1</option>
                    <option value="1" ${correctIdx===1?'selected':''}>Option 2</option>
                    <option value="2" ${correctIdx===2?'selected':''}>Option 3</option>
                    <option value="3" ${correctIdx===3?'selected':''}>Option 4</option>
                </select>
            </div>
        </div>`;
}

function addEditQuestionRow() {
    document.getElementById('eqQuestionsList').insertAdjacentHTML('beforeend', renderEditQuestionRow());
}
