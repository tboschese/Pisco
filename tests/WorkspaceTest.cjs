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
assert.match(read("README.md"),/docs\/loja\/icone-512\.png/);
assert.match(read("README.md"),/github\.com\/tboschese\/Pisco/);
assert.doesNotMatch(read("README.md"),/Não há repositório remoto configurado/);
const ci=read(".github/workflows/ci.yml"),play=read(".github/workflows/play.yml");
assert.match(ci,/bash dev\.sh test/);
assert.match(ci,/bash dev\.sh build/);
assert.match(play,/workflow_dispatch/);
assert.match(play,/PISCO_UPLOAD_KEY_BASE64/);
assert.match(play,/PLAY_SERVICE_ACCOUNT_JSON/);
assert.match(play,/packageName: br\.com\.capi\.tempo/);
assert.match(play,/track: internal/);
assert.doesNotMatch(play,/BEGIN PRIVATE KEY|pisco-upload\.p12[\s\S]*MII/);
assert.match(read("docs/PLAY.md"),/PISCO_UPLOAD_KEY_BASE64/);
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
assert.match(service,/control\.attention\.reset\(\);dark=true;playback\.reset\(\);heardAt=0;watch\(\);/);
assert.match(service,/removeViewImmediate\(watcher\)/);
assert.match(read("src/br/com/capi/tempo/Control.java"),/UsageTracker\.post\(b,spans,midnight,changed,attention,playing\)/);
assert.match(read("docs/PRIVACIDADE.md"),/Não sabe onde foi o toque/);
// Audiolivro fora da tela: vale o app de escuta com reprodução em segundo plano. No Android 9 fica a reserva
// do app que estava sozinho na frente quando a tela apagou, com limite de silêncio.
assert.match(service,/if\(!dark\)\{listening=sound&&Readers\.audio\(front\)&&control\.earns\(front\)\?front:"";quiet=0;\}/);
assert.match(service,/if\(gap\|\|quiet>QUIET\)listening="";\s*String player=playback\.app\(\);\s*who=control\.earns\(player\)\?player:listening;\s*if\(sound&&!gap&&!who\.isEmpty\(\)\)control\.listen\(who,now-previous\);/);
assert.match(service,/tracker\.consume\(e\.getTimeStamp\(\),e\.getEventType\(\),e\.getPackageName\(\),e\.getClassName\(\)\);\s*playback\.consume\(e\.getEventType\(\),e\.getPackageName\(\),e\.getClassName\(\)\);/);
assert.match(service,/if\(!awake&&sound&&now-heardAt>=DARK_QUERY\)hear\(/);
assert.match(service,/control\.account\(tracker\.finish\(now\),current,tracker\.activity\(\),tracker\.beside\(\),who\);/);
assert.match(service,/"Ouvindo "\+control\.name\(ear\)/);
assert.match(read("src/br/com/capi/tempo/Control.java"),/\(\(!id\.isEmpty\(\)\|\|!heard\.isEmpty\(\)\)&&SystemClock\.elapsedRealtime\(\)-saved>=5000\)\)persist\(\);/);
// Olhos da lateral: cor da dupla e expressão próprias para gasto, ganho e espera.
assert.match(service,/eyes\.mode\(!earn\?Sidekick\.SPEND:why==Budget\.COUNTING\|\|!heard\.isEmpty\(\)\?Sidekick\.EARN:Sidekick\.WAIT\);/);
assert.match(service,/if\(awake\)front=tracker\.beside\(\)\.isEmpty\(\)\?current:"";/);
// Cartão principal em páginas, com a leitura primeiro.
const panel=read("src/br/com/capi/tempo/QuickPanel.java");
assert.match(panel,/slides\.page\(reading\);slides\.page\(spending\);/);
assert.match(panel,/"Leitura de hoje"[\s\S]*"Uso de apps hoje"/);
assert.match(panel,/versus\(rows,b\);/);
assert.match(read("src/br/com/capi/tempo/Slides.java"),/go\(\(getScrollX\(\)\+getWidth\(\)\/2\)\/getWidth\(\)\)/);
// Níveis do Pisco: coleção na Jornada, doze cards no pacote e cor aplicada aos olhos.
assert.match(panel,/collection\(rows,j\.totalRead\(read\),page\);/);
assert.match(panel,/eyes\.tint\(data\.tint\);/);
const side=read("src/br/com/capi/tempo/Sidekick.java");
assert.match(side,/int tone=mode==SPEND\?state\.spendTint:state\.tint;/);
assert.match(side,/float upper=mode==WAIT\?\.5f:0,lower=mode==EARN\?\.36f:0;/);
assert.match(read("src/br/com/capi/tempo/Control.java"),/if\(!prefs\.getBoolean\("quietVoice",false\)\)\{\s*voice=false;/);
assert.match(read("src/br/com/capi/tempo/Control.java"),/else voice=prefs\.getBoolean\("voice",false\);/);
assert.match(panel,/shape\(Levels\.SPENDING\[i\],7\)/);
for(let n=1;n<=12;n++)assert.ok(fs.existsSync(`res/drawable-nodpi/card_${String(n).padStart(2,"0")}.webp`),"card "+n);
// Subida de nível: o card fica virado até a revelação, que só marca o nível como visto ao fechar.
const reveal=read("src/br/com/capi/tempo/Reveal.java");
assert.match(panel,/if\(!asked&&\(!data\.toured\|\|!data\.hasApps\(\)\|\|!isShown\(\)\|\|!host\.hasWindowFocus\(\)\)\)return false;/);
assert.match(panel,/Reveal\.show\(this,next,next<top,this::journey,\(\)->\{revealing=false;data\.sawLevel\(next\);update\(\);\}\);/);
assert.match(panel,/fresh\?Reveal\.back\(this,new Eyes\(host\)\):cardArt\(i,open\)/);
assert.doesNotMatch(panel,/private void journey\(\)\{\s*data\.sawLevel/);
assert.match(read("src/br/com/capi/tempo/Control.java"),/void sawLevel\(int shown\)\{int now=Math\.min\(shown,level\(\)\);if\(now>seenLevel\)/);
assert.match(reveal,/ValueAnimator\.ofFloat\(0,540\)/);
assert.match(reveal,/for\(ValueAnimator a:running\)a\.cancel\(\);\s*if\(done!=null\)done\.run\(\);/);
console.log("Configuração do VS Code, isolamento do manifesto Dev, orientação de configuração restrita, pacote da Play, passeio guiado, sinal de toque, audiolivro fora da tela, olhos por situação, cartão em páginas, coleção e revelação do card OK");
