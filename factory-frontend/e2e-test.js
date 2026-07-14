import axios from 'axios';
import { execSync } from 'child_process';

const api = axios.create({ baseURL: 'http://localhost:8080/api' });
let adminToken = '';

async function runTests() {
  console.log('--- Starting API E2E Tests ---');
  try {
    const capRes = await api.get('/auth/captcha');
    const captchaKey = capRes.data.data.captchaKey;
    const codeOutput = execSync(`docker exec factory-redis redis-cli GET "captcha:${captchaKey}"`).toString().trim();
    console.log('Captcha fetched from redis: ' + codeOutput);

    const loginRes = await api.post('/auth/login', {
      username: 'admin',
      password: '123456',
      captchaKey: captchaKey,
      captchaCode: codeOutput.replace(/"/g, '') 
    });
    
    if (loginRes.data.code !== 200) {
       console.log('Login failed: ', loginRes.data);
       return;
    }
    
    adminToken = loginRes.data.data.token;
    api.defaults.headers.common['Authorization'] = 'Bearer ' + adminToken;
    console.log('✅ Admin Login Success');

    const uniqueId = Date.now();
    const mRes = await api.post('/materials', {
      materialCode: 'MAT-TEST-' + uniqueId,
      name: 'Test Wheel ' + uniqueId,
      category: 1,
      unit: 'pcs',
      spec: 'Standard',
      enableSerial: 0
    });
    if (mRes.data.code !== 200) throw new Error('Material create failed: ' + mRes.data.msg);
    console.log('✅ Material Created');

    // Need to fetch material ID since POST doesn't return it
    const listRes = await api.get('/materials?current=1&size=10');
    const materialId = listRes.data.data.records[0].id;

    const bRes = await api.post('/boms', {
      parentMaterialId: materialId,
      version: 'V1.0',
      items: [{ childMaterialId: materialId, quantity: 4, position: 'WheelBase' }]
    });
    if (bRes.data.code !== 200) throw new Error('BOM create failed: ' + bRes.data.msg);
    console.log('✅ BOM Created');

    const oRes = await api.post('/orders', {
      customerName: 'Test Customer',
      deliveryDate: '2026-12-31',
      items: [{ materialId: materialId, quantity: 1000, price: 10.5 }]
    });
    if (oRes.data.code !== 200) throw new Error('Order create failed: ' + oRes.data.msg);
    console.log('✅ Sales Order Created');

    const wRes = await api.get('/work-orders?current=1&size=10');
    console.log('✅ Work Orders Fetched, count: ' + (wRes.data.data.records ? wRes.data.data.records.length : 0));

    console.log('🎉 All Backend API basic flows are intact!');
  } catch (err) {
    console.error('❌ Error during testing:', err.response ? (err.response.data || err.response.statusText) : err.message);
  }
}
runTests();
