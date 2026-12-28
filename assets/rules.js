'use strict';
const R=(()=>{
 const day=(d=new Date())=>[d.getFullYear(),d.getMonth()+1,d.getDate()].join('/');
 const words=t=>t.match(/[\p{L}]{3,}/gu)||[];
 function mix(a){a=a.slice();for(let i=a.length-1;i>0;i--){let j=Math.floor(Math.random()*(i+1));[a[j],a[i]]=[a[i],a[j]]}return a}
 function question(raw){
  const text=raw.replace(/\s+/g,' ').trim();
  const opts=[...new Set(words(text).filter(w=>w.length>=5&&w.length<20).map(w=>w.toLowerCase()))];
  if(opts.length<4)return;
  const m=mix([...text.matchAll(/[\p{L}]{5,19}/gu)].filter(m=>m.index>16&&m.index<text.length-10&&opts.includes(m[0].toLowerCase())))[0];if(!m)return;
  const a=text.slice(0,m.index),b=text.slice(m.index+m[0].length),ans=m[0].toLowerCase();
  return {ans,choices:mix([ans,...mix(opts.filter(w=>w!==ans)).slice(0,3)]),clue:(a.length>80?'…'+a.slice(-80).replace(/^\S*\s/,''):a)+'______'+(b.length>84?b.slice(0,84).replace(/\s\S*$/,'')+'…':b)}
 }
 function hash(str){let h=2166136261;for(const c of str.toLowerCase().replace(/[^\p{L}\d]/gu,''))h=Math.imul(h^c.charCodeAt(0),16777619);return 'h'+(h>>>0).toString(36)}
 function parse(raw){return raw.replace(/\r/g,'').split(/={8,}/).map(b=>{
 const rows=b.trim().split('\n').map(x=>x.trim()).filter(Boolean),ref=(rows[1]||'').match(/(?:posição|posiç[aã]o|location|posición|página|page|loc\.)\s*:?\s*([\d.,]+)/i);
 return {title:rows[0],pos:ref?.[1],text:rows.slice(2).join(' ')}
 }).filter(x=>x.title&&x.pos&&words(x.text).length>=5)}
 function spans(points,now=Date.now()){
 let ret=[];for(let i=1;i<points.length;i++){
 const a=points[i-1],b=points[i],t=(b.t-a.t)/1000;
 if(!(t>0&&t<=120&&b.t<=now+60000&&day(new Date(a.t))===day(new Date(now))))continue;
 let d=NaN,r=Math.PI/180;
 if([a.lat,b.lat,a.lon,b.lon].every(Number.isFinite)&&Math.max(Math.abs(a.lat),Math.abs(b.lat))<=90&&Math.max(Math.abs(a.lon),Math.abs(b.lon))<=180)d=12742000*Math.asin(Math.sqrt(Math.sin((a.lat-b.lat)*r/2)**2+Math.cos(a.lat*r)*Math.cos(b.lat*r)*Math.sin((a.lon-b.lon)*r/2)**2));
 else if(Number.isFinite(a.d)&&Number.isFinite(b.d))d=b.d-a.d;
 if((d/t>=.45&&d/t<=18)||(Number.isNaN(d)&&a.hr>50&&a.hr<230&&b.hr>50&&b.hr<230))ret.push([a.t,b.t])
 }return ret}
 function merge(arr){let out=[];for(const p of arr.slice().sort((a,b)=>a[0]-b[0])){const prev=out.at(-1);if(prev&&p[0]<=prev[1])prev[1]=Math.max(prev[1],p[1]);else out.push(p.slice())}return out}
 const seconds=a=>Math.floor(merge(a).reduce((s,p)=>s+p[1]-p[0],0)/1000);
 return {day,words,mix,question,hash,parse,spans,merge,seconds}
})();
if(typeof module!=='undefined')module.exports=R;
