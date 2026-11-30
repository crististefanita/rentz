/** Browser MCP acceptance. Uses public controls and rendered DOM only; never injects game state. */
export class RentzWebFlow {
  constructor(tab, capture) {
    this.tab = tab;
    this.capture = capture;
    this.points = [];
    this.actions = [];
    this.completed = [];
  }
  async observe(title, checks) {
    const point = {title, checks, actions:this.actions.splice(0),
      snapshot:await this.tab.playwright.domSnapshot()};
    await this.capture(point, await this.tab.screenshot({fullPage:false}));
    this.points.push(point);
    if (checks.some(check=>!check.passed)) throw new Error(`Failed browser checkpoint: ${title}`);
  }
  async click(name) {
    await this.tab.playwright.getByRole('button',{name,exact:true}).click();
    this.actions.push(`Click ${name}`);
    return this.tab.playwright.domSnapshot();
  }
  async start(automatic = true, contract = "Rentz") {
    await this.click('Partidă nouă');
    await this.tab.playwright.getByRole('combobox',{name:'Jucători',exact:true}).selectOption({label:'4'});
    await this.tab.playwright.getByRole('combobox',{name:'Nivelul adversarilor',exact:true}).selectOption({label:'Greu'});
    await this.click('Începe partida');
    await this.click('Arată cărțile');
    await this.tab.playwright.getByRole('combobox',{name:'Alege sub-jocul',exact:true}).selectOption({label:contract});
    this.actions.push('Select ' + contract + ' after reveal');
    if (contract === 'Rentz') {
      await this.tab.playwright.getByRole('group',{name:'Șirurile Rentz',exact:true}).waitFor({state:'visible'});
      await this.geometry('Four-seat Rentz geometry before play');
    }
    if (automatic) await this.automatic();
  }
  async automatic() {
    await this.tab.playwright.locator('#table[aria-busy="true"]').waitFor({state:'hidden',timeout:40000});
    await this.tab.playwright.getByRole('checkbox',{name:'Joc automat',exact:true}).check();
    this.actions.push('Enable Joc automat through checkbox');
  }
  async waitForScore() {
    try {
      await this.tab.playwright.getByRole('heading',{name:'Rezultatul mâinii',exact:true}).waitFor({state:'visible',timeout:40000});
      return true;
    } catch (error) {
      if (!/timeout|timed out/i.test(String(error))) throw error;
      return false;
    }
  }
  async geometry(title) {
    const geometry = await this.tab.playwright.evaluate(()=> {
      const rect = e => {const r=e.getBoundingClientRect(); return {left:r.left,top:r.top,right:r.right,bottom:r.bottom};};
      const panel=document.querySelector('.rentz-sequence');
      return {seats:Array.from(document.querySelectorAll('.seat')).map(rect), panel:rect(panel),
        logicalWidth:panel.clientWidth,logicalFont:+getComputedStyle(panel).getPropertyValue('--rentz-label-size').replace('px',''),
        scale:panel.getBoundingClientRect().width/panel.clientWidth,
        cards:Array.from(panel.querySelectorAll('.played')).map(rect),
        rows:panel.querySelectorAll('.rentz-sequence-row').length,
        automatic:!!document.querySelector('input[type="checkbox"]')};
    });
    const overlaps=(a,b)=>a.left<b.right && a.right>b.left && a.top<b.bottom && a.bottom>b.top;
    const freeHeight=geometry.seats[0].top-Math.max(...geometry.seats.slice(1).map(s=>s.bottom))-24*geometry.scale;
    const expectedHeight=Math.min(248*geometry.scale,Math.max(0,freeHeight));
    await this.observe(title,[comparison('Four seats',4,geometry.seats.length),
      comparison('Four stable suit rows',4,geometry.rows),
      comparison('Board does not intersect any player',false,geometry.seats.some(seat=>overlaps(seat,geometry.panel))),
      comparison('Played card faces do not intersect players',false,geometry.cards.some(card=>geometry.seats.some(seat=>overlaps(seat,card)))),
      comparison('Auto checkbox remains present',true,geometry.automatic),
      comparison('Rentz uses available space for four full card rows',true,geometry.panel.bottom-geometry.panel.top>=expectedHeight-2*geometry.scale),
      comparison('Card indices are measured before viewport scaling',true,geometry.logicalFont>=(geometry.logicalWidth>=300?12:10))]);
  }
  async achievements() {
    await this.click('Realizări');
    const dialog = this.tab.playwright.locator('dialog.player-dialog.achievement-catalogue[open]');
    await dialog.waitFor({state:'visible'});
    const first = dialog.locator('.achievement-content .goals details').first();
    await first.locator('summary').click();
    const readCatalog = () => dialog.evaluate(element => {
      const body = element.querySelector('.achievement-content');
      const list = body?.querySelector('.goals');
      const navigation = body?.querySelector('.surface-pages');
      const firstRow = list?.querySelector('details:not([hidden])');
      const rect = node => {
        const bounds = node?.getBoundingClientRect();
        return bounds ? {left:bounds.left,right:bounds.right,top:bounds.top,bottom:bounds.bottom,width:bounds.width,height:bounds.height} : null;
      };
      const frame = document.querySelector('#frame');
      const frameBounds = rect(frame);
      const dialogBounds = rect(element);
      const listBounds = rect(list);
      const navBounds = rect(navigation);
      const closeBounds = rect(element.querySelector(':scope > button'));
      const visibleRows = list ? Array.from(list.querySelectorAll('details')).filter(row => {
        const bounds = row.getBoundingClientRect();
        return bounds.width > 0 && bounds.height > 0 && row.getClientRects().length > 0
          && bounds.bottom > listBounds.top && bounds.top < listBounds.bottom;
      }).length : 0;
      return {
        title: element.querySelector('h2')?.textContent.trim() ?? '',
        progress: element.querySelector('.achievement-summary')?.textContent.trim() ?? '',
        page: navigation?.textContent.replaceAll('\n', ' ').replaceAll('\r', ' ').trim() ?? '',
        rows: visibleRows,
        listOverflowY: list ? getComputedStyle(list).overflowY : '',
        listClientHeight: list?.clientHeight ?? 0,
        listScrollHeight: list?.scrollHeight ?? 0,
        listScrollTop: list?.scrollTop ?? 0,
        detailOpen: firstRow?.open ?? false,
        detail: firstRow?.innerText ?? '',
        frameLeft: frameBounds?.left ?? 0,
        frameRight: frameBounds?.right ?? innerWidth,
        frameWidth: frameBounds?.width ?? innerWidth,
        dialogLeft: dialogBounds?.left ?? -1,
        dialogRight: dialogBounds?.right ?? -1,
        dialogWidth: dialogBounds?.width ?? 0,
        dialogTop: dialogBounds?.top ?? -1,
        dialogBottom: dialogBounds?.bottom ?? -1,
        listTop: listBounds?.top ?? -1,
        listBottom: listBounds?.bottom ?? -1,
        contentBottom: rect(body)?.bottom ?? -1,
        navTop: navBounds?.top ?? -1,
        navBottom: navBounds?.bottom ?? -1,
        closeTop: closeBounds?.top ?? -1,
        closeBottom: closeBounds?.bottom ?? -1,
        titleTop: rect(element.querySelector('h2'))?.top ?? -1,
        titleBottom: rect(element.querySelector('h2'))?.bottom ?? -1,
        viewportWidth: innerWidth,
        viewportHeight: innerHeight,
      };
    });
    const catalog = await readCatalog();
    await this.observe('WEB achievements catalog and expanded detail', achievementCatalogChecks(catalog));
    await this.click('Înainte');
    const nextPage = await readCatalog();
    await this.observe('WEB achievements catalog pagination', [
      comparison('Pagination advances to the next catalog page', true, nextPage.page.includes('2 / 4')),
      comparison('Next page contains a visible achievement', true, nextPage.rows > 0),
      comparison('Long achievement category uses an internal scroll viewport',true,
        ['auto','scroll'].includes(nextPage.listOverflowY) && nextPage.listScrollHeight > nextPage.listClientHeight),
      ...achievementViewportChecks(nextPage),
    ]);
    await dialog.locator('.achievement-content > .goals').evaluate(list => { list.scrollTop = list.scrollHeight; });
    const scrolledPage = await readCatalog();
    await this.observe('WEB achievements long-page scrolling', [
      comparison('Long achievement list scrolls within its bounded viewport', true,
        scrolledPage.listScrollTop > 0 && scrolledPage.listScrollTop + scrolledPage.listClientHeight >= scrolledPage.listScrollHeight - 1),
      comparison('Scrolling entries leaves pagination in its fixed position', true,
        Math.abs(scrolledPage.navTop - nextPage.navTop) < 1 && Math.abs(scrolledPage.navBottom - nextPage.navBottom) < 1),
      ...achievementViewportChecks(scrolledPage),
    ]);
    await this.click('Înapoi');
    const previousPage = await readCatalog();
    await this.observe('WEB achievements previous navigation remains visible', [
      comparison('Previous returns to the first catalog page',true,previousPage.page.includes('1 / 4')),
      comparison('First page still contains a visible achievement',true,previousPage.rows > 0),
      comparison('Previous navigation resets the achievement list to its top',0,previousPage.listScrollTop),
      ...achievementViewportChecks(previousPage),
    ]);
    await this.click('Închide');
  }
  async table(selector) {
    return this.tab.playwright.locator(selector).evaluate(table=>({
      labels:Array.from(table.tHead.rows[1].cells).slice(1).map(c=>c.textContent.trim()),
      names:Array.from(table.tHead.rows[0].cells).slice(1).map(c=>c.textContent.trim()),
      rows:Array.from(table.tBodies[0].rows).map(row=>({contract:row.cells[0].textContent.trim(),
        values:Array.from(row.cells).slice(1).map(c=>Number(c.textContent.trim()))}))
    }));
  }
  async score(number) {
    const visible=await this.tab.playwright.locator('.whist-score .whist-score-grid').evaluate(table=>({
      labels:Array.from(table.tHead.rows[0].cells).map(c=>c.textContent.trim()),
      rows:Array.from(table.tBodies[0].rows).map(row=>Array.from(row.cells).map(c=>c.textContent.trim())),
      weights:Array.from(table.querySelectorAll('th,td')).map(c=>getComputedStyle(c).fontWeight)
    }));
    const summary=await this.tab.playwright.locator('.whist-score-status').innerText();
    const match=summary.match(/^(.*?) · Mâna (\d+)$/);
    if(!match) throw new Error('Unknown visible settlement identity: '+summary);
    const table={names:visible.rows.map(row=>row[0]),labels:Array.from({length:4},()=>['Δ','Σ']).flat(),
      rows:[{contract:match[2]+' · '+match[1],values:visible.rows.flatMap(row=>row.slice(1).map(Number))}]};
    await this.click('Detalii de punctaj');
    const text=await this.tab.playwright.locator('dialog[open]').innerText();
    await this.click('Închide');
    const checks=[comparison('Compact settlement headings',['Jucător','Δ:','Σ:'],visible.labels),
      comparison('One row per player',4,visible.rows.length),
      comparison('No bold score cells',true,visible.weights.every(weight=>weight==='400')),
      comparison('One Δ/Σ pair per seat',8,table.rows[0].values.length),
      comparison('Legend below the result',true,await this.tab.playwright.getByText('Δ: punctele mâinii · Σ: total după mână',{exact:true}).isVisible())];
    const values=table.rows[0].values;
    const deltas=values.filter((_,i)=>i%2===0);
    if(number===1 && table.rows[0].contract.includes("Rentz")) {
      checks.push(comparison('Rentz completed first','1 · Rentz',table.rows[0].contract),
        comparison('Rentz four-seat finish awards',[0,100,200,300],[...deltas].sort((a,b)=>a-b)),
        comparison('Exactly one Rentz player scores zero',1,deltas.filter(x=>x===0).length));
      this.first=table;
    }
    if(table.rows[0].contract.includes('Rentz')) checks.push(
      comparison('Exactly one zero in every completed Rentz contract',1,deltas.filter(x=>x===0).length));
    const previous=this.completed.at(-1);
    for(let seat=0;seat<4;seat++) {
      checks.push(comparison(`Result details match history for ${table.names[seat]}`,true,
        text.includes(`${table.names[seat]} · Δ: ${values[seat*2]} · Σ: ${values[seat*2+1]}`)),
        comparison(`Cumulative points at seat ${seat}`,(previous?.rows[0].values[seat*2+1]??0)+deltas[seat],values[seat*2+1]));
    }
    if(number===1) this.first=table;
    if(number===2) this.second=table;
    await this.observe(`Complete contract ${number}`,checks);
    this.completed.push(table);
    return table;
  }
  async collection() {
    await this.tab.playwright.locator('#table[data-collecting="true"]').waitFor({state:'visible',timeout:20000});
    const facts=await this.tab.playwright.evaluate(()=>({
      cards:Array.from(document.querySelectorAll('.cards-on-table .played-card')).map(card=>card.dataset.seat),
      copies:document.querySelectorAll('.collection .card').length,
      score:!!document.querySelector('.whist-score')
    }));
    await this.observe('All four trick faces remain visible before collection',[
      comparison('Four cards on the table',4,facts.cards.length),
      comparison('One card per player',4,new Set(facts.cards).size),
      comparison('Four common collection faces',4,facts.copies),
      comparison('Score waits for collection',false,facts.score)]);
  }
  async next() {
    await this.click('Mâna următoare');
    await this.tab.playwright.getByRole('heading',{name:'Rezultatul mâinii',exact:true}).waitFor({state:'hidden'});
    // Opponent chooses the next contract through the real engine; its cards remain hidden.
    await this.tab.playwright.getByRole('checkbox',{name:'Joc automat',exact:true}).waitFor({state:'visible'});
    await this.automatic();
  }
  async history() {
    await this.click('Istoricul scorului');
    const table=await this.table('dialog[open] .record-history');
    const expected=this.completed.map(result=>result.rows[0]);
    await this.observe('Full mixed-contract Δ/Σ history',[
      comparison('At least two distinct sub-games completed',true,new Set(expected.map(row=>row.contract.split(' · ')[1])).size>=2),
      comparison('All completed contracts in chronological order',expected,table.rows),
      comparison('Seat order remains stable',this.first.names,table.names),
      comparison('Δ/Σ headings preserved',this.first.labels,table.labels),
      comparison('Legend visible below history',true,await this.tab.playwright.getByText('Δ: punctele mâinii · Σ: total după mână',{exact:true}).last().isVisible())]);
    await this.click('Închide');
  }
  async restore() {
    await this.tab.reload();
    await this.tab.playwright.getByRole('button',{name:'Continuă partida',exact:true}).waitFor({state:'visible'});
    await this.click('Continuă partida');
    await this.tab.playwright.getByRole('heading',{name:'Rezultatul mâinii',exact:true}).waitFor({state:'visible'});
    await this.history();
  }
}
function comparison(name,expected,actual) {
  return {name,expected:JSON.stringify(expected),actual:JSON.stringify(actual),passed:JSON.stringify(expected)===JSON.stringify(actual)};
}

