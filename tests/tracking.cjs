const { chromium } = require('playwright'),
  assert = require('node:assert');
(async () => {
  const browser = await chromium.launch({ channel: 'chrome', headless: true });
  try {
    const p = await browser.newPage({ viewport: { width: 1280, height: 900 } });
    p.setDefaultTimeout(4500);
    const errors = [];
    p.on('dialog', (d) => d.accept());
    p.on('pageerror', (e) => errors.push(e.message));
    p.on('console', (e) => {
      if (
        e.type() === 'error' &&
        !e.location().url.endsWith('/favicon.ico') &&
        !e.location().url.endsWith('/99999/internship')
      )
        errors.push(e.text());
    });
    p.on('response', (r) => {
      if (r.status() >= 400) errors.push(r.status() + ' ' + r.url());
    });
    const port = process.argv[2] || '8080';
    assert.match(port, /^[0-9]+$/);
    const url = 'http://127.0.0.1:' + port;
    const check = await p.request.get(
      url + '/api/v1/students/1/internship?academicYear=2026-2027',
      { headers: { 'X-Demo-Actor': 'STUDENT:1' } },
    );
    const demo = await check.json();
    assert(
      demo.student?.email === 'ines@example.org' &&
        demo.teacher?.email === 'sami@example.org' &&
        demo.status === 'PLANNED',
      'Relancer le profil demo sur une base neuve.',
    );
    await p.goto(url);
    await p.click('[href="/suivi.html"]');
    const field = (name, v) => p.fill('[name=' + name + ']', v);
    const click = async (name) => {
      await p.getByRole('button', { name, exact: true }).click();
      await p.waitForFunction(() => document.body.ariaBusy === 'false');
      if (await p.locator('#message.error').count()) throw Error(await p.innerText('#message'));
    };
    async function open(role) {
      await p.selectOption('[name=role]', role);
      await field('actor', '1');
      if (role === 'STUDENT') await field('year', '2026-2027');
      await click('Consulter');
      assert(await p.isVisible('#summary'));
      assert(await p.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
    }
    await field('actor', '99999');
    await p.click('#profile button');
    await p.waitForSelector('#message.error');
    assert(errors.shift().startsWith('404'));
    await open('TEACHER');
    await click('Démarrer le stage');
    await field('agenda', 'Bilan');
    await field('scheduledAt', '2027-03-03T11:00');
    await click('Planifier');
    await click('Marquer comme tenue');
    await field('content', 'Bonne analyse');
    await click('Publier');
    await p.selectOption('[name=type]', 'RECOMMENDATION');
    await field('content', 'Tester');
    await click('Publier');
    await p.setViewportSize({ width: 375, height: 800 });
    await open('STUDENT');
    assert.match(await p.innerText('#observations'), /Tester/);
    await p.fill('[data-path=progress-updates] textarea', 'Analyse');
    await field('progressPercentage', '30');
    await click('Déclarer');
    await field('title', 'Rapport');
    await field('url', 'https://example.org/rapport');
    await click('Ajouter le lien');
    await click('Soumettre Cadrage');
    await p.reload();
    await open('TEACHER');
    assert.match(await p.innerText('#summary'), /30 %/);
    assert.match(await p.innerText('#deliverables'), /Rapport/);
    await p.getByText('Demander une révision', { exact: true }).click();
    await p.waitForSelector('#message.error');
    await p.fill('#steps textarea', 'Préciser');
    await click('Demander une révision');
    await open('STUDENT');
    await click('Soumettre Cadrage');
    await click('Soumettre Rapport final');
    await open('TEACHER');
    for (let i = 0; i < 2; i++) {
      await p.getByText('Approuver', { exact: true }).first().click();
      await p.waitForFunction(() => document.body.ariaBusy === 'false');
    }
    await click('Terminer le stage');
    assert.match(await p.innerText('#summary'), /Terminé/);
    for (const path of ['students', 'teachers', 'companies', 'internships']) {
      assert.equal((await p.goto(url + '/admin/' + path)).status(), 200);
    }
    assert.match(await p.innerText('body'), /COMPLETED/);
    assert.deepEqual(errors, []);
    console.log('PASS', url);
  } finally {
    await browser.close();
  }
})().catch((e) => {
  console.error(e);
  process.exitCode = 1;
});
