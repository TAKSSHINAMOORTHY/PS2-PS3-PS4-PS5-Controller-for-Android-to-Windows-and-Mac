import fs from 'node:fs'
import {execFileSync} from 'node:child_process'
fs.mkdirSync('pages',{recursive:true})
fs.writeFileSync('pages/index.jsx',"export {default} from '../site'\n")
fs.writeFileSync('pages/_app.jsx',"import '../site.css'; export default function App({Component,pageProps}){return <Component {...pageProps}/>}")
execFileSync(process.execPath,['node_modules/next/dist/bin/next','build','--webpack'],{stdio:'inherit',env:{...process.env,NEXT_TELEMETRY_DISABLED:'1'}})
// Keep the Pages deployment portable across project paths, including offline previews.
let html=fs.readFileSync('out/index.html','utf8')
const read=path=>fs.readFileSync('out'+path,'utf8')
html=html.replace(/<link[^>]*href="(\/_next\/[^"]+\.css)"[^>]*>/g,(tag,path)=>tag.includes('stylesheet')?'<style>'+read(path)+'</style>':'')
let scripts=""
html=html.replace(/<script[^>]*src="(\/_next\/[^"]+)"[^>]*><\/script>/g,(tag,path)=>{if(!tag.includes('noModule'))scripts+='<script>'+read(path).replace(/<\/script/gi,'<\\/script')+'</script>';return ''})
html=html.replace('</body>',()=>scripts+'</body>').replace('<html>','<html lang="en">')
html=html.replaceAll("OMNIPAD_COVER_URL","data:image/jpeg;base64,"+fs.readFileSync("controller.jpg").toString("base64"))
html=html.replaceAll("OMNI_LOGO_URI","data:image/svg+xml;base64,"+fs.readFileSync("omnipad.svg").toString("base64"))
fs.writeFileSync('index.html',html)
const notices=['next/license.md','react/LICENSE','react-dom/LICENSE','three/LICENSE','scheduler/LICENSE']
  .map(path=>path.split('/')[0]+'\n'+fs.readFileSync('node_modules/'+path,'utf8')).join('\n\n')
fs.appendFileSync('index.html','\n<!-- Third-party notices\n'+notices+'\n-->\n')
