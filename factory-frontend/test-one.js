import axios from 'axios'; axios.post('http://localhost:8080/api/planner/materials').then(r => console.log(r.status)).catch(e => console.log('Err: ' + e.response.status));
