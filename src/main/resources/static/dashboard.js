const REFRESH_MS = 5000;

// Chart helpers 

function makeDataset(label, color) {
    return { label, data: [], borderColor: color, borderWidth: 2 };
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

const chPH = new Chart(document.getElementById('ch-phh'), {
    type: 'line',
    data: {
        labels: [],
        datasets: [makeDataset('Pollution', '#f85149'), makeDataset('Happiness',  '#00ffc8'),makeDataset('City Health', '#e3b341')]
    },
    options: makeChartOptions(true)
});

const chEH = new Chart(document.getElementById('ch-e'), {
    type: 'line',
    data: {
        labels: [],
        datasets: [makeDataset('Energy', '#bc8cff') ]
    },
    options: makeChartOptions(false)
});

//  Stats bar

function updateStats(s) {
    document.getElementById('c-tick').textContent   = 'Tick ' + s.tick;
    document.getElementById('c-policy').textContent = s.policy;

    document.getElementById('v-budget').textContent = s.budget.toFixed(1);
    document.getElementById('v-pop').textContent    = s.population;
    document.getElementById('v-poll').textContent   = s.pollution.toFixed(1) + '%';
    document.getElementById('v-hap').textContent    = s.happiness.toFixed(1) + '%';
    document.getElementById('v-energy').textContent = s.energy.toFixed(1);
    document.getElementById('v-health').textContent = s.cityHealth.toFixed(1) + '%';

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
    chPH.data.datasets[2].data     = history.map(h => h.cityHealth);
    chEH.data.datasets[0].data     = history.map(h => h.energy);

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
    } catch (e) {
        console.warn('Dashboard refresh failed:', e);
    }
}

refresh();
setInterval(refresh, REFRESH_MS);
