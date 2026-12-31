import fs from 'node:fs'
import {execFileSync} from 'node:child_process'
fs.mkdirSync('pages',{recursive:true})
fs.writeFileSync('pages/index.jsx',"export {default} from '../site'\n")
fs.writeFileSync('pages/_app.jsx',"import '../site.css'; export default function App({Component,pageProps}){return <Component {...pageProps}/>}")
execFileSync(process.execPath,['node_modules/next/dist/bin/next','build','--webpack'],{stdio:'inherit',env:{...process.env,NEXT_TELEMETRY_DISABLED:'1'}})
// Serve the initial HTML and defer the compiled JavaScript on GitHub Pages.
let html=fs.readFileSync('out/index.html','utf8')
const read=path=>fs.readFileSync('out'+path,'utf8')
html=html.replace(/<link[^>]*href="(\/_next\/[^"]+\.css)"[^>]*>/g,(tag,path)=>tag.includes('stylesheet')?'<style>'+read(path)+'</style>':'')
let scripts=""
html=html.replace(/<script[^>]*src="(\/_next\/[^"]+)"[^>]*><\/script>/g,(tag,path)=>{if(!tag.includes('noModule'))scripts+=read(path)+'\n;\n';return ''})
html=html.replace('</body>','<script defer src="/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/omnipad-web.js"></script></body>').replace('<html>','<html lang="en">')
html=html.replaceAll("OMNI_LOGO_URI","data:image/svg+xml;base64,"+fs.readFileSync("omnipad.svg").toString("base64"))
fs.writeFileSync('index.html',html)
const notices=['next/license.md','react/LICENSE','react-dom/LICENSE','three/LICENSE','scheduler/LICENSE']
  .map(path=>path.split('/')[0]+'\n'+fs.readFileSync('node_modules/'+path,'utf8')).join('\n\n')
fs.writeFileSync('omnipad-web.js',scripts+'\n/* Third-party notices\n'+notices+'\n*/\n')
