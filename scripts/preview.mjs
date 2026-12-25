import {createServer} from 'node:http';
import {readFile} from 'node:fs/promises';
import {fileURLToPath} from 'node:url';
import {resolve,extname,relative,isAbsolute} from 'node:path';
const root=resolve(fileURLToPath(new URL('../',import.meta.url)));
const port=Number(process.env.PORT||5187);
const mime={'.html':'text/html; charset=utf-8','.css':'text/css; charset=utf-8','.js':'text/javascript; charset=utf-8','.mjs':'text/javascript; charset=utf-8','.json':'application/json; charset=utf-8','.png':'image/png'};
createServer(async(req,res)=>{
 try{
 const pathname=decodeURIComponent(new URL(req.url,'http://localhost').pathname);
 if(pathname==='/'){res.writeHead(302,{Location:'/preview/'}).end();return;}
 if(!pathname.startsWith('/preview/')&&!pathname.startsWith('/docs/')){res.writeHead(404).end();return;}
 const target=resolve(root,'.'+pathname+(pathname.endsWith('/')?'index.html':''));
 const rel=relative(root,target);
 if(rel.startsWith('..')||isAbsolute(rel)){res.writeHead(403).end();return;}
 const body=await readFile(target);res.writeHead(200,{'Content-Type':mime[extname(target)]||'application/octet-stream','Cache-Control':'no-store'}).end(body);
 }catch{res.writeHead(404).end('Not found');}
}).listen(port,'127.0.0.1',()=>console.log(`Doko preview is running at http://localhost:${port}/preview/`));
