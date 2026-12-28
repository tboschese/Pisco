'use strict';
const $=q=>document.querySelector(q),main=$('main'),modal=$('dialog'),toast=$('#toast'),key='capi-v1';
const paths={
 book:'M12 5.5Q8 2.5 2 4v15q6-1.5 10 1.5 4-3 10-1.5V4q-6-1.5-10 1.5v15',
 books:'M3 3h5v18H3zM3 7h5M11 4v17m3-16 4-1 4 16-4 1z',
 mail:'M2 4.5h20v15H2zM3 6l9 7 9-7M4 18l5-6M20 18l-5-6',
 gear:'M9.6 2h4.8l.7 2.4 2 .9 2.4-1.1 2.4 4.2-1.9 1.7v3.8l1.9 1.7-2.4 4.2-2.4-1.1-2 .9-.7 2.4H9.6l-.7-2.4-2-.9-2.4 1.1-2.4-4.2L4 14v-4L2.1 8.4l2.4-4.2 2.4 1.1 2-.9ZM8.5 12a3.5 3.5 0 1 0 7 0 3.5 3.5 0 1 0-7 0',
 clock:'M3 12a9 9 0 1 0 18 0 9 9 0 1 0-18 0M12 6v6l4 2',
 activity:'M2 12h5l3-9 4 18 3-9h5',
 run:'M13.5 4a2 2 0 1 0 4 0 2 2 0 1 0-4 0M5 10l3-3 5 1 3 4 5-1m-8-3-3 6 6 2v6M3 18h4l3-4',
 pin:'M20 10c0 6-8 12-8 12S4 16 4 10a8 8 0 0 1 16 0zM9.5 10a2.5 2.5 0 1 0 5 0 2.5 2.5 0 1 0-5 0',
 info:'M3 12a9 9 0 1 0 18 0 9 9 0 1 0-18 0M12 11v5m0-9v.3',
 phone:'M7 2h10q2 0 2 2v16q0 2-2 2H7q-2 0-2-2V4q0-2 2-2ZM11 18h2',
 close:'m6 6 12 12M6 18 18 6',lock:'M4 10h16v11H4zM7 10V7a5 5 0 0 1 10 0v3m-5 4v3',
 plus:'M12 4v16M4 12h16',trash:'M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15m-9 4v7m4-7v7',
 sun:'M8 12a4 4 0 1 0 8 0 4 4 0 1 0-8 0M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.4 1.4m11.2 11.2L19 19m0-14-1.4 1.4M6.4 17.6 5 19',
 trophy:'M6 3h12v6a6 6 0 0 1-12 0ZM6 5H2q0 7 5 7m11-7h4q0 7-5 7m-5 3v5M7 21h10'
};
const I=n=>`<svg viewBox="0 0 24 24" aria-hidden="true" class="i"><path d="${paths[n]}"/></svg>`;
const esc=x=>String(x).replace(/[&<>"']/g,c=>'&#'+c.charCodeAt(0)+';');
const B=(a,t,c='primary',extra='')=>`<button type="button" class="${c}" data-a="${a}" ${extra}>${t}</button>`;
const tile=(a,i,t,s)=>B(a,I(i)+'<div>'+t+'<small>'+s+'</small></div>','tile');
const pts=n=>`<span class="point"><svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="m12 1 3.4 7.1 7.6 1.1-5.5 5.5 1.3 7.6-6.8-3.6-6.8 3.6 1.3-7.6L1 9.2l7.6-1.1Z"/></svg>+${n} pts</span>`;
const eyes='<span class="eyes" aria-hidden="true"><i></i><i></i></span>';
const scene=()=>'<div class="scene cheer" aria-hidden="true">'+eyes+'</div>';
// Exercícios fora da interface por enquanto. As regras e as telas continuam aqui para a volta.
const EXERCISES=false;
let S,volatile=false,tab='home',reader=null,cleanup,toastId;
try{S=JSON.parse(localStorage.getItem(key))}catch{}
S||={limit:15,fit:5,date:R.day(),used:0,running:0,events:[],books:[],pages:{},spans:[],steps:0,paidSteps:0};
function save(){try{localStorage.setItem(key,JSON.stringify(S))}catch{volatile=true}}

function notify(t){(modal.open?modal:document.body).append(toast);toast.textContent=t;toast.hidden=false;clearTimeout(toastId);toastId=setTimeout(()=>toast.hidden=true,4300)}
function hide(){document.body.append(toast);if(cleanup){cleanup();cleanup=null}modal.close()}
function show(title,html){
 hide();modal.innerHTML='<div class="spread"><h2 id="title">'+title+'</h2>'+B('close',I('close'),'circle','aria-label="Fechar"')+'</div><div class="stack">'+html+'</div>';modal.showModal();modal.scrollTop=0
}
modal.oncancel=e=>{e.preventDefault();hide()};
modal.onclick=e=>{if(e.target===modal){let r=modal.getBoundingClientRect();if(e.clientX<r.left||e.clientY<r.top||e.clientX>r.right||e.clientY>r.bottom)hide()}};

const android=window.PiscoControl||null;
let device={};
const currentDay=()=>{let d=new Date();return Date.UTC(d.getFullYear(),d.getMonth(),d.getDate())/86400000};
S.plan||={start:currentDay(),first:20,drop:5,min:5};
const week=()=>Math.max(0,Math.floor((currentDay()-S.plan.start)/7));
const valueAt=w=>Math.max(S.plan.min,S.plan.first-w*S.plan.drop);
const price=()=>valueAt(week());
const left=()=>device.left;
function pause(){S.running=0;save()}
function sync(){device=JSON.parse(android.status());S.limit=device.limit;}
function dayCheck(){
 if(S.date===R.day())return false;
 Object.assign(S,{date:R.day(),used:0,running:0,steps:0,paidSteps:0,spans:[],saves:0});
 sync();save();return true;
}
const fmt=n=>Math.floor(n/60)+' min'+(n%60?' '+String(n%60).padStart(2,'0')+' s':'');
const field=(title,name,val,min=1,max=1440)=>`<label>${title}<input type="number" inputmode="numeric" name="${name}" required min="${min}" max="${max}" value="${val}"></label>`;
function go(id){
 hide();dayCheck();if(reader){saveReading();reader.doc?.destroy();reader=null}
 sync();tab=id;window.scrollTo(0,0);({home,library}[id])()
}
function home(){
 main.innerHTML='<section class="inner"><h2>Outras atividades</h2><p>Saldo de '+fmt(left())+'</p><div class="stack">'+
 (EXERCISES?tile('exercise','run','Exercícios','Contar passos ou importar um treino'):'')+
 tile('library','book','Meus PDFs','Leitor interno e desafios por capítulo')+
 B('leave','Voltar ao saldo','soft')+'</div></section>';
}
const received=r=>S.events.some(e=>e.refs.includes(r));
function award(label,value,refs=[]){
 dayCheck();if(refs.length)value=price();
 if(refs.some(received)){go('home');notify('Essa leitura já rendeu pontos.');return}
 const eventId=refs.length?R.hash(refs.join('|')):'treino-'+S.steps+'-'+R.seconds(S.spans)+'-'+S.events.length;
 if(android&&!android.reward(eventId,value)){go('home');notify('Não foi possível registrar o crédito.');return}
 S.events.push({day:S.date,label,value,refs,time:new Date().toLocaleTimeString('pt-BR',{hour:'2-digit',minute:'2-digit'})});save();go('home');
 show('+'+value+' min de tela!',scene()+'<div class="note">'+esc(label)+' · <b>'+value+' pontos</b><br>Saldo compartilhado · '+fmt(left())+'</div>'+B('close','Fechar')+B('library','Continuar lendo','soft'))
}
window.piscoBack=()=>{if(modal.open){hide();return true}if(tab!=='home'){go(reader?'library':'home');return true}return false};
window.refreshPisco=force=>{sync();if(force)go('home');else if(!modal.open&&tab==='home')home()};
setInterval(()=>{if(document.hidden)return;const d=dayCheck();if(android&&tab==='home'&&!modal.open){const was=JSON.stringify(device);sync();if(was!==JSON.stringify(device)||d)home()}else if(d&&tab==='home')home()},1500);

const story=[
 ['O carimbo azul','A pasta de cartas perdidas ficava na última gaveta dos Correios. Numa sexta-feira de sol, Pisco achou ali um envelope com um endereço impossível. Dizia apenas “Para a casa que muda de lugar”.','Dentro havia uma chave de latão e um bilhete. Antes de ir embora, o carteiro emprestou ao Pisco seu carimbo azul.'],
 ['A pista','A primeira parada foi na padaria. O padeiro olhou a chave, sacudiu a cabeça e apontou para o cais. “De manhã, essa casa faz sombra no meu forno. De tarde, faz sombra no mercado.”','Pisco atravessou a praça a tempo de ver uma janela amarela deslizando entre os barcos.'],
 ['O convés','A janela era de uma biblioteca flutuante. A chave abriu um baú cheio de livros, todos com o mesmo pedido escrito na primeira página. Quem terminasse a leitura deveria escrever de onde tinha lido e passar o livro adiante.','Pisco escolheu o mais fino. Abriu o livro na beira do rio e molhou a almofada do carimbo.'],
 ['A última página','Vinte cidades depois, o livro voltou para a agência. Entre as páginas, havia pétalas, uma passagem de trem e um desenho da lua feito por uma criança.','Na última folha sobrava um cantinho branco. O carteiro carimbou ali o endereço da próxima viagem.']
];
const sample={id:'sample',title:'A casa que muda de lugar',len:4};
function storage(op,id,data){
 return new Promise((resolve,reject)=>{
  let r=indexedDB.open('capi-livros',1);
  r.onupgradeneeded=()=>r.result.createObjectStore('pdf');
  r.onerror=()=>reject(Error('Não foi possível abrir os livros salvos.'));
  r.onsuccess=()=>{let db=r.result,tx=db.transaction('pdf',op==='get'?'readonly':'readwrite'),s=tx.objectStore('pdf');
   let a=op==='put'?s.put(data,id):s[op](id);
   tx.oncomplete=()=>{db.close();resolve(a.result)};
   tx.onabort=()=>{db.close();reject(Error('Não foi possível salvar o PDF. Verifique o espaço no aparelho.'))}
  }
 })
}
async function loadPdf(file){
 if(!file)throw Error('Arquivo ausente. Importe o PDF novamente.');
 const lib=await import('./pdf/pdf.min.mjs');
 lib.GlobalWorkerOptions.workerSrc=new URL('pdf/pdf.worker.min.mjs',document.baseURI).href;
 const base=new URL('pdf/',document.baseURI).href;
 return lib.getDocument({data:new Uint8Array(await file.arrayBuffer()),cMapUrl:base+'cmaps/',cMapPacked:true,standardFontDataUrl:base+'standard_fonts/',wasmUrl:base+'wasm/',isEvalSupported:false,enableXfa:false}).promise
}
async function importPdf(file){
 show('Abrindo o PDF…','<p>O livro fica no seu aparelho.</p>');
 let doc;
 try{
 doc=await loadPdf(file);
 let id='p'+doc.fingerprints[0],b=S.books.find(x=>x.id===id);
 if(!b){
  let outline=[];
  try{
    for(const node of (await doc.getOutline()||[]).slice(0,250)){
     const dest=typeof node.dest==='string'?await doc.getDestination(node.dest):node.dest;
     if(!dest)continue;
     const p=typeof dest[0]==='number'?dest[0]+1:await doc.getPageIndex(dest[0])+1;
     if(p>0&&p<=doc.numPages&&!outline.some(x=>x.p===p))outline.push({p,title:(node.title||'Seção').slice(0,90)})
    }
  }catch{}
  outline.sort((a,b)=>a.p-b.p);
  b={id,title:file.name.replace(/\.pdf$/i,'').slice(0,120),len:doc.numPages,outline};
  await storage('put',id,file);S.books.unshift(b);save()
 }else await storage('put',id,file);
 go('library');selectBook(id)
 }catch(e){show('Não consegui abrir o PDF','<p>'+esc(e.name==='PasswordException'?'Escolha um PDF sem senha.':e.message?.includes('armazenamento')||e.message?.includes('salvar')?e.message:'Confira se o arquivo é um PDF válido e sem proteção.')+'</p>'+B('pdf','Escolher outro PDF'))}
 finally{doc?.destroy()}
}
const book=id=>id==='sample'?sample:S.books.find(x=>x.id===id);
const nextPage=b=>{let p=1;while(p<=b.len&&S.pages[b.id]?.paid.includes(p))p++;return p};
function library(){
 main.innerHTML='<section class="inner"><h2>Sua estante</h2><p>Leia um capítulo e responda uma pergunta sobre o texto para ganhar '+price()+' pontos.</p><div class="choices">'+
 tile('pdf','plus','Importar PDF','Ler neste aparelho')+tile('how','info','Como pontuar','Entender a leitura')+'</div><div class="sep">Seus livros</div><div class="stack">'+
 [...S.books,sample].map(b=>{
 let st=S.pages[b.id],p=nextPage(b),kind=b===sample?'Conto do Pisco · 4 capítulos':'PDF · '+b.len+' pág.';
 return '<div class="spread">'+tile('select:'+b.id,'book',esc(b.title),kind+' · '+(st?.pending?'Continuar na pág. '+st.pending.p:p>b.len?'Concluído':b===sample?'Capítulo '+p:'Pág. '+p))+(b===sample?'':B('remove:'+b.id,I('trash'),'circle','aria-label="Remover PDF"'))+'</div>'
 }).join('')+'</div></section>'
}
function how(){show('Como pontuar','<p>O tempo só conta com a página em primeiro plano. Leia todas as páginas da seção e responda uma pergunta sobre uma delas.</p><p>O Pisco estima o tempo pelo tamanho do texto. Virar páginas depressa ou deixar a aba escondida não basta.</p><p class="note">São indícios de leitura. PDFs que só contêm imagens podem ser lidos, mas precisam de texto selecionável para gerar a pergunta.</p>'+B('close','Entendi'))}
function selectBook(id){
 const b=book(id),pending=S.pages[id]?.pending,start=nextPage(b);
 if(pending){show('Continuar a leitura?',`<p>${esc(b.title)} · pág. ${pending.p} de ${pending.end}</p>${B('resume:'+id,'Continuar')}${B('abandon:'+id,'Escolher outro capítulo','soft')}`);return}
 if(id==='sample'){
 if(start>b.len){show('Conto concluído','<p>Você já ganhou os pontos de todos os capítulos. Importe um livro para continuar.</p>'+B('pdf','Importar PDF'));return}
 begin(b,start,start);return
 }
 const chapters=b.outline||[],index=chapters.findIndex(c=>c.p===start),end=index>=0?(chapters[index+1]?.p||b.len+1)-1:Math.min(b.len,start+4);
 show('Escolha um capítulo',`<p style="overflow-wrap:anywhere">${esc(b.title)} · ${b.len} páginas</p><form class="stack" id="range">
 ${chapters.length?'<label>Sumário<select id="outline"><option value="-1">Páginas personalizadas</option>'+chapters.map((c,i)=>'<option value="'+i+'" '+(i===index?'selected':'')+'>'+c.p+' · '+esc(c.title)+'</option>').join('')+'</select></label>':'<p class="note">Não encontrei um sumário com links. Indique as páginas de início e fim do capítulo.</p>'}
 <div class="two">${field('Primeira página','first',Math.min(start,b.len),1,b.len)+field('Última página','last',Math.min(end,b.len),1,b.len)}</div>
 <div id="msg" class="sub"></div><button class="primary">Abrir capítulo</button></form>`);
 const f=$('#range'),a=f.elements.first,z=f.elements.last;
 function check(){
 const paid=S.pages[id]?.paid||[],dup=paid.some(p=>p>=+a.value&&p<=+z.value);
 $('#msg').textContent=+z.value<+a.value?'A página final deve vir depois do início.':dup?'Esse intervalo inclui páginas já pontuadas. Você pode reler sem ganhar pontos.':'+'+price()+' pontos após a pergunta.';
 f.querySelector('button').disabled=+z.value<+a.value;
 }
 if($('#outline'))$('#outline').onchange=e=>{let i=+e.target.value;if(i>=0){a.value=chapters[i].p;z.value=(chapters[i+1]?.p||b.len+1)-1}check()};
 a.oninput=z.oninput=()=>{if($('#outline'))$('#outline').value='-1';check()};check();
 f.onsubmit=e=>{e.preventDefault();begin(b,+a.value,+z.value)}
}
function saveReading(){
 let r=reader;if(!r)return;
 let st=S.pages[r.b.id]||={paid:[]};st.pending={start:r.start,end:r.end,p:r.p,times:r.times};save()
}
async function begin(b,start,end,pending){
 pause();hide();tab='library';
 const r=reader={b,start,end,p:start,times:{},...pending,serial:0,zoom:1,ready:false,doc:null};
 main.innerHTML='<div class="reading"><p>Preparando a leitura…</p></div>';
 window.scrollTo(0,0);
 try{
 if(b!==sample){const doc=await loadPdf(await storage('get',b.id));if(reader!==r){doc.destroy();return}r.doc=doc}
 await renderPage()
 }catch(e){if(reader===r){go('library');notify('Não consegui abrir essa página. Tente importar o PDF outra vez.')}}
}
async function pageText(r,p){
 if(!r.doc)return story[p-1].slice(1).join(' ');
 const pg=await r.doc.getPage(p),content=await pg.getTextContent();
 return content.items.filter(t=>t.str).map(t=>t.str).join(' ')
}
async function renderPage(){
 const r=reader,p=r.p,serial=++r.serial;r.ready=false;saveReading();window.scrollTo(0,0);
 main.innerHTML=`<div class="reading"><div class="spread"><div><div class="sub">${r.doc?'Páginas '+r.start+' a '+r.end:'Capítulo '+p+' de '+r.b.len}</div><h3>${esc(r.b.title)}</h3></div>${B('library','Sair','link')}</div>
 <article class="piece ${r.doc?'pdf':''}">${r.doc?'<canvas></canvas>':'<h2>'+esc(story[p-1][0])+'</h2>'+story[p-1].slice(1).map(t=>'<p>'+esc(t)+'</p>').join('')}</article>
 <div class="controls"><div><span class="bar"><i id="readbar" style="width:0"></i></span>
 <div class="spread"><span class="sub" id="readtime">Preparando…</span><span class="sub">Pág. ${p} / ${r.b.len}</span></div>
 <div class="spread">${r.doc?B('prev','Anterior','soft',p===r.start?'disabled':'')+B('zoom',r.zoom>1?'Ajustar':'Ampliar','link'):B('how',I('info')+' Como pontuar','link')}${B('next',p<r.end?'Próxima':'Responder','primary','id="next" disabled')}</div></div></div></div>`;
 if(r.doc){
 const c=$('canvas'),pg=await r.doc.getPage(p);
 if(reader!==r||serial!==r.serial)return;
 const width=Math.max(200,c.parentElement.clientWidth)*r.zoom,base=pg.getViewport({scale:1}),scale=Math.min(2.5,window.devicePixelRatio||1);
 const vp=pg.getViewport({scale:Math.min(width*scale/base.width,4800/base.height,3200/base.width)});
 c.width=vp.width;c.height=vp.height;c.style.width=width+'px';
 await pg.render({canvasContext:c.getContext('2d'),viewport:vp}).promise
 }
 const text=await pageText(r,p);
 if(reader!==r||serial!==r.serial)return;
 r.need=Math.max(3,Math.min(95,Math.ceil(R.words(text).length/5)));
 r.last=Date.now();r.times[p]||=0;r.ready=true;readBar()
}
function readBar(){
 const r=reader;if(!r?.ready||!$('#next'))return;
 const s=Math.ceil(r.need-r.times[r.p]);
 $('#readtime').textContent=s>0?'Leitura · mais '+s+' s':'Tempo de leitura atingido';
 $('#readbar').style.width=Math.min(100,100*r.times[r.p]/r.need)+'%';
 $('#next').disabled=s>0
}
setInterval(()=>{
 const r=reader;if(!r?.ready)return;
 const now=Date.now(),diff=(now-r.last)/1000;r.last=now;
 if(document.hidden||!document.hasFocus()||modal.open||diff>1.8)return;
 if(r.times[r.p]<r.need){
 const old=Math.floor(r.times[r.p]);r.times[r.p]+=Math.max(0,diff);if(Math.floor(r.times[r.p])!==old)saveReading();readBar()
 }
},300);
document.addEventListener('visibilitychange',()=>{if(reader){saveReading();reader.last=Date.now()}});
async function next(){
 const r=reader;if(!r?.ready||r.times[r.p]<r.need)return;
 if(r.p<r.end){r.p++;return renderPage()}
 const st=S.pages[r.b.id];
 if(st.paid.some(p=>p>=r.start&&p<=r.end)){reader=null;r.doc?.destroy();delete st.pending;save();go('library');notify('Releitura concluída. Os pontos já foram registrados.');return}
 const picks=R.mix(Array.from({length:r.end-r.start+1},(_,i)=>r.start+i));
 let q;
 for(const p of picks.slice(0,20)){const t=await pageText(r,p);if(reader!==r)return;q=R.question(t);if(q)break}
 if(!q){show('Texto insuficiente','<p>Não foi possível criar a pergunta. Tente uma seção com texto selecionável ou outro PDF.</p>'+B('abandon:'+r.b.id,'Escolher capítulo'));return}
 quiz(q,()=>{
  const refs=[];for(let i=r.start;i<=r.end;i++){st.paid.push(i);refs.push(r.b.id+':'+i)}
  delete st.pending;r.doc?.destroy();reader=null;
  award(r.b.title+' · '+(r.doc?'pág. '+r.start+'–'+r.end:'cap. '+r.p),price(),refs)
 },()=>{r.times[r.p]=Math.max(0,r.need-4);saveReading();readBar()})
}
function quiz(q,onYes,onNo){
 show('Qual palavra faltou?',`<p>Complete o trecho que você leu.</p><div class="note">“${esc(q.clue)}”</div><div class="stack" id="answers">${q.choices.map((s,i)=>'<button class="soft" data-answer="'+i+'">'+esc(s)+'</button>').join('')}</div>`);
 $('#answers').onclick=e=>{const btn=e.target.closest('[data-answer]');if(!btn)return;
 if(q.choices[+btn.dataset.answer]===q.ans){hide();onYes()}else{hide();onNo();notify('Tente de novo depois de reler o trecho.')}}
}

function exercise(){
 pause();if(tab==='home')home();
 show('Hora de se mexer',`<p>Cada 10 minutos de treino registrado ou 1.000 passos contados valem <b>${S.fit} pontos</b>. Escolha uma opção.</p>
 ${tile('work','activity','Importar treino','Arquivo GPX ou TCX de hoje')}
 ${tile('steps','run','Contar passos','Sensor de movimento do celular')}
 <div class="note">Hoje você já registrou ${Math.floor(R.seconds(S.spans)/60)} min de treino e ${S.steps} passos no contador.</div>
 <p class="sub">Use só uma das opções por atividade. Os arquivos são analisados neste aparelho.</p>`)
}
async function workout(file){
 try{
 const xml=new DOMParser().parseFromString(await file.text(),'application/xml');
 if(xml.querySelector('parsererror'))throw Error('Formato inválido. Escolha um arquivo GPX ou TCX.');
 const get=(el,name)=>el.getElementsByTagNameNS('*',name)[0]?.textContent;
 const tags=(el,name)=>Array.from(el.getElementsByTagNameNS('*',name));
 const gpx=tags(xml,'trkseg'),parts=gpx.length?gpx:tags(xml,'Track');
 const spans=[];
 for(const seg of parts){
  const records=tags(seg,gpx.length?'trkpt':'Trackpoint').map(x=>({t:Date.parse(get(x,gpx.length?'time':'Time')),lat:parseFloat(gpx.length?x.getAttribute('lat'):get(x,'LatitudeDegrees')),lon:parseFloat(gpx.length?x.getAttribute('lon'):get(x,'LongitudeDegrees')),d:parseFloat(get(x,'DistanceMeters')),hr:parseFloat(get(x,'HeartRateBpm'))}));
  for(const t of R.spans(records))spans.push(t)
 }
 if(!spans.length)throw Error('Use um treino de hoje com horário e registros de movimento, distância ou frequência cardíaca. Intervalos acima de 2 minutos são ignorados.');
 dayCheck();
 const old=R.seconds(S.spans),newSpans=R.merge([...S.spans,...spans]),now=R.seconds(newSpans);
 if(now<=old)throw Error('Os horários deste treino já foram registrados hoje.');
 const value=(Math.floor(now/600)-Math.floor(old/600))*S.fit;
 S.spans=newSpans;save();
 if(value>0)award('Treino · '+Math.floor((now-old)/60)+' min novos',value);
 else show('Treino registrado','<p>Você acumulou '+fmt(now)+' hoje. Faltam '+fmt(600-now%600)+' para liberar mais '+S.fit+' pontos.</p>'+B('close','Entendi'))
 }catch(e){show('Treino sem pontos','<p>'+esc(e.message)+'</p>'+B('work','Escolher outro arquivo')+B('exercise','Voltar','soft'))}
}
async function steps(){
 show('Contador de passos','<p>Guarde o celular no bolso com esta página aberta. A contagem pode parar quando a tela for bloqueada.</p><div class="counter" id="steps">'+S.steps+'</div><p id="move">Aguardando o sensor…</p>'+B('endSteps','Encerrar e salvar')+B('work','Importar treino','soft'));
 function unavailable(){if($('#move'))$('#move').textContent='Sem movimento detectado. Confira a permissão de sensores ou importe um treino.'}
 if(!window.DeviceMotionEvent){unavailable();return}
 try{if(typeof DeviceMotionEvent.requestPermission==='function'&&await DeviceMotionEvent.requestPermission()!=='granted'){unavailable();return}}catch{unavailable();return}
 if(!$('#move')||!modal.open)return;
 let last=0,up=false,baseline,series=0;
 const id=setTimeout(unavailable,5500);
 function count(e){
  const a=e.accelerationIncludingGravity;
  if(!a||a.x==null||document.hidden)return;
  clearTimeout(id);const mag=Math.hypot(a.x,a.y,a.z);
  if(!Number.isFinite(mag))return;
  baseline=baseline===undefined?mag:baseline*.88+mag*.12;
  const swing=mag-baseline,now=performance.now();
  if(swing<-.55)up=true;
  if(up&&swing>1.35&&now-last>280){
   up=false;series=(now-last>1400)?1:series+1;last=now;
   if(series>=3){dayCheck();S.steps+=series===3?3:1;$('#steps').textContent=S.steps;save()}
  }
  const info=Math.floor(S.steps/1000)*1000-S.paidSteps;
  const msg=info>0?'Ao encerrar, você ganha '+info/1000*S.fit+' pontos.':'Faltam '+(1000-S.steps%1000)+' passos para ganhar '+S.fit+' pontos.';
  if($('#move').textContent!==msg)$('#move').textContent=msg
 }
 window.addEventListener('devicemotion',count);
 cleanup=()=>{clearTimeout(id);window.removeEventListener('devicemotion',count);save()}
}
function endSteps(){
 hide();const n=Math.floor(S.steps/1000)*1000-S.paidSteps;
 if(n>0){S.paidSteps+=n;award(n.toLocaleString('pt-BR')+' passos',n/1000*S.fit)}
 else notify('Progresso guardado. Continue quando quiser.')
}
const actions={home:()=>go('home'),leave:()=>{if(reader)saveReading();android.close()},library:()=>go('library'),close:hide,
 exercise,steps,endSteps,work:()=>$('#work').click(),
 select:selectBook,how,pdf:()=>$('#pdf').click(),
 remove:id=>show('Remover este PDF?','<p>'+esc(book(id).title)+' será excluído deste aparelho. Os pontos conquistados serão mantidos.</p>'+B('delete:'+id,'Remover')+B('close','Cancelar','soft')),
 delete:async id=>{await storage('delete',id);S.books=S.books.filter(b=>b.id!==id);if(S.pages[id])delete S.pages[id].pending;save();go('library')},
 resume:id=>{let p=S.pages[id].pending;begin(book(id),p.start,p.end,p)},
 abandon:id=>{go('library');delete S.pages[id].pending;save();library();selectBook(id)},
 prev:()=>{if(reader?.ready&&reader.p>reader.start){reader.p--;return renderPage()}},
 zoom:()=>{if(reader?.ready){reader.zoom=reader.zoom===1?1.8:1;return renderPage()}},next
};
document.addEventListener('click',async e=>{
 const el=e.target.closest('button[data-a]');if(!el||el.disabled)return;
 const [action,param]=el.dataset.a.split(':');dayCheck();
 try{await actions[action]?.(param)}catch(err){console.error(err);notify('Não foi possível concluir. Tente novamente.')}
});
for(const [name,fn] of [['pdf',importPdf],['work',workout]]){
 $('#'+name).onchange=async e=>{const file=e.target.files?.[0];e.target.value='';if(file)try{await fn(file)}catch(err){notify('Confira o formato do arquivo.')}}}
sync(true);dayCheck();save();go('home');
