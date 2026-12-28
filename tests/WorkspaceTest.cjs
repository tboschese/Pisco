const fs = require("node:fs");
const assert = require("node:assert/strict");
const {execFileSync} = require("node:child_process");
const read = path => fs.readFileSync(path, "utf8");
const base = read("AndroidManifest.xml");
const dev = execFileSync("bash", ["scripts/manifest-dev.sh"], {encoding:"utf8"});
assert.match(base, /package="br\.com\.capi\.tempo"/);
assert.match(dev, /package="br\.com\.capi\.tempo\.dev"/);
assert.match(dev, /android:label="Pisco Dev"/);
for (const component of ["MainActivity", "FocusService"]) {
  assert.ok(dev.includes('android:name="br.com.capi.tempo.' + component + '"'));
}
assert.doesNotMatch(dev,/android:name="\./);
assert.equal(dev.replace('package="br.com.capi.tempo.dev"', 'package="br.com.capi.tempo"')
  .replace('android:label="Pisco Dev"', 'android:label="Pisco"')
  .replaceAll('android:name="br.com.capi.tempo.', 'android:name=".'), base);
assert.equal(read("AndroidManifest.xml"),base);
const tasks = JSON.parse(read(".vscode/tasks.json")).tasks;
assert.deepEqual(tasks.map(t=>t.args[1]).sort(),["build","check","devices","install","test"]);
for(const t of tasks){
  assert.equal(t.command,"bash");
  assert.equal(t.args[0],"dev.sh");
  assert.notEqual(t.runOptions?.runOn,"folderOpen");
}
JSON.parse(read(".vscode/settings.json"));
assert.ok(JSON.parse(read(".vscode/extensions.json")).recommendations.includes("openai.chatgpt"));
// Instalação por arquivo: o Android trava os acessos especiais e o setup precisa ensinar a destravar.
assert.match(read("src/br/com/capi/tempo/Access.java"),/PACKAGE_SOURCE_LOCAL_FILE\|\|source==PackageInstaller\.PACKAGE_SOURCE_DOWNLOADED_FILE/);
assert.match(read("src/br/com/capi/tempo/Setup.java"),/Permitir configurações restritas/);
assert.match(read("src/br/com/capi/tempo/Setup.java"),/pending==step\|\|locked\(\)/);
assert.match(read("src/br/com/capi/tempo/MainActivity.java"),/ACTION_APPLICATION_DETAILS_SETTINGS/);
// Pacote da Play: identificador de referência, download conferido e nenhuma senha no script.
const bundle=read("bundle.sh");
assert.match(bundle,/^package=br\.com\.capi\.tempo$/m);
assert.match(bundle,/TOOL_SHA=[0-9a-f]{64}/);
assert.match(bundle,/shasum -a 256 -c/);
assert.match(bundle,/version\+=\(--replace-version\)/);
assert.match(bundle,/-storepass:file "\$PASS"/);
assert.doesNotMatch(bundle,/pass:android|-storepass \S|--ks-pass/);
assert.match(read("dev.sh"),/bundle\)[\s\S]*bash test\.sh\s+bash bundle\.sh/);
assert.match(read(".gitignore"),/^\*\.p12$/m);
// Passeio guiado: aparece uma vez com apps escolhidos, fica salvo, fecha no Voltar e pode ser repetido.
const tour=read("src/br/com/capi/tempo/Tour.java"),main=read("src/br/com/capi/tempo/MainActivity.java");
assert.match(tour,/FillType\.EVEN_ODD/);
assert.match(tour,/target\.isShown\(\)/);
assert.match(tour,/"Pular"/);
assert.match(main,/onWindowFocusChanged[\s\S]*!control\.toured[\s\S]*hasWindowFocus\(\)/);
assert.match(main,/!again&&\(control\.toured\|\|!control\.onboarded\|\|!control\.hasApps\(\)\)/);
assert.match(main,/onBackPressed\(\)\{\s*if\(tour!=null\)\{tour\.finish\(\);return;\}/);
assert.match(read("src/br/com/capi/tempo/Control.java"),/putBoolean\("toured",toured\)/);
assert.match(read("src/br/com/capi/tempo/QuickPanel.java"),/"Ver o passeio"[\s\S]*host\.tour\(true\)/);
// Sinal de toque: janela que só ouve toques de fora, prova pelo toque alheio e remoção ao encerrar.
const service=read("src/br/com/capi/tempo/FocusService.java");
assert.match(service,/FLAG_NOT_TOUCH_MODAL\s*\|WindowManager\.LayoutParams\.FLAG_WATCH_OUTSIDE_TOUCH/);
assert.match(service,/ACTION_OUTSIDE\)\s*control\.attention\.touch\(System\.currentTimeMillis\(\),Build\.VERSION\.SDK_INT<31\|\|\(e\.getX\(\)==0&&e\.getY\(\)==0\)\)/);
assert.match(service,/control\.attention\.reset\(\);dark=true;watch\(\);/);
assert.match(service,/removeViewImmediate\(watcher\)/);
assert.match(read("src/br/com/capi/tempo/Control.java"),/UsageTracker\.post\(b,spans,midnight,changed,attention\)/);
assert.match(read("docs/PRIVACIDADE.md"),/Não sabe onde foi o toque/);
console.log("Configuração do VS Code, isolamento do manifesto Dev, orientação de configuração restrita, pacote da Play, passeio guiado e sinal de toque OK");
