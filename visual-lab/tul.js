// Tül • sculpted front shell for restrained, front-facing motion.
// Coordinates use the original 627 px portrait's orthographic camera.
function startTul(transparent=false){
 const cv=$('#bust'),img=$('#portrait'),field=$('#field')
 let gl=cv.getContext('webgl',{alpha:transparent,premultipliedAlpha:false,antialias:true,powerPreference:'low-power'})
 function safe(){cv.hidden=true;renderer='Sabit portre';state(s,mode==='file'?'Yerel ses':'Tül')}
 if(!gl)return safe()
 cv.addEventListener('webglcontextlost',safe)
 const P=gl.createProgram()
 function shader(kind,text){
  let sh=gl.createShader(kind);gl.shaderSource(sh,text);gl.compileShader(sh)
  if(!gl.getShaderParameter(sh,gl.COMPILE_STATUS))throw Error(gl.getShaderInfoLog(sh))
  gl.attachShader(P,sh)
 }
 shader(gl.VERTEX_SHADER,`precision highp float;
 attribute vec3 vertex;
 uniform vec4 head;
 uniform vec2 expression;
 uniform vec4 face;
 uniform float humanMode;
 varying vec2 uv;
 varying float rim;
 void main(){
  vec3 p=vertex-vec3(320.,209.,0.);
  uv=vertex.xy;
  float neck=1.-smoothstep(320.,476.,vertex.y);
  float joint=neck*(1.-smoothstep(124.,240.,abs(p.x)));
  float jaw=face.w*smoothstep(273.,307.,vertex.y)*(1.-smoothstep(341.,360.,vertex.y))*(1.-smoothstep(20.,75.,abs(p.x)));
  float happy=max(expression.y,0.);
  float sad=max(-expression.y,0.);
  if(humanMode>.5){jaw*=.12;happy*=.26;sad*=.28;}
  float cheek=exp(-dot((uv-vec2(320.+sign(p.x)*53.,231.))/vec2(32.,29.),(uv-vec2(320.+sign(p.x)*53.,231.))/vec2(32.,29.)));
  vec2 mc=vec2((abs(p.x)-28.)/19.,(uv.y-291.)/17.);
  float corner=exp(-dot(mc,mc));
  p.y-=corner*(9.*happy-5.8*sad)+cheek*(6.*happy-2.*sad);
  p.z+=cheek*4.5*happy;
  p.x+=sign(p.x)*corner*happy*5.;
  float opening=jaw*.165;
  vec2 hinge=p.yz-vec2(7.,12.);
  p.yz=vec2(cos(opening)*hinge.x+sin(opening)*hinge.y,cos(opening)*hinge.y-sin(opening)*hinge.x)+vec2(7.,12.);
  float y=head.x*joint,x=head.y*joint,r=head.z*joint;
  p.xz=mat2(cos(y),-sin(y),sin(y),cos(y))*p.xz;
  p.yz=mat2(cos(x),sin(x),-sin(x),cos(x))*p.yz;
  p.xy=mat2(cos(r),sin(r),-sin(r),cos(r))*p.xy;
  p.y+=head.w*(1.-smoothstep(465.,620.,vertex.y));
  rim=p.x*.005*y;
  gl_Position=vec4((p.x+6.5)/313.5,(-p.y+104.5)/313.5,-p.z/400.,1.);
 }`)
 shader(gl.FRAGMENT_SHADER,`precision highp float;
 varying vec2 uv;
 varying float rim;
 uniform sampler2D art;
 uniform sampler2D humanArt;
 uniform float humanMode;
 uniform float rubyMode;
 uniform float redMode;
 uniform vec4 face;
 uniform vec2 eyes;
 uniform vec2 expression;
 float bell(float t){return exp(-t*t);}
 vec4 humanPixel(vec2 pos){
   return texture2D(humanArt,clamp(pos,vec2(1.),vec2(625.))/627.);
 }
 vec3 humanFace(vec2 pos,vec3 base){
   // The new portrait has real eyes. Compress only each eyelid region during a blink.
   float direction=pos.x<315.?-1.:1.;
   vec2 center=vec2(direction<0.?266.5:362.5,192.5);
   vec2 ep=pos-center;
   float open=direction<0.?eyes.x:eyes.y;
   open*=1.-.16*max(expression.y,0.)-.18*max(-expression.y,0.);
   float zone=(1.-smoothstep(19.,28.,abs(ep.x)))*(1.-smoothstep(10.,17.,abs(ep.y)));
   float scale=.12+.88*open;
   float compressed=ep.y/scale;
   float warp=clamp(compressed,-16.,16.);
   vec3 blinkColor=humanPixel(vec2(pos.x,center.y+warp)).rgb;
   // Closed lid uses adjacent skin, so a wink never draws an artificial dark rectangle.
   float lidMask=smoothstep(7.0,13.,abs(compressed));
   vec3 lidSkin=humanPixel(vec2(pos.x,center.y+sign(ep.y)*14.)).rgb;
   blinkColor=mix(blinkColor,lidSkin,lidMask*(1.-open));
   base=mix(base,blinkColor,zone*(1.-open)*.96);
   float lash=bell(ep.y/1.25)*(1.-smoothstep(15.,24.,abs(ep.x)))*(1.-open);
   base=mix(base,vec3(.24,.105,.105),lash*.72);
   // Inverse-warp the photograph's actual lips instead of painting over them.
   // Landmarks measured on the retained 627 px human portrait.
   float x=(pos.x-314.)/39.;
   float ar=abs(x);
   if(ar<1.12 && pos.y>268. && pos.y<319.){
     float span=pow(max(0.,1.-x*x),.82);
     float seam=292.0-6.4*min(1.,x*x);
     float happy=max(expression.y,0.),sad=max(-expression.y,0.);
     float emotionCurve=(happy*.9-sad*.8)*min(1.,x*x)*(1.-smoothstep(.85,1.12,ar));
     float y=pos.y+emotionCurve;
     float jaw=clamp(face.w,0.,1.);
     float mouthOpen=smoothstep(.08,.97,jaw);
     float up=mouthOpen*1.25*span;
     float down=mouthOpen*4.4*span;
     float top=seam-up, bottom=seam+down;
     float sampleY=y;
     if(y<top){
       sampleY=y+up*(1.-smoothstep(0.,13.,top-y));
     }else if(y>bottom){
       sampleY=y-down*(1.-smoothstep(0.,17.,y-bottom));
     }else sampleY=seam;
     float region=(1.-smoothstep(.95,1.12,ar))*(1.-smoothstep(17.,25.,abs(pos.y-seam)));
     vec3 lip=humanPixel(vec2(pos.x,sampleY)).rgb;
     base=mix(base,lip,region);
     float gap=smoothstep(.10,.85,y-top)*smoothstep(.10,.85,bottom-y)*span;
     gap*=smoothstep(.14,.42,mouthOpen);
     float inside=clamp((y-top)/max(.1,bottom-top),0.,1.);
     vec3 seamColor=humanPixel(vec2(pos.x,seam)).rgb;
     vec3 cavity=mix(seamColor*.61,vec3(.20,.075,.075),inside*.48);
     // A restrained hint of upper teeth at the widest phonemes, never a flat painted bar.
     float teeth=(1.-smoothstep(.50,.76,ar))*smoothstep(.68,.96,mouthOpen);
     teeth*=smoothstep(.08,.28,inside)*(1.-smoothstep(.34,.55,inside));
     cavity=mix(cavity,vec3(.72,.57,.50),teeth*.35);
     base=mix(base,cavity,gap*.90);
   }
   return base;
 }
 vec3 rubyColor(vec3 base,vec2 pos){
   float lum=max(base.r,max(base.g,base.b));
   vec3 ruby=vec3(lum*.98,lum*.18,lum*.25);
   float y=pos.y;
   float width=mix(40.,98.,smoothstep(68.,153.,y));
   width=mix(width,30.,smoothstep(244.,344.,y));
   float faceMask=(1.-smoothstep(width-10.,width+8.,abs(pos.x-320.)))*smoothstep(68.,115.,y)*(1.-smoothstep(323.,346.,y));
   float detail=pow(lum,.65);
   float light=bell((pos.x-320.)/80.)*(.7+.3*bell((y-210.)/120.));
   return mix(ruby,vec3(detail*.78,detail*.56,detail*.59)+vec3(.16,.10,.11)*light,faceMask*.88);
 }
 void main(){
 const float textureSide=${transparent?'627.':'1254.'};
 vec4 portrait=texture2D(art,clamp(uv,vec2(1.),vec2(625.))/textureSide);
 if(humanMode>.5){
   vec4 human=humanPixel(uv);
   gl_FragColor=vec4(humanFace(uv,human.rgb)*(1.+rim*.5),human.a);
   return;
 }
 vec3 color=rubyMode>.5?rubyColor(portrait.rgb,uv):portrait.rgb;
 color*=1.+rim;
 if(redMode>.5){
   float lum=max(color.r,max(color.g,color.b));
   float hair=smoothstep(75.,135.,abs(uv.x-320.)) + (1.-smoothstep(65.,120.,uv.y));
   hair=clamp(hair,0.,1.);
   vec3 warm=vec3(lum*.98,lum*.14,lum*.21);
   color=mix(color,warm,hair*.78);
   float faceMask=(1.-smoothstep(86.,103.,abs(uv.x-320.)))*smoothstep(115.,145.,uv.y)*(1.-smoothstep(315.,355.,uv.y));
   color+=faceMask*vec3(.075,.048,.054);
 }
 vec2 p=uv-vec2(320.,187.);
 float dx=abs(p.x)-46.;
 if(abs(p.x)<92. && abs(p.y)<26.){
   float mask=(1.-smoothstep(7.,23.,abs(p.y)))*(1.-smoothstep(77.,92.,abs(p.x)));
   vec3 dark=texture2D(art,vec2(uv.x,211.)/textureSide).rgb;
   if(rubyMode>.5){
     // Rounded separate eye regions, no rectangular band through the face.
     float eyeRegion=bell(dx/23.)*bell(p.y/10.);
     color=mix(color,rubyColor(dark,vec2(uv.x,211.)),eyeRegion*.88);
   }else color=mix(color,dark,mask);
   float gaze=p.x-sign(p.x)*46.-face.x;
   float joy=max(expression.y,0.);
   float sad=max(-expression.y,0.);
   float openness=(p.x<0.?eyes.x:eyes.y)*(1.-.24*joy-.36*sad);
   float u=dx/19.;
   float arch=max(0.,1.-u*u);
   float cy=p.y-face.y-.045*dx+joy*(2.3*arch+.09*dx)-sad*(.18*dx+1.3);
   float top=cy+arch*(5.4*openness-1.8);
   float bottom=cy-arch*(2.8*openness+1.8);
   float iris=smoothstep(-1.,.6,top)*(1.-smoothstep(-.5,1.,bottom))*openness*arch;
   float lid=bell(top/1.05)*arch;
   float gleam=bell(gaze/3.7)*bell(cy/3.5)*openness;
   float ray=bell(cy/.95)*bell(gaze/24.)*openness;
   vec3 ice=mix(vec3(.56,.82,1.),vec3(1.,.28,.35),max(redMode,rubyMode));
   color+=ice*(.46*lid+.36*iris+gleam+ray*.63+bell(gaze/12.)*bell(cy/8.)*.32*openness);
   float brow=dx/23.;
   float curve=max(0.,1.-brow*brow);
   float lift=13.+4.*curve+joy*2.+sad*(2.-6.5*brow);
   color+=mix(vec3(.7,.84,1.),vec3(1.,.51,.55),max(redMode,rubyMode))*bell((p.y+lift)/1.75)*curve*(.17+.21*sad+.09*joy);
 }
 vec2 lips=uv-vec2(321.,291.);
 if(abs(lips.x)<42. && abs(lips.y)<28.){
   float k=lips.x/(30.-expression.x*6.);
   float span=sqrt(max(0.,1.-k*k));
   float seam=lips.y+expression.y*k*k*3.9+.85*cos(k*5.);
   float upper=seam+span*(.5+face.w*2.4);
   float lower=seam-span*(.35+face.w*6.2);
   float cavity=smoothstep(-1.,1.,upper)*(1.-smoothstep(-1.,1.,lower))*span;
   color=mix(color,vec3(.004,.013,.031),cavity);
   color+=mix(vec3(.46,.75,1.),vec3(1.,.25,.36),max(redMode,rubyMode))*span*(.30*bell(upper/1.15)+.43*bell(lower/1.45)+.085*bell((lower-3.)/2.4));
 }
 gl_FragColor=vec4(color,${transparent?"portrait.a":"1."});
 }`)
 gl.linkProgram(P);if(!gl.getProgramParameter(P,gl.LINK_STATUS))throw Error(gl.getProgramInfoLog(P))
 gl.useProgram(P)
 const vertices=[],indices=[],N=144
 const {exp,sqrt,pow,abs,sin,cos,max,min}=Math
 const bell=x=>exp(-x*x)
 function loft(y,rows){
  for(let i=1;i<rows.length;i++){
   let [Y,r]=rows[i-1],[Z,l]=rows[i]
   if(y<=Z)return r+(l-r)*(y-Y)/(Z-Y)
  }
  return rows[rows.length-1][1]
 }
 for(let j=0;j<=N;j++)for(let i=0;i<=N;i++){
  const x=i*627/N,y=j*627/N,u=abs(x-320)
  const radius=loft(y,[[0,16],[38,84],[110,106],[188,101],[240,91],[288,77],[320,53],[342,21],[348,0],[627,0]])
  let skull=radius*sqrt(max(0,1-(u/max(1,radius))**2))
  const socket=bell((u-46)/24)*bell((y-187)/18)
  const cheek=bell((u-56)/25)*bell((y-225)/26)
  const nose=bell(u/13)*(18*bell((y-225)/33)+21*bell((y-249)/14))
  const muzzle=bell(u/38)*(21*bell((y-290)/25)+27*bell((y-328)/22))
  const hair=loft(y,[[0,0],[34,46],[170,22],[330,7],[510,0],[627,0]])*bell((u-106)/43)
  const neck=loft(y,[[0,0],[300,0],[342,15],[398,21],[467,42],[627,18]])*bell(u/105)
  vertices.push(x,y,skull-12*socket+9*cheek+nose+muzzle+neck+hair)
  let q=j*(N+1)+i;if(i&&j)indices.push(q-N-2,q-1,q,q-N-2,q,q-N-1)
 }
 function buffer(kind,arr){gl.bindBuffer(kind,gl.createBuffer());gl.bufferData(kind,arr,gl.STATIC_DRAW)}
 buffer(gl.ARRAY_BUFFER,new Float32Array(vertices));buffer(gl.ELEMENT_ARRAY_BUFFER,new Uint16Array(indices))
 const loc=gl.getAttribLocation(P,'vertex')
 gl.enableVertexAttribArray(loc);gl.vertexAttribPointer(loc,3,gl.FLOAT,false,12,0)
 gl.enable(gl.DEPTH_TEST)
 gl.bindTexture(gl.TEXTURE_2D,gl.createTexture())
 for(let p of [gl.TEXTURE_WRAP_S,gl.TEXTURE_WRAP_T])gl.texParameteri(gl.TEXTURE_2D,p,gl.CLAMP_TO_EDGE)
 gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MIN_FILTER,gl.LINEAR)
 gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,gl.RGBA,gl.UNSIGNED_BYTE,img)
 // A separate texture keeps both previously approved avatars byte-identical.
 const originalTexture=gl.getParameter(gl.TEXTURE_BINDING_2D);
 gl.activeTexture(gl.TEXTURE1);
 const humanTexture=gl.createTexture();gl.bindTexture(gl.TEXTURE_2D,humanTexture);
 for(let p of [gl.TEXTURE_WRAP_S,gl.TEXTURE_WRAP_T])gl.texParameteri(gl.TEXTURE_2D,p,gl.CLAMP_TO_EDGE);
 gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MIN_FILTER,gl.LINEAR);
 gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MAG_FILTER,gl.LINEAR);
 gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,1,1,0,gl.RGBA,gl.UNSIGNED_BYTE,new Uint8Array([0,0,0,0]));
 gl.uniform1i(gl.getUniformLocation(P,'art'),0);
 gl.uniform1i(gl.getUniformLocation(P,'humanArt'),1);
 gl.activeTexture(gl.TEXTURE0);gl.bindTexture(gl.TEXTURE_2D,originalTexture);
 let humanReady=false;
 const humanImage=new Image();
 humanImage.onload=()=>{if(gl.isContextLost())return;gl.activeTexture(gl.TEXTURE1);gl.bindTexture(gl.TEXTURE_2D,humanTexture);gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,gl.RGBA,gl.UNSIGNED_BYTE,humanImage);gl.activeTexture(gl.TEXTURE0);gl.bindTexture(gl.TEXTURE_2D,originalTexture);humanReady=true;};
 humanImage.src='tul-human.webp';
 const [H,F,E,eyes,red,human,ruby]=['head','face','expression','eyes','redMode','humanMode','rubyMode'].map(k=>gl.getUniformLocation(P,k))
 let last=0,blink=-Infinity,wink=-Infinity,next=1.8,yaw=0,pitch=0,gx=0,gy=0,tap=0,x=0,y=0,jaw=0,smile=0,manual=0
 const time=()=>performance.now()*.001
 next+=time()
 function aim(e){
  let r=cv.getBoundingClientRect()
  x=max(-1,min(1,2*(e.clientX-r.x)/r.width-1));y=max(-1,min(1,2*(e.clientY-r.y)/r.height-1))
  tap=time()+2.3
 }
 field.addEventListener('pointerdown',aim)
 field.addEventListener('pointermove',e=>{if(e.buttons)aim(e)})
 function eyeOpening(elapsed,close,hold,end){
  if(elapsed<0||elapsed>=end)return 1
  if(elapsed<close)return 1-elapsed/close
  if(elapsed<hold)return 0
  return (elapsed-hold)/(end-hold)
 }
 // Keep spontaneous blinks symmetrical. The button winks on screen-left.
 $('#wink').onclick=()=>{wink=time();blink=-Infinity;next=wink+3}
 $('#look').onclick=()=>{manual=time()+4.2;tap=0;emotion.until=0}
 function draw(ms){
  if(gl.isContextLost())return
  if(!mini&&!document.hidden&&cv.clientWidth&&ms-last>=(low?62:32)){
   const t=ms/1000,dt=min(.12,(ms-last)/1000);last=ms
   let size=min(1100,Math.round(cv.clientWidth*min(2,devicePixelRatio)))
   if(cv.width!==size){cv.width=cv.height=size;gl.viewport(0,0,size,size)}
   if(t>next&&!low){blink=t;next=t+2.8+Math.random()*2.9}
   const open=eyeOpening(t-blink,.09,.13,.26)
   const winkOpen=eyeOpening(t-wink,.12,.27,.48)
   let auto=low?0:1
   let left=emotion.until-t
   let em=left>0?emotion.val*min(1,left/.92):0
   let happy=max(0,em),sad=max(0,-em)
   const phase=t-emotion.start
   let ax=t<tap?x:t<manual?Math.tanh(2.15*sin((t-manual+4.2)*Math.PI/2.1)):auto*(s===4?.72*sin(t*2):.24*sin(.78*t)+.11*sin(2.2*t)+sad*.21)
   if(t<manual&&t>=tap)ax*=min(1,(manual-t)*3)
   
   let ay=t<tap?y:auto*(s===2?.6:s===1?-.22:.15*sin(t*1.5)+.65*sad-.29*happy)
   yaw+=(ax*.323-yaw)*(1-exp(-dt*5));pitch+=(-ay*.136-pitch)*(1-exp(-dt*3.8))
   gx+=(ax*7-gx)*(1-exp(-dt*17));gy+=(ay*2.6-gy)*(1-exp(-dt*17))
   let laugh=happy*.33*bell((phase-1.1)/.58)*(.68+.32*sin(phase*16))
   const humanSelected=document.body.dataset.avatarPalette==="human"&&humanReady
   const jawTarget=max(s===3?a:0,laugh)
   jaw+=(jawTarget-jaw)*(1-exp(-dt*(humanSelected?10.5:21)))
   smile+=((em|| (s===6?.9:s===3?.13:0))-smile)*(1-exp(-dt*(em<0?3:4.4)))
   let nod=happy*.042*bell((phase-1.12)/.66)*sin(phase*13)-sad*.065*bell((phase-.8)/.45)
   gl.uniform4f(H,yaw,pitch+auto*nod+auto*(s===6?.036*sin(t*5):.009*sin(1.42*t)),yaw*.09+smile*.061*auto,auto*1.35*sin(t*1.4))
   gl.uniform4f(F,gx,gy,0,jaw)
   gl.uniform2f(eyes,min(open,winkOpen),open)
   gl.uniform2f(E,jaw*(.5+.5*cos(t*8)),smile)
   gl.uniform1f(red,document.body.dataset.avatarPalette==='red'?1:0)
   const wantsHuman=document.body.dataset.avatarPalette==='human'
   gl.uniform1f(human,wantsHuman&&humanReady?1:0)
   gl.uniform1f(ruby,document.body.dataset.avatarPalette==='ruby'?1:0)
   if(transparent)gl.clearColor(0,0,0,0);else gl.clearColor(.018,.04,.08,1);gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT)
   gl.drawElements(gl.TRIANGLES,indices.length,gl.UNSIGNED_SHORT,0)
   if(cv.style.opacity!=='1'){cv.style.opacity='1';renderer='Tül 3B';state(s,mode==='file'?'Yerel ses':'Simülasyon')}
  }
  requestAnimationFrame(draw)
 }
 requestAnimationFrame(draw)
}
