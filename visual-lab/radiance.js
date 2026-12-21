// A fully opaque portrait is independent of the effects surface.
function radiance(){
 const field=$('#field'),art=$('#art'),canvas=$('#light'),g=canvas.getContext('2d')
 const stars=Array.from({length:350},(_,i)=>[Math.random()*6.283,.41+Math.random()*.28,Math.random(),Math.random()])
 const light=['#95eaff','#62e8ff','#ba9aff','#a0dfff','#82afff','#dbc0ff','#8effdc','#ffb48e','#becce8']
 let last=0,tx=.5,ty=.86,flash=-9
 field.onpointerdown=e=>{
  let box=art.getBoundingClientRect()
  tx=(e.clientX-box.left)/box.width;ty=(e.clientY-box.top)/box.height;flash=performance.now()/1000
 }
 function tick(ms){
  if(mini||document.hidden||ms-last<(low?120:s===0?50:32))return
  last=ms
  const size=Math.min(1100,Math.round(art.clientWidth*Math.min(devicePixelRatio,2)))
  if(!size||!g)return
  if(canvas.width!==size)canvas.width=canvas.height=size
  g.setTransform(size,0,0,size,0,0)
  g.clearRect(0,0,1,1);g.globalCompositeOperation='lighter'
  let t=ms/1000,c=light[s],v=low?0:t,energy=Math.min(1,a+.12+.07*Math.sin(v*2))
  function mote(x,y,r,alpha,color=c){
   g.globalAlpha=alpha;g.fillStyle=color;g.beginPath();g.arc(x,y,r,0,Math.PI*2);g.fill()
  }
  function glow(x,y,r,alpha){
   let q=g.createRadialGradient(x,y,0,x,y,r)
   q.addColorStop(0,c);q.addColorStop(1,c+'00');g.fillStyle=q;g.globalAlpha=alpha;g.fillRect(x-r,y-r,2*r,2*r)
  }
  for(let [p,r,h,b] of stars){
   let phi=p+v*(.042+.035*b),z=Math.sin(phi)*r,sc=1/(1-.33*z)
   let x=.5+r*Math.cos(phi)*sc,y=.5+((h+v*(.015+b*.03))%1-.5)*sc
   if(Math.abs(x-.5)<.19&&y<.68)continue
   let l=(.5+.45*Math.sin(p*17+v*2.4))*(.55+energy*.4)
   mote(x,y,(.00065+.0016*b)*sc,l,b>.6?'#ffffff':c)
  }
  if(n===0){
   for(let side of [-1,1]){
    for(let j=0;j<9;j++){
     let u=(v*(.21+.006*j)+j/9)%1
     let x=.51+side*(.185+.20*u**3+.016*Math.sin(j)+.01*Math.sin(v+j))
     let y=.25+.72*u
     glow(x,y,.024,.26);mote(x,y,.0025,.94,'white')
    }
   }
   glow(.505,.883,.085+.11*energy,.5)
  }
  if(n===3||s===6||s===2||s===4){
   let angle=v*(s===4?2:.75)
   for(let j=0;j<65;j++)mote(.507+Math.cos(angle-j*.013)*.432,.445+Math.sin(angle-j*.013)*.432,.0023,(65-j)/75)
  }
  if(n===1||n===2)glow(.5+.29*Math.sin(v),.22+.12*Math.cos(v),.14,.24+energy*.32)
  if(!low&&t-flash<1.25){
   let b=(t-flash)/1.25
   g.strokeStyle=c;g.globalAlpha=(1-b)*.7;g.lineWidth=.002;g.beginPath();g.arc(tx,ty,b*.48,0,Math.PI*2);g.stroke()
   glow(tx,ty,.17,(1-b)*.52)
  }
  if(s===1||s===3){
   for(let j=-28;j<=28;j++){
    let h=.002+Math.pow(Math.cos(j*.055),2)*(.004+energy*.036*(1+Math.sin(j*.65+v*7)))
    g.globalAlpha=.9;g.fillStyle=c;g.fillRect(.5+j*.009,.914-h,.003,h*2)
   }
  }
 }
 return tick
}
