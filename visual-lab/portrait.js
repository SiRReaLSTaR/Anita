// WHİTE | vertex field. MediaPipe canonical_face_model.obj, Google, Apache-2.0.
// Modified proportions, sampled surface, new fibers, eyes, neck and morphs.
function portrait(c,read,cpu=false){
const v=VERTICES, f=FACES
const gl=cpu?null:c.getContext('webgl',{alpha:true,premultipliedAlpha:false,antialias:false,powerPreference:'low-power'})
if(!gl&&!cpu)return portrait(c,read,true);if(cpu)renderer='Hafif görünüm';let data,program; if(gl){
program=gl.createProgram()
function shader(type,source){
 const s=gl.createShader(type);gl.shaderSource(s,source);gl.compileShader(s)
 if(!gl.getShaderParameter(s,gl.COMPILE_STATUS))throw Error(gl.getShaderInfoLog(s))
 gl.attachShader(program,s)
}
shader(gl.VERTEX_SHADER,`precision highp float;
attribute vec3 xyz,attr;
uniform vec4 ctl,view,fx;
varying vec4 color;
void main(){
float t=ctl.x,amp=ctl.y,yaw=ctl.z,b=ctl.w;
float kind=attr.x,k=attr.y,r=attr.z;
vec3 p=xyz;
float w=abs(p.x);
float beat=sin(2.4*t+p.y*.6+r*6.28);
float wave=pow(.5+.5*cos(p.y*.56-t*fx.y-r*2.),8.);
float head=smoothstep(-14.,-6.,p.y);
if(kind<1.5){
 float mouth=exp(-.35*p.x*p.x-1.2*pow(abs(p.y+3.99),2.));
 p.y-=amp*(.44*smoothstep(-3.9,-4.5,p.y)*head+mouth*(p.y< -3.98?.39:-.17));
 k+=amp*.43*mouth;
 float eye=exp(-.54*(w-3.)*(w-3.)-1.8*(p.y-2.61)*(p.y-2.61));
 p.y=mix(p.y,2.6,b*eye);
 if(kind>.5){k*=1.-b;p.x+=.12*sin(t*1.75);}
}
if(kind==2.){p.x+=.38*beat*(1.-smoothstep(-16.,6.,p.y));k*=.75+1.9*wave;}
if(kind==3.){p.y+=sin(t*.6+r*32.)*.8;p.x+=cos(t+r*9.)*.65;k*=.65+.52*sin(r*400.+t*2.5);}
if(kind==4.){k*=.55+wave*1.5;}
float d=yaw*head;
float x=p.x*cos(d)+p.z*sin(d);
float z=p.z*cos(d)-p.x*sin(d);
float y=p.y+view.w*z*head+.22*sin(t*1.5)*head+.12*beat*step(2.9,kind);
float entry=fx.z*fx.z;
x+=entry*18.*sin(r*500.);
y+=entry*16.*cos(r*900.);
float scale=1.+.006*z;
gl_Position=vec4(vec2(x,y+4.0)*view.xy*scale,0.,1.);
gl_PointSize=max(1.,view.z*(1.1+min(1.5,k)+r*.45));
vec3 tint=mix(vec3(.25,.68,1.),vec3(.76,.55,1.),clamp(r*.75+fx.x,0.,1.));
tint=mix(tint,vec3(.88,.97,1.),min(1.,k*.72+wave*.23));
if(fx.w>.5)tint=mix(tint,vec3(.2,1.,.85),.54);
if(fx.w<-.5)tint=mix(tint,vec3(.58,.7,.84),.8);
color=vec4(tint,min(.98,k*(.7+.52*amp+.27*wave)*(1.-.6*entry)));
}`.replace('smoothstep(-3.9,-4.5,p.y)','(1.-smoothstep(-4.5,-3.9,p.y))'))
shader(gl.FRAGMENT_SHADER,`precision mediump float;varying vec4 color;
void main(){vec2 a=gl_PointCoord-.5;float k=max(0.,1.-4.*dot(a,a));gl_FragColor=vec4(color.rgb,color.a*k*k);}`)
gl.linkProgram(program);if(!gl.getProgramParameter(program,gl.LINK_STATUS))throw Error()
gl.useProgram(program);gl.bindBuffer(gl.ARRAY_BUFFER,gl.createBuffer())
for(const [i,s] of ['xyz','attr'].entries()){let n=gl.getAttribLocation(program,s);gl.enableVertexAttribArray(n);gl.vertexAttribPointer(n,3,gl.FLOAT,false,24,i*12)}
gl.enable(gl.BLEND);gl.blendFuncSeparate(gl.SRC_ALPHA,gl.ONE,gl.ONE,gl.ONE)
}
let count=0,style=-1,start=0
function build(n){
 let a=[],seed=9281
 const R=()=>((seed=16807*seed%2147483647)/2147483647)
 const {sin,cos,hypot,abs,pow,exp,PI}=Math
 const add=(x,y,z,g,k,r=R())=>a.push(x,y,z,g,k,r)
 for(let i=0;i<f.length;i+=3){
 let [A,B,C]=f.slice(i,i+3).map(j=>v[j]),[u,h,d]=B.map((x,j)=>x-A[j]),[l,m,o]=C.map((x,j)=>x-A[j])
 let X=h*o-d*m,Y=d*l-u*o,Z=u*m-h*l,L=hypot(X,Y,Z)
 if(!L)continue
 let light=abs((.55*X+.76*Y+.25*Z)/L),edge=1-abs(Z/L)
 for(let j=0;j<L*72;j++){
 let s=R(),t=R();if(s+t>1){s=1-s;t=1-t}
 let x=(A[0]+s*u+t*l)*.936,y=A[1]+s*h+t*m,z=A[2]+s*d+t*o
 let lip=exp(-x*x*.36-(y+4)**2*3),ey=exp(-((abs(x)-3)**2)*.5-(y-2.6)**2*2)
 x*=.95-.15*Math.max(0,-y/8); y+=.24*lip*x*x;let k=(.062+.25*light**3+.44*edge**2+.16*lip)*(1-.76*ey)
 if(n==0)k*=.14+1.24*edge**2+.09*lip;if(n==0&&abs(x)<2.1&&y<2)k*=.22
 if(n>1){let dy=n==3?.34:.23;y=Math.round((y+z*.22)/dy)*dy-z*.22;k*=.81}
 add(x,y,z,0,k*(.38+R()))
 }
 }
 for(let side of [-1,1]){
 for(let i=0;i<500;i++){
 let s=R()*2-1,w=1-s*s
 add(side*(2.95+s*1.48),2.57+s*.012+(n===0?0:w*(R()<.65?.43:-.24)),4.2,1,(n===0?.32:.22)*w)
 let p=R()*PI*2;add(side*2.95+cos(p)*.32,2.67+sin(p)*.32,4.25,1,n===0?.004:.145)
 }
 // Neck, shoulders and radial collar
 for(let j=0;j<100;j++){
 let r=R(),b=R()
 for(let i=0;i<145;i++){
 let t=i/145,x=3.35+.37*sin(t*6)+t**4*13
 let y=-6.4-10*t-3*r*t-3*t**10
 add(side*x*(1-r*.9),y,1+2*r,4,(j<3?.54:.106)*(1-t**9),b)
 }
 }
 if(n<3)for(let j=0;j<190;j++){
 let r=R(),b=R(),e=R(),h=n===1?side*4:0
 for(let i=0;i<153;i++){
 let t=i/152,x,y,z
 if(n==0){
 let q=t*1.571
 x=side*((6.15+2.2*r)*sin(q)+.13);y=1+(6.4+3*r)*cos(q)+.39*sin(t*6);z=4.35-5*t
 if(i>74){let u=(i-74)/78;x=side*(6.37+2.2*r+u**2*(1.5+6*b)+sin(u*6+b)*.45*u);y=1-21*u;z=-.5+2*b}
 else {q=i/74*1.571;x=side*((6.24+2.2*r)*sin(q)+.13);y=1+(6.4+3*r)*cos(q)+.54*sin(q*2);z=4.35-4.85*q/1.571}
 }else if(n==1){
 x=side*6.6*cos(t*2.3)+t**2*(4+15*r);y=2+sin(t*2.5)*(6.2+3*e)+r*t*2;z=sin(t*3)*3
 x+=R()*t**2*3;y+=R()*t**2*3
 }else{
 let q=t*3.3
 x=side*(7.5+3*r)*sin(q)+1.9*cos(2*q)-1.1;y=1+(7.2+2*r)*cos(q)+.75*sin(q*5+b);z=3*cos(q*2)
 }
 add(x,y,z,2,(j%19==0?.92:.102)*(.24+e)*(1-t**5),b+i*0.000001)
 }
 }
 if(n==3)for(let j=0;j<58;j++){let x=R()*6.1;for(let i=0;i<64;i++)add(side*x,Math.sqrt(133-x*x)-i*.058,-1,4,.145*(1-i/64))}
 }
 for(let i=0;i<3300;i++){let t=R()*PI*2,r=7.6+R()**2*13;add(cos(t)*r,sin(t)*r,-2,3,R()**4*.9)}
 if(n>=2)for(let i=0;i<3800;i++){let t=R()*6.283,r=n==3?11.55:14;add(cos(t)*r,(n===3?1:.32)*sin(t)*r+(n===3?0:cos(t)*4),-6,4,.32)}
 count=a.length/6;if(cpu){data=a;return};gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(a),gl.STATIC_DRAW)
}
let last=-100,px=0,py=0
c.onpointermove=e=>{let r=c.getBoundingClientRect();px=(e.clientX-r.x)/r.width-.5;py=(e.clientY-r.y)/r.height-.5}
c.onpointerleave=()=>{px=py=0}
let yaw=0,pitch=0,uniform=['ctl','view','fx'].map(k=>gl?.getUniformLocation(program,k))
function draw(ms){
 let {n,a,s,low,mini}=read(),t=ms*.001
 if(!document.hidden&&!mini&&ms-last>=(low?90:cpu?49:31)&&c.clientWidth){
 last=ms
 let d=Math.min(2,devicePixelRatio,1050/Math.max(c.clientWidth,c.clientHeight)),w=Math.round(c.clientWidth*d),h=Math.round(c.clientHeight*d)
 if(w!==c.width||h!==c.height){c.width=w;c.height=h;gl?.viewport(0,0,w,h)}
 if(n!==style){style=n;build(n);start=t}
 let scale=Math.min(w/31,h/34)
 yaw+=.12*((low?0:Math.sin(t*.64)*.115+px*.89+(n==1?-.19:n==2?.24:0)+(s==4?.22*Math.sin(t*2):0))-yaw)
 pitch+=.1*((low?0:.055*Math.sin(t*.96)-py*.42+(s==1?.09:s==2?-.12:s==6?.11*Math.sin(t*5):0))-pitch)
 if(cpu){
 let g=c.getContext('2d');g.clearRect(0,0,w,h);g.globalCompositeOperation='lighter'
 g.fillStyle=n===2?'#ab97ff':'#7ecaff'
 let prior=null
 for(let i=0;i<data.length;i+=6){
 let x=data[i],y=data[i+1],z=data[i+2],k=data[i+3],r=data[i+5]
 if(k===0&&i%12)continue
 if(k===4&&i%18)continue
 let q=yaw*Math.min(1,Math.max(0,(y+14)/8))
 if(k===2)x+=.35*Math.sin(t*2+r*6+y*.22)*Math.min(1,(11-y)/18)
 if(k===3)x+=.72*Math.sin(t+r*66)
 if(y< -4&&y> -8)y-=.5*a
 let blink=low?0:Math.pow(Math.max(0,Math.sin(t*1.55)),165)
 let strength=data[i+4]*(.83+a*.5+.34*Math.sin(t*(s===0?1:3)+y*.6+r*2))
 let X=w/2+scale*(x*Math.cos(q)+z*Math.sin(q)),Y=h/2-scale*(4+y+pitch*z+.16*Math.sin(t))
 if(k===2&&n!==1){
 if(prior&&Math.abs(prior[2]-r)<.00001){
 g.lineTo(X,Y)
 }else{
 if(prior)g.stroke()
 g.beginPath();g.moveTo(X,Y);g.lineWidth=Math.max(.55,scale*.037)
 g.strokeStyle=r<.25?'#9975ff':r<.64?'#77beff':'#e3f2ff'
 g.globalAlpha=Math.min(.86,strength*(n===0?1.22:1))
 }
 prior=[X,Y,r];continue
 }
 if(prior){g.stroke();prior=null}
 g.globalAlpha=Math.min(1,strength*(k===1?1-blink:1))
 let b=Math.max(1,scale/(k===3?14:13))
 g.fillRect(X,Y,b,b)
 }
 requestAnimationFrame(draw);return
 }
 gl.clear(gl.COLOR_BUFFER_BIT)
 gl.uniform4f(uniform[0],t,a,yaw,low?0:Math.pow(Math.max(0,Math.sin(t*1.55)),165))
 gl.uniform4f(uniform[1],scale/w*2,scale/h*2,Math.max(.82,scale/21),pitch)
 gl.uniform4f(uniform[2],n===2||s===2?.48:-.08,low?0:s===0||s>6?1:4,low?0:Math.max(0,1-(t-start)/1.18),s===6?1:s>=7?-1:0)
 gl.drawArrays(gl.POINTS,0,count)
 }
 requestAnimationFrame(draw)
}
draw(0)
}
