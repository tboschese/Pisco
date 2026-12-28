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
console.log("Configuração do VS Code e isolamento do manifesto Dev OK");
