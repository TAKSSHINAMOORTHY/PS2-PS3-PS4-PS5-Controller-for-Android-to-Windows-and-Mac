import {useEffect,useRef} from 'react'
import * as T from 'three'
import {RoundedBoxGeometry} from 'three/examples/jsm/geometries/RoundedBoxGeometry.js'

function screen(){
  const map=document.createElement('canvas')
  map.width=2000;map.height=960
  const c=map.getContext('2d')
  c.scale(2,2)
  c.fillStyle='#090f19';c.fillRect(0,0,1000,480)
  function box(x,y,w,h,r,color='#1d2a3e'){
    c.fillStyle=color;c.beginPath();c.roundRect(x-w/2,y-h/2,w,h,r);c.fill()
  }
  function text(t,x,y,size,color='#e2edff'){
    c.fillStyle=color;c.font='bold '+size+'px Arial';c.textAlign='center';c.textBaseline='middle';c.fillText(t,x,y)
  }
  box(500,50,248,88,24,'#122033')
  text('O M N I P A D',500,34,16);text('BT ONLINE  ▾',500,68,18,'#65ebd2')
  for(const [t,x,y] of [['L2',92,65],['L1',215,65],['R2',908,65],['R1',785,65],['SHARE',380,130],['OPTIONS',620,130],['L3',318,435],['R3',682,435],['HOME',500,375]]){
    box(x,y,102,58,19);text(t,x,y,t.length>4?15:21)
  }
  for(const x of [340,660]){
    box(x,292,166,166,83);box(x,292,86,86,43,'#394e69');text(x<500?'L':'R',x,292,21)
  }
  box(135,258,166,166,83)
  for(let i=0;i<4;i++){
    c.save();c.translate(135,258);c.rotate(i*Math.PI/2);text('▲',0,-51,27);c.restore()
  }
  for(const [x,y,s,color] of [[865,338,'×','#80baff'],[945,258,'○','#ff818a'],[785,258,'□','#ff99d2'],[865,178,'△','#61e6c4']]){
    box(x,y,74,74,37);text(s,x,y,44,color)
  }
  return map
}