export function achievementCatalogChecks(actual) {
  const description=actual.detail.trim().split(/\n\s*\n/).at(-1) ?? '';
  return [
    comparison('Achievements dialog title','Realizări',actual.title),
    comparison('Progress summary is present',true,actual.progress.startsWith('Deblocate ') && actual.progress.includes('/')),
    comparison('A catalog page contains visible entries',true,Number.isInteger(actual.rows) && actual.rows > 0),
    comparison('Catalog exposes its first of four pages',true,actual.page.includes('1 / 4')),
    comparison('Achievement detail can be expanded',true,actual.detailOpen),
    comparison('Expanded achievement description is readable',true,description.trim().length > 0),
    comparison('Achievement category has an internal scroll viewport',true,
      ['auto','scroll'].includes(actual.listOverflowY)),
    ...achievementViewportChecks(actual),
  ];
}

export function achievementViewportChecks(actual) {
  return [
    comparison('Achievement dialog stays inside the game frame and viewport',true,
      actual.dialogLeft >= actual.frameLeft - 1 && actual.dialogRight <= actual.frameRight + 1
        && actual.dialogLeft >= 0 && actual.dialogRight <= actual.viewportWidth
        && actual.dialogTop >= 0 && actual.dialogBottom <= actual.viewportHeight),
    comparison('Long catalog pages keep a readable dialog width',true,
      actual.dialogWidth >= actual.frameWidth * .45),
    comparison('Achievement title remains visible',true,
      actual.titleTop >= actual.dialogTop && actual.titleBottom <= actual.dialogBottom
        && actual.titleTop >= 0 && actual.titleBottom <= actual.viewportHeight),
    comparison('Pagination remains visible outside the scrolling list',true,
      actual.listBottom <= actual.navTop + 1 && actual.navBottom <= actual.contentBottom + 1
        && actual.navTop >= 0 && actual.navBottom <= actual.viewportHeight),
    comparison('Close action remains visible inside the dialog',true,
      actual.closeTop >= actual.dialogTop && actual.closeBottom <= actual.dialogBottom
        && actual.closeTop >= 0 && actual.closeBottom <= actual.viewportHeight),
  ];
}
