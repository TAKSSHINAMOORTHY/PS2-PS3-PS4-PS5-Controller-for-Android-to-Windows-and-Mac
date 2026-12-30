import Head from 'next/head'
import {useState} from 'react'
import Phone from './phone'

const repo='https://github.com/TAKSSHINAMOORTHY/PS4-Controller'
const release=repo+'/releases/tag/v0.11.0-alpha'
const apk=repo+'/releases/download/v0.11.0-alpha/OmniPad.apk'
const home='https://taksshinamoorthy.github.io/PS4-Controller/'
const setupCmdSh='mkdir -p "$HOME/.omnipad" && curl -fsSL https://taksshinamoorthy.github.io/PS4-Controller/omnipad-map.sh -o "$HOME/.omnipad/omnipad-map.sh" && sh "$HOME/.omnipad/omnipad-map.sh"'
const setupCmdPs='$d="$HOME\\.omnipad"; New-Item -ItemType Directory -Force $d | Out-Null; Invoke-WebRequest "https://taksshinamoorthy.github.io/PS4-Controller/omnipad-map.ps1" -OutFile "$d\\omnipad-map.ps1" -UseBasicParsing; & "$d\\omnipad-map.ps1"'
const scriptShUrl=home+'omnipad-map.sh'
const scriptPsUrl=home+'omnipad-map.ps1'
const pageTitle='OmniPad – Android Gamepad for Mac & Windows | Download APK'
const description='Download OmniPad v0.11.0-alpha by Taksshinamoorthy V T. Turn your Android phone into a universal DualShock 4-layout Bluetooth gamepad for Mac, Linux and Windows, with zero-install local SDL mapping scripts.'
const app={
 '@context':'https://schema.org','@type':'MobileApplication','@id':home+'#app',
 name:'OmniPad',alternateName:'PulsePad',url:home,description,
 author:{'@type':'Person',name:'Taksshinamoorthy V T',url:'https://github.com/TAKSSHINAMOORTHY'},
 operatingSystem:'Android 9 or later',applicationCategory:'UtilitiesApplication',
 softwareVersion:'0.11.0-alpha',downloadUrl:apk,installUrl:release,
 image:home+'controller.jpg',isAccessibleForFree:true,
 offers:{'@type':'Offer',price:'0',priceCurrency:'USD',url:release},
 featureList:['Single DualShock 4 / PlayStation Bluetooth HID layout','In-app DS4 bindings & SDL/PCSX2 mapping export','DSU over Wi-Fi, hotspot or USB tethering','Adjustable analog sticks and custom layouts']
}
const modes=[
 ['Bluetooth','Direct Bluetooth','No desktop receiver','Pair your Android phone with your computer in Bluetooth settings.','Tap Connect → Bluetooth HID and select your computer. OmniPad uses one controller layout: DualShock 4 / PlayStation (no keyboard mode).','When DS4 ONLINE appears, run the universal helper below to save your DualShock 4 SDL mapping locally in ~/.omnipad/ (without modifying any game or emulator).','SELECT and START are visible by default. Android BluetoothHidDevice cannot advertise Sony’s VID/PID (054C:09CC). The script writes only to ~/.omnipad/gamecontrollerdb.txt and ~/.omnipad/env.sh — never inside PCSX2, RPCS3 or any app.'],
 ['Wi-Fi','Shared Wi-Fi','DSU · UDP 26760','Connect the phone and computer to the same trusted Wi-Fi network.','Tap Connect → Wi-Fi & hotspot → Same Wi-Fi. Select the phone’s Wi-Fi address and tap Start.','Enter the displayed phone IP in your DSU client or receiver. Wait for DSU ONLINE.','Use a private network. Guest networks may block local traffic. DSU is unencrypted and the first subscriber can read your inputs.'],
 ['Hotspot','Phone hotspot','DSU · UDP 26760','Enable a password-protected Android hotspot and join it from your computer.','Tap Connect → Wi-Fi & hotspot → Phone hotspot. Select the gateway address or enter it manually.','Tap Start and use the displayed address in the DSU client or receiver.','No router needed. Other computer traffic may use your mobile data. Some phones limit hotspot connections to local services.'],
 ['USB','USB tethering','DSU · UDP 26760','Plug in a data cable and enable USB tethering on Android. Check that your computer sees a network adapter.','Tap Connect → USB tethering. Choose the phone’s tether interface and tap Start.','Connect your DSU client or receiver to the displayed phone address.','The cable carries network data. This mode requires compatible tethering support, which may be unavailable on macOS. Disable sharing when finished.']
]
const faq=[
 ['How do I install the OmniPad APK?', 'Download OmniPad.apk from this site or the GitHub release by TAKSSHINAMOORTHY. Open the file on Android 9 or later. If you already have PulsePad from this project, install the update over it to keep your layouts.'],
 ['Can I use my phone as a gamepad without Wi-Fi?', 'Yes. Pair the phone directly over Bluetooth HID if both devices support it. You can also use a USB data cable with tethering and a DSU client or the optional receiver.'],
 ['Will it work with my game?', 'Start with Bluetooth for games and emulators that accept generic controllers. RPCS3 and shadPS4 are intended targets. For Windows games that require XInput, try the optional receiver with a compatible virtual bus. Individual games, ports and device combinations remain unverified.'],
 ['Do I need the receiver?', 'Bluetooth works directly on compatible devices. Wi-Fi, hotspot and USB tethering require an emulator that accepts DSU button data or the optional desktop receiver. The experimental Mac receiver failed to create a virtual controller in testing. On Mac, try Bluetooth or native DSU first.'],
 ['How do I customize the controls?', 'SELECT and START are visible by default. Open Connect → Move buttons to drag controls, Sensitivity to tune one control, or Create button to toggle Start and Select. Choose Edit menu → Save layout to keep changes.'],
 ['Why does PCSX2 or another SDL app not auto-map the phone?', 'Android’s BluetoothHidDevice API does not let apps advertise Sony’s VID/PID (054C:09CC). Run the highlighted zero-install shell command in the Setup section to save a universal DualShock 4 mapping strictly inside ~/.omnipad/ (gamecontrollerdb.txt and env.sh) — no Python, libraries, or changes to PCSX2, RPCS3, or any game are needed.'],
 ['Can I try the controls offline?', 'Yes. Open Connect → Offline test to check your layout without sending inputs. Tap Test · Exit to leave.'],
 ['What happens when I close the app?', 'Leaving OmniPad or locking your phone stops the session. Layouts stay on the phone. OmniPad does not change Bluetooth or hotspot settings. Turn off sharing yourself when finished.']
]
function Icon({name}){
 const paths={pad:'M3 12h8M7 8v8m9-3h.05M20 9h.05',arrow:'M5 19 19 5M6 5h13v13',download:'M12 3v12m-5-5 5 5 5-5M4 16v4h16v-4',move:'M12 2v20M2 12h20M9 5l3-3 3 3M9 19l3 3 3-3M5 9l-3 3 3 3m14-6 3 3-3 3',zones:'M9 5a7 7 0 1 0 0 14ZM15 5a7 7 0 1 1 0 14Z',tune:'M3 6h4m4 0h10M3 18h10m4 0h4M8 3v6m8 6v6',cursor:'M3 3l7 17 2-8 8-2Z'}
 return <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={name==='pad'?3:1.8} strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={paths[name]}/></svg>
}
function Brand(){return <a className="brand" href="#top"><img src="OMNI_LOGO_URI" width="39" height="39" alt=""/>OmniPad</a>}
export default function Site(){
 const [mode,select]=useState(0)
 const [osTab,setOsTab]=useState(0)
 const [copied,setCopied]=useState(false)
 const [,title,protocol,...steps]=modes[mode]
 const activeCmd=osTab===0?setupCmdSh:setupCmdPs
 function copyCmd(){
  navigator.clipboard?.writeText(activeCmd).then(()=>{setCopied(true);setTimeout(()=>setCopied(false),1800)}).catch(()=>{})
 }
 return <>
 <Head>
 <title>{pageTitle}</title>
 <link rel="canonical" href={home}/>
 <link rel="icon" href={home+'omnipad.svg'} type="image/svg+xml"/>
 <meta name="description" content={description}/>
 <meta name="author" content={app.author.name}/>
 <meta name="robots" content="index,follow,max-image-preview:large"/>
 <meta property="og:type" content="website"/>
 <meta property="og:site_name" content="OmniPad"/>
 <meta property="og:url" content={home}/>
 <meta property="og:title" content={pageTitle}/>
 <meta property="og:description" content={description}/>
 <meta property="og:image" content={app.image}/>
 <meta property="og:image:width" content="2000"/>
 <meta property="og:image:height" content="960"/>
 <meta property="og:image:alt" content="OmniPad controller layout with dual analog sticks, triggers and D-pad"/>
 <meta name="twitter:card" content="summary_large_image"/>
 <meta name="twitter:title" content={pageTitle}/>
 <meta name="twitter:description" content={description}/>
 <meta name="twitter:image" content={app.image}/>
 <script type="application/ld+json" dangerouslySetInnerHTML={{__html:JSON.stringify(app)}}/>
 </Head>
 <header id="top"><nav><Brand/><div className="links"><a href="#controls">Controls</a><a href="#connect">Setup</a><a href="#faq">FAQ</a></div><a className="source" href={repo}>GitHub <Icon name="arrow"/></a></nav></header>
 <main>
 <section className="hero">
 <div className="intro">
 <a className="version" href={release}><b/> V0.11.0 ALPHA</a>
 <h1>OmniPad<br/><em>for Android.</em></h1>
 <p>Use your phone as a Bluetooth gamepad for Mac and Windows. Play games and emulators with your own button layout.</p>
 <div className="actions"><a className="download" href={apk}><Icon name="download"/>Download APK</a><a href="#connect">Setup guide <span>↓</span></a></div>
 <small>Android 9+ <span>·</span> Free <span>·</span> No account</small>
 </div>
 <div className="scene">
 <div className="orb"/><div className="shadow"/>
 <Phone/>
 <span className="mark m1">✦</span><span className="mark m2">✦</span>
 <div className="hint"><Icon name="cursor"/>Move to tilt</div>
 </div>
 </section>
 <section id="controls" className="section">
 <div className="kicker">01 / CONTROLS</div>
 <h2>Customize your gamepad.</h2>
 <div className="features">{[
 ['move','Move and resize','Drag a single button or move a group together. Scale controls from 50% to 175% and save the layout on your phone.'],
 ['zones','Floating sticks','Use either half of the screen as a stick. Drag across a button without pressing it, then tap it with another finger.'],
 ['tune','Tune the response','Adjust stick travel, trigger response and button touch areas. Try your changes offline before connecting.']
 ].map(([icon,t,p])=><article key={t}><Icon name={icon}/><h3>{t}</h3><p>{p}</p></article>)}</div>
 </section>
 <section className="section" id="connect">
 <div className="kicker">02 / SETUP</div><h2>Connect OmniPad to your computer.</h2>
 <noscript><p>For all four connection methods, see the <a href={repo+'#wi-fi-and-wired-setup'}>setup instructions on GitHub</a>.</p></noscript>
 <div className="tabs">{modes.map(([m],i)=><button key={m} aria-pressed={mode===i} onClick={()=>select(i)}>{m}</button>)}</div>
 <div className="guide" aria-live="polite"><div><small>{protocol}</small><h3>{title}</h3><p>{steps[3]}</p><a href={repo+'#optional-desktop-receiver'}>Receiver guide <Icon name="arrow"/></a></div><ol>{steps.slice(0,3).map((s,i)=><li key={s}><b>0{i+1}</b>{s}</li>)}</ol></div>
 <div className="cmdbox highlight">
  <div><span className="stepbadge">★ RECOMMENDED · ZERO INSTALLS · MAC, LINUX &amp; WINDOWS</span><a href={osTab===0?scriptShUrl:scriptPsUrl}>View {osTab===0?'omnipad-map.sh':'omnipad-map.ps1'} <Icon name="arrow"/></a></div>
  <h3>Save your universal DualShock 4 SDL mapping locally</h3>
  <p className="cmdlead">{osTab===0?<>Run in Terminal on <b>macOS or Linux</b>. Uses only built-in <code>sh</code> — no Python, Homebrew, or extra libraries required.</>:<>Run in <b>Windows PowerShell</b> (built into Windows 10/11) — no Python or extra libraries required. If scripts are disabled, run once with <code>powershell -ExecutionPolicy Bypass -File &quot;$HOME\.omnipad\omnipad-map.ps1&quot;</code>.</>}</p>
  <div className="ostabs"><button type="button" aria-pressed={osTab===0} onClick={()=>{setOsTab(0);setCopied(false)}}>macOS / Linux (sh)</button><button type="button" aria-pressed={osTab===1} onClick={()=>{setOsTab(1);setCopied(false)}}>Windows (PowerShell)</button></div>
  <div className="cmdrow"><code>{activeCmd}</code><button type="button" onClick={copyCmd}>{copied?'Copied':'Copy'}</button></div>
  <ul className="cmdfacts">
   <li><b>DualShock 4 mappings only</b> — writes <b>only</b> DualShock 4 into <code>{osTab===0?'~/.omnipad/gamecontrollerdb.txt':'%USERPROFILE%\\.omnipad\\gamecontrollerdb.txt'}</code> with zero prompts or extra files.</li>
   <li><b>Optional custom phone GUID</b> — defaults to Sony DS4 v2/v1 Bluetooth GUIDs. If your phone reports a different SDL GUID, re-run passing your 32-hex GUID as an argument.</li>
   <li><b>Safe &amp; universal</b> — backs up any existing file to <code>.bak</code> and never modifies PCSX2, RPCS3, shadPS4, Steam, dotfiles, or the Windows Registry.</li>
  </ul>
 </div>
 </section>
 <section id="faq" className="section faq"><div><div className="kicker">03 / FAQ</div><h2>Before you play.</h2></div>
 <div>{faq.map(([q,a])=><details key={q}><summary>{q}</summary><p>{a}</p></details>)}</div></section>
 <aside><h2>Help test OmniPad.</h2><p>I’m Taksshinamoorthy V T, the independent developer behind OmniPad. If something breaks, tell me your phone model, computer OS, connection mode and game.</p><a href={repo+'/issues/new'}>Report an issue <Icon name="arrow"/></a></aside>
 </main>
 <footer><Brand/><span>Built by <a href="https://github.com/TAKSSHINAMOORTHY">Taksshinamoorthy V T</a></span><a href={release}>Release notes <Icon name="arrow"/></a></footer>
 </>
}
