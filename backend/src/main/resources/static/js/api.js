const API_BASE = '/api';

function getToken() {
    return localStorage.getItem('dpres_token');
}

function getUser() {
    const raw = localStorage.getItem('dpres_user');
    return raw ? JSON.parse(raw) : null;
}

function setAuth(token, user) {
    localStorage.setItem('dpres_token', token);
    localStorage.setItem('dpres_user', JSON.stringify(user));
}

function logout() {
    localStorage.removeItem('dpres_token');
    localStorage.removeItem('dpres_user');
    window.location.href = '/login.html';
}

async function apiFetch(endpoint, options = {}) {
    const headers = options.headers || {};
    if (!(options.body instanceof FormData)) {
        headers['Content-Type'] = 'application/json';
    }
    const token = getToken();
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }
    const res = await fetch(`${API_BASE}${endpoint}`, { ...options, headers });
    if (res.status === 401) {
        logout();
        return;
    }
    return res;
}

const I18N = {
    en: {
        brand: 'DPRES Portal',
        overview: 'Dashboard Overview',
        disasters: 'Disaster Library',
        firstAid: 'First-Aid Education',
        quizzes: 'Quizzes & Assessments',
        drills: 'Mock Drills',
        contacts: 'Emergency Contacts',
        checklist: 'Preparedness Checklist',
        assistant: 'AI Learning Assistant',
        adminPanel: 'Users & Reports',
        logout: 'Logout'
    },
    ta: {
        brand: 'பேரிடர் பாதுகாப்பு தளம்',
        overview: 'முகப்பு & புள்ளிவிவரம்',
        disasters: 'பேரிடர் கல்வி நூலகம்',
        firstAid: 'முதலுதவி கல்வி',
        quizzes: 'வினாடி வினா & தேர்வுகள்',
        drills: 'பாதுகாப்பு ஒத்திகைகள்',
        contacts: 'அவசர தொடர்புகள்',
        checklist: 'முன்னெச்சரிக்கை பட்டியல்',
        assistant: 'AI கற்றல் உதவியாளர்',
        adminPanel: 'பயனர்கள் & அறிக்கைகள்',
        logout: 'வெளியேறு'
    }
};

function getLang() {
    return localStorage.getItem('dpres_lang') || 'en';
}

function setLang(lang) {
    localStorage.setItem('dpres_lang', lang);
}
