const fs = require('fs');
const path = require('path');

const targetDir = path.join(__dirname, 'assets', 'tabbar');
if (!fs.existsSync(targetDir)) {
  fs.mkdirSync(targetDir, { recursive: true });
}

// 1x1 transparent PNG base64 data
const transparentPngBase64 = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=';
const buffer = Buffer.from(transparentPngBase64, 'base64');

const files = [
  'dashboard.png',
  'dashboard_active.png',
  'orders.png',
  'orders_active.png',
  'tasks.png',
  'tasks_active.png',
  'andon.png',
  'andon_active.png',
  'ai.png',
  'ai_active.png'
];

files.forEach(file => {
  const filePath = path.join(targetDir, file);
  fs.writeFileSync(filePath, buffer);
  console.log(`Created: ${file}`);
});
console.log('All tabbar placeholder icons created successfully.');
