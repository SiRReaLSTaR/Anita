const assert=require('node:assert/strict'),vm=require('node:vm'),fs=require('node:fs');
const src=fs.readFileSync(process.argv[2]||'float.html','utf8').match(/<script>([\s\S]+)<\/script>/)[1];
let time=0,draws=0,counter=0,options,clear,fragment;
const queue=new Map(),uniforms={};
const gl=new Proxy({
  clearColor:(...args)=>clear=args,shaderSource:(_,text)=>{if(text.includes('gl_FragColor'))fragment=text},
  getShaderParameter:()=>true,getProgramParameter:()=>true,isContextLost:()=>false,
  getUniformLocation:(_,name)=>name,drawElements:()=>draws++,
  uniform2f:(name,...values)=>uniforms[name]=values,uniform4f:(name,...values)=>uniforms[name]=values
},{get:(target,k)=>target[k]??(()=>null)});
const button=()=>({click(){this.onclick?.()}});
const classes=new Set(),nodes={
 '#field':{dataset:{},addEventListener(){},classList:{toggle(k,v){v?classes.add(k):classes.delete(k)},add:k=>classes.add(k),remove:k=>classes.delete(k)}},
 '#portrait':{complete:true,naturalWidth:627,style:{}},'#bust':{getContext:(_,opts)=>{options=opts;return gl},clientWidth:124,style:{},addEventListener(){}},
 '#wink':button(),'#look':button(),'#fallbackFace':{}
};
const ctx={window:{},document:{querySelector:k=>nodes[k],hidden:false},matchMedia:()=>({matches:false}),devicePixelRatio:2,
 performance:{now:()=>time},requestAnimationFrame(fn){queue.set(++counter,fn);return counter},
 cancelAnimationFrame(i){queue.delete(i)}};
vm.runInNewContext(src,ctx);
const event=(a,b)=>ctx.window.anitaAvatarEvent(a,b);
const frame=t=>{time=t;let ops=[...queue.values()];queue.clear();for(const fn of ops)fn(t)};
frame(64);assert.equal(draws,0,'hidden overlay should not render');
event('visible','true');frame(100);assert.equal(draws,1);assert.equal(options.alpha,true);assert.deepEqual(clear,[0,0,0,0]);assert.match(fragment,/vec4\(color,portrait\.a\)/);assert.equal(nodes['#bust'].style.opacity,'1');
event('heard','Göz kırp');frame(250);assert.deepEqual(uniforms.eyes,[0,1],'only left eye closes');
event('heard','Çok beğendim');frame(325);frame(400);assert.ok(uniforms.expression[1]>0);
event('heard','Beğenmedim');for(let t=480;t<=1200;t+=80)frame(t);
assert.ok(uniforms.expression[1]<0);
event('visible','false');event('visible','true');event('voice','speaking');frame(1280);frame(1360);
assert.ok(uniforms.face[3]>0,'jaw animates in speaking state');
const count=draws;event('visible','false');frame(1450);assert.equal(draws,count);
console.log('PASS: shared Tül overlay renderer, left wink, moods, voice jaw, hidden pause');
