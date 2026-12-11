import http from 'node:http';
import {readFile} from 'node:fs/promises';
import {fileURLToPath} from 'node:url';
const routes={'/':'../frontend/index.html','/admin/':'../frontend/admin/index.html','/client/':'../frontend/client/index.html'};
http.createServer(async(req,res)=>{
  const file=routes[new URL(req.url,'http://localhost').pathname];
  if(!file){res.writeHead(404);res.end('Not found');return;}
  try{res.writeHead(200,{'Content-Type':'text/html; charset=utf-8'});res.end(await readFile(fileURLToPath(new URL(file,import.meta.url))));}
  catch{res.writeHead(500);res.end('Cannot read page');}
}).listen(5500,'127.0.0.1',()=>console.log('Frontend: http://localhost:5500 (Ctrl+C to stop)'));
