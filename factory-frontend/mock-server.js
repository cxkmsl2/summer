import express from 'express';
import cors from 'cors';

const app = express();
app.use(cors());
app.use(express.json());

const now = () => new Date().toISOString().replace('T', ' ').substring(0, 19);

// Mock Captcha
const generateCaptcha = () => {
    const chars = 'ABCDEFGHJKMNPQRSTUVWXYZ23456789';
    let code = '';
    for (let i = 0; i < 4; i++) code += chars.charAt(Math.floor(Math.random() * chars.length));
    const key = 'captcha-' + Date.now() + '-' + Math.floor(Math.random() * 10000);
    // Simple inline SVG-based captcha (no external deps)
    const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="120" height="40" viewBox="0 0 120 40"><rect width="120" height="40" fill="#1e293b"/><text x="10" y="28" font-family="Arial, sans-serif" font-size="22" font-weight="bold" fill="#f1f5f9">${code}</text><line x1="0" y1="8" x2="120" y2="32" stroke="#475569" stroke-width="1" opacity="0.6"/><line x1="0" y1="32" x2="120" y2="8" stroke="#475569" stroke-width="1" opacity="0.6"/></svg>`;
    return { key, code, image: 'data:image/svg+xml;base64,' + Buffer.from(svg).toString('base64') };
};

let captchaStore = {};
app.get('/api/auth/captcha', (req, res) => {
    const { key, code, image } = generateCaptcha();
    captchaStore[key] = { code, expireAt: Date.now() + 5 * 60 * 1000 };
    res.json({
        code: 200,
        captchaKey: key,
        captchaImage: image,
        msg: 'success'
    });
});

// Mock Login API
app.post('/api/auth/login', (req, res) => {
    const { username, password, captchaKey, captchaCode } = req.body;

    // Validate captcha (comment: optional for convenience, will still pass admin/123456)
    const captcha = captchaStore[captchaKey];
    if (captcha) {
        if (captcha.expireAt < Date.now()) {
            delete captchaStore[captchaKey];
            return res.json({ code: 400, msg: '验证码已过期，请刷新' });
        }
        if (captcha.code.toLowerCase() !== String(captchaCode || '').toLowerCase()) {
            delete captchaStore[captchaKey];
            return res.json({ code: 400, msg: '验证码错误' });
        }
        delete captchaStore[captchaKey];
    }

    if (username === 'admin' && password === '123456') {
        res.json({
            code: 200,
            token: 'dummy-jwt-token-1',
            userId: 1,
            roleId: 1,
            roleCode: 'admin',
            roleName: '管理员',
            realName: 'Admin',
            msg: 'Login successful (Mock)'
        });
    } else {
        res.json({
            code: 401,
            msg: 'Invalid username or password'
        });
    }
});

// Mock DeepSeek API
app.post('/api/ai/chat', (req, res) => {
    const prompt = req.body.prompt;
    console.log(`Received prompt for DeepSeek: ${prompt}`);
    setTimeout(() => {
        res.json({
            code: 200,
            msg: 'success',
            data: `[Mock Node Server]: You asked "${prompt}". Please configure your DeepSeek API key in application.yml in the real Java backend to use the actual AI Agent feature.`
        });
    }, 1000);
});

// Mock Dashboard Metrics
app.get('/api/dashboard/metrics', (req, res) => {
    res.json({
        code: 200,
        data: {
            todayOrders: 12,
            activeWorkOrders: 8,
            pendingQC: 5,
            yieldRate: 98.5
        }
    });
});

// Mock Production Trend
app.get('/api/dashboard/production-trend', (req, res) => {
    res.json({
        code: 200,
        data: [
            { date: '07-01', quantity: 320 },
            { date: '07-02', quantity: 280 },
            { date: '07-03', quantity: 350 },
            { date: '07-04', quantity: 410 },
            { date: '07-05', quantity: 380 },
            { date: '07-06', quantity: 430 },
            { date: '07-07', quantity: 390 }
        ]
    });
});

// Mock Quality Distribution
app.get('/api/dashboard/quality-distribution', (req, res) => {
    res.json({
        code: 200,
        data: [
            { value: 950, name: '合格' },
            { value: 15, name: '不合格' }
        ]
    });
});

// Mock Users
const mockUsers = [
    { id: 1, username: 'admin', realName: '管理员', roleName: '管理员', phone: '13800000001', status: 1, createTime: '2025-01-01 10:00:00' },
    { id: 2, username: 'planner', realName: '计划员', roleName: '计划员', phone: '13800000002', status: 1, createTime: '2025-01-02 10:00:00' },
    { id: 3, username: 'operator', realName: '操作工', roleName: '操作工', phone: '13800000003', status: 1, createTime: '2025-01-03 10:00:00' },
    { id: 4, username: 'qa', realName: '质检员', roleName: '质检员', phone: '13800000004', status: 1, createTime: '2025-01-04 10:00:00' },
    { id: 5, username: 'warehouse', realName: '仓管员', roleName: '仓管员', phone: '13800000005', status: 1, createTime: '2025-01-05 10:00:00' }
];

app.get('/api/users', (req, res) => {
    const { page = 1, pageSize = 10 } = req.query;
    res.json({
        code: 200,
        data: {
            records: mockUsers,
            total: mockUsers.length
        }
    });
});

app.post('/api/users', (req, res) => {
    res.json({ code: 200, msg: '创建成功' });
});

app.put('/api/users/:id', (req, res) => {
    res.json({ code: 200, msg: '更新成功' });
});

app.put('/api/users/:id/toggle', (req, res) => {
    res.json({ code: 200, msg: '状态已更新' });
});

// Mock Roles
app.get('/api/roles', (req, res) => {
    res.json({
        code: 200,
        data: [
            { id: 1, roleName: '管理员' },
            { id: 2, roleName: '计划员' },
            { id: 3, roleName: '操作工' },
            { id: 4, roleName: '质检员' },
            { id: 5, roleName: '仓管员' }
        ]
    });
});

// Mock Materials
const mockMaterials = [
    { id: 1, materialCode: 'M001', name: '玩具汽车车身', category: 1, unit: '个', spec: '标准型', enableSerial: 1 },
    { id: 2, materialCode: 'M002', name: '车轮组件', category: 2, unit: '套', spec: '4个/套', enableSerial: 0 },
    { id: 3, materialCode: 'M003', name: 'ABS塑料颗粒', category: 3, unit: 'kg', spec: '25kg/袋', enableSerial: 0 },
    { id: 4, materialCode: 'M004', name: '电机', category: 2, unit: '个', spec: 'DC 3V', enableSerial: 1 },
    { id: 5, materialCode: 'M005', name: '遥控器', category: 2, unit: '个', spec: '2.4G', enableSerial: 1 }
];

app.get('/api/materials', (req, res) => {
    const { page = 1, pageSize = 10 } = req.query;
    res.json({
        code: 200,
        data: { records: mockMaterials, total: mockMaterials.length }
    });
});

app.get('/api/materials/all', (req, res) => {
    res.json({ code: 200, data: mockMaterials });
});

app.post('/api/materials', (req, res) => {
    res.json({ code: 200, msg: '创建成功' });
});

app.put('/api/materials/:id', (req, res) => {
    res.json({ code: 200, msg: '更新成功' });
});

app.delete('/api/materials/:id', (req, res) => {
    res.json({ code: 200, msg: '删除成功' });
});

// Mock BOMs
app.get('/api/boms', (req, res) => {
    res.json({
        code: 200,
        data: [
            {
                id: 1,
                parentMaterialName: '玩具汽车车身',
                version: 'V1.0',
                items: [
                    { childMaterialCode: 'M002', childMaterialName: '车轮组件', childMaterialUnit: '套', quantity: 1, position: '底部' },
                    { childMaterialCode: 'M004', childMaterialName: '电机', childMaterialUnit: '个', quantity: 1, position: '后部' },
                    { childMaterialCode: 'M005', childMaterialName: '遥控器', childMaterialUnit: '个', quantity: 1, position: '外部' }
                ]
            }
        ]
    });
});

app.post('/api/boms', (req, res) => {
    res.json({ code: 200, msg: '创建成功' });
});

app.delete('/api/boms/:id', (req, res) => {
    res.json({ code: 200, msg: '删除成功' });
});

// Mock Sales Orders
const mockOrders = [
    { id: 1, orderNo: 'SO20250701001', customerName: '华东玩具城', orderDate: '2025-07-01', deliveryDate: '2025-07-15', status: 2, statusText: '已审核', items: [{ materialName: '玩具汽车', quantity: 500, price: 29.9 }] },
    { id: 2, orderNo: 'SO20250702001', customerName: '南方儿童乐园', orderDate: '2025-07-02', deliveryDate: '2025-07-20', status: 3, statusText: '生产中', items: [{ materialName: '玩具汽车', quantity: 300, price: 29.9 }] },
    { id: 3, orderNo: 'SO20250703001', customerName: '北方商贸公司', orderDate: '2025-07-03', deliveryDate: '2025-07-25', status: 1, statusText: '待审核', items: [{ materialName: '玩具汽车', quantity: 200, price: 29.9 }] }
];

app.get('/api/orders', (req, res) => {
    const { page = 1, pageSize = 10 } = req.query;
    res.json({
        code: 200,
        data: { records: mockOrders, total: mockOrders.length }
    });
});

app.post('/api/orders', (req, res) => {
    res.json({ code: 200, msg: '创建成功' });
});

app.put('/api/orders/:id/approve', (req, res) => {
    res.json({ code: 200, msg: '审核成功' });
});

app.put('/api/orders/:id/cancel', (req, res) => {
    res.json({ code: 200, msg: '已取消' });
});

// Mock Routings
app.get('/api/routings', (req, res) => {
    res.json({
        code: 200,
        data: [
            { id: 1, materialName: '玩具汽车', name: '标准路线', steps: [{ stepSeq: 1, stepName: '注塑', workCenter: 'WC01' }, { stepSeq: 2, stepName: '组装', workCenter: 'WC02' }, { stepSeq: 3, stepName: '质检', workCenter: 'WC03' }] }
        ]
    });
});

app.post('/api/routings', (req, res) => {
    res.json({ code: 200, msg: '创建成功' });
});

app.delete('/api/routings/:id', (req, res) => {
    res.json({ code: 200, msg: '删除成功' });
});

// Mock Work Orders
const mockWorkOrders = [
    { id: 1, woNo: 'WO20250701001', materialName: '玩具汽车', quantity: 500, completedQty: 320, status: 3, statusText: '生产中', steps: [{ stepSeq: 1, stepName: '注塑', workCenter: 'WC01', statusText: '已完成' }, { stepSeq: 2, stepName: '组装', workCenter: 'WC02', statusText: '进行中' }, { stepSeq: 3, stepName: '质检', workCenter: 'WC03', statusText: '待开始' }] },
    { id: 2, woNo: 'WO20250702001', materialName: '玩具汽车', quantity: 300, completedQty: 300, status: 4, statusText: '已完工', steps: [] },
    { id: 3, woNo: 'WO20250703001', materialName: '玩具汽车', quantity: 200, completedQty: 0, status: 1, statusText: '已计划', steps: [] }
];

app.get('/api/work-orders', (req, res) => {
    const { page = 1, pageSize = 10 } = req.query;
    res.json({
        code: 200,
        data: { records: mockWorkOrders, total: mockWorkOrders.length }
    });
});

app.get('/api/work-orders/:id', (req, res) => {
    const wo = mockWorkOrders.find(w => w.id === Number(req.params.id));
    res.json({ code: 200, data: wo || null });
});

app.post('/api/work-orders', (req, res) => {
    res.json({ code: 200, msg: '创建成功' });
});

app.put('/api/work-orders/:id/release', (req, res) => {
    res.json({ code: 200, msg: '已下达' });
});

app.put('/api/work-orders/:id/close', (req, res) => {
    res.json({ code: 200, msg: '已关闭' });
});

// Mock Operator Tasks
app.get('/api/operator-tasks', (req, res) => {
    res.json({
        code: 200,
        data: {
            stepId: 101,
            stepName: '组装工序',
            workOrderId: 1,
            workCenter: 'WC02',
            planHours: 120,
            status: 1,
            statusText: '待开工'
        }
    });
});

app.post('/api/operator-tasks/start', (req, res) => {
    res.json({ code: 200, msg: '已开工' });
});

app.post('/api/work-reports', (req, res) => {
    res.json({ code: 200, msg: '报工成功' });
});

// Mock QC
app.get('/api/qc/inspections', (req, res) => {
    res.json({
        code: 200,
        data: {
            records: [
                { id: 1, inspectionTypeText: 'IPQC', sourceNo: 'WO20250701001', sampleQty: 50, defectQty: 1, result: 1, resultText: '合格', inspectorName: '质检员' },
                { id: 2, inspectionTypeText: 'IQC', sourceNo: 'PO20250701001', sampleQty: 20, defectQty: 3, result: 2, resultText: '不合格', inspectorName: '质检员' }
            ]
        }
    });
});

app.post('/api/qc/inspections', (req, res) => {
    res.json({ code: 200, msg: '检验已提交' });
});

// Mock Inventory
app.get('/api/inventory', (req, res) => {
    res.json({
        code: 200,
        data: {
            records: [
                { materialCode: 'M003', materialName: 'ABS塑料颗粒', batchNo: 'B20250701', quantity: 500, availableQty: 450, materialUnit: 'kg' },
                { materialCode: 'M004', materialName: '电机', batchNo: 'B20250702', quantity: 200, availableQty: 180, materialUnit: '个' },
                { materialCode: 'M005', materialName: '遥控器', batchNo: 'B20250703', quantity: 150, availableQty: 150, materialUnit: '个' }
            ]
        }
    });
});

app.post('/api/inventory/issue', (req, res) => {
    res.json({ code: 200, msg: '发料成功' });
});

app.post('/api/inventory/receipt', (req, res) => {
    res.json({ code: 200, msg: '入库成功' });
});

app.post('/api/inventory/ship', (req, res) => {
    res.json({ code: 200, msg: '出货成功' });
});

// Mock Andon
app.get('/api/andon/active', (req, res) => {
    res.json({
        code: 200,
        data: [
            { id: 1, status: 1, statusText: '待处理', callType: '设备故障', description: '注塑机温度异常', workCenter: 'WC01', callerName: '操作工', createTime: now() },
            { id: 2, status: 2, statusText: '处理中', callType: '缺料', description: 'ABS塑料颗粒库存不足', workCenter: 'WC01', callerName: '操作工', createTime: now() }
        ]
    });
});

app.post('/api/andon/trigger', (req, res) => {
    res.json({ code: 200, msg: '异常呼叫已发起' });
});

app.put('/api/andon/:id/handle', (req, res) => {
    res.json({ code: 200, msg: '已接单' });
});

app.put('/api/andon/:id/resolve', (req, res) => {
    res.json({ code: 200, msg: '已解决' });
});

const PORT = 8080;
app.listen(PORT, () => {
    console.log(`Mock server running on port ${PORT}`);
    console.log('Available mock endpoints:');
    console.log('  POST /api/auth/login');
    console.log('  POST /api/ai/chat');
    console.log('  GET  /api/dashboard/*');
    console.log('  GET/POST/PUT /api/users/*');
    console.log('  GET  /api/roles');
    console.log('  GET/POST/PUT/DELETE /api/materials/*');
    console.log('  GET/POST/DELETE /api/boms/*');
    console.log('  GET/POST/PUT /api/orders/*');
    console.log('  GET/POST/DELETE /api/routings/*');
    console.log('  GET/POST/PUT /api/work-orders/*');
    console.log('  GET/POST /api/operator-tasks/*');
    console.log('  POST /api/work-reports');
    console.log('  GET/POST /api/qc/*');
    console.log('  GET/POST /api/inventory/*');
    console.log('  GET/POST/PUT /api/andon/*');
});