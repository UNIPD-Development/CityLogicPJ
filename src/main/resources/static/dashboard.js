const REFRESH_MS = 5000;

// Chart helpers 

function makeDataset(label, color) {
    return {
        label,
        data: [],
        borderColor: color,
        backgroundColor: color + '18',
        fill: true,
        tension: 0.35,
        pointRadius: 2,
        borderWidth: 2
    };
}

function makeChartOptions(fixedYAxis) {
    const tickStyle = { color: '#8b949e', font: { size: 10 } };
    const gridStyle = { color: '#21262d' };
    return {
        responsive: true,
        maintainAspectRatio: false,
        animation: { duration: 250 },
        plugins: {
            legend: { labels: { color: '#c9d1d9', boxWidth: 10, font: { size: 11 } } }
        },
        scales: {
            x: { ticks: { color: '#8b949e', maxTicksLimit: 12, font: { size: 10 } }, grid: gridStyle },
            y: fixedYAxis
                ? { ticks: tickStyle, grid: gridStyle, min: 0, max: 100 }
                : { ticks: tickStyle, grid: gridStyle }
        }
    };
}

// Charts 

const chBudget = new Chart(document.getElementById('ch-budget'), {
    type: 'line',
    data: { labels: [], datasets: [makeDataset('Budget', '#3fb950')] },
    options: makeChartOptions(false)
});

const chPop = new Chart(document.getElementById('ch-pop'), {
    type: 'line',
    data: { labels: [], datasets: [makeDataset('Population', '#58a6ff')] },
    options: makeChartOptions(false)
});

const chPH = new Chart(document.getElementById('ch-ph'), {
    type: 'line',
    data: {
        labels: [],
        datasets: [makeDataset('Pollution', '#f85149'), makeDataset('Happiness', '#d29922')]
    },
    options: makeChartOptions(true)
});

const chEH = new Chart(document.getElementById('ch-eh'), {
    type: 'line',
    data: {
        labels: [],
        datasets: [makeDataset('Energy', '#bc8cff'), makeDataset('City Health', '#e3b341')]
    },
    options: makeChartOptions(false)
});

//  Stats bar

let prevState = null;

function showDelta(id, current, previous, unit) {
    const el = document.getElementById(id);
    if (previous == null || Math.abs(current - previous) < 0.05) {
        el.textContent = '';
        return;
    }
    const diff = current - previous;
    el.textContent = (diff > 0 ? '+' : '') + diff.toFixed(1) + (unit || '');
    el.style.color = diff > 0 ? '#3fb950' : '#f85149';
}

function updateStats(s) {
    document.getElementById('c-tick').textContent   = 'Tick ' + s.tick;
    document.getElementById('c-policy').textContent = s.policy;

    document.getElementById('v-budget').textContent = s.budget.toFixed(1);
    document.getElementById('v-pop').textContent    = s.population;
    document.getElementById('v-poll').textContent   = s.pollution.toFixed(1) + '%';
    document.getElementById('v-hap').textContent    = s.happiness.toFixed(1) + '%';
    document.getElementById('v-energy').textContent = s.energy.toFixed(1);
    document.getElementById('v-health').textContent = s.cityHealth.toFixed(1) + '%';

    const p = prevState;
    showDelta('d-budget', s.budget,     p && p.budget);
    showDelta('d-pop',    s.population, p && p.population);
    showDelta('d-poll',   s.pollution,  p && p.pollution,  '%');
    showDelta('d-hap',    s.happiness,  p && p.happiness,  '%');
    showDelta('d-energy', s.energy,     p && p.energy);
    showDelta('d-health', s.cityHealth, p && p.cityHealth, '%');

    prevState = s;

    const disasters = [];
    if (s.fireActive)          disasters.push('🔥 Fire');
    if (s.heatWaveActive)      disasters.push('🌡️ Heat Wave');
    if (s.economicCrashActive) disasters.push('💸 Economic Crash');

    document.getElementById('disaster-banner').classList.toggle('visible', disasters.length > 0);
    document.getElementById('disaster-text').textContent = disasters.join(' · ');
}

// Charts update 

function updateCharts(history) {
    const labels = history.map(h => 'T' + h.tick);

    chBudget.data.labels = chPop.data.labels = chPH.data.labels = chEH.data.labels = labels;

    chBudget.data.datasets[0].data = history.map(h => h.budget);
    chPop.data.datasets[0].data    = history.map(h => h.population);
    chPH.data.datasets[0].data     = history.map(h => h.pollution);
    chPH.data.datasets[1].data     = history.map(h => h.happiness);
    chEH.data.datasets[0].data     = history.map(h => h.energy);
    chEH.data.datasets[1].data     = history.map(h => h.cityHealth);

    [chBudget, chPop, chPH, chEH].forEach(c => c.update('none'));
}

// Refresh loop

async function refresh() {
    try {
        const [state, history] = await Promise.all([
            fetch('/api/state').then(r => r.json()),
            fetch('/api/history').then(r => r.json())
        ]);
        updateStats(state);
        updateCharts(history);
        document.getElementById('last-update').textContent = new Date().toLocaleTimeString();
    } catch (e) {
        console.warn('Dashboard refresh failed:', e);
    }
}

refresh();
setInterval(refresh, REFRESH_MS);
