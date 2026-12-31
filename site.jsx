import Head from 'next/head'
import Phone from './phone'

const repo='https://github.com/TAKSSHINAMOORTHY/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac'
const release=repo+'/releases/tag/v0.12.0'
const apk=repo+'/releases/download/v0.12.0/OmniPad.apk'
const home='https://taksshinamoorthy.github.io/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/'
const pageTitle='OmniPad – Android Bluetooth Controller for Windows & Mac'
const description='Use your Android phone as a PS2 controller for PCSX2 on Mac or Windows. Get the free Bluetooth gamepad APK and check PS3, PS4 and PS5 game compatibility.'
const app={
 '@context':'https://schema.org','@type':'MobileApplication','@id':home+'#app',
 name:'OmniPad',alternateName:'PulsePad',url:home,description,
 author:{'@type':'Person',name:'Taksshinamoorthy V T',url:'https://github.com/TAKSSHINAMOORTHY'},
 operatingSystem:'Android 9 or later',applicationCategory:'UtilitiesApplication',
 softwareVersion:'0.12.0',downloadUrl:apk,installUrl:release,
 image:home+'controller.jpg',isAccessibleForFree:true,
 offers:{'@type':'Offer',price:'0',priceCurrency:'USD',url:release},
 featureList:['Bluetooth HID gamepad','Floating stick zones','Adjustable analog sticks','Custom button layouts']
}
const modes=[
 ['Bluetooth','Direct Bluetooth','No desktop receiver','On Windows, open Bluetooth settings and choose Add device. On Mac, open System Settings → Bluetooth. Pair your Android phone and confirm the code on both screens.','Tap Connect → Bluetooth HID and select the paired computer. Keep OmniPad open.','When BT ONLINE appears, select the gamepad in your game or emulator.','Requires Bluetooth HID Device support on the phone and generic gamepad support on the computer. Bluetooth keyboards paired to your phone may pause during play.'],
]
const faq=[
 ['How do I use my Android phone as a controller for PC?', 'Pair the phone with Windows in Bluetooth settings. In OmniPad, choose Connect → Bluetooth HID and select the PC. Once BT ONLINE appears, open your game and choose the phone in its controller settings.'],
 ['Is OmniPad a universal controller for PS2, PS3, PS4 and PS5?', 'You can reuse the same Android layout across compatible Windows and Mac games. Each game or emulator must accept generic HID input. OmniPad does not connect directly to PlayStation consoles.'],
 ['Can I use OmniPad as a PS4 controller for Android?', 'OmniPad puts a PS4-style controller on your Android screen for playing computer games. It sends generic Bluetooth gamepad input to your computer. It does not pair with a PS4 console or control other Android apps.'],
 ['How do I use my phone as a joystick for PCSX2 on Mac?', 'Connect before opening PCSX2. In controller settings, enable SDL and map the phone to Controller Port 1. Move each stick and press each trigger separately to confirm the axes, then save the profile.'],
 ['Is there a free Bluetooth gamepad APK without a PC server?', 'Yes. Download OmniPad for Android 9 or later. The phone needs Bluetooth HID Device support, and the game must accept a generic controller. No account or server is required.'],
 ['Do I need a desktop app?', 'OmniPad pairs directly as a Bluetooth HID gamepad. Some games need a controller profile. The optional Mac launchers load mappings for specific installations.'],
 ['Which games work with OmniPad?', 'We verified God of War I gameplay in PCSX2 on a Mac with an iQOO 11. Look for generic gamepad support in your game. Windows games that require XInput may ignore the controller.'],
 ['How do I disconnect?', 'Tap BT ONLINE, leave the app or lock the phone. Your layout stays on the phone.'],
 ['How do I install the OmniPad APK?', 'Download OmniPad.apk from this site or the GitHub release by TAKSSHINAMOORTHY. Open the file on Android 9 or later. If you already have PulsePad from this project, install the update over it to keep your layouts.'],
 ['Can I try the controls offline?', 'Yes. Open Connect → Offline test to check your layout without sending inputs. Tap Test · Exit to leave.'],
]
function Icon({name}){
 const paths={pad:'M3 12h8M7 8v8m9-3h.05M20 9h.05',arrow:'M5 19 19 5M6 5h13v13',download:'M12 3v12m-5-5 5 5 5-5M4 16v4h16v-4',move:'M12 2v20M2 12h20M9 5l3-3 3 3M9 19l3 3 3-3M5 9l-3 3 3 3m14-6 3 3-3 3',zones:'M9 5a7 7 0 1 0 0 14ZM15 5a7 7 0 1 1 0 14Z',tune:'M3 6h4m4 0h10M3 18h10m4 0h4M8 3v6m8 6v6',cursor:'M3 3l7 17 2-8 8-2Z'}
 return <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={name==='pad'?3:1.8} strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={paths[name]}/></svg>
}
function Brand(){return <a className="brand" href="#top"><img src="OMNI_LOGO_URI" width="39" height="39" alt=""/>OmniPad</a>}
export default function Site(){
 const [,title,protocol,...steps]=modes[0]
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
 <a className="version" href={release}><b/> V0.12.0</a>
 <h1>OmniPad<br/><em>for Android.</em></h1>
 <p>Use your Android phone as a Bluetooth controller for Windows and Mac. Play PS2 games in PCSX2 with a layout you can customize.</p>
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
 <div className="kicker">02 / SETUP</div><h2>Connect Android to Windows or Mac.</h2>
 <div className="guide" aria-live="polite"><div><small>{protocol}</small><h3>{title}</h3><p>{steps[3]}</p><a href={repo+'#bluetooth-setup'}>Bluetooth guide <Icon name="arrow"/></a></div><ol>{steps.slice(0,3).map((s,i)=><li key={s}><b>0{i+1}</b>{s}</li>)}</ol></div>
 </section>
 <section id="compatibility" className="section faq">
 <div><div className="kicker">03 / COMPATIBILITY</div><h2>One layout for four generations.</h2></div>
 <div>
 <h3>PS2 controller for Android to Windows and Mac</h3>
 <p>Pair over Bluetooth before starting PCSX2. Select your phone under controller settings, assign Port 1 and save your bindings. <strong>Verified on Mac</strong> with God of War I and an iQOO 11. Windows verification is pending.</p>
 <h3>PS3 games with RPCS3</h3>
 <p>If your phone appears in the gamepad list, map the buttons and sticks for Player 1. Games requiring motion controls may need another controller. RPCS3 support is unverified.</p>
 <h3>PS4 games and shadPS4</h3>
 <p>Use the PS4-style touch layout with computer games that recognize a generic joystick. We have not verified shadPS4 compatibility.</p>
 <h3>PS5 games on PC</h3>
 <p>For a PC release, check whether it accepts a generic Bluetooth gamepad. OmniPad does not emulate a DualSense, adaptive triggers or a touchpad. PS5 game compatibility is unverified.</p>
 </div></section>
 <section id="faq" className="section faq"><div><div className="kicker">04 / FAQ</div><h2>Before you play.</h2></div>
 <div>{faq.map(([q,a])=><details key={q}><summary>{q}</summary><p>{a}</p></details>)}</div></section>
 <aside><h2>Share your setup.</h2><p>I’m Taksshinamoorthy V T, the independent developer behind OmniPad. If something breaks, tell me your phone model, computer OS, and game.</p><a href={repo+'/issues/new'}>Report an issue <Icon name="arrow"/></a></aside>
 </main>
 <footer><Brand/><span>Built by <a href="https://github.com/TAKSSHINAMOORTHY">Taksshinamoorthy V T</a></span><a href={release}>Release notes <Icon name="arrow"/></a></footer>
 </>
}
