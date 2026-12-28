const vm = require("node:vm");
const fs = require("node:fs");
const assert = require("node:assert/strict");
const state = {limit:15,left:900, used:0, bonus:0, selected:[], enabled:false, connected:false, pet:false, voice:true, usage:{}};
const PiscoControl = {
  apps:()=>JSON.stringify([{id:'app.a',name:'Um'},{id:'app.b',name:'Dois'}]),
  status:()=>JSON.stringify(state),
  configure:(ids,minutes,pet,voice)=>{ Object.assign(state,{selected:JSON.parse(ids),limit:minutes,pet,voice}); return true },
  reward:(id,min)=>{state.bonus+=min;return true}
};
const root = {};
function element(q){return root[q]??={innerHTML:'',close(){},showModal(){},append(){},addEventListener(){}}}
const context = vm.createContext({
 window:{PiscoControl,scrollTo(){}},document:{querySelector:element,body:element('body'),addEventListener(){}},
 localStorage:{getItem(){return null},setItem(){}},setInterval(){},clearTimeout(){},setTimeout(){},console
});
function run(js){return vm.runInContext(js,context)}
for(let file of ['rules.js','app.js'])run(fs.readFileSync('assets/'+file,'utf8'));
assert.match(root.main.innerHTML,/Outras atividades/);
// Exercícios estão fora da interface por enquanto. A tela e as regras seguem testadas abaixo.
assert.equal(run("EXERCISES"),false);
assert.doesNotMatch(root.main.innerHTML,/Exercícios/);
assert.match(root.main.innerHTML,/Meus PDFs/);
assert.match(fs.readFileSync("src/br/com/capi/tempo/QuickPanel.java","utf8"),/static final boolean EXERCISES=false;/);
run("exercise()");assert.match(root.dialog.innerHTML,/Importar treino/);
run("award('Treino',5)");assert.equal(state.bonus,5);
run("go('library')");assert.match(root.main.innerHTML,/Conto do Pisco/);
assert.doesNotMatch(root.main.innerHTML,/Kindle/);
const manifest=fs.readFileSync("AndroidManifest.xml","utf8");
assert.match(manifest,/package="br.com.capi.tempo"/);
assert.match(manifest,/versionCode="6"/);
assert.doesNotMatch(manifest,/BIND_ACCESSIBILITY_SERVICE|android.permission.INTERNET/);
assert.match(manifest,/android.permission.PACKAGE_USAGE_STATS/);
assert.equal(run("key"),'capi-v1');
assert.match(fs.readFileSync("assets/app.js","utf8"),/indexedDB.open\('capi-livros'/);
console.log('Exercício, crédito, estante e ponte OK');
