'use strict';

const byId = id => document.getElementById(id);
const profile = byId('profile');
const workspace = byId('workspace');
const selector = byId('stages');
const forms = [...workspace.querySelectorAll('form')];
const labels = {
    PLANNED: 'Prévu', IN_PROGRESS: 'En cours', CANCELLED: 'Annulé', COMPLETED: 'Terminé',
    PENDING: 'À soumettre', SUBMITTED: 'En examen', REVISION_REQUIRED: 'À corriger',
    APPROVED: 'Approuvée', SCHEDULED: 'Planifiée', HELD: 'Tenue',
    OBSERVATION: 'Observation', RECOMMENDATION: 'Recommandation'
};
let actor, teacher, root;
const person = p => p.firstName + ' ' + p.lastName;
const instant = time => new Date(time).toLocaleString('fr-FR');
const date = day => day.split('-').reverse().join('/');

function element(tag, text, style) {
    const node = document.createElement(tag);
    if (text != null) node.textContent = text;
    if (style) node.className = style;
    return node;
}

function message(text, error = false) {
    byId('message').textContent = text;
    byId('message').classList.toggle('error', error);
}

async function run(task) {
    if (document.body.ariaBusy === 'true') return;
    document.body.ariaBusy = 'true';
    const controls = [...document.querySelectorAll('button, input, select, textarea')];
    controls.forEach(control => control.disabled = true);
    message('Chargement…');
    try {
        message(await task());
    } catch (error) {
        message(error.message, true);
    } finally {
        controls.forEach(control => control.disabled = false);
        document.body.ariaBusy = 'false';
    }
}

async function api(path, method = 'GET', body) {
    const response = await fetch('/api/v1' + path, {
        method, headers: {'X-Demo-Actor': actor, 'Content-Type': 'application/json'},
        body: JSON.stringify(body)
    });
    if (response.status === 204) return;
    const data = await response.json();
    if (!response.ok) throw new Error(data.detail || 'Erreur HTTP ' + response.status);
    return data;
}

function save(path, method, body, form) {
    run(async () => {
        await api(root + path, method, body);
        form?.reset();
        try {
            await refresh();
        } catch (error) {
            throw new Error('Enregistré. Actualisation impossible. ' + error.message);
        }
        return 'Modification enregistrée.';
    });
}

function action(title, path, method, body) {
    const button = element('button', title);
    button.type = 'button';
    button.onclick = () => {
        if (confirm(title + ' ?')) save(path, method, body);
    };
    return button;
}

function summary(stage, steps, updates) {
    const box = byId('summary');
    const company = stage.company;
    const mentor = stage.teacher;
    const approved = steps.filter(step => step.status === 'APPROVED').length;
    const meter = element('progress');
    meter.max = steps.length || 1;
    meter.value = approved;
    meter.setAttribute('aria-label', 'Étapes approuvées');
    const percent = updates.find(item => item.progressPercentage != null)?.progressPercentage;
    box.replaceChildren(element('span', labels[stage.status], 'badge'), element('h2', stage.title),
        element('p', person(stage.student) + ' · ' + stage.academicYear + ' · ' + date(stage.startDate) + ' au ' + date(stage.endDate)),
        element('p', 'Entreprise · ' + [company.name, company.address, company.contactEmail].filter(Boolean).join(' · ')),
        element('p', 'Encadrant · ' + (mentor ? person(mentor) + ' · ' + mentor.email : 'Non affecté')),
        element('p', approved + ' / ' + steps.length + ' étapes approuvées · Progression déclarée : ' +
            (percent == null ? 'non renseignée' : percent + ' %')), meter);
    if (!teacher || !['PLANNED', 'IN_PROGRESS'].includes(stage.status)) return;
    const actions = element('div', null, 'actions');
    if (stage.status === 'PLANNED') actions.append(action('Démarrer le stage', '', 'PATCH', {status: 'IN_PROGRESS'}));
    else if (approved === steps.length) actions.append(action('Terminer le stage', '', 'PATCH', {status: 'COMPLETED'}));
    actions.append(action('Annuler le stage', '', 'PATCH', {status: 'CANCELLED'}));
    box.append(actions);
}