export default function Phone(){
  const area=useRef(null)
  useEffect(()=>{
    const node=area.current, art=screen()
    const cover=new Image()
    cover.src="https://taksshinamoorthy.github.io/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/controller.jpg"
    const canvas=document.createElement('canvas')
    const gl=canvas.getContext('webgl2',{alpha:true,antialias:true})
    if(!gl)return
    const renderer=new T.WebGLRenderer({canvas,context:gl,antialias:true,alpha:true})
    renderer.setPixelRatio(Math.min(2,devicePixelRatio))
    const scene=new T.Scene(),camera=new T.PerspectiveCamera(29,1,.1,100)
    const phone=new T.Group()
    scene.add(phone)
    const part=(w,h,d,r,mat,z,x=0,y=0)=>{
      const obj=new T.Mesh(new RoundedBoxGeometry(w,h,d,7,r),mat)
      obj.position.set(x,y,z);phone.add(obj);return obj
    }
    const metal=new T.MeshStandardMaterial({color:0xb9c3dc,metalness:.62,roughness:.29})
    const black=new T.MeshStandardMaterial({color:0x080a10,roughness:.26})
    // Rounded planar outline with a beveled aluminum rim.
    const shell=(w,h,r,d,z,mat,bevel=.045)=>{
      const s=new T.Shape(),x=w/2,y=h/2
      s.moveTo(-x+r,-y);s.lineTo(x-r,-y);s.absarc(x-r,-y+r,r,-Math.PI/2,0)
      s.lineTo(x,y-r);s.absarc(x-r,y-r,r,0,Math.PI/2)
      s.lineTo(-x+r,y);s.absarc(-x+r,y-r,r,Math.PI/2,Math.PI)
      s.lineTo(-x,-y+r);s.absarc(-x+r,-y+r,r,Math.PI,1.5*Math.PI)
      const m=new T.Mesh(new T.ExtrudeGeometry(s,{depth:d,bevelThickness:bevel,bevelSize:bevel,bevelSegments:5,curveSegments:20}),mat)
      m.position.z=z;phone.add(m);return m
    }
    shell(6.38,3.18,.44,.24,-.14,metal)
    shell(6.32,3.12,.425,.04,.134,black,.035)
    const texture=new T.CanvasTexture(art);texture.colorSpace=T.SRGBColorSpace;texture.anisotropy=8
    const face=shell(6.15,2.952,.36,.006,.214,new T.MeshBasicMaterial({map:texture}),0)
    const pos=face.geometry.attributes.position,uv=face.geometry.attributes.uv
    for(let i=0;i<pos.count;i++)uv.setXY(i,pos.getX(i)/6.15+.5,pos.getY(i)/2.952+.5)
    for(const x of [-1.63,-.78,1.67])part(.67,.088,.14,.04,metal,0,x,1.64)
    part(.075,.46,.08,.035,black,-.025,3.23)
    for(const y of [-.93,-.81,-.69,-.57,.57,.69,.81,.93])part(.05,.058,.058,.022,black,0,3.228,y)
    const cam=new T.Mesh(new T.CircleGeometry(.062,32),new T.MeshBasicMaterial({color:0x010205}))
    cam.position.set(-2.935,0,.23);phone.add(cam)
    scene.add(new T.HemisphereLight(0xffffff,0x5775ca,2.1))
    for(const [x,y,z,v] of [[-3,6,5,3],[6,-3,2,2.5],[-3,-5,-3,1.4]]){
      const light=new T.DirectionalLight(0xffffff,v);light.position.set(x,y,z);scene.add(light)
    }
    node.appendChild(canvas)
    let x=.25,y=-.22,frame
    phone.rotation.set(x,y,.16,'YXZ')
    function render(){
      phone.rotation.x+=(x-phone.rotation.x)*.14
      phone.rotation.y+=(y-phone.rotation.y)*.14
      renderer.render(scene,camera)
      if(Math.abs(x-phone.rotation.x)+Math.abs(y-phone.rotation.y)>.001)frame=requestAnimationFrame(render)
    }
    function draw(){cancelAnimationFrame(frame);render()}
    cover.onload=()=>{art.getContext('2d').drawImage(cover,0,0,1000,480);texture.needsUpdate=true;draw()}
    const resize=new ResizeObserver(()=>{
      const w=node.clientWidth,h=node.clientHeight
      if(!w||!h)return
      camera.aspect=w/h;camera.position.z=Math.max(9.65,14.6/camera.aspect)
      camera.updateProjectionMatrix();renderer.setSize(w,h,false);draw()
    })
    resize.observe(node)
    function tilt(e){
      if(matchMedia('(prefers-reduced-motion: reduce)').matches)return
      const b=node.getBoundingClientRect()
      x=.25+((e.clientY-b.top)/b.height-.5)*.85
      y=-.22+((e.clientX-b.left)/b.width-.5)*1.15;draw()
    }
    function reset(){x=.25;y=-.22;draw()}
    node.onpointermove=tilt;node.onpointerleave=reset;node.onpointerup=reset
    return ()=>{cover.onload=null;resize.disconnect();cancelAnimationFrame(frame);canvas.remove();texture.dispose();phone.children.forEach(p=>{p.geometry.dispose();p.material.dispose()});renderer.dispose()}
  },[])
  return <div className="viewer" ref={area} role="img" aria-label="Interactive 3D phone showing the OmniPad landscape controller layout"><img className="flat" src="https://taksshinamoorthy.github.io/PS2-PS3-PS4-PS5-Controller-for-Android-to-Windows-and-Mac/controller.jpg" alt="OmniPad Android gamepad with two analog sticks and a directional pad" width="2000" height="960" fetchPriority="high"/></div>
}
