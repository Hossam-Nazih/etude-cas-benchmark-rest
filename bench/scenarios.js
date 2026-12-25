import http from 'k6/http';

// VARIANT = A (Jersey) | C (@RestController) | D (Spring Data REST) ; SCENARIO = read | join | mixed | heavy
const V = __ENV.VARIANT, SC = __ENV.SCENARIO;
const BASE = `http://localhost:${{ A: 8101, C: 8102, D: 8103 }[V]}`;
const VUS = parseInt(__ENV.VUS), DUR = __ENV.DUR || '12s';
const H = { headers: { 'Content-Type': 'application/json', Accept: 'application/json' } };
http.setResponseCallback(http.expectedStatuses({ min: 200, max: 299 }));

const EPS = ['items_list', 'items_by_cat', 'cat_items', 'cat_list', 'item_get', 'item_post', 'item_put', 'item_delete', 'cat_post', 'cat_put'];
const thresholds = {};
EPS.forEach((e) => {
  thresholds[`http_req_duration{ep:${e}}`] = ['max>=0'];
  thresholds[`http_req_failed{ep:${e}}`] = ['rate>=0'];
  thresholds[`http_reqs{ep:${e}}`] = ['count>=0'];
});
export const options = {
  stages: [{ duration: '3s', target: VUS }, { duration: DUR, target: VUS }],
  thresholds,
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)'],
};

const rnd = (n) => 1 + Math.floor(Math.random() * n);
const pad = (n) => 'x'.repeat(n);
const get = (u, ep) => http.get(BASE + u, { tags: { ep }, headers: H.headers });
const itemsByCat = (c) => (V === 'D' ? `/items/search/findByCategoryId?categoryId=${c}&page=0&size=50` : `/items?categoryId=${c}&page=0&size=50`);
const catItems = (c) => (V === 'D' ? `/categories/${c}/items` : `/categories/${c}/items?page=0&size=50`);
const itemBody = (kb) => JSON.stringify({ sku: `K6-${__VU}-${__ITER}-${Math.random()}`, name: 'k6 item', price: 9.99, stock: 10, categoryId: rnd(2000), description: pad(kb * 1000 - 100) });
const catBody = () => JSON.stringify({ code: `K6C-${__VU}-${__ITER}-${Math.floor(Math.random() * 1e6)}`, name: 'k6 category ' + pad(100) });

let mine = [];
export default function () {
  const p = Math.random() * 100;
  if (SC === 'read') {
    if (p < 50) get(`/items?page=${rnd(1900)}&size=50`, 'items_list');
    else if (p < 70) get(itemsByCat(rnd(2000)), 'items_by_cat');
    else if (p < 90) get(catItems(rnd(2000)), 'cat_items');
    else get(`/categories?page=${rnd(30)}&size=50`, 'cat_list');
  } else if (SC === 'join') {
    if (p < 70) get(itemsByCat(rnd(2000)), 'items_by_cat'); else get(`/items/${rnd(100000)}`, 'item_get');
  } else if (SC === 'mixed') {
    if (p < 40) get(`/items?page=${rnd(1900)}&size=50`, 'items_list');
    else if (p < 60) { const r = http.post(BASE + '/items', itemBody(1), { ...H, tags: { ep: 'item_post' } }); try { mine.push(r.json('id')); } catch (e) {} }
    else if (p < 70) http.put(`${BASE}/items/${rnd(100000)}`, itemBody(1), { ...H, tags: { ep: 'item_put' } });
    else if (p < 80) { const id = mine.pop(); if (id) http.del(`${BASE}/items/${id}`, null, { ...H, tags: { ep: 'item_delete' } }); else get(`/items/${rnd(100000)}`, 'item_get'); }
    else if (p < 90) http.post(BASE + '/categories', catBody(), { ...H, tags: { ep: 'cat_post' } });
    else http.put(`${BASE}/categories/${rnd(2000)}`, JSON.stringify({ code: `CAT${rnd(2000)}-${Math.random()}`, name: 'updated' }), { ...H, tags: { ep: 'cat_put' } });
  } else { // heavy : payload 5 KB
    if (p < 50) http.post(BASE + '/items', itemBody(5), { ...H, tags: { ep: 'item_post' } });
    else http.put(`${BASE}/items/${rnd(100000)}`, itemBody(5), { ...H, tags: { ep: 'item_put' } });
  }
}
