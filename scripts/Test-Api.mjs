// Replays the project's generated Postman requests and their assertions without external dependencies.
import fs from 'node:fs/promises';
import vm from 'node:vm';
import assert from 'node:assert/strict';
const collection = JSON.parse(await fs.readFile(new URL('../postman/Lab03.postman_collection.json', import.meta.url), 'utf8'));
const vars = new Map([['productBase', process.env.PRODUCT_API_URL || 'http://localhost:8081'], ['orderBase', process.env.ORDER_API_URL || 'http://localhost:8082']]);
let assertions = 0;
function expand(s) { return s.replace(/\{\{(\w+)\}\}/g, (_, k) => { assert(vars.has(k), 'Missing variable ' + k); return vars.get(k); }); }
for (const item of collection.item) {
  const pm = { info: { requestName: item.name }, collectionVariables: { set: (k, v) => vars.set(k, v), get: k => vars.get(k) }, test: (_name, f) => { f(); assertions++; }, expect: x => ({ to: { eql: y => assert.deepEqual(x, y) } }) };
  for (const e of collection.event || []) if (e.listen === 'prerequest') vm.runInNewContext(e.script.exec.join('\n'), { pm, Date });
  const response = await fetch(expand(item.request.url), { method: item.request.method, headers: Object.fromEntries(item.request.header.map(h => [h.key, h.value])), body: item.request.body ? expand(item.request.body.raw) : undefined, signal: AbortSignal.timeout(20000) });
  const text = await response.text();
  pm.response = { code: response.status, json: () => JSON.parse(text), to: { have: { status: expected => assert.equal(response.status, expected, item.name + ' ' + text) } } };
  for (const e of item.event || []) if (e.listen === 'test') vm.runInNewContext(e.script.exec.join('\n'), { pm });
  console.log(response.status, item.name);
}
console.log(`PASS: ${collection.item.length} HTTP requests, ${assertions} assertions`);