function stepView(step, active) {
    const row = element('article');
    const path = '/milestones/' + step.id;
    row.append(element('strong', step.sequenceOrder + '. ' + step.title + ' · ' + date(step.dueDate) + ' '),
        element('span', labels[step.status], 'badge'));
    if (step.feedback) row.append(element('p', step.feedback));
    if (active && !teacher && ['PENDING', 'REVISION_REQUIRED'].includes(step.status)) {
        row.append(action('Soumettre ' + step.title, path + '/submissions', 'POST'));
    }
    if (active && teacher && step.status === 'SUBMITTED') {
        const label = element('label', 'Retour pour ' + step.title);
        const feedback = element('textarea');
        feedback.maxLength = 2000;
        label.append(feedback);
        const actions = element('div', null, 'actions');
        for (const decision of ['APPROVED', 'REVISION_REQUIRED']) {
            const button = element('button', decision === 'APPROVED' ? 'Approuver' : 'Demander une révision');
            button.onclick = () => {
                const text = feedback.value.trim();
                if (!text && decision === 'REVISION_REQUIRED') {
                    feedback.focus();
                    return message('Précisez les corrections attendues.', true);
                }
                if (confirm(button.textContent + ' · ' + step.title + ' ?')) {
                    save(path + '/reviews', 'POST', {decision, feedback: text});
                }
            };
            actions.append(button);
        }
        row.append(label, actions);
    }
    return row;
}

function historyList(id, items, render) {
    const box = byId(id);
    box.replaceChildren();
    if (!items.length) box.append(element('p', 'Aucun élément pour le moment.'));
    for (const item of items) {
        const row = element('article');
        row.append(...render(item));
        box.append(row);
    }
}

async function refresh() {
    const [stage, steps, updates, links, meetings, notes] = await Promise.all(
        ['', '/milestones', '/progress-updates', '/deliverables', '/meetings', '/observations']
            .map(path => api(root + path)));
    const active = stage.status === 'IN_PROGRESS';
    const open = active || stage.status === 'PLANNED';
    summary(stage, steps, updates);
    forms.forEach(form => {
        form.hidden = teacher ? !open || form.dataset.role !== 'TEACHER' : !active || form.dataset.role !== 'STUDENT';
    });
    byId('steps').replaceChildren(...steps.map(step => stepView(step, active)));
    historyList('progress-updates', updates, update => [
        element('strong', instant(update.createdAt) + (update.progressPercentage == null ? '' : ' · ' + update.progressPercentage + ' %')),
        element('p', update.description)
    ]);
    historyList('deliverables', links, link => {
        const anchor = element('a', link.title);
        if (/^https?:\/\//i.test(link.url)) anchor.href = link.url;
        anchor.target = '_blank';
        anchor.rel = 'noopener noreferrer';
        return [anchor, element('p', link.description), element('small', instant(link.submittedAt))];
    });
    historyList('observations', notes, note => [
        element('strong', labels[note.type] + ' · ' + instant(note.createdAt)), element('p', note.content)
    ]);
    historyList('meetings', meetings, meeting => {
        const nodes = [element('strong', meeting.agenda + ' · ' + instant(meeting.scheduledAt) + ' '),
            element('span', labels[meeting.status], 'badge'), element('p', meeting.notes)];
        if (teacher && open && meeting.status === 'SCHEDULED') {
            const path = '/meetings/' + meeting.id;
            nodes.push(action('Marquer comme tenue', path, 'PATCH', {status: 'HELD'}),
                action('Annuler la réunion', path, 'PATCH', {status: 'CANCELLED'}));
        }
        return nodes;
    });
    workspace.hidden = false;
}

async function selectStage() {
    workspace.hidden = true;
    forms.forEach(form => form.reset());
    root = '/internships/' + selector.value;
    await refresh();
    return '';
}

selector.onchange = () => run(selectStage);
profile.oninput = () => {
    workspace.hidden = byId('selection').hidden = true;
    byId('period').hidden = profile.elements.role.value === 'TEACHER';
    message('');
};

profile.onsubmit = event => {
    event.preventDefault();
    const {role, actor: id, year} = Object.fromEntries(new FormData(profile));
    teacher = role === 'TEACHER';
    actor = role + ':' + id;
    run(async () => {
        workspace.hidden = byId('selection').hidden = true;
        const stages = teacher ? await api('/teachers/' + id + '/internships')
            : [await api('/students/' + id + '/internship' + (year ? '?academicYear=' + encodeURIComponent(year) : ''))];
        selector.replaceChildren(...stages.map(stage => new Option(
            person(stage.student) + ' · ' + stage.title + ' · ' + stage.academicYear, stage.id)));
        if (!stages.length) return 'Aucun stage affecté.';
        byId('selection').hidden = !teacher;
        return selectStage();
    });
};

const requestedRole = new URLSearchParams(window.location.search).get('role')?.toUpperCase();
if (requestedRole === 'STUDENT' || requestedRole === 'TEACHER') {
    profile.elements.role.value = requestedRole;
    byId('period').hidden = requestedRole === 'TEACHER';
}

for (const form of forms) {
    form.onsubmit = event => {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(form));
        if ('progressPercentage' in data) data.progressPercentage = data.progressPercentage === '' ? null : Number(data.progressPercentage);
        if (data.scheduledAt) data.scheduledAt = new Date(data.scheduledAt).toISOString();
        save('/' + form.dataset.path, 'POST', data, form);
    };
}
